package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import java.util.List;

import io.github.opencubicchunks.cubicchunks.client.CubicRenderSections;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SectionOcclusionGraph.class)
public abstract class MixinSectionOcclusionGraph {
    @Shadow private ViewArea viewArea;

    @Inject(method = "addSectionsInFrustum", at = @At("TAIL"))
    private void cc_addOutOfRangeSections(Frustum frustum,
                                          List<SectionRenderDispatcher.RenderSection> visible,
                                          List<SectionRenderDispatcher.RenderSection> nearby,
                                          CallbackInfo ci) {
        if (this.viewArea != null) {
            CubicRenderSections.appendVisible(frustum, visible, this.viewArea.getCameraSectionPos(),
                    this.viewArea.getViewDistance(),
                    io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig.get().verticalRenderDistance());
        }
    }
}
