package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.worldgen.generator.GlobalGeneratorConfig;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinWorld_HeightLimits.class */
@MethodsReturnNonnullByDefault
@Mixin({World.class})
@ParametersAreNonnullByDefault
public abstract class MixinWorld_HeightLimits implements ICubicWorld {

    @Shadow
    @Final
    public WorldProvider field_73011_w;

    @Shadow
    public abstract boolean func_175701_a(BlockPos blockPos);

    @Shadow
    public abstract boolean func_175667_e(BlockPos blockPos);

    @Shadow
    public abstract IBlockState func_180495_p(BlockPos blockPos);

    @Shadow
    public abstract int func_175642_b(EnumSkyBlock enumSkyBlock, BlockPos blockPos);

    @ModifyConstant(method = {"getLightFromNeighborsFor"}, constant = {@Constant(intValue = 0, expandZeroConditions = {Constant.Condition.LESS_THAN_ZERO})}, slice = {@Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;getY()I"), to = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;getZ()I"))})
    @Group(name = "getLightFromNeighborsFor", min = 2, max = GlobalGeneratorConfig.Y_SECTIONS)
    private int getLightFromNeighborsFor_getMinHeight(int zero) {
        return getMinHeight();
    }

    @ModifyArg(method = {"getLightFromNeighborsFor"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;<init>(III)V"), index = 1, require = 1)
    @Group(name = "getLightFromNeighborsFor")
    private int getLightFromNeighborsForGetMinHeight(int origY) {
        return getMinHeight();
    }
}
