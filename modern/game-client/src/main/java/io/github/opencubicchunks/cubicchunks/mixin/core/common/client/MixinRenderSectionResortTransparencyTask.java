package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.client.CubicRenderSectionAccess;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.TranslucencyPointOfView;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prevents {@code SectionPos.of(long)} and {@code TranslucencyPointOfView.of(Vec3, long)} in
 * {@code RenderSection.ResortTransparencyTask.doTask} from truncating {@code sectionY} to 20 bits.
 */
@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection$ResortTransparencyTask")
public abstract class MixinRenderSectionResortTransparencyTask {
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

    @Redirect(
            method = "doTask",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/chunk/TranslucencyPointOfView;of(Lnet/minecraft/world/phys/Vec3;J)Lnet/minecraft/client/renderer/chunk/TranslucencyPointOfView;"
            )
    )
    private TranslucencyPointOfView cc_fullTranslucencyPointOfView(Vec3 cameraPos, long sectionNode) {
        CubicRenderSectionAccess access = (CubicRenderSectionAccess) this.this$1;
        if (access.cubicchunks$hasFullCoords()) {
            int fullSecY = access.cubicchunks$sectionY();
            int packedSecY = SectionPos.y(sectionNode);
            if (fullSecY != packedSecY) {
                Vec3 adjusted = new Vec3(
                        cameraPos.x,
                        cameraPos.y - ((double) (fullSecY - packedSecY) * 16.0),
                        cameraPos.z);
                return TranslucencyPointOfView.of(adjusted, sectionNode);
            }
        }
        return TranslucencyPointOfView.of(cameraPos, sectionNode);
    }
}
