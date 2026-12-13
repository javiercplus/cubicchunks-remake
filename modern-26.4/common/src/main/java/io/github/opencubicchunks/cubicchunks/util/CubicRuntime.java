package io.github.opencubicchunks.cubicchunks.util;

/** Runtime switch used while ServerConfig/ServerLevel integration is completed. */
public final class CubicRuntime {
    /** Vertical bounds used while the world operates in cubic mode. */
    public static final int CUBIC_MIN_Y = -30_000_000;
    public static final int CUBIC_MAX_Y = 30_000_000;

    /**
     * Grey zone below {@link #CUBIC_MIN_Y} in which entities are still not killed, so that
     * landing in the very deepest generated terrain never counts as "fell out of the world".
     * Void damage only begins strictly below {@code CUBIC_MIN_Y - VOID_MARGIN}.
     */
    public static final int VOID_MARGIN = 64;

    private static volatile boolean cubicEnabled = readDefault();

    private CubicRuntime() {
    }

    private static boolean readDefault() {
        String value = System.getProperty("cubicchunks.cubic");
        if (value == null) {
            value = System.getenv("CUBICCHUNKS_CUBIC");
        }
        return Boolean.parseBoolean(value);
    }

    public static boolean isCubicEnabled() {
        return cubicEnabled;
    }

    public static void setCubicEnabled(boolean enabled) {
        cubicEnabled = enabled;
    }

    /**
     * Whether {@code y} lies outside the buildable range. In cubic mode only the very large
     * cubic bounds are enforced; otherwise the vanilla {@code [minY, maxY)} range applies.
     *
     * <p>Pure function so it can be unit-tested without a {@code Level} instance;</p>
     */
    public static boolean isOutsideBuildHeight(int y, int vanillaMinY, int vanillaMaxY) {
        return isOutsideBuildHeight(y, vanillaMinY, vanillaMaxY, cubicEnabled);
    }

    public static boolean isOutsideBuildHeight(int y, int vanillaMinY, int vanillaMaxY, boolean cubic) {
        if (cubic) {
            return y < CUBIC_MIN_Y || y >= CUBIC_MAX_Y;
        }
        return y < vanillaMinY || y >= vanillaMaxY;
    }

    /** Horizontal world limit used by {@code Level.isInWorldBoundsHorizontal} (roughly ±30M). */
    public static boolean isInsideWorldHorizontal(int x, int z) {
        return Math.abs(x) <= 29_999_999 && Math.abs(z) <= 29_999_999;
    }

    /**
     * Whether the bottom bedrock layer at {@code y} should be opened (replaced with deepslate)
     * so survival players can dig from the surface straight into the 3D caves below.
     * Only the lowest few layers of an overworld-like dimension ({@code minY <= -60}) are opened.
     */
    public static boolean opensBottomBedrock(boolean cubic, int y, int minY) {
        return cubic && minY <= -60 && y >= minY && y <= minY + 4;
    }

    /**
     * Whether a block Y fits the 12-bit packing used by {@code FriendlyByteBuf.writeBlockPos}
     * ({@code BlockPos.asLong}), i.e. {@code [-2048, 2047]}. Beyond that vanilla packets truncate
     * or corrupt the Y coordinate, so cubic networking must use a varint payload instead.
     */
    public static boolean fitsVanillaBlockPosPacking(int y) {
        return y >= -2048 && y <= 2047;
    }

    /**
     * Whether a section Y fits the 20-bit signed packing used by {@code SectionPos.asLong},
     * i.e. {@code [-524288, 524287]} sections ({@code [-8_388_608, 8_388_607]} blocks).
     * Beyond that, {@code SectionPos.asLong} wraps Y and collides with other heights.
     */
    public static boolean fitsVanillaSectionPosPacking(int sectionY) {
        return sectionY >= -524_288 && sectionY <= 524_287;
    }

    /** True when {@code y} is inside the cubic vertical bounds (so void damage is suppressed). */
    public static boolean isWithinCubicBounds(double y) {
        return y >= CUBIC_MIN_Y && y < CUBIC_MAX_Y;
    }

    /**
     * Whether the lethal "below world" (void) logic should be suppressed for this entity Y.
     * In cubic mode void damage only applies strictly below {@code CUBIC_MIN_Y - VOID_MARGIN}.
     */
    public static boolean suppressBelowWorld(double y) {
        return cubicEnabled && y >= (double) CUBIC_MIN_Y - VOID_MARGIN;
    }

    /**
     * Vertical threshold where void sky/fog darkness begins. In cubic Overworld mode this moves
     * from vanilla's {@code -64} down to {@link #CUBIC_MIN_Y} so there is no black horizon cutoff
     * when descending below {@code Y = -64}.
     */
    public static int voidHorizonY(boolean cubic, int vanillaMinY) {
        return cubic ? CUBIC_MIN_Y : vanillaMinY;
    }
}
