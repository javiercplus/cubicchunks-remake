package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.vanillaclient;

import net.minecraft.network.play.client.CPacketPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/vanillaclient/ICPacketPlayer.class */
@Mixin({CPacketPlayer.class})
public interface ICPacketPlayer {
    @Accessor("x")
    void setX(double d);

    @Accessor("x")
    double getX();

    @Accessor("y")
    void setY(double d);

    @Accessor("y")
    double getY();

    @Accessor("z")
    void setZ(double d);

    @Accessor("z")
    double getZ();
}
