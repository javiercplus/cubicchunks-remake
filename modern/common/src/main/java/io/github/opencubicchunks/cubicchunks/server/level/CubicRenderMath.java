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

    /**
     * Section coords affected by a block change: the block's own section plus, for each
     * axis where the block sits on a section face ({@code local == 0} or {@code 15}), the
     * neighbouring section on that side. Returned as {@code {sectionX, sectionY, sectionZ}}
     * triples so it stays free of Minecraft classes and can be unit tested.
     */
    public static int[][] affectedSectionCoords(int x, int y, int z) {
        int sx = sectionOf(x);
        int sy = sectionOf(y);
        int sz = sectionOf(z);
        boolean xLow = localOf(x) == 0;
        boolean xHigh = localOf(x) == SECTION_BLOCKS - 1;
        boolean yLow = localOf(y) == 0;
        boolean yHigh = localOf(y) == SECTION_BLOCKS - 1;
        boolean zLow = localOf(z) == 0;
        boolean zHigh = localOf(z) == SECTION_BLOCKS - 1;
        int xSpan = 1 + (xLow ? 1 : 0) + (xHigh ? 1 : 0);
        int ySpan = 1 + (yLow ? 1 : 0) + (yHigh ? 1 : 0);
        int zSpan = 1 + (zLow ? 1 : 0) + (zHigh ? 1 : 0);
        int[][] result = new int[xSpan * ySpan * zSpan][3];
        int index = 0;
        for (int dx = xLow ? -1 : 0; dx <= (xHigh ? 1 : 0); dx++) {
            for (int dy = yLow ? -1 : 0; dy <= (yHigh ? 1 : 0); dy++) {
                for (int dz = zLow ? -1 : 0; dz <= (zHigh ? 1 : 0); dz++) {
                    result[index++] = new int[] {sx + dx, sy + dy, sz + dz};
                }
            }
        }
        return result;
    }
}
