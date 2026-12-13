package io.github.opencubicchunks.cubicchunks;

import io.github.opencubicchunks.cubicchunks.command.CubicCommand;
import io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.network.CubicNetworking;
import io.github.opencubicchunks.cubicchunks.platform.CubicPlatform;
import io.github.opencubicchunks.cubicchunks.platform.FabricCubicPlatform;
import io.github.opencubicchunks.cubicchunks.platform.FabricCubicNetworking;
import io.github.opencubicchunks.cubicchunks.smoketest.CubicSmoke;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric 26.3 entry point.
 *
 * <p>Fabric has no global event bus: Forge {@code @SubscribeEvent} handlers are
 * translated to Fabric API callbacks (here {@link ServerLifecycleEvents}) or to
 * Mixins when no callback exists.</p>
 */
public class CubicChunksFabric implements ModInitializer {
    public static final String MOD_ID = "cubichunks_remake";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CubicPlatform.set(new FabricCubicPlatform());
        CubicChunksConfig.load(CubicPlatform.configDir());
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
                CubicCommand.register(dispatcher));
        CubicNetworking.set(new FabricCubicNetworking());
        CubicNetworking.register();
        LOGGER.info("CubicChunks platform: {} (config: {}, production: {})",
                CubicPlatform.loaderName(), CubicPlatform.configDir(), CubicPlatform.get().isProduction());

        ServerLifecycleEvents.SERVER_STARTED.register(server ->
                LOGGER.info("CubicChunks (Fabric) attached to a running server"));

        if (System.getenv("CUBICCHUNKS_SMOKE_TEST") != null) {
            ServerLifecycleEvents.SERVER_STARTED.register(CubicSmoke::onServerStarted);
            ServerTickEvents.END_SERVER_TICK.register(CubicSmoke::onTick);
        }

        LOGGER.info("CubicChunks Fabric initialized for Minecraft 26.3 (Java 25)");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
