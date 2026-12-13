package io.github.opencubicchunks.cubicchunks.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Server -> client compact single-block delta inside an already-sent cube. */
public record CubeBlockUpdatePayload(BlockPos pos, BlockState state) implements CustomPacketPayload {
    public static final Type<CubeBlockUpdatePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("cubichunks_remake", "cube_block_update"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CubeBlockUpdatePayload> STREAM_CODEC = StreamCodec.of(
            (RegistryFriendlyByteBuf buf, CubeBlockUpdatePayload payload) -> {
                buf.writeVarInt(payload.pos.getX());
                buf.writeVarInt(payload.pos.getY());
                buf.writeVarInt(payload.pos.getZ());
                buf.writeVarInt(Block.getId(payload.state));
            },
            (RegistryFriendlyByteBuf buf) -> {
                BlockPos pos = new BlockPos(buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
                BlockState state = Block.stateById(buf.readVarInt());
                return new CubeBlockUpdatePayload(pos, state);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
