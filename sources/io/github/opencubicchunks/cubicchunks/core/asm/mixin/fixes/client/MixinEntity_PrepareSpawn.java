package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.client;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/client/MixinEntity_PrepareSpawn.class */
@Mixin({Entity.class})
public class MixinEntity_PrepareSpawn {

    @Shadow
    public World field_70170_p;

    @ModifyConstant(method = {"preparePlayerToSpawn"}, constant = {@Constant(doubleValue = 0.0d)})
    private double getMinHeight(double zero) {
        if (!this.field_70170_p.func_175667_e(new BlockPos((Entity) this))) {
            return Double.POSITIVE_INFINITY;
        }
        return this.field_70170_p.getMinHeight();
    }

    @ModifyConstant(method = {"preparePlayerToSpawn"}, constant = {@Constant(doubleValue = 256.0d)})
    private double getMaxHeight(double _256) {
        return this.field_70170_p.getMaxHeight();
    }
}
