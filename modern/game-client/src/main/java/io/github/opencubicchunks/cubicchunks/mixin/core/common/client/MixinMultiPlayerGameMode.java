package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.network.CubeUseItemOnPayload;
import io.github.opencubicchunks.cubicchunks.network.CubicClientNetworking;
import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Intercepts {@link ServerboundUseItemOnPacket} in {@link MultiPlayerGameMode#startPrediction}
 * when the target block Y lies outside vanilla's 12-bit {@code BlockPos} packing
 * ({@code [-2048, 2047]}), sending {@link CubeUseItemOnPayload} instead so right-click
 * interactions work at arbitrary cubic heights and depths.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MixinMultiPlayerGameMode {

    @Shadow @Final private Minecraft minecraft;

    @Redirect(
            method = "startPrediction",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"
            )
    )
    private void cc_sendUseItemOnPacket(ClientPacketListener connection, Packet<?> packet) {
        if (packet instanceof ServerboundUseItemOnPacket useItemOn
                && CubicLevels.isCubicLevel(this.minecraft.level)
                && !CubicRuntime.fitsVanillaBlockPosPacking(useItemOn.hitResult().getBlockPos().getY())) {
            CubicClientNetworking.sendUseItemOn(CubeUseItemOnPayload.of(
                    useItemOn.hand(), useItemOn.hitResult(), useItemOn.sequence()));
            return;
        }
        connection.send(packet);
    }
}
