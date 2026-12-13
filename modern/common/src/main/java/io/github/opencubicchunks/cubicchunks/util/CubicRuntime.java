package io.github.opencubicchunks.cubicchunks.util;

/** Runtime switch used while ServerConfig/ServerLevel integration is completed. */
public final class CubicRuntime {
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
}
