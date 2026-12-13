package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.common;

import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityLockable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/common/MixinTileEntityBeaconBetterFps.class */
@Mixin({TileEntityBeacon.class})
public abstract class MixinTileEntityBeaconBetterFps extends TileEntityLockable {
    @ModifyConstant(method = {"updateLevels(III)V"}, constant = {@Constant(expandZeroConditions = {Constant.Condition.LESS_THAN_ZERO})}, remap = false)
    private int updateLevelsYValue(int orig) {
        return this.field_145850_b.getMinHeight();
    }
}
