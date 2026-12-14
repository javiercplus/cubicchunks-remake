package io.github.opencubicchunks.cubicchunks.platform;

import io.github.opencubicchunks.cubicchunks.network.CubeBlockUpdatePayload;
import io.github.opencubicchunks.cubicchunks.network.CubeBlockDestructionPayload;
import io.github.opencubicchunks.cubicchunks.network.CubeBlockEventPayload;
import io.github.opencubicchunks.cubicchunks.network.CubePayload;
import io.github.opencubicchunks.cubicchunks.network.CubeUseItemOnHandler;
import io.github.opencubicchunks.cubicchunks.network.CubeUseItemOnPayload;
import io.github.opencubicchunks.cubicchunks.network.CubicNetworking;
import io.github.opencubicchunks.cubicchunks.network.DropCubePayload;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** Fabric 26.3 payload registration (Fabric API 0.169.0+26.3). */
public final class FabricCubicNetworking implements CubicNetworking.INetworking {
    @Override
    public void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(CubePayload.TYPE, CubePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(DropCubePayload.TYPE, DropCubePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CubeBlockUpdatePayload.TYPE, CubeBlockUpdatePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CubeBlockDestructionPayload.TYPE, CubeBlockDestructionPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CubeBlockEventPayload.TYPE, CubeBlockEventPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CubeUseItemOnPayload.TYPE, CubeUseItemOnPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CubeUseItemOnPayload.TYPE, (payload, context) ->
                context.server().execute(() -> CubeUseItemOnHandler.handle(context.player(), payload)));
    }

    @Override
    public void sendCube(ServerPlayer player, LevelCube cube) {
        ServerPlayNetworking.send(player, CubePayload.of(cube));
    }

    @Override
    public void sendDrop(ServerPlayer player, CloPos pos) {
        ServerPlayNetworking.send(player, new DropCubePayload(pos.asLong()));
    }

    @Override
    public void sendBlockUpdate(ServerPlayer player, BlockPos pos, BlockState state) {
        ServerPlayNetworking.send(player, new CubeBlockUpdatePayload(pos, state));
    }

    @Override
    public void sendBlockDestruction(ServerPlayer player, int breakerId, BlockPos pos, int progress) {
        ServerPlayNetworking.send(player, new CubeBlockDestructionPayload(breakerId, pos.getX(), pos.getY(), pos.getZ(), progress));
    }

    @Override
    public void sendBlockEvent(ServerPlayer player, BlockPos pos,
                               net.minecraft.world.level.block.Block block, int b0, int b1) {
        ServerPlayNetworking.send(player, CubeBlockEventPayload.of(pos, block, b0, b1));
    }
}
