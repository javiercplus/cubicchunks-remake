package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Moves the void-darkness fog onset threshold from vanilla's {@code -64} down to
 * {@link CubicRuntime#CUBIC_MIN_Y} in the cubic Overworld so fog does not snap to
 * pitch black below {@code Y = -64}.
 */
@Mixin(FogRenderer.class)
public abstract class MixinFogRenderer {
    @Redirect(
            method = "computeFogColor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getMinY()I")
    )
    private int cc_voidFogMinY(ClientLevel level) {
        return CubicRuntime.voidHorizonY(CubicLevels.isCubicLevel(level), level.getMinY());
    }
}
