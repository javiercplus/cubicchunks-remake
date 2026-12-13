package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinEntityBoat.class */
@MethodsReturnNonnullByDefault
@Mixin({EntityBoat.class})
@ParametersAreNonnullByDefault
public abstract class MixinEntityBoat extends Entity {
    public MixinEntityBoat(World worldIn) {
        super(worldIn);
    }

    @ModifyConstant(method = {"checkInWater"}, constant = {@Constant(doubleValue = Double.MIN_VALUE)})
    private double waterLevelMinValue(double orig) {
        return Double.NEGATIVE_INFINITY;
    }
}
