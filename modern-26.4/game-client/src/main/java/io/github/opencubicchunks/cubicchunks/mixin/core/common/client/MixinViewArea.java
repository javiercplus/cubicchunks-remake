package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.client.CubicRenderSections;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ViewArea.class)
public abstract class MixinViewArea {
    @Inject(method = "getRenderSection", at = @At("HEAD"), cancellable = true)
    private void cc_getRenderSection(long node, CallbackInfoReturnable<SectionRenderDispatcher.RenderSection> cir) {
        SectionRenderDispatcher.RenderSection section = CubicRenderSections.get(node);
        if (section != null) {
            cir.setReturnValue(section);
        }
    }

    @Inject(method = "getRenderSectionAt", at = @At("HEAD"), cancellable = true)
    private void cc_getRenderSectionAt(BlockPos pos,
                                       CallbackInfoReturnable<SectionRenderDispatcher.RenderSection> cir) {
        long node = SectionPos.asLong(SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getY()), SectionPos.blockToSectionCoord(pos.getZ()));
        SectionRenderDispatcher.RenderSection section = CubicRenderSections.get(node);
        if (section != null) {
            cir.setReturnValue(section);
        }
    }
}
