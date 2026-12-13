package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicLight;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderSectionRegion.class)
public abstract class MixinRenderSectionRegion {
    @Shadow @Final private ClientLevel level;

    private boolean cc_outOfRange(int y) {
        return CubicLevels.isCubicLevel(this.level) && (y < this.level.getMinY() || y >= this.level.getMaxY());
    }

    private LevelCube cc_cube(BlockPos pos) {
        int shift = CubicConstants.SIZE_BITS;
        long key = CloPos.cube(pos.getX() >> shift, pos.getY() >> shift, pos.getZ() >> shift).asLong();
        return CubicClientCubes.get(key);
    }

    private static int cc_local(int coord) {
        return coord & (LevelCube.SIZE - 1);
    }

    @Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
    private void cc_getBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        if (!this.cc_outOfRange(pos.getY())) {
            return;
        }
        LevelCube cube = this.cc_cube(pos);
        cir.setReturnValue(cube == null ? Blocks.AIR.defaultBlockState()
                : cube.getBlockState(cc_local(pos.getX()), cc_local(pos.getY()), cc_local(pos.getZ())));
    }

    @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
    private void cc_getFluidState(BlockPos pos, CallbackInfoReturnable<FluidState> cir) {
        if (!this.cc_outOfRange(pos.getY())) {
            return;
        }
        LevelCube cube = this.cc_cube(pos);
        cir.setReturnValue(cube == null ? Blocks.AIR.defaultBlockState().getFluidState()
                : cube.getFluidState(cc_local(pos.getX()), cc_local(pos.getY()), cc_local(pos.getZ())));
    }

    @Inject(method = "getBlockEntity", at = @At("HEAD"), cancellable = true)
    private void cc_getBlockEntity(BlockPos pos, CallbackInfoReturnable<BlockEntity> cir) {
        if (!this.cc_outOfRange(pos.getY())) {
            return;
        }
        LevelCube cube = this.cc_cube(pos);
        cir.setReturnValue(cube == null ? null : cube.getBlockEntity(pos));
    }

    public int getBrightness(LightLayer layer, BlockPos pos) {
        if (!this.cc_outOfRange(pos.getY())) {
            return this.level.getBrightness(layer, pos);
        }
        LevelCube cube = this.cc_cube(pos);
        return CubicLight.sample(layer, pos.getY(), this.level.getMinY(), this.level.getMaxY(), cube,
                cc_local(pos.getX()), cc_local(pos.getY()), cc_local(pos.getZ()));
    }
}
