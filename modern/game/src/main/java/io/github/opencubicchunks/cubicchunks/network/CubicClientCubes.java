package io.github.opencubicchunks.cubicchunks.network;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicLight;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Client-side cache of real {@link LevelCube}s streamed by the server. */
public final class CubicClientCubes {
    public interface Listener {
        void cubeReceived(LevelCube cube);

        void cubeDropped(long cloPos);

        void blockUpdated(int x, int y, int z);

        default void serverBlockUpdated(BlockPos pos, BlockState state) {
        }

        default void blockDestruction(int breakerId, BlockPos pos, int progress) {
        }

        default void blockEvent(BlockPos pos, net.minecraft.world.level.block.Block block, int b0, int b1) {
        }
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
            int lx = pos.getX() & (LevelCube.SIZE - 1);
            int ly = pos.getY() & (LevelCube.SIZE - 1);
            int lz = pos.getZ() & (LevelCube.SIZE - 1);
            BlockState oldState = cube.getBlockState(lx, ly, lz);
            cube.setBlockState(lx, ly, lz, payload.state());
            if (oldState != payload.state()) {
                CubicLight.onBlockChanged(cube, lx, ly, lz, oldState, payload.state(), CUBES::get);
            }
            Listener current = listener;
            if (current != null) {
                current.serverBlockUpdated(pos, payload.state());
                current.blockUpdated(pos.getX(), pos.getY(), pos.getZ());
            }
        }
    }

    public static void applyBlockDestruction(CubeBlockDestructionPayload payload) {
        Listener current = listener;
        if (current != null) {
            current.blockDestruction(payload.breakerId(), payload.pos(), payload.progress());
        }
    }

    public static void applyBlockEvent(CubeBlockEventPayload payload) {
        Listener current = listener;
        if (current != null) {
            current.blockEvent(payload.pos(), payload.block(), payload.b0(), payload.b1());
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
        int lx = x & (LevelCube.SIZE - 1);
        int ly = y & (LevelCube.SIZE - 1);
        int lz = z & (LevelCube.SIZE - 1);
        BlockState oldState = cube.getBlockState(lx, ly, lz);
        cube.setBlockState(lx, ly, lz, state);
        if (oldState != state) {
            CubicLight.onBlockChanged(cube, lx, ly, lz, oldState, state, CUBES::get);
        }
        Listener current = listener;
        if (current != null) {
            current.blockUpdated(x, y, z);
        }
        return true;
    }

    public static void notifyBlockUpdated(BlockPos pos) {
        Listener current = listener;
        if (current != null && pos != null) {
            current.blockUpdated(pos.getX(), pos.getY(), pos.getZ());
        }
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
