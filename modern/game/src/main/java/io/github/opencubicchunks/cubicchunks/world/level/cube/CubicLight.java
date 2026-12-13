package io.github.opencubicchunks.cubicchunks.world.level.cube;

import java.util.ArrayDeque;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.util.CubicLightMath;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Minimal incremental block-light propagation for {@link LevelCube}s outside the
 * vanilla range. Vanilla's {@code LevelLightEngine} only knows the 2D sections inside
 * {@code [minY, maxY)}, so light emitters (torches, lava, glowstone, lanterns) placed
 * in cubic terrain would otherwise never light anything.
 *
 * <p>The BFS only touches loaded cubes (via the supplied {@link CubeSource}); the
 * maximum light radius is 15 blocks, so propagation stays cheap and is bounded by a
 * hard iteration guard.</p>
 */
public final class CubicLight {
    private static final int SHIFT = CubicConstants.SIZE_BITS;
    private static final int LOCAL_MASK = LevelCube.SIZE - 1;
    private static final int MAX_ITERATIONS = 200_000;
    private static final int OPAQUE_DAMPENING = 15;

    private static final int[][] DIRECTIONS = {
            {-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}
    };

    /** Resolves a loaded cube by {@code CloPos.asLong()}, or {@code null} if absent. */
    @FunctionalInterface
    public interface CubeSource {
        LevelCube get(long cloPosAsLong);
    }

    private CubicLight() {
    }

    /**
     * Resolves the light level at a block for an out-of-range {@code Y}. Used by both
     * {@code MixinLevel.getBrightness} (entities/hand) and
     * {@code MixinRenderSectionRegion.getBrightness} (terrain meshing) so the two never
     * disagree. Underground cubes have zeroed sky/block layers → returns 0 (real
     * darkness); cubes at/above {@code maxY} get sky 15.
     */
    public static int sample(LightLayer layer, int worldY, int minY, int maxY,
                             LevelCube cube, int localX, int localY, int localZ) {
        if (layer == LightLayer.SKY) {
            int nibble = cube == null ? 0 : cube.getSkyLightAt(localX, localY, localZ);
            return CubicLightMath.skyBrightness(worldY, minY, maxY, cube != null, nibble);
        }
        int nibble = cube == null ? 0 : cube.getBlockLightAt(localX, localY, localZ);
        return CubicLightMath.blockBrightness(cube != null, nibble);
    }

    /**
     * Updates the cube block light after a block changed from {@code oldState} to
     * {@code newState} at cube-local coordinates.
     */
    public static void onBlockChanged(LevelCube cube, int localX, int localY, int localZ,
                                      BlockState oldState, BlockState newState, CubeSource source) {
        int oldEmit = oldState.getLightEmission();
        int newEmit = newState.getLightEmission();
        if (oldEmit == newEmit) {
            return;
        }
        int wx = cube.getCloPos().getX() * LevelCube.SIZE + localX;
        int wy = cube.getCloPos().getY() * LevelCube.SIZE + localY;
        int wz = cube.getCloPos().getZ() * LevelCube.SIZE + localZ;
        if (oldEmit > 0) {
            removeLight(wx, wy, wz, oldEmit, source);
        }
        if (newEmit > 0) {
            addLight(wx, wy, wz, newEmit, source);
        }
    }

    private static void addLight(int wx, int wy, int wz, int level, CubeSource source) {
        if (level <= 0) {
            return;
        }
        // Max-merge: an already-brighter cell is left as is, but we still enqueue so a
        // re-propagation after a removal can refill the region it darkened.
        setBlockLight(source, wx, wy, wz, level);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] {wx, wy, wz, level});
        propagate(queue, source);
    }

    private static void propagate(ArrayDeque<int[]> queue, CubeSource source) {
        int iterations = 0;
        while (!queue.isEmpty() && iterations++ < MAX_ITERATIONS) {
            int[] entry = queue.poll();
            int currentLevel = entry[3];
            if (currentLevel <= 1) {
                continue;
            }
            int nextLevel = currentLevel - 1;
            for (int[] dir : DIRECTIONS) {
                int nx = entry[0] + dir[0];
                int ny = entry[1] + dir[1];
                int nz = entry[2] + dir[2];
                if (lightDampening(source, nx, ny, nz) >= OPAQUE_DAMPENING) {
                    continue;
                }
                if (getBlockLight(source, nx, ny, nz) >= nextLevel) {
                    continue;
                }
                setBlockLight(source, nx, ny, nz, nextLevel);
                queue.add(new int[] {nx, ny, nz, nextLevel});
            }
        }
    }

    /**
     * Seeds block light from every emitter already present in a freshly generated cube and
     * runs a single multi-source BFS (used after underground structures place torches, lava,
     * etc.). Only this cube is touched; cross-cube spill is handled when a neighbour cube
     * generates its own emitters.
     */
    public static void relightEmitters(LevelCube cube) {
        CubeSource source = key -> key == cube.getCloPos().asLong() ? cube : null;
        int size = LevelCube.SIZE;
        int baseX = cube.getCloPos().getX() * size;
        int baseY = cube.getCloPos().getY() * size;
        int baseZ = cube.getCloPos().getZ() * size;
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    int emit = cube.getBlockState(x, y, z).getLightEmission();
                    if (emit > 0) {
                        cube.setBlockLightAt(x, y, z, emit);
                        queue.add(new int[] {baseX + x, baseY + y, baseZ + z, emit});
                    }
                }
            }
        }
        if (!queue.isEmpty()) {
            propagate(queue, source);
        }
    }

    private static void removeLight(int wx, int wy, int wz, int oldLevel, CubeSource source) {
        ArrayDeque<int[]> removeQueue = new ArrayDeque<>();
        ArrayDeque<int[]> reAddQueue = new ArrayDeque<>();
        // The source's own cell held (at least) its emission; clear it.
        setBlockLight(source, wx, wy, wz, 0);
        removeQueue.add(new int[] {wx, wy, wz, oldLevel});
        int iterations = 0;
        while (!removeQueue.isEmpty() && iterations++ < MAX_ITERATIONS) {
            int[] entry = removeQueue.poll();
            int level = entry[3];
            for (int[] dir : DIRECTIONS) {
                int nx = entry[0] + dir[0];
                int ny = entry[1] + dir[1];
                int nz = entry[2] + dir[2];
                int neighborLevel = getBlockLight(source, nx, ny, nz);
                if (neighborLevel == 0) {
                    continue;
                }
                if (neighborLevel < level) {
                    setBlockLight(source, nx, ny, nz, 0);
                    removeQueue.add(new int[] {nx, ny, nz, neighborLevel});
                } else {
                    // Lit by another source: repropagate from here.
                    reAddQueue.add(new int[] {nx, ny, nz, neighborLevel});
                }
            }
        }
        while (!reAddQueue.isEmpty()) {
            int[] entry = reAddQueue.poll();
            int level = getBlockLight(source, entry[0], entry[1], entry[2]);
            if (level > 0) {
                addLight(entry[0], entry[1], entry[2], level, source);
            }
        }
    }

    private static int getBlockLight(CubeSource source, int x, int y, int z) {
        LevelCube cube = cubeAt(source, x, y, z);
        if (cube == null) {
            return 0;
        }
        return cube.getBlockLightAt(x & LOCAL_MASK, y & LOCAL_MASK, z & LOCAL_MASK);
    }

    private static void setBlockLight(CubeSource source, int x, int y, int z, int value) {
        LevelCube cube = cubeAt(source, x, y, z);
        if (cube == null) {
            return;
        }
        cube.setBlockLightAt(x & LOCAL_MASK, y & LOCAL_MASK, z & LOCAL_MASK, value);
    }

    private static int lightDampening(CubeSource source, int x, int y, int z) {
        LevelCube cube = cubeAt(source, x, y, z);
        if (cube == null) {
            return OPAQUE_DAMPENING; // unknown cube: treat as opaque, don't spill into it
        }
        BlockState state = cube.getBlockState(x & LOCAL_MASK, y & LOCAL_MASK, z & LOCAL_MASK);
        return state.getLightDampening();
    }

    private static LevelCube cubeAt(CubeSource source, int x, int y, int z) {
        return source.get(CloPos.cube(x >> SHIFT, y >> SHIFT, z >> SHIFT).asLong());
    }
}
