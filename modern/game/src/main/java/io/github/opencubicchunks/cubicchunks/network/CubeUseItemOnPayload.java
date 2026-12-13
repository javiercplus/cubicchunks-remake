package io.github.opencubicchunks.cubicchunks.network;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Client -> server block interaction payload for positions whose Y cannot be represented by
 * vanilla's {@code ServerboundUseItemOnPacket} (which packs {@link BlockPos} into a long with
 * only 12 bits of Y, i.e. {@code [-2048, 2047]}).
 *
 * <p>Block coordinates are sent as full 32-bit varints and the hit location is sent as block-local
 * float offsets so any cubic Y survives the round-trip without truncation.</p>
 */
public record CubeUseItemOnPayload(
        InteractionHand hand,
        int blockX,
        int blockY,
        int blockZ,
        Direction direction,
        float hitOffsetX,
        float hitOffsetY,
        float hitOffsetZ,
        boolean inside,
        boolean worldBorderHit,
        int sequence
) implements CustomPacketPayload {

    public static final Type<CubeUseItemOnPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("cubichunks_remake", "cube_use_item_on"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CubeUseItemOnPayload> STREAM_CODEC =
            StreamCodec.of(
                    (RegistryFriendlyByteBuf buf, CubeUseItemOnPayload payload) -> {
                        buf.writeEnum(payload.hand);
                        buf.writeVarInt(payload.blockX);
                        buf.writeVarInt(payload.blockY);
                        buf.writeVarInt(payload.blockZ);
                        buf.writeEnum(payload.direction);
                        buf.writeFloat(payload.hitOffsetX);
                        buf.writeFloat(payload.hitOffsetY);
                        buf.writeFloat(payload.hitOffsetZ);
                        buf.writeBoolean(payload.inside);
                        buf.writeBoolean(payload.worldBorderHit);
                        buf.writeVarInt(payload.sequence);
                    },
                    (RegistryFriendlyByteBuf buf) -> new CubeUseItemOnPayload(
                            buf.readEnum(InteractionHand.class),
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readVarInt(),
                            buf.readEnum(Direction.class),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readBoolean(),
                            buf.readBoolean(),
                            buf.readVarInt()));

    public static CubeUseItemOnPayload of(InteractionHand hand, BlockHitResult hitResult, int sequence) {
        BlockPos pos = hitResult.getBlockPos();
        Vec3 loc = hitResult.getLocation();
        return new CubeUseItemOnPayload(
                hand,
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                hitResult.getDirection(),
                (float) (loc.x - pos.getX()),
                (float) (loc.y - pos.getY()),
                (float) (loc.z - pos.getZ()),
                hitResult.isInside(),
                hitResult.isWorldBorderHit(),
                sequence);
    }

    public BlockPos blockPos() {
        return new BlockPos(this.blockX, this.blockY, this.blockZ);
    }

    public BlockHitResult toBlockHitResult() {
        Vec3 location = new Vec3(
                this.blockX + (double) this.hitOffsetX,
                this.blockY + (double) this.hitOffsetY,
                this.blockZ + (double) this.hitOffsetZ);
        return new BlockHitResult(location, this.direction, blockPos(), this.inside, this.worldBorderHit);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
