package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import io.github.opencubicchunks.cubicchunks.MarkableAsCubic;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.util.CubicTrackerMath;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.server.level.ChunkTracker;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mixin(ChunkTracker.class)
public abstract class MixinChunkTracker extends DynamicGraphMinFixedPoint implements MarkableAsCubic {
    private static final Logger CC_LOGGER = LoggerFactory.getLogger("cubicchunks");
    @Unique private boolean cc_isCubic;

    protected MixinChunkTracker() {
        super(0, 0, 0);
    }

    @Inject(method = "<init>(III)V", at = @At("RETURN"))
    private void cc_initTracker(int levelCount, int expectedUpdatesByLevel, int expectedPropagationLevels, CallbackInfo ci) {
        CC_LOGGER.info("CubicChunks: ChunkTracker mixin applied to {}", this.getClass().getName());
        // Keep vanilla 2D trackers for columns until ServerChunkCache/CubeMap
        // resolution is complete; CubeMap uses its own 3D lifecycle.

    }

    @Override
    public void cc_setCubic() {
        this.cc_isCubic = true;
    }

    @Override
    public boolean cc_isCubic() {
        return this.cc_isCubic;
    }

    @Inject(method = "checkNeighborsAfterUpdate(JIZ)V", at = @At("HEAD"), cancellable = true)
    private void cc_checkNeighborsAfterUpdate(long pos, int level, boolean decreasing, CallbackInfo ci) {
        if (!this.cc_isCubic) {
            return;
        }
        ci.cancel();
        LongList neighbors = CubicTrackerMath.neighboursOf(pos);
        for (int i = 0; i < neighbors.size(); i++) {
            long neighbor = neighbors.getLong(i);
            if (neighbor != pos) {
                this.checkNeighbor(pos, neighbor, level, decreasing);
            }
        }
    }

    @Inject(method = "getComputedLevel(JJI)I", at = @At("HEAD"), cancellable = true)
    private void cc_getComputedLevel(long pos, long excludedSourcePos, int level, CallbackInfoReturnable<Integer> cir) {
        if (!this.cc_isCubic) {
            return;
        }
        int computed = level;
        LongList neighbors = CubicTrackerMath.neighboursOf(pos);
        for (int i = 0; i < neighbors.size(); i++) {
            long neighbor = neighbors.getLong(i);
            if (neighbor == pos) {
                neighbor = CloPos.INVALID_CLO_POS;
            }
            if (neighbor == excludedSourcePos) {
                continue;
            }
            int neighborLevel = this.computeLevelFromNeighbor(neighbor, pos, this.getLevel(neighbor));
            if (computed > neighborLevel) {
                computed = neighborLevel;
            }
            if (computed == 0) {
                cir.setReturnValue(0);
                return;
            }
        }
        cir.setReturnValue(computed);
    }

    /**
     * Cube -> column edges do not add one level, otherwise a single column could
     * load every cube in the vertical column.
     */
    @Inject(method = "computeLevelFromNeighbor(JJI)I", at = @At("HEAD"), cancellable = true)
    private void cc_computeLevelFromNeighbor(long fromPos, long toPos, int level, CallbackInfoReturnable<Integer> cir) {
        if (this.cc_isCubic && CloPos.isCube(fromPos) && CloPos.isColumn(toPos)) {
            cir.setReturnValue(level);
        }
    }
}
