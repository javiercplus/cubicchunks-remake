package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicChunkMapHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Routes {@link ServerChunkCache#blockChanged(BlockPos)} to {@link CubeMap#blockChanged(BlockPos)}
 * when {@code pos.getY()} lies outside vanilla's {@code [minY, maxY)} in the cubic Overworld,
 * bypassing {@code ChunkHolder.blockChanged} and its 24-section array.
 */
@Mixin(ServerChunkCache.class)
public abstract class MixinServerChunkCache {
    @Shadow @Final public ChunkMap chunkMap;
    @Shadow @Final private ServerLevel level;

    @Inject(method = "blockChanged", at = @At("HEAD"), cancellable = true)
    private void cc_routeCubicBlockChanged(BlockPos pos, CallbackInfo ci) {
        if (CubicLevels.isCubicLevel(this.level)
                && (pos.getY() < this.level.getMinY() || pos.getY() >= this.level.getMaxY())) {
            CubeMap cubeMap = ((CubicChunkMapHolder) this.chunkMap).cubicchunks$getCubeMap();
            if (cubeMap != null) {
                cubeMap.blockChanged(pos);
            }
            ci.cancel();
        }
    }
}
