package io.github.opencubicchunks.cubicchunks.util;

/**
 * Pure light rules for positions outside the vanilla {@code [minY, maxY)} range.
 * Kept free of Minecraft classes so it can be unit tested in {@code common}; the
 * game-side light code and mixins delegate to these helpers.
 */
public final class CubicLightMath {
    public static final int MAX_LIGHT = 15;

    private CubicLightMath() {
    }

    public static boolean isOutsideVanillaRange(int y, int minY, int maxY) {
        return y < minY || y >= maxY;
    }

    /**
     * Sky light for a cubic position. Open sky above the vanilla ceiling is always
     * fully lit; deep below the floor stays dark unless the cube stored a sky nibble.
     */
    public static int skyBrightness(int y, int minY, int maxY, boolean hasCube, int cubeSkyNibble) {
        if (y >= maxY) {
            return MAX_LIGHT;
        }
        if (!hasCube) {
            return 0;
        }
        return clampNibble(cubeSkyNibble);
    }

    /** Block light for a cubic position; only a loaded cube can carry block light. */
    public static int blockBrightness(boolean hasCube, int cubeBlockNibble) {
        return hasCube ? clampNibble(cubeBlockNibble) : 0;
    }

    /** Vanilla {@code getRawBrightness}: block light wins, else sky minus ambient darkening. */
    public static int rawBrightness(int sky, int block, int ambientDarkening) {
        int darkened = sky - Math.max(0, ambientDarkening);
        return Math.max(0, Math.max(block, darkened));
    }

    public static int clampNibble(int value) {
        if (value < 0) {
            return 0;
        }
        return Math.min(value, MAX_LIGHT);
    }
}
