package io.github.opencubicchunks.cubicchunks;

import io.github.opencubicchunks.cubicchunks.client.CubicChunksConfigScreen;
import io.github.opencubicchunks.cubicchunks.client.CubicClientHooks;
import io.github.opencubicchunks.cubicchunks.command.CubicCommand;
import io.github.opencubicchunks.cubicchunks.client.CubicClientSmoke;
import io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.network.CubicNetworking;
import io.github.opencubicchunks.cubicchunks.platform.CubicPlatform;
import io.github.opencubicchunks.cubicchunks.platform.ForgeCubicPlatform;
import io.github.opencubicchunks.cubicchunks.platform.ForgeCubicNetworking;
import io.github.opencubicchunks.cubicchunks.smoketest.CubicSmoke;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.Commands;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge 26.3 entry point.
 *
 * <p>Modern Forge (EventBus 7) injects the mod loading context through the
 * constructor, as shown by the official Forge 26.x examples. Listeners are
 * registered on the event-type {@code BUS} instead of the old global bus.</p>
 */
@Mod(CubicChunks.MODID)
public class CubicChunks {
    public static final String MODID = "cubicchunks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public CubicChunks(FMLJavaModLoadingContext context) {
        CubicPlatform.set(new ForgeCubicPlatform(context));
        CubicChunksConfig.load(CubicPlatform.configDir());
        CubicNetworking.set(new ForgeCubicNetworking());
        CubicNetworking.register();
        LOGGER.info("CubicChunks platform: {} (config: {}, production: {})",
                CubicPlatform.loaderName(), CubicPlatform.configDir(), CubicPlatform.get().isProduction());

        RegisterCommandsEvent.BUS.addListener(event -> CubicCommand.register(event.getDispatcher()));
        TickEvent.ServerTickEvent.Post.BUS.addListener(this::onServerTick);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FMLClientSetupEvent.getBus(context.getModBusGroup()).addListener(event -> CubicClientHooks.install());
            context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory(
                            (minecraft, parent) -> new CubicChunksConfigScreen(parent)));
            RegisterClientCommandsEvent.BUS.addListener(event -> event.getDispatcher().register(
                    Commands.literal("cubicchunks").then(Commands.literal("config").executes(command -> {
                        CubicChunksConfigScreen.open();
                        return 1;
                    }))));
            TickEvent.ClientTickEvent.Post.BUS.addListener(event -> {
                CubicChunksConfigScreen.tickPending();
                CubicClientSmoke.onClientTick();
            });
        }
        if (System.getenv("CUBICCHUNKS_SMOKE_TEST") != null) {
            setupSmokeTest();
        }
        LOGGER.info("CubicChunks initialized for Minecraft 26.3 (Java 25)");
    }

    private static void setupSmokeTest() {
        ServerStartedEvent.BUS.addListener(event -> CubicSmoke.onServerStarted(event.getServer()));
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> CubicSmoke.onTick(event.server()));
    }

    private void onServerTick(TickEvent.ServerTickEvent.Post event) {
        // Placeholder for the server tick integration that replaces the old
        // Forge 1.12 event handlers.
    }
}
