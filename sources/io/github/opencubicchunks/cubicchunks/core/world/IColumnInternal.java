package io.github.opencubicchunks.cubicchunks.core.world;

import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.util.AddressTools;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.chunk.ChunkPrimer;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/IColumnInternal.class */
public interface IColumnInternal extends IColumn {
    ChunkPrimer getCompatGenerationPrimer();

    void removeFromStagingHeightmap(ICube iCube);

    void addToStagingHeightmap(ICube iCube);

    int getTopYWithStaging(int i, int i2);

    default void writeHeightmapDataForClient(PacketBuffer out) {
        for (int i = 0; i < 256; i++) {
            out.writeInt(getTopYWithStaging(AddressTools.getLocalX(i), AddressTools.getLocalZ(i)));
        }
    }

    default void loadClientHeightmapData(PacketBuffer in) {
        ((ClientHeightMap) getOpacityIndex()).loadData(in);
    }
}
