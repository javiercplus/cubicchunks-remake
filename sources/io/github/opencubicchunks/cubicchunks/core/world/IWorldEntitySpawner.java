package io.github.opencubicchunks.cubicchunks.core.world;

import javax.annotation.Nullable;
import net.minecraft.world.WorldServer;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/IWorldEntitySpawner.class */
public interface IWorldEntitySpawner {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/IWorldEntitySpawner$Handler.class */
    public interface Handler {
        void setEntitySpawner(@Nullable IWorldEntitySpawner iWorldEntitySpawner);

        @Nullable
        IWorldEntitySpawner getEntitySpawner();
    }

    int findChunksForSpawning(WorldServer worldServer, boolean z, boolean z2, boolean z3);
}
