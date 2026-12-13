package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.client.optifine;

import io.github.opencubicchunks.cubicchunks.core.asm.optifine.IOptifineExtendedBlockStorage;
import io.github.opencubicchunks.cubicchunks.core.asm.optifine.IOptifineRenderChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/client/optifine/MixinRenderChunkUtils.class */
@Pseudo
@Mixin(targets = {"net.optifine.util.RenderChunkUtils"})
public class MixinRenderChunkUtils {
    @Inject(method = {"getCountBlocks(Lnet/minecraft/client/renderer/chunk/RenderChunk;)I"}, at = {@At("HEAD")}, cancellable = true, remap = false)
    @Dynamic
    private static void getCountBlocks(RenderChunk renderChunk, CallbackInfoReturnable<Integer> cbi) {
        if (((IOptifineRenderChunk) renderChunk).isCubic()) {
            IOptifineExtendedBlockStorage storage = ((IOptifineRenderChunk) renderChunk).getCube().getStorage();
            int ret = storage == null ? 0 : storage.getBlockRefCount();
            cbi.setReturnValue(Integer.valueOf(ret));
        }
    }
}
