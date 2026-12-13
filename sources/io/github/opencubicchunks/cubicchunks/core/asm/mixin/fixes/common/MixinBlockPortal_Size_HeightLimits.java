package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.BlockPortal;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.util.Constants;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinBlockPortal_Size_HeightLimits.class */
@MethodsReturnNonnullByDefault
@Mixin({BlockPortal.Size.class})
@ParametersAreNonnullByDefault
public abstract class MixinBlockPortal_Size_HeightLimits {
    @ModifyConstant(method = {Constants.CTOR}, constant = {@Constant(intValue = 0, ordinal = 0, expandZeroConditions = {Constant.Condition.GREATER_THAN_ZERO})}, require = 1)
    private int portalSizeClassInitReplace0(int posY, World worldIn, BlockPos origin, EnumFacing.Axis axis) {
        return ((ICubicWorld) worldIn).getMinHeight();
    }
}
