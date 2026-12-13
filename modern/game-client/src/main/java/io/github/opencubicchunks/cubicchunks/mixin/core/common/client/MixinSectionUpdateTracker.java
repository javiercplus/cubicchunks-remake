package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.client.CubicRenderSections;
import io.github.opencubicchunks.cubicchunks.server.level.CubicRenderMath;
import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.SectionUpdateTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SectionUpdateTracker.class)
public abstract class MixinSectionUpdateTracker {
    @Inject(method = "getDirtyState", at = @At("HEAD"), cancellable = true)
    private void cc_getDirtyState(long node,
                                  CallbackInfoReturnable<SectionUpdateTracker.SectionDirtyState> cir) {
        SectionUpdateTracker.SectionDirtyState state = CubicRenderSections.getDirtyState(node);
        if (state != null) {
            cir.setReturnValue(state);
        }
    }

    @Inject(method = "setDirty", at = @At("HEAD"), cancellable = true)
    private void cc_setDirty(int x, int y, int z, boolean immediate, CallbackInfo ci) {
        ClientLevel level = Minecraft.getInstance().level;
        if (CubicLevels.isCubicLevel(level) && CubicRenderMath.isOutsideVanillaSections(y,
                level.getMinSectionY(), level.getMaxSectionY() + 1)) {
            CubicRenderSections.markDirty(x, y, z, false);
            ci.cancel();
        }
    }

    @Inject(method = "hasAllNeighbors", at = @At("HEAD"), cancellable = true)
    private void cc_hasAllNeighbors(ClientLevel level, long node, CallbackInfoReturnable<Boolean> cir) {
        if (CubicRenderSections.contains(node)) {
            cir.setReturnValue(true);
        }
    }
}
