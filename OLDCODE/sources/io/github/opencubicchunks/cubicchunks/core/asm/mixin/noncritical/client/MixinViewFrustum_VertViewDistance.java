package io.github.opencubicchunks.cubicchunks.core.asm.mixin.noncritical.client;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.asm.CubicChunksMixinConfig;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/noncritical/client/MixinViewFrustum_VertViewDistance.class */
@MethodsReturnNonnullByDefault
@Mixin({ViewFrustum.class})
@ParametersAreNonnullByDefault
public class MixinViewFrustum_VertViewDistance {

    @Shadow
    @Final
    protected World field_178167_b;

    @Shadow
    @Final
    protected RenderGlobal field_178169_a;
    private int renderDistance = 16;

    @Inject(method = {"setCountChunksXYZ"}, at = {@At("HEAD")})
    private void onSetCountChunks(int renderDistance, CallbackInfo cbi) {
        if (this.field_178167_b.isCubicWorld()) {
            this.renderDistance = ((CubicChunksMixinConfig.BoolOptions.VERT_RENDER_DISTANCE.getValue() ? CubicChunksConfig.verticalCubeLoadDistance : renderDistance) * 2) + 1;
        } else {
            ICubicWorld world = this.field_178167_b;
            this.renderDistance = Coords.blockToCube(world.getMaxHeight()) - Coords.blockToCube(world.getMinHeight());
        }
    }

    @ModifyArg(method = {"updateChunkPositions"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/RenderChunk;setPosition(III)V"), index = 1)
    private int modifyRenderChunkPosWhenUpdatingPositions(int y) {
        return y + this.field_178167_b.getMinHeight();
    }

    @ModifyVariable(method = {"markBlocksForUpdate"}, at = @At("HEAD"), argsOnly = true, index = 2)
    private int modifyMinYForUpdate(int minY) {
        if (this.field_178167_b.isCubicWorld()) {
            return minY;
        }
        return minY - this.field_178167_b.getMinHeight();
    }

    @ModifyVariable(method = {"markBlocksForUpdate"}, at = @At("HEAD"), argsOnly = true, index = 5)
    private int modifyMaxYForUpdate(int maxY) {
        if (this.field_178167_b.isCubicWorld()) {
            return maxY;
        }
        return maxY - this.field_178167_b.getMinHeight();
    }

    @Redirect(method = {"getRenderChunk"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;getY()I"))
    private int modifyMaxYForUpdate(BlockPos instance) {
        if (this.field_178167_b.isCubicWorld()) {
            return instance.func_177956_o();
        }
        return instance.func_177956_o() - this.field_178167_b.getMinHeight();
    }

    @ModifyConstant(method = {"setCountChunksXYZ"}, constant = {@Constant(intValue = ICube.SIZE)})
    private int getYViewDistance(int oldDistance) {
        return this.renderDistance;
    }
}
