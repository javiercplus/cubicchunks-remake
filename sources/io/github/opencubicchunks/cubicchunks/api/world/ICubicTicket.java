package io.github.opencubicchunks.cubicchunks.api.world;

import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Map;
import net.minecraft.util.math.ChunkPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/ICubicTicket.class */
public interface ICubicTicket {
    Map<ChunkPos, IntSet> getAllForcedChunkCubes();
}
