package io.github.opencubicchunks.cubicchunks.platform;

import java.nio.file.Path;

import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge 26.3 / EventBus 7 implementation of the cubic platform SPI. */
public final class ForgeCubicPlatform implements ICubicPlatform {
    private final FMLJavaModLoadingContext context;

    public ForgeCubicPlatform(FMLJavaModLoadingContext context) {
        this.context = context;
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isProduction() {
        return FMLLoader.isProduction();
    }

    @Override
    public String getLoaderName() {
        return "forge";
    }

    @Override
    public void onCommonSetup(Runnable action) {
        FMLCommonSetupEvent.getBus(this.context.getModBusGroup()).addListener(event -> action.run());
    }

    @Override
    public void onServerStarted(Runnable action) {
        ServerStartedEvent.BUS.addListener(event -> action.run());
    }

    @Override
    public void onServerStopping(Runnable action) {
        ServerStoppingEvent.BUS.addListener(event -> action.run());
    }
}
