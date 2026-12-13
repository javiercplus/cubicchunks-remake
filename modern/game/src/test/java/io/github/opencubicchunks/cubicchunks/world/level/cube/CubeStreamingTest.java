package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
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
}
