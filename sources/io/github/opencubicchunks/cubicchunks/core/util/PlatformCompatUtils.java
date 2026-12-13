package io.github.opencubicchunks.cubicchunks.core.util;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/PlatformCompatUtils.class */
public class PlatformCompatUtils {
    private static final boolean isHybridEnv = isClassExists("org.bukkit.Bukkit");

    private PlatformCompatUtils() {
    }

    public static boolean isClassLoaded(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static boolean isClassExists(String className) {
        String classPath = className.replace('.', '/') + ".class";
        return Thread.currentThread().getContextClassLoader().getResource(classPath) != null;
    }

    public static boolean isHybridEnv() {
        return isHybridEnv;
    }
}
