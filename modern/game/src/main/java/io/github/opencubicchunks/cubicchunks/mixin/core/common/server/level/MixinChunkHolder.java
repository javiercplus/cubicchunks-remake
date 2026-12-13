package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents {@link ChunkHolder#blockChanged(BlockPos)} from indexing
 * {@code changedBlocksPerSection} out of bounds when a block changes outside vanilla's
 * 24-section range ({@code [-64, 320)}) in the cubic Overworld.
 */
@Mixin(ChunkHolder.class)
public abstract class MixinChunkHolder {
    @Shadow @Final private LevelHeightAccessor levelHeightAccessor;
    @Shadow @Final private ShortSet[] changedBlocksPerSection;

    @Inject(method = "blockChanged", at = @At("HEAD"), cancellable = true)
    private void cc_guardOutOfRangeBlockChanged(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (this.levelHeightAccessor instanceof Level level && CubicLevels.isCubicLevel(level)) {
            int sectionIndex = this.levelHeightAccessor.getSectionIndex(pos.getY());
            if (sectionIndex < 0 || sectionIndex >= this.changedBlocksPerSection.length) {
                cir.setReturnValue(false);
            }
        }
    }
}
