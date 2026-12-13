package io.github.opencubicchunks.cubicchunks;

import io.github.opencubicchunks.cubicchunks.command.CubicCommand;
import io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.network.CubicNetworking;
import io.github.opencubicchunks.cubicchunks.platform.CubicPlatform;
import io.github.opencubicchunks.cubicchunks.platform.ForgeCubicPlatform;
import io.github.opencubicchunks.cubicchunks.platform.ForgeCubicNetworking;
import io.github.opencubicchunks.cubicchunks.smoketest.CubicSmoke;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge 26.3 entry point.
 *
 * <p>Modern Forge (EventBus 7) injects the mod loading context through the
 * constructor, as shown by the official Forge 26.x examples. Listeners are
 * registered on the event-type {@code BUS} instead of the old global bus.</p>
 *
 * <p>This class must never reference client-only types (directly or in any
 * method/lambda descriptor): the class is loaded on a dedicated server, where
 * {@code RuntimeDistCleaner} rejects any {@code net.minecraft.client.*} type.
 * All client setup therefore lives in {@link CubicChunksClient} and is reached
 * by reflection only when running on the physical client.</p>
 */
@Mod(CubicChunks.MODID)
public class CubicChunks {
    public static final String MODID = "cubichunks_remake";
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
            runClientSetup(context);
        }
        if (System.getenv("CUBICCHUNKS_SMOKE_TEST") != null) {
            setupSmokeTest();
        }
        LOGGER.info("CubicChunks initialized for Minecraft 26.3 (Java 25)");
    }

    /**
     * Loads the client-only bootstrap by name so that no {@code net.minecraft.client.*}
     * type appears in this class's constant pool. Loading it directly (even guarded by a
     * dist check) risks the verifier resolving client classes on a dedicated server.
     */
    private static void runClientSetup(FMLJavaModLoadingContext context) {
        try {
            Class.forName("io.github.opencubicchunks.cubicchunks.CubicChunksClient")
                    .getMethod("init", FMLJavaModLoadingContext.class)
                    .invoke(null, context);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to initialize CubicChunks client", e);
        }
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
