package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Guards against the "standing on air - force-sending blocks below" false positive: a
 * cube that is already subscribed (sent) and loaded at any Y — e.g. {@code Y=-1149} —
 * must never trigger a forced resend.
 */
class CubeStreamingTest {
    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
    }

    @Test
    void loadedAndTrackedFloorNeedsNoRescue() {
        assertFalse(CubeMap.shouldRescueFloor(true, true),
                "floor cube already sent and loaded must not be re-sent");
    }

    @Test
    void onlyAnUntrackedOrUnloadedFloorIsRescued() {
        assertTrue(CubeMap.shouldRescueFloor(false, true), "not subscribed yet");
        assertTrue(CubeMap.shouldRescueFloor(true, false), "not loaded yet");
        assertTrue(CubeMap.shouldRescueFloor(false, false));
    }

    @Test
    void deepFloorCubesAreResolvedWithoutResendWhenSubscribedAndLoaded() {
        int shift = CubicConstants.SIZE_BITS;
        BlockPos standingAt = new BlockPos(0, -1148, 0);
        BlockPos below = standingAt.below();
        assertEquals(CloPos.cube(0, -36, 0),
                CloPos.cube(standingAt.getX() >> shift, standingAt.getY() >> shift, standingAt.getZ() >> shift));
        assertEquals(CloPos.cube(0, -36, 0),
                CloPos.cube(below.getX() >> shift, below.getY() >> shift, below.getZ() >> shift));

        BlockPos cubeBorder = new BlockPos(0, -1152, 0);
        BlockPos borderBelow = cubeBorder.below();
        assertEquals(-36, cubeBorder.getY() >> shift);
        assertEquals(-37, borderBelow.getY() >> shift);
        assertFalse(CubeMap.shouldRescueFloor(true, true));
    }
}
