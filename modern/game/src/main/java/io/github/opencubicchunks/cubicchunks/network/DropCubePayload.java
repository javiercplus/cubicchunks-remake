package io.github.opencubicchunks.cubicchunks.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server -> client: stop rendering/holding the cube at {@code cloPos}. */
public record DropCubePayload(long cloPos) implements CustomPacketPayload {
    public static final Type<DropCubePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("cubichunks_remake", "drop_cube"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DropCubePayload> STREAM_CODEC = StreamCodec.of(
            (RegistryFriendlyByteBuf buf, DropCubePayload payload) -> buf.writeLong(payload.cloPos),
            (RegistryFriendlyByteBuf buf) -> new DropCubePayload(buf.readLong()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
