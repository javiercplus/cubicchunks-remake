package io.github.opencubicchunks.cubicchunks.platform;

import java.nio.file.Path;

/**
 * Loader-neutral platform contract. Implementations live in the Forge and
 * Fabric projects; this interface intentionally contains no loader or
 * Minecraft types so it can live in the shared module.
 */
public interface ICubicPlatform {
    /** Directory where mod configuration files are written. */
    Path getConfigDir();

    /** True when running in a production (non-development) environment. */
    boolean isProduction();

    /** Stable loader name: {@code "forge"} or {@code "fabric"}. */
    String getLoaderName();

    /**
     * Schedules work for the loader's common setup phase. Fabric runs this
     * immediately from {@code ModInitializer}; Forge hooks it to
     * {@code FMLCommonSetupEvent}.
     */
    void onCommonSetup(Runnable action);

    /** Schedules work for server start. */
    void onServerStarted(Runnable action);

    /** Schedules work for server shutdown. */
    void onServerStopping(Runnable action);
}
