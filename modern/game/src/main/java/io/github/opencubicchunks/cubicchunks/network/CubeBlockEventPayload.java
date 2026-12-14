package io.github.opencubicchunks.cubicchunks.network;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/**
 * Server -> client block event (e.g. chest/shulker lid open/close) for positions whose Y
 * cannot be represented by vanilla's {@code ClientboundBlockEventPacket} (12-bit Y).
 */
public record CubeBlockEventPayload(int x, int y, int z, Block block, int b0, int b1)
        implements CustomPacketPayload {
    public static final Type<CubeBlockEventPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("cubichunks_remake", "cube_block_event"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Block> BLOCK_CODEC =
            ByteBufCodecs.registry(Registries.BLOCK);

    public static final StreamCodec<RegistryFriendlyByteBuf, CubeBlockEventPayload> STREAM_CODEC =
            StreamCodec.of(
                    (RegistryFriendlyByteBuf buf, CubeBlockEventPayload payload) -> {
                        buf.writeVarInt(payload.x);
                        buf.writeVarInt(payload.y);
                        buf.writeVarInt(payload.z);
                        BLOCK_CODEC.encode(buf, payload.block);
                        buf.writeByte(payload.b0);
                        buf.writeByte(payload.b1);
                    },
                    (RegistryFriendlyByteBuf buf) -> new CubeBlockEventPayload(
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readVarInt(),
                            BLOCK_CODEC.decode(buf),
                            buf.readUnsignedByte(),
                            buf.readUnsignedByte()));

    public static CubeBlockEventPayload of(BlockPos pos, Block block, int b0, int b1) {
        return new CubeBlockEventPayload(pos.getX(), pos.getY(), pos.getZ(), block, b0, b1);
    }

    public BlockPos pos() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
