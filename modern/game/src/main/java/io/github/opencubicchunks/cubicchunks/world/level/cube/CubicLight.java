package io.github.opencubicchunks.cubicchunks.world.level.cube;

import java.util.Arrays;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.util.CubicLightMath;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * Incremental block-light propagation for {@link LevelCube}s outside the vanilla range.
 * Uses primitive flat {@link IntQuadQueue} buffers and {@link LevelChunkSection#maybeHas}
 * fast-paths to avoid per-node allocations and skip homogeneous air/stone sections.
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

    private static final class IntQuadQueue {
        private int[] data = new int[256 * 4];
        private int head;
        private int tail;

        boolean isEmpty() {
            return this.head >= this.tail;
        }

        void add(int x, int y, int z, int level) {
            if (this.tail + 4 > this.data.length) {
                if (this.head > 0) {
                    int remaining = this.tail - this.head;
                    System.arraycopy(this.data, this.head, this.data, 0, remaining);
                    this.head = 0;
                    this.tail = remaining;
                }
                if (this.tail + 4 > this.data.length) {
                    this.data = Arrays.copyOf(this.data, this.data.length * 2);
                }
            }
            int t = this.tail;
            this.data[t] = x;
            this.data[t + 1] = y;
            this.data[t + 2] = z;
            this.data[t + 3] = level;
            this.tail = t + 4;
        }

        int pollIndex() {
            int idx = this.head;
            this.head = idx + 4;
            return idx;
        }
    }

    private CubicLight() {
    }

    public static int sample(LightLayer layer, int worldY, int minY, int maxY,
                             LevelCube cube, int localX, int localY, int localZ) {
        if (layer == LightLayer.SKY) {
            int nibble = cube == null ? 0 : cube.getSkyLightAt(localX, localY, localZ);
            return CubicLightMath.skyBrightness(worldY, minY, maxY, cube != null, nibble);
        }
        int nibble = cube == null ? 0 : cube.getBlockLightAt(localX, localY, localZ);
        return CubicLightMath.blockBrightness(cube != null, nibble);
    }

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
        setBlockLight(source, wx, wy, wz, level);
        IntQuadQueue queue = new IntQuadQueue();
        queue.add(wx, wy, wz, level);
        propagate(queue, source);
    }

    private static void propagate(IntQuadQueue queue, CubeSource source) {
        int iterations = 0;
        while (!queue.isEmpty() && iterations++ < MAX_ITERATIONS) {
            int idx = queue.pollIndex();
            int cx = queue.data[idx];
            int cy = queue.data[idx + 1];
            int cz = queue.data[idx + 2];
            int currentLevel = queue.data[idx + 3];
            if (currentLevel <= 1) {
                continue;
            }
            int nextLevel = currentLevel - 1;
            for (int[] dir : DIRECTIONS) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];
                int nz = cz + dir[2];
                if (lightDampening(source, nx, ny, nz) >= OPAQUE_DAMPENING) {
                    continue;
                }
                if (getBlockLight(source, nx, ny, nz) >= nextLevel) {
                    continue;
                }
                setBlockLight(source, nx, ny, nz, nextLevel);
                queue.add(nx, ny, nz, nextLevel);
            }
        }
    }

    /**
     * Seeds block light from every emitter already present in a freshly generated cube.
     * Skips homogeneous air or non-emitting sections in O(1) via {@link LevelChunkSection#maybeHas}.
     */
    public static void relightEmitters(LevelCube cube) {
        CubeSource source = key -> key == cube.getCloPos().asLong() ? cube : null;
        int baseX = cube.getCloPos().getX() * LevelCube.SIZE;
        int baseY = cube.getCloPos().getY() * LevelCube.SIZE;
        int baseZ = cube.getCloPos().getZ() * LevelCube.SIZE;
        IntQuadQueue queue = new IntQuadQueue();
        int sectionsPerAxis = LevelCube.SECTIONS_PER_AXIS;
        for (int sy = 0; sy < sectionsPerAxis; sy++) {
            for (int sz = 0; sz < sectionsPerAxis; sz++) {
                for (int sx = 0; sx < sectionsPerAxis; sx++) {
                    LevelChunkSection section = cube.getSection(sx, sy, sz);
                    if (section.hasOnlyAir() || !section.maybeHas(state -> state.getLightEmission() > 0)) {
                        continue;
                    }
                    int offX = sx << 4;
                    int offY = sy << 4;
                    int offZ = sz << 4;
                    for (int ly = 0; ly < 16; ly++) {
                        for (int lx = 0; lx < 16; lx++) {
                            for (int lz = 0; lz < 16; lz++) {
                                int emit = section.getBlockState(lx, ly, lz).getLightEmission();
                                if (emit > 0) {
                                    int cx = offX + lx;
                                    int cy = offY + ly;
                                    int cz = offZ + lz;
                                    cube.setBlockLightAt(cx, cy, cz, emit);
                                    queue.add(baseX + cx, baseY + cy, baseZ + cz, emit);
                                }
                            }
                        }
                    }
                }
            }
        }
        if (!queue.isEmpty()) {
            propagate(queue, source);
        }
    }

    private static void removeLight(int wx, int wy, int wz, int oldLevel, CubeSource source) {
        IntQuadQueue removeQueue = new IntQuadQueue();
        IntQuadQueue reAddQueue = new IntQuadQueue();
        setBlockLight(source, wx, wy, wz, 0);
        removeQueue.add(wx, wy, wz, oldLevel);
        int iterations = 0;
        while (!removeQueue.isEmpty() && iterations++ < MAX_ITERATIONS) {
            int idx = removeQueue.pollIndex();
            int cx = removeQueue.data[idx];
            int cy = removeQueue.data[idx + 1];
            int cz = removeQueue.data[idx + 2];
            int level = removeQueue.data[idx + 3];
            for (int[] dir : DIRECTIONS) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];
                int nz = cz + dir[2];
                int neighborLevel = getBlockLight(source, nx, ny, nz);
                if (neighborLevel == 0) {
                    continue;
                }
                if (neighborLevel < level) {
                    setBlockLight(source, nx, ny, nz, 0);
                    removeQueue.add(nx, ny, nz, neighborLevel);
                } else {
                    reAddQueue.add(nx, ny, nz, neighborLevel);
                }
            }
        }
        while (!reAddQueue.isEmpty()) {
            int idx = reAddQueue.pollIndex();
            int rx = reAddQueue.data[idx];
            int ry = reAddQueue.data[idx + 1];
            int rz = reAddQueue.data[idx + 2];
            int level = getBlockLight(source, rx, ry, rz);
            if (level > 0) {
                addLight(rx, ry, rz, level, source);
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
            return OPAQUE_DAMPENING;
        }
        BlockState state = cube.getBlockState(x & LOCAL_MASK, y & LOCAL_MASK, z & LOCAL_MASK);
        return state.getLightDampening();
    }

    private static LevelCube cubeAt(CubeSource source, int x, int y, int z) {
        return source.get(CloPos.cube(x >> SHIFT, y >> SHIFT, z >> SHIFT).asLong());
    }
}
