package io.github.opencubicchunks.cubicchunks.mixin.core.common.world.entity;

import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Belts-and-braces counterpart to {@link MixinEntity#cc_checkBelowWorld}: cancels the lethal
 * {@code fellOutOfWorld} damage if {@code onBelowWorld()} is reached directly (e.g. from
 * {@code Player} subclasses) while the world is cubic.
 */
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    @Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
    private void cc_onBelowWorld(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (CubicRuntime.suppressBelowWorld(self.getY())) {
            ci.cancel();
        }
    }
}
