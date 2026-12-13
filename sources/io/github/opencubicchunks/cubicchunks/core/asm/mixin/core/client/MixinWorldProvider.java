package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinWorldProvider.class */
@MethodsReturnNonnullByDefault
@Mixin({WorldProvider.class})
@ParametersAreNonnullByDefault
public abstract class MixinWorldProvider {

    @Shadow
    protected World field_76579_a;

    @Inject(method = {"getVoidFogYFactor"}, at = {@At("HEAD")}, cancellable = true)
    private void getVoidFogYFactor_injectReplace(CallbackInfoReturnable<Double> cir) {
        if (cubicWorld().isCubicWorld()) {
            cir.setReturnValue(Double.valueOf(Double.NaN));
        }
    }

    private ICubicWorld cubicWorld() {
        return this.field_76579_a;
    }
}
