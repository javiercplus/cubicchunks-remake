package io.github.opencubicchunks.cubicchunks.core.server;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.player.EntityPlayerMP;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/WatcherPlayerEntry.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
class WatcherPlayerEntry {

    @Nonnull
    EntityPlayerMP player;

    WatcherPlayerEntry(EntityPlayerMP player) {
        this.player = player;
    }
}
