package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.client.CubicRenderSectionAccess;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prevents {@code SectionPos.of(long)} in {@code RenderSection.CompileTask.doTask} from
 * truncating {@code sectionY} to 20 bits when compiling sections beyond {@code ±8,388,608}.
 */
@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection$CompileTask")
public abstract class MixinRenderSectionCompileTask {
    @Shadow @Final SectionRenderDispatcher.RenderSection this$1;

    @Redirect(
            method = "doTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;of(J)Lnet/minecraft/core/SectionPos;")
    )
    private SectionPos cc_fullSectionPos(long sectionNode) {
        CubicRenderSectionAccess access = (CubicRenderSectionAccess) this.this$1;
        if (access.cubicchunks$hasFullCoords()) {
            return access.cubicchunks$sectionPos();
        }
        return SectionPos.of(sectionNode);
    }
}
