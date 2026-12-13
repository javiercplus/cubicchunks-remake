package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Moves the void sky occlusion threshold from vanilla's {@code -64} down to
 * {@link CubicRuntime#CUBIC_MIN_Y} in the cubic Overworld so descending below
 * {@code Y = -64} does not render a black horizon cutoff.
 */
@Mixin(SkyRenderer.class)
public abstract class MixinSkyRenderer {
    @Redirect(
            method = "isBelowMinY",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getMinY()I")
    )
    private int cc_voidSkyMinY(ClientLevel level) {
        return CubicRuntime.voidHorizonY(CubicLevels.isCubicLevel(level), level.getMinY());
    }
}
