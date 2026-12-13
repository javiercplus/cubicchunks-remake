package io.github.opencubicchunks.cubicchunks.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CubicLightMathTest {
    private static final int MIN_Y = -64;
    private static final int MAX_Y = 320;

    @Test
    void openSkyAboveCeilingIsFullyLit() {
        // Y=500 sits above the vanilla ceiling: entities and blocks there must not be black.
        assertEquals(15, CubicLightMath.skyBrightness(500, MIN_Y, MAX_Y, true, 0));
        assertEquals(15, CubicLightMath.skyBrightness(500, MIN_Y, MAX_Y, false, 0));
        assertEquals(15, CubicLightMath.skyBrightness(MAX_Y, MIN_Y, MAX_Y, false, 0));
    }

    @Test
    void deepUndergroundIsDarkWithoutBlockLight() {
        assertEquals(0, CubicLightMath.skyBrightness(-500, MIN_Y, MAX_Y, true, 0));
        assertEquals(0, CubicLightMath.skyBrightness(-500, MIN_Y, MAX_Y, false, 0));
        // A stored sky nibble is respected when a cube exists.
        assertEquals(7, CubicLightMath.skyBrightness(-500, MIN_Y, MAX_Y, true, 7));
    }

    @Test
    void blockLightComesFromCubeNibble() {
        assertEquals(0, CubicLightMath.blockBrightness(false, 15));
        assertEquals(0, CubicLightMath.blockBrightness(true, 0));
        assertEquals(13, CubicLightMath.blockBrightness(true, 13));
        assertEquals(15, CubicLightMath.blockBrightness(true, 99));
    }

    @Test
    void rawBrightnessPicksBrightestAndClampsDarkening() {
        assertEquals(15, CubicLightMath.rawBrightness(15, 0, 0));
        assertEquals(8, CubicLightMath.rawBrightness(15, 0, 7));
        assertEquals(12, CubicLightMath.rawBrightness(0, 12, 4));
        assertEquals(0, CubicLightMath.rawBrightness(0, 0, 4));
        // Over-darkening cannot produce a negative light level.
        assertEquals(0, CubicLightMath.rawBrightness(5, 0, 40));
    }

    @Test
    void outsideVanillaRangeMatchesHeightBounds() {
        assertEquals(false, CubicLightMath.isOutsideVanillaRange(0, MIN_Y, MAX_Y));
        assertEquals(true, CubicLightMath.isOutsideVanillaRange(MIN_Y - 1, MIN_Y, MAX_Y));
        assertEquals(true, CubicLightMath.isOutsideVanillaRange(MAX_Y, MIN_Y, MAX_Y));
    }
}
