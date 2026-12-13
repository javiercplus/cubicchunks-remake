package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinEntityMinecart_KillFix.class */
@MethodsReturnNonnullByDefault
@Mixin({EntityMinecart.class})
@ParametersAreNonnullByDefault
public abstract class MixinEntityMinecart_KillFix extends Entity {
    public MixinEntityMinecart_KillFix(World worldIn) {
        super(worldIn);
    }

    @ModifyConstant(method = {"onUpdate"}, constant = {@Constant(doubleValue = -64.0d)}, require = 1)
    private double getDeathY(double originalY) {
        return ((double) this.field_70170_p.getMinHeight()) + originalY;
    }
}
