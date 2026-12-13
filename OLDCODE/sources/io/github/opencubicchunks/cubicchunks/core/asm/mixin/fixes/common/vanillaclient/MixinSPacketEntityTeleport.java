package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.vanillaclient;

import io.github.opencubicchunks.cubicchunks.core.server.vanillaproxy.IPositionPacket;
import net.minecraft.network.play.server.SPacketEntityTeleport;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/vanillaclient/MixinSPacketEntityTeleport.class */
@Mixin({SPacketEntityTeleport.class})
public class MixinSPacketEntityTeleport implements IPositionPacket {

    @Shadow
    private double field_149456_b;

    @Shadow
    private double field_149457_c;

    @Shadow
    private double field_149454_d;
    private BlockPos posOffset = BlockPos.field_177992_a;

    @Override // io.github.opencubicchunks.cubicchunks.core.server.vanillaproxy.IPositionPacket
    public void setPosOffset(BlockPos posOffset) {
        this.posOffset = posOffset;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.vanillaproxy.IPositionPacket
    public boolean hasPosOffset() {
        return this.posOffset != BlockPos.field_177992_a;
    }

    @Redirect(method = {"writePacketData"}, at = @At(value = "FIELD", target = "Lnet/minecraft/network/play/server/SPacketEntityTeleport;posX:D"))
    private double preprocessPacketX(SPacketEntityTeleport _this) {
        return this.field_149456_b + ((double) this.posOffset.func_177958_n());
    }

    @Redirect(method = {"writePacketData"}, at = @At(value = "FIELD", target = "Lnet/minecraft/network/play/server/SPacketEntityTeleport;posY:D"))
    private double preprocessPacketY(SPacketEntityTeleport _this) {
        return this.field_149457_c + ((double) this.posOffset.func_177956_o());
    }

    @Redirect(method = {"writePacketData"}, at = @At(value = "FIELD", target = "Lnet/minecraft/network/play/server/SPacketEntityTeleport;posZ:D"))
    private double preprocessPacketZ(SPacketEntityTeleport _this) {
        return this.field_149454_d + ((double) this.posOffset.func_177952_p());
    }
}
