package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.vanillaclient;

import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/vanillaclient/INetHandlerPlayServer.class */
@Mixin({NetHandlerPlayServer.class})
public interface INetHandlerPlayServer {
    @Accessor
    int getTeleportId();

    @Accessor
    void setTeleportId(int i);
}
