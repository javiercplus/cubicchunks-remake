package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Moves the void sky dark-disc horizon threshold from vanilla's {@code -64} down to
 * {@link CubicRuntime#CUBIC_MIN_Y} in the cubic Overworld so descending below
 * {@code Y = -64} does not render a black horizon cutoff.
 */
@Mixin(SkyRenderer.class)
public abstract class MixinSkyRenderer {
    @Redirect(
            method = "shouldRenderDarkDisc",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel$ClientLevelData;getHorizonHeight(Lnet/minecraft/world/level/LevelHeightAccessor;)D"
            )
    )
    private double cc_voidSkyHorizon(ClientLevel.ClientLevelData data, LevelHeightAccessor heightAccessor) {
        if (heightAccessor instanceof Level level && CubicLevels.isCubicLevel(level)) {
            return CubicRuntime.CUBIC_MIN_Y;
        }
        return data.getHorizonHeight(heightAccessor);
    }
}
