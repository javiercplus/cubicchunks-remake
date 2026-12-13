package io.github.opencubicchunks.cubicchunks.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

/** Ensures right-click block interaction payloads survive round-trip at extreme cubic heights. */
class CubeUseItemOnPayloadTest {

    private static CubeUseItemOnPayload roundTrip(CubeUseItemOnPayload payload) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        CubeUseItemOnPayload.STREAM_CODEC.encode(buffer, payload);
        return CubeUseItemOnPayload.STREAM_CODEC.decode(buffer);
    }

    @Test
    void roundTripsAtMinusTwentyMillionY() {
        int y = -20_000_000;
        BlockPos chestPos = new BlockPos(12345, y, -54321);
        Vec3 hitLocation = new Vec3(chestPos.getX() + 0.5, chestPos.getY() + 0.875, chestPos.getZ() + 0.25);
        BlockHitResult hit = new BlockHitResult(hitLocation, Direction.UP, chestPos, false, false);

        CubeUseItemOnPayload payload = CubeUseItemOnPayload.of(InteractionHand.MAIN_HAND, hit, 42);
        CubeUseItemOnPayload decoded = roundTrip(payload);

        assertEquals(payload, decoded, "payload must decode identically");
        assertEquals(y, decoded.blockPos().getY(), "Y must not be truncated to 12 bits");
        assertEquals(12345, decoded.blockPos().getX());
        assertEquals(-54321, decoded.blockPos().getZ());
        assertEquals(InteractionHand.MAIN_HAND, decoded.hand());
        assertEquals(Direction.UP, decoded.direction());
        assertEquals(42, decoded.sequence());
        assertFalse(decoded.inside());
        assertFalse(decoded.worldBorderHit());

        BlockHitResult reconstructed = decoded.toBlockHitResult();
        assertEquals(chestPos, reconstructed.getBlockPos());
        assertEquals(Direction.UP, reconstructed.getDirection());
        assertEquals(hitLocation.x, reconstructed.getLocation().x, 1e-5);
        assertEquals(hitLocation.y, reconstructed.getLocation().y, 1e-5);
        assertEquals(hitLocation.z, reconstructed.getLocation().z, 1e-5);
    }

    @Test
    void roundTripsAtPlusTenMillionY() {
        int y = 10_000_000;
        BlockPos furnacePos = new BlockPos(-987, y, 654);
        Vec3 hitLocation = new Vec3(furnacePos.getX() + 0.125, furnacePos.getY() + 0.5, furnacePos.getZ() + 0.75);
        BlockHitResult hit = new BlockHitResult(hitLocation, Direction.NORTH, furnacePos, true, true);

        CubeUseItemOnPayload payload = CubeUseItemOnPayload.of(InteractionHand.OFF_HAND, hit, 99);
        CubeUseItemOnPayload decoded = roundTrip(payload);

        assertEquals(payload, decoded);
        assertEquals(y, decoded.blockPos().getY(), "Y must not be truncated to 12 bits");
        assertEquals(InteractionHand.OFF_HAND, decoded.hand());
        assertEquals(Direction.NORTH, decoded.direction());
        assertTrue(decoded.inside());
        assertTrue(decoded.worldBorderHit());
        assertEquals(99, decoded.sequence());

        BlockHitResult reconstructed = decoded.toBlockHitResult();
        assertEquals(furnacePos, reconstructed.getBlockPos());
        assertEquals(Direction.NORTH, reconstructed.getDirection());
        assertTrue(reconstructed.isInside());
        assertTrue(reconstructed.isWorldBorderHit());
        assertEquals(hitLocation.x, reconstructed.getLocation().x, 1e-5);
        assertEquals(hitLocation.y, reconstructed.getLocation().y, 1e-5);
        assertEquals(hitLocation.z, reconstructed.getLocation().z, 1e-5);
    }
}
