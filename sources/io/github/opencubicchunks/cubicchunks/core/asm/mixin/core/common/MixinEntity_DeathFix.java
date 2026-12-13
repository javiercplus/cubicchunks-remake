package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinEntity_DeathFix.class */
@MethodsReturnNonnullByDefault
@Mixin({Entity.class})
@ParametersAreNonnullByDefault
public class MixinEntity_DeathFix {

    @Shadow
    public World field_70170_p;

    @ModifyConstant(method = {"onEntityUpdate"}, constant = {@Constant(doubleValue = -64.0d)}, require = 1)
    private double getDeathY(double originalY) {
        return ((double) this.field_70170_p.getMinHeight()) + originalY;
    }
}
