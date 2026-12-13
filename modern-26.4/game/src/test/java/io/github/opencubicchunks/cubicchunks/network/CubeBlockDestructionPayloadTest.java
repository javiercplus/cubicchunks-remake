package io.github.opencubicchunks.cubicchunks.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

/** Ensures block-break progress survives the round-trip at extreme cubic heights. */
class CubeBlockDestructionPayloadTest {

    private static CubeBlockDestructionPayload roundTrip(CubeBlockDestructionPayload payload) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        CubeBlockDestructionPayload.STREAM_CODEC.encode(buffer, payload);
        return CubeBlockDestructionPayload.STREAM_CODEC.decode(buffer);
    }

    @Test
    void roundTripsDeepBelowTheTwelveBitLimit() {
        int y = -19_999_984; // far outside vanilla's 12-bit BlockPos packing [-2048, 2047]
        CubeBlockDestructionPayload payload = CubeBlockDestructionPayload.of(42, new BlockPos(12345, y, -54321), 7);
        CubeBlockDestructionPayload decoded = roundTrip(payload);
        assertEquals(payload, decoded, "payload must decode identically");
        assertEquals(y, decoded.pos().getY(), "Y must not be truncated to 12 bits");
        assertEquals(12345, decoded.pos().getX());
        assertEquals(-54321, decoded.pos().getZ());
        assertEquals(42, decoded.breakerId());
        assertEquals(7, decoded.progress());
    }

    @Test
    void roundTripsHighAboveTheTwelveBitLimit() {
        int y = 19_999_984;
        CubeBlockDestructionPayload payload = CubeBlockDestructionPayload.of(-7, new BlockPos(-1, y, 1), 3);
        CubeBlockDestructionPayload decoded = roundTrip(payload);
        assertEquals(payload, decoded);
        assertEquals(y, decoded.pos().getY());
        assertEquals(-7, decoded.breakerId());
    }
}
