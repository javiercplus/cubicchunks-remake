package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.server;

import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinPlayerList;
import net.minecraft.server.dedicated.DedicatedPlayerList;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.util.Constants;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/server/MixinDedicatedPlayerList.class */
@Mixin({DedicatedPlayerList.class})
public class MixinDedicatedPlayerList extends MixinPlayerList {
    @Inject(method = {Constants.CTOR}, at = {@At("RETURN")})
    private void setVerticalViewDistance(DedicatedServer server, CallbackInfo cbi) {
        setVerticalViewDistance(server.func_71327_a("vertical-view-distance", -1));
    }
}
