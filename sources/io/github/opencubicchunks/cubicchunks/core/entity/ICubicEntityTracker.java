package io.github.opencubicchunks.cubicchunks.core.entity;

import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import net.minecraft.entity.player.EntityPlayerMP;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/entity/ICubicEntityTracker.class */
public interface ICubicEntityTracker {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/entity/ICubicEntityTracker$Entry.class */
    public interface Entry {
        void setMaxVertRange(int i);
    }

    void sendLeashedEntitiesInCube(EntityPlayerMP entityPlayerMP, ICube iCube);

    void setVertViewDistance(int i);
}
