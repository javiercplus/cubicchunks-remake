package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.worldgen;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import java.util.Random;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/worldgen/MixinWorldGenTallGrass.class */
@MethodsReturnNonnullByDefault
@Mixin({WorldGenTallGrass.class})
@ParametersAreNonnullByDefault
public class MixinWorldGenTallGrass {
    private int minY;

    @Inject(method = {"generate"}, at = {@At("HEAD")})
    private void onGenerate(World worldIn, Random rand, BlockPos position, CallbackInfoReturnable<Boolean> cbi) {
        this.minY = Coords.getMinCubePopulationPos(position.func_177956_o());
    }

    @ModifyConstant(method = {"generate"}, constant = {@Constant(intValue = 0, ordinal = 0, expandZeroConditions = {Constant.Condition.GREATER_THAN_ZERO})})
    private int getMinGenHeight(int orig, World worldIn, Random rand, BlockPos position) {
        if (((ICubicWorld) worldIn).isCubicWorld()) {
            return this.minY;
        }
        return orig;
    }
}
