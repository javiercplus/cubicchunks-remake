package io.github.opencubicchunks.cubicchunks.server.level;

/**
 * Pure helpers for selecting out-of-range render sections. Kept free of client
 * classes so it can be unit tested in {@code common}.
 */
public final class CubicRenderMath {
    public static final int SECTION_BLOCKS = 16;

    private CubicRenderMath() {
    }

    public static boolean isOutsideVanillaSections(int sectionY, int minSectionY, int maxSectionY) {
        return sectionY < minSectionY || sectionY >= maxSectionY;
    }

    public static boolean withinRenderDistance(int cameraSectionX, int cameraSectionY, int cameraSectionZ,
                                               int sectionX, int sectionY, int sectionZ,
                                               int horizontalRadius, int verticalRadius) {
        return Math.abs(sectionX - cameraSectionX) <= horizontalRadius
                && Math.abs(sectionY - cameraSectionY) <= verticalRadius
                && Math.abs(sectionZ - cameraSectionZ) <= horizontalRadius;
    }

    /** True when a block-local coordinate sits on a section face (needs neighbor remesh). */
    public static boolean touchesSectionEdge(int localX, int localY, int localZ) {
        int max = SECTION_BLOCKS - 1;
        return localX <= 0 || localX >= max || localY <= 0 || localY >= max || localZ <= 0 || localZ >= max;
    }

    public static int sectionOf(int blockCoord) {
        return blockCoord >> 4;
    }

    public static int localOf(int blockCoord) {
        return blockCoord & (SECTION_BLOCKS - 1);
    }
}
