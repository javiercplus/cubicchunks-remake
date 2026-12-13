package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.WorldSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/IIntegratedServer.class */
@Mixin({IntegratedServer.class})
public interface IIntegratedServer {
    @Accessor
    WorldSettings getWorldSettings();
}
