package io.github.opencubicchunks.cubicchunks.core.asm.mixin.noncritical.common;

import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityLockable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/noncritical/common/MixinTileEntityBeacon.class */
@Mixin({TileEntityBeacon.class})
public abstract class MixinTileEntityBeacon extends TileEntityLockable {
    @ModifyConstant(method = {"updateSegmentColors"}, constant = {@Constant(expandZeroConditions = {Constant.Condition.LESS_THAN_ZERO})})
    private int updateSegmentColorsYValue(int orig) {
        return this.field_145850_b.getMinHeight();
    }
}
