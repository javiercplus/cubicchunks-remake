package io.github.opencubicchunks.cubicchunks.platform;

import java.nio.file.Path;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Fabric Loader 0.20.1 / Fabric API implementation of the cubic platform SPI. */
public final class FabricCubicPlatform implements ICubicPlatform {
    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isProduction() {
        return !FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public String getLoaderName() {
        return "fabric";
    }

    @Override
    public void onCommonSetup(Runnable action) {
        // Fabric's ModInitializer already runs in the common setup phase.
        action.run();
    }

    @Override
    public void onServerStarted(Runnable action) {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> action.run());
    }

    @Override
    public void onServerStopping(Runnable action) {
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> action.run());
    }
}
