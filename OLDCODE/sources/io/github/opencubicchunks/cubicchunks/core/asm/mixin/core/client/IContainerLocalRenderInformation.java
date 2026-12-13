package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import net.minecraft.client.renderer.chunk.RenderChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/IContainerLocalRenderInformation.class */
@Mixin(targets = {"net.minecraft.client.renderer.RenderGlobal$ContainerLocalRenderInformation"})
public interface IContainerLocalRenderInformation {
    @Accessor
    RenderChunk getRenderChunk();
}
