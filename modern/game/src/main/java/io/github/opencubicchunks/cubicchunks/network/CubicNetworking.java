package io.github.opencubicchunks.cubicchunks.network;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.server.level.ServerPlayer;

/**
 * Loader-neutral networking SPI. The Forge/Fabric projects install an
 * implementation that registers the payload types on their own channel APIs.
 */
public final class CubicNetworking {
    public interface INetworking {
        void registerPayloads();

        void sendCube(ServerPlayer player, LevelCube cube);

        void sendDrop(ServerPlayer player, CloPos pos);

        void sendBlockUpdate(ServerPlayer player, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state);

        void sendBlockDestruction(ServerPlayer player, int breakerId, net.minecraft.core.BlockPos pos, int progress);

        void sendBlockEvent(ServerPlayer player, net.minecraft.core.BlockPos pos,
                            net.minecraft.world.level.block.Block block, int b0, int b1);
    }

    private static volatile INetworking impl;

    private CubicNetworking() {
    }

    public static void set(INetworking networking) {
        impl = networking;
    }

    public static boolean isSet() {
        return impl != null;
    }

    public static void register() {
        INetworking networking = impl;
        if (networking != null) {
            networking.registerPayloads();
        }
    }

    public static void sendCube(ServerPlayer player, LevelCube cube) {
        INetworking networking = impl;
        if (networking != null) {
            networking.sendCube(player, cube);
        }
    }

    public static void sendDrop(ServerPlayer player, CloPos pos) {
        INetworking networking = impl;
        if (networking != null) {
            networking.sendDrop(player, pos);
        }
    }

    public static void sendBlockUpdate(ServerPlayer player, net.minecraft.core.BlockPos pos,
                                       net.minecraft.world.level.block.state.BlockState state) {
        INetworking networking = impl;
        if (networking != null) {
            networking.sendBlockUpdate(player, pos, state);
        }
    }

    public static void sendBlockDestruction(ServerPlayer player, int breakerId,
                                            net.minecraft.core.BlockPos pos, int progress) {
        INetworking networking = impl;
        if (networking != null) {
            networking.sendBlockDestruction(player, breakerId, pos, progress);
        }
    }

    public static void sendBlockEvent(ServerPlayer player, net.minecraft.core.BlockPos pos,
                                      net.minecraft.world.level.block.Block block, int b0, int b1) {
        INetworking networking = impl;
        if (networking != null) {
            networking.sendBlockEvent(player, pos, block, b0, b1);
        }
    }
}
