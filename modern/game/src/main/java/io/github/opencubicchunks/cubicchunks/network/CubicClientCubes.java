package io.github.opencubicchunks.cubicchunks.network;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.core.BlockPos;

/** Client-side cache of real {@link LevelCube}s streamed by the server. */
public final class CubicClientCubes {
    public interface Listener {
        void cubeReceived(LevelCube cube);

        void cubeDropped(long cloPos);

        void blockUpdated(int x, int y, int z);
    }

    private static final Map<Long, LevelCube> CUBES = new ConcurrentHashMap<>();
    private static volatile Listener listener;

    private CubicClientCubes() {
    }

    public static void setListener(Listener newListener) {
        listener = newListener;
    }

    public static void accept(CubePayload payload) {
        LevelCube cube = payload.cube();
        CUBES.put(cube.getCloPos().asLong(), cube);
        Listener current = listener;
        if (current != null) {
            current.cubeReceived(cube);
        }
    }

    public static void drop(DropCubePayload payload) {
        CUBES.remove(payload.cloPos());
        Listener current = listener;
        if (current != null) {
            current.cubeDropped(payload.cloPos());
        }
    }

    public static void applyBlockUpdate(CubeBlockUpdatePayload payload) {
        BlockPos pos = payload.pos();
        int shift = CubicConstants.SIZE_BITS;
        long key = CloPos.cube(pos.getX() >> shift, pos.getY() >> shift, pos.getZ() >> shift).asLong();
        LevelCube cube = CUBES.get(key);
        if (cube != null) {
            cube.setBlockState(pos.getX() & (LevelCube.SIZE - 1), pos.getY() & (LevelCube.SIZE - 1),
                    pos.getZ() & (LevelCube.SIZE - 1), payload.state());
            Listener current = listener;
            if (current != null) {
                current.blockUpdated(pos.getX(), pos.getY(), pos.getZ());
            }
        }
    }

    /**
     * Applies a locally predicted block write (client-side prediction and vanilla
     * {@code ClientboundBlockUpdatePacket} application) to the cube cache, marking the
     * affected section dirty. Returns {@code false} if the target cube is not loaded.
     */
    public static boolean setBlockLocal(int x, int y, int z, net.minecraft.world.level.block.state.BlockState state) {
        int shift = CubicConstants.SIZE_BITS;
        long key = CloPos.cube(x >> shift, y >> shift, z >> shift).asLong();
        LevelCube cube = CUBES.get(key);
        if (cube == null) {
            return false;
        }
        cube.setBlockState(x & (LevelCube.SIZE - 1), y & (LevelCube.SIZE - 1), z & (LevelCube.SIZE - 1), state);
        Listener current = listener;
        if (current != null) {
            current.blockUpdated(x, y, z);
        }
        return true;
    }

    public static LevelCube get(long cloPos) {
        return CUBES.get(cloPos);
    }

    public static int size() {
        return CUBES.size();
    }

    public static void clear() {
        CUBES.clear();
    }
}
