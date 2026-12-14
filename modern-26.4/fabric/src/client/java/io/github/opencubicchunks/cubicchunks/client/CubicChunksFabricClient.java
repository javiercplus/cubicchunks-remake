package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cubicchunks.network.CubeBlockUpdatePayload;
import io.github.opencubicchunks.cubicchunks.network.CubeBlockDestructionPayload;
import io.github.opencubicchunks.cubicchunks.network.CubeBlockEventPayload;
import io.github.opencubicchunks.cubicchunks.network.CubePayload;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.network.CubicClientNetworking;
import io.github.opencubicchunks.cubicchunks.network.DropCubePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CubicChunksFabricClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CubePayload.TYPE,
                (payload, context) -> CubicClientCubes.accept(payload));
        ClientPlayNetworking.registerGlobalReceiver(DropCubePayload.TYPE,
                (payload, context) -> CubicClientCubes.drop(payload));
        ClientPlayNetworking.registerGlobalReceiver(CubeBlockUpdatePayload.TYPE,
                (payload, context) -> CubicClientCubes.applyBlockUpdate(payload));
        ClientPlayNetworking.registerGlobalReceiver(CubeBlockDestructionPayload.TYPE,
                (payload, context) -> CubicClientCubes.applyBlockDestruction(payload));
        ClientPlayNetworking.registerGlobalReceiver(CubeBlockEventPayload.TYPE,
                (payload, context) -> CubicClientCubes.applyBlockEvent(payload));
        CubicClientNetworking.setUseItemOnSender(ClientPlayNetworking::send);
        CubicClientHooks.install();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) ->
                dispatcher.register(ClientCommands.literal("cubicchunks")
                        .then(ClientCommands.literal("config").executes(context -> {
                            CubicChunksConfigScreen.open();
                            return 1;
                        }))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            CubicChunksConfigScreen.tickPending();
            CubicClientSmoke.onClientTick();
        });
        LOGGER.info("CubicChunks Fabric client initialized (cube payload receivers registered)");
    }
}
