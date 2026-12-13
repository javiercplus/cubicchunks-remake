package io.github.opencubicchunks.cubicchunks.platform;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Explicit platform registry (no ServiceLoader needed across the shared
 * source set). Each loader calls {@link #set(ICubicPlatform)} from its
 * entry point before any config or gameplay code runs.
 */
public final class CubicPlatform {
    private static volatile ICubicPlatform instance;

    private CubicPlatform() {
    }

    public static void set(ICubicPlatform platform) {
        Objects.requireNonNull(platform, "platform");
        ICubicPlatform previous = instance;
        if (previous != null && previous != platform) {
            throw new IllegalStateException("Cubic platform already set to " + previous.getLoaderName());
        }
        instance = platform;
    }

    public static boolean isSet() {
        return instance != null;
    }

    public static ICubicPlatform get() {
        ICubicPlatform platform = instance;
        if (platform == null) {
            throw new IllegalStateException("Cubic platform has not been initialised yet");
        }
        return platform;
    }

    public static Path configDir() {
        return get().getConfigDir();
    }

    public static String loaderName() {
        return get().getLoaderName();
    }
}
