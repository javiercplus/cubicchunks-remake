package io.github.opencubicchunks.cubicchunks.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pure-unit coverage of the cubic build-height bounds used by the Level mixins. */
class CubicRuntimeTest {

    private static final int VANILLA_MIN = -64;
    private static final int VANILLA_MAX = 320;

    @Test
    void cubicModeAllowsExtremeY() {
        assertFalse(CubicRuntime.isOutsideBuildHeight(-200, VANILLA_MIN, VANILLA_MAX, true));
        assertFalse(CubicRuntime.isOutsideBuildHeight(500, VANILLA_MIN, VANILLA_MAX, true));
        assertFalse(CubicRuntime.isOutsideBuildHeight(0, VANILLA_MIN, VANILLA_MAX, true));
        // inclusive lower bound, exclusive upper bound of the cubic range
        assertFalse(CubicRuntime.isOutsideBuildHeight(CubicRuntime.CUBIC_MIN_Y, VANILLA_MIN, VANILLA_MAX, true));
        assertTrue(CubicRuntime.isOutsideBuildHeight(CubicRuntime.CUBIC_MAX_Y, VANILLA_MIN, VANILLA_MAX, true));
        assertTrue(CubicRuntime.isOutsideBuildHeight(CubicRuntime.CUBIC_MIN_Y - 1, VANILLA_MIN, VANILLA_MAX, true));
    }

    @Test
    void nonCubicModeKeepsVanillaRange() {
        assertTrue(CubicRuntime.isOutsideBuildHeight(-200, VANILLA_MIN, VANILLA_MAX, false));
        assertTrue(CubicRuntime.isOutsideBuildHeight(500, VANILLA_MIN, VANILLA_MAX, false));
        assertFalse(CubicRuntime.isOutsideBuildHeight(-64, VANILLA_MIN, VANILLA_MAX, false));
        assertFalse(CubicRuntime.isOutsideBuildHeight(319, VANILLA_MIN, VANILLA_MAX, false));
        assertTrue(CubicRuntime.isOutsideBuildHeight(320, VANILLA_MIN, VANILLA_MAX, false));
    }

    @Test
    void horizontalWorldBoundsAreLimited() {
        assertTrue(CubicRuntime.isInsideWorldHorizontal(0, 0));
        assertTrue(CubicRuntime.isInsideWorldHorizontal(29_999_999, -29_999_999));
        assertFalse(CubicRuntime.isInsideWorldHorizontal(30_000_000, 0));
        assertFalse(CubicRuntime.isInsideWorldHorizontal(0, -30_000_000));
    }

    @Test
    void opensBottomBedrockOnlyInCubicOverworld() {
        // cubic, overworld floor at -64: only the lowest 5 layers are opened
        assertTrue(CubicRuntime.opensBottomBedrock(true, -64, -64));
        assertTrue(CubicRuntime.opensBottomBedrock(true, -60, -64));
        assertFalse(CubicRuntime.opensBottomBedrock(true, -59, -64));
        assertFalse(CubicRuntime.opensBottomBedrock(true, 0, -64));
        // disabled: never open
        assertFalse(CubicRuntime.opensBottomBedrock(false, -64, -64));
        // nether-like floor above -60: leave intact
        assertFalse(CubicRuntime.opensBottomBedrock(true, 0, 0));
    }

    @Test
    void voidDamageSuppressedOnlyInCubicMode() {
        boolean previous = CubicRuntime.isCubicEnabled();
        try {
            CubicRuntime.setCubicEnabled(true);
            // Below the vanilla void threshold (-128) but inside the cubic range: suppressed.
            assertTrue(CubicRuntime.suppressBelowWorld(-300));
            assertTrue(CubicRuntime.suppressBelowWorld(-500));
            assertTrue(CubicRuntime.isWithinCubicBounds(CubicRuntime.CUBIC_MIN_Y));
            // The void only bites strictly below CUBIC_MIN_Y - VOID_MARGIN.
            assertTrue(CubicRuntime.suppressBelowWorld(CubicRuntime.CUBIC_MIN_Y - CubicRuntime.VOID_MARGIN));
            assertFalse(CubicRuntime.suppressBelowWorld(CubicRuntime.CUBIC_MIN_Y - CubicRuntime.VOID_MARGIN - 1));

            CubicRuntime.setCubicEnabled(false);
            assertFalse(CubicRuntime.suppressBelowWorld(-300));
        } finally {
            CubicRuntime.setCubicEnabled(previous);
        }
    }

    @Test
    void vanillaBlockPosPackingLimitIsTwelveBits() {
        assertTrue(CubicRuntime.fitsVanillaBlockPosPacking(-2048));
        assertTrue(CubicRuntime.fitsVanillaBlockPosPacking(2047));
        assertFalse(CubicRuntime.fitsVanillaBlockPosPacking(-2049));
        assertFalse(CubicRuntime.fitsVanillaBlockPosPacking(2048));
    }

    @Test
    void vanillaSectionPosPackingLimitIsTwentyBits() {
        assertTrue(CubicRuntime.fitsVanillaSectionPosPacking(-524_288));
        assertTrue(CubicRuntime.fitsVanillaSectionPosPacking(524_287));
        assertFalse(CubicRuntime.fitsVanillaSectionPosPacking(-524_289));
        assertFalse(CubicRuntime.fitsVanillaSectionPosPacking(524_288));
        assertFalse(CubicRuntime.fitsVanillaSectionPosPacking(-20_000_000 >> 4));
        assertFalse(CubicRuntime.fitsVanillaSectionPosPacking(15_000_000 >> 4));
    }

    @Test
    void spawnValidationAllowsExtremeCubicY() {
        // handleUseItemOn / isInWorldBounds route through isOutsideBuildHeight with cubic mode.
        assertFalse(CubicRuntime.isOutsideBuildHeight(-19_999_984, VANILLA_MIN, VANILLA_MAX, true),
                "spawn/item use must be allowed at Y=-19,999,984");
        assertFalse(CubicRuntime.isOutsideBuildHeight(19_999_984, VANILLA_MIN, VANILLA_MAX, true),
                "spawn/item use must be allowed at Y=+19,999,984");
        assertTrue(CubicRuntime.isOutsideBuildHeight(-31_000_000, VANILLA_MIN, VANILLA_MAX, true),
                "beyond the cubic range is still out of bounds");
    }

    @Test
    void deepPlayersDoNotFallOutOfTheWorldDownToMinusThirtyMillion() {
        boolean previous = CubicRuntime.isCubicEnabled();
        try {
            CubicRuntime.setCubicEnabled(true);
            // Well past the old -2,000,000 limit, but still safely generated terrain.
            assertTrue(CubicRuntime.suppressBelowWorld(-20_000_011));
            assertTrue(CubicRuntime.suppressBelowWorld(-20_000_050));
            assertTrue(CubicRuntime.suppressBelowWorld(-29_999_000));
            assertTrue(CubicRuntime.suppressBelowWorld(CubicRuntime.CUBIC_MIN_Y));
            // Sanity: the vertical range is the full +/-30,000,000.
            assertTrue(CubicRuntime.CUBIC_MIN_Y == -30_000_000);
            assertTrue(CubicRuntime.CUBIC_MAX_Y == 30_000_000);
        } finally {
            CubicRuntime.setCubicEnabled(previous);
        }
    }
}
