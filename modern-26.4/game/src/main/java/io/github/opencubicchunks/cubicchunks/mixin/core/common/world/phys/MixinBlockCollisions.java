package io.github.opencubicchunks.cubicchunks.mixin.core.common.world.phys;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Entity collision outside {@code [minY, maxY)}: vanilla {@code BlockCollisions} reads blocks
 * from the 2D {@code LevelChunk} ({@code getChunkForCollisions(x,z).getBlockState(pos)}), which
 * is empty outside the build range, so players walked through cubic terrain. Redirect the
 * per-block read to {@link Level#getBlockState} (which CubicChunks routes to the {@code CubeMap}
 * on the server and {@code CubicClientCubes} on the client) when the cursor Y is out of the
 * vanilla range. Works for both client and server since {@code Level} implements CollisionGetter.
 */
@Mixin(BlockCollisions.class)
public abstract class MixinBlockCollisions {
    @Shadow @Final private CollisionGetter collisionGetter;

    @Redirect(method = "computeNext",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/BlockGetter;getBlockState(Lnet/minecraft/core/BlockPos;)"
                            + "Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState cc_getBlockState(BlockGetter chunkGetter, BlockPos pos) {
        if (this.collisionGetter instanceof Level level && CubicLevels.isCubicLevel(level)) {
            int y = pos.getY();
            if (y < level.getMinY() || y >= level.getMaxY()) {
                return level.getBlockState(pos);
            }
        }
        return chunkGetter.getBlockState(pos);
    }
}
