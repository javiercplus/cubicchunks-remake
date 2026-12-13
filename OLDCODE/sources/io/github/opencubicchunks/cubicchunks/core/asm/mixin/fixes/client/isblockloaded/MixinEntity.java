package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.client.isblockloaded;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/client/isblockloaded/MixinEntity.class */
@MethodsReturnNonnullByDefault
@Mixin({Entity.class})
@ParametersAreNonnullByDefault
public abstract class MixinEntity {

    @Shadow
    public double field_70163_u;

    @Shadow
    public abstract float func_70047_e();

    @ModifyArg(method = {"getBrightnessForRender"}, index = 1, at = @At(target = "Lnet/minecraft/util/math/BlockPos$MutableBlockPos;<init>(III)V", value = "INVOKE"))
    public int getModifiedYPos_getBrightnessForRender(int y) {
        return MathHelper.func_76128_c(this.field_70163_u + ((double) func_70047_e()));
    }
}
