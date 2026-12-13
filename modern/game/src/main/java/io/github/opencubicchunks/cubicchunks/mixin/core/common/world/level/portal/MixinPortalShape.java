package io.github.opencubicchunks.cubicchunks.mixin.core.common.world.level.portal;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Allows Nether portals to detect their bottom frame below vanilla's {@code -64} floor
 * in the cubic Overworld.
 */
@Mixin(PortalShape.class)
public abstract class MixinPortalShape {
    @Redirect(
            method = "calculateBottomLeft",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockGetter;getMinY()I")
    )
    private static int cc_portalMinY(BlockGetter level) {
        if (level instanceof Level l && CubicLevels.isCubicLevel(l)) {
            return CubicRuntime.CUBIC_MIN_Y;
        }
        return level.getMinY();
    }
}
