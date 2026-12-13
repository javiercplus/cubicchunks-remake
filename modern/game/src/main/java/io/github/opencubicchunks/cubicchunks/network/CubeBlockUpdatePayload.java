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
                buf.writeBlockPos(payload.pos);
                buf.writeVarInt(Block.BLOCK_STATE_REGISTRY.getId(payload.state));
            },
            (RegistryFriendlyByteBuf buf) -> {
                BlockPos pos = buf.readBlockPos();
                BlockState state = Block.BLOCK_STATE_REGISTRY.byId(buf.readVarInt());
                return new CubeBlockUpdatePayload(pos, state);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
