package io.github.opencubicchunks.cubicchunks.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server -> client block-breaking progress for positions whose Y cannot be represented by
 * vanilla's {@code ClientboundBlockDestructionPacket} (which packs BlockPos into a long with
 * only 12 bits of Y, i.e. {@code [-2048, 2047]}).
 *
 * <p>Coordinates are sent as full varints so any cubic Y survives the round-trip. The client
 * feeds this back into {@code ClientLevel.destroyBlockProgress} to render the crack overlay.</p>
 */
public record CubeBlockDestructionPayload(int breakerId, int x, int y, int z, int progress)
        implements CustomPacketPayload {
    public static final Type<CubeBlockDestructionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("cubichunks_remake", "cube_block_destruction"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CubeBlockDestructionPayload> STREAM_CODEC =
            StreamCodec.of(
                    (RegistryFriendlyByteBuf buf, CubeBlockDestructionPayload payload) -> {
                        buf.writeVarInt(payload.breakerId);
                        buf.writeVarInt(payload.x);
                        buf.writeVarInt(payload.y);
                        buf.writeVarInt(payload.z);
                        buf.writeVarInt(payload.progress);
                    },
                    (RegistryFriendlyByteBuf buf) -> new CubeBlockDestructionPayload(
                            buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                            buf.readVarInt(), buf.readVarInt()));

    public BlockPos pos() {
        return new BlockPos(this.x, this.y, this.z);
    }

    public static CubeBlockDestructionPayload of(int breakerId, BlockPos pos, int progress) {
        return new CubeBlockDestructionPayload(breakerId, pos.getX(), pos.getY(), pos.getZ(), progress);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
