package io.github.opencubicchunks.cubicchunks.mixin.core.common.world.entity;

import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * In cubic mode the world has no bottom, so the vanilla "below world" logic must not fire:
 * {@code checkBelowWorld()} otherwise calls {@code onBelowWorld()} once
 * {@code getY() < getMinY() - 64}, discarding non-living entities and (in
 * {@code LivingEntity}) dealing lethal {@code fellOutOfWorld} damage. Cancelling it here lets
 * players, items and mobs descend freely into the infinite caves below {@code Y = -64}.
 */
@Mixin(Entity.class)
public abstract class MixinEntity {

    @Inject(method = "checkBelowWorld", at = @At("HEAD"), cancellable = true)
    private void cc_checkBelowWorld(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (CubicRuntime.suppressBelowWorld(self.getY())) {
            ci.cancel();
        }
    }

    @Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
    private void cc_onBelowWorld(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (CubicRuntime.suppressBelowWorld(self.getY())) {
            ci.cancel();
        }
    }
}
