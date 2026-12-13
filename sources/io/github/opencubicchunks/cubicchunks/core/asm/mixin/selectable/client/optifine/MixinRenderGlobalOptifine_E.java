package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.client.optifine;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/client/optifine/MixinRenderGlobalOptifine_E.class */
@Mixin({RenderGlobal.class})
public class MixinRenderGlobalOptifine_E {

    @Shadow
    private WorldClient field_72769_h;

    @ModifyConstant(method = {"setupTerrain"}, constant = {@Constant(intValue = 256)})
    @Dynamic
    public int getMaxWorldHeight(int _256) {
        return this.field_72769_h.getMaxHeight();
    }
}
