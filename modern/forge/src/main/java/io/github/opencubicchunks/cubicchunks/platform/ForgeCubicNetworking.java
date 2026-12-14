package io.github.opencubicchunks.cubicchunks.platform;

import io.github.opencubicchunks.cubicchunks.network.CubeBlockUpdatePayload;
import io.github.opencubicchunks.cubicchunks.network.CubeBlockDestructionPayload;
import io.github.opencubicchunks.cubicchunks.network.CubeBlockEventPayload;
import io.github.opencubicchunks.cubicchunks.network.CubePayload;
import io.github.opencubicchunks.cubicchunks.network.CubeUseItemOnHandler;
import io.github.opencubicchunks.cubicchunks.network.CubeUseItemOnPayload;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.network.CubicNetworking;
import io.github.opencubicchunks.cubicchunks.network.DropCubePayload;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;

/** Forge 26.3 payload channel for cubic cube streaming. */
public final class ForgeCubicNetworking implements CubicNetworking.INetworking {
    private static Channel<CustomPacketPayload> channel;

    @Override
    public void registerPayloads() {
        channel = ChannelBuilder.named(Identifier.fromNamespaceAndPath("cubichunks_remake", "main"))
                .networkProtocolVersion(1)
                .payloadChannel()
                .play()
                .clientbound()
                .addMain(CubePayload.TYPE, CubePayload.STREAM_CODEC, (payload, context) -> {
                    CubicClientCubes.accept(payload);
                    context.setPacketHandled(true);
                })
                .addMain(DropCubePayload.TYPE, DropCubePayload.STREAM_CODEC, (payload, context) -> {
                    CubicClientCubes.drop(payload);
                    context.setPacketHandled(true);
                })
                .addMain(CubeBlockUpdatePayload.TYPE, CubeBlockUpdatePayload.STREAM_CODEC, (payload, context) -> {
                    CubicClientCubes.applyBlockUpdate(payload);
                    context.setPacketHandled(true);
                })
                .addMain(CubeBlockDestructionPayload.TYPE, CubeBlockDestructionPayload.STREAM_CODEC, (payload, context) -> {
                    CubicClientCubes.applyBlockDestruction(payload);
                    context.setPacketHandled(true);
                })
                .addMain(CubeBlockEventPayload.TYPE, CubeBlockEventPayload.STREAM_CODEC, (payload, context) -> {
                    CubicClientCubes.applyBlockEvent(payload);
                    context.setPacketHandled(true);
                })
                .serverbound()
                .addMain(CubeUseItemOnPayload.TYPE, CubeUseItemOnPayload.STREAM_CODEC, (payload, context) -> {
                    CubeUseItemOnHandler.handle(context.getSender(), payload);
                    context.setPacketHandled(true);
                })
                .build();
    }

    public static void sendUseItemOn(CubeUseItemOnPayload payload) {
        if (channel != null) {
            channel.send(payload, PacketDistributor.SERVER.noArg());
        }
    }

    @Override
    public void sendCube(ServerPlayer player, LevelCube cube) {
        if (channel != null) {
            channel.send(CubePayload.of(cube), PacketDistributor.PLAYER.with(player));
        }
    }

    @Override
    public void sendDrop(ServerPlayer player, CloPos pos) {
        if (channel != null) {
            channel.send(new DropCubePayload(pos.asLong()), PacketDistributor.PLAYER.with(player));
        }
    }

    @Override
    public void sendBlockUpdate(ServerPlayer player, BlockPos pos, BlockState state) {
        if (channel != null) {
            channel.send(new CubeBlockUpdatePayload(pos, state), PacketDistributor.PLAYER.with(player));
        }
    }

    @Override
    public void sendBlockDestruction(ServerPlayer player, int breakerId, BlockPos pos, int progress) {
        if (channel != null) {
            channel.send(new CubeBlockDestructionPayload(breakerId, pos.getX(), pos.getY(), pos.getZ(), progress),
                    PacketDistributor.PLAYER.with(player));
        }
    }

    @Override
    public void sendBlockEvent(ServerPlayer player, BlockPos pos,
                               net.minecraft.world.level.block.Block block, int b0, int b1) {
        if (channel != null) {
            channel.send(CubeBlockEventPayload.of(pos, block, b0, b1), PacketDistributor.PLAYER.with(player));
        }
    }
}
