package io.github.opencubicchunks.cubicchunks.core.world.chunkloader;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicTicket;
import io.github.opencubicchunks.cubicchunks.core.util.ticket.ITicket;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/chunkloader/ICubicTicketInternal.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubicTicketInternal extends ICubicTicket, ITicket {
    void addRequestedCube(CubePos cubePos);

    void removeRequestedCube(CubePos cubePos);

    void setForcedChunkCubes(ChunkPos chunkPos, IntSet intSet);

    void clearForcedChunkCubes(ChunkPos chunkPos);

    void setAllForcedChunkCubes(Map<ChunkPos, IntSet> map);

    void setModData(NBTTagCompound nBTTagCompound);

    void setPlayer(String str);

    void setEntityChunkX(int i);

    void setEntityChunkY(int i);

    void setEntityChunkZ(int i);

    int getEntityChunkX();

    int getEntityChunkY();

    int getEntityChunkZ();

    int getMaxCubeDepth();

    Set<CubePos> requestedCubes();

    @Override // io.github.opencubicchunks.cubicchunks.core.util.ticket.ITicket, io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher
    default boolean shouldTick() {
        return true;
    }
}
