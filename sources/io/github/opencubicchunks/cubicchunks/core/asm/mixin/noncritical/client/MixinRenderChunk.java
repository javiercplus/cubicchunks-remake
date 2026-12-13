package io.github.opencubicchunks.cubicchunks.core.asm.mixin.noncritical.client;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.client.RenderCubeCache;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.util.Constants;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/noncritical/client/MixinRenderChunk.class */
@MethodsReturnNonnullByDefault
@Mixin({RenderChunk.class})
@ParametersAreNonnullByDefault
public abstract class MixinRenderChunk {

    @Shadow
    private World field_178588_d;

    @Shadow
    protected abstract void func_178567_n();

    @Inject(method = {Constants.CTOR}, at = {@At("RETURN")})
    private void onConstruct(World worldIn, RenderGlobal renderGlobalIn, int indexIn, CallbackInfo ci) {
        func_178567_n();
    }

    @Redirect(method = {"setPosition"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/RenderChunk;initModelviewMatrix()V"))
    private void noop(RenderChunk instance) {
    }

    @Inject(method = {"createRegionRenderCache"}, at = {@At("HEAD")}, remap = false, cancellable = true)
    private void createCubicChunkCache(World world, BlockPos from, BlockPos to, int subtract, CallbackInfoReturnable<ChunkCache> cbi) {
        if (((ICubicWorld) world).isCubicWorld()) {
            cbi.setReturnValue(new RenderCubeCache(world, from, to, subtract));
        }
    }
}
