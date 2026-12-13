package io.github.opencubicchunks.cubicchunks.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CubicSpawnMathTest {
    @Test
    void spawnShellIsBoundedBetween24And64Blocks() {
        // Just inside the inner radius: too close, no spawn.
        assertFalse(CubicSpawnMath.withinSpawnShell(23.0D, 0.0D, 0.0D));
        // Exactly on the inner edge: allowed.
        assertTrue(CubicSpawnMath.withinSpawnShell(24.0D, 0.0D, 0.0D));
        // In the middle of the shell.
        assertTrue(CubicSpawnMath.withinSpawnShell(0.0D, 40.0D, 0.0D));
        // Exactly on the outer edge: allowed.
        assertTrue(CubicSpawnMath.withinSpawnShell(0.0D, 0.0D, 64.0D));
        // Beyond the outer radius: rejected.
        assertFalse(CubicSpawnMath.withinSpawnShell(0.0D, 65.0D, 0.0D));
    }

    @Test
    void spawnShellUsesEuclidean3dDistance() {
        // 24/24/24 -> dist^2 = 1728, sqrt ~41.6 -> inside the [24,64] shell
        assertTrue(CubicSpawnMath.withinSpawnShell(24.0D, 24.0D, 24.0D));
        // 40/40/40 -> dist^2 = 4800 -> sqrt ~69.3 -> outside
        assertFalse(CubicSpawnMath.withinSpawnShell(40.0D, 40.0D, 40.0D));
    }

    @Test
    void despawnTriggersBeyond80Blocks() {
        assertFalse(CubicSpawnMath.shouldDespawn(80.0D, 0.0D, 0.0D));
        assertTrue(CubicSpawnMath.shouldDespawn(80.5D, 0.0D, 0.0D));
        // 60/60/0 -> dist ~84.8 -> despawn
        assertTrue(CubicSpawnMath.shouldDespawn(60.0D, 60.0D, 0.0D));
    }

    @Test
    void mobCapIsStrictly35() {
        assertTrue(CubicSpawnMath.belowMobCap(0));
        assertTrue(CubicSpawnMath.belowMobCap(34));
        assertFalse(CubicSpawnMath.belowMobCap(35));
        assertFalse(CubicSpawnMath.belowMobCap(100));
        assertEquals(35, CubicSpawnMath.MAX_MOBS_PER_PLAYER);
    }
}
