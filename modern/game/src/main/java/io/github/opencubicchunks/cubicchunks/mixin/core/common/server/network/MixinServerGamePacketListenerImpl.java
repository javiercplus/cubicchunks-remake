package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.network;

import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Lets block placement and breaking reach arbitrary Y in cubic mode.
 *
 * <p>Vanilla {@code handleUseItemOn} / {@code handlePlayerAction} read
 * {@code level.getMinY()/getMaxY()} into locals and reject (with a
 * "minimum/height limit for building" message) anything outside that range. We redirect
 * only those reads inside these two packet handlers to the cubic bounds; the level's
 * actual {@code getMinY()/getMaxY()} and its 2D section arrays are untouched.</p>
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListenerImpl {

    @Redirect(method = "handleUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMaxY()I"))
    private int cc_useItemOnMaxY(ServerLevel level) {
        return CubicRuntime.isCubicEnabled() ? CubicRuntime.CUBIC_MAX_Y : level.getMaxY();
    }

    @Redirect(method = "handleUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMinY()I"))
    private int cc_useItemOnMinY(ServerLevel level) {
        return CubicRuntime.isCubicEnabled() ? CubicRuntime.CUBIC_MIN_Y : level.getMinY();
    }

    @Redirect(method = "handlePlayerAction",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMaxY()I"))
    private int cc_playerActionMaxY(ServerLevel level) {
        return CubicRuntime.isCubicEnabled() ? CubicRuntime.CUBIC_MAX_Y : level.getMaxY();
    }
}
