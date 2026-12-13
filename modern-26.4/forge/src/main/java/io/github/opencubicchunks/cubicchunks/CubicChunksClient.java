package io.github.opencubicchunks.cubicchunks;

import io.github.opencubicchunks.cubicchunks.client.CubicChunksConfigScreen;
import io.github.opencubicchunks.cubicchunks.client.CubicClientHooks;
import io.github.opencubicchunks.cubicchunks.client.CubicClientSmoke;
import io.github.opencubicchunks.cubicchunks.network.CubicClientNetworking;
import io.github.opencubicchunks.cubicchunks.platform.ForgeCubicNetworking;
import net.minecraft.commands.Commands;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Client-only Forge setup, reached only from {@link CubicChunks} on the physical client
 * (via reflection). Keeping this out of the main entry point stops client types from
 * ending up in the dedicated-server class constant pool.
 */
public final class CubicChunksClient {
    private CubicChunksClient() {
    }

    public static void init(FMLJavaModLoadingContext context) {
        CubicClientNetworking.setUseItemOnSender(ForgeCubicNetworking::sendUseItemOn);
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
}
