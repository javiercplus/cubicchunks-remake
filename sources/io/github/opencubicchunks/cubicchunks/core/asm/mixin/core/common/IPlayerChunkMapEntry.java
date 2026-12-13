package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/IPlayerChunkMapEntry.class */
@Mixin({PlayerChunkMapEntry.class})
public interface IPlayerChunkMapEntry {
    @Accessor("players")
    List<EntityPlayerMP> getPlayerList();

    @Accessor
    void setLastUpdateInhabitedTime(long j);

    @Accessor
    void setSentToPlayers(boolean z);

    @Accessor(remap = false)
    boolean isLoading();

    @Accessor(remap = false)
    Runnable getLoadedRunnable();

    @Accessor
    Chunk getChunk();

    @Accessor
    void setChunk(Chunk chunk);

    @Accessor
    ChunkPos getPos();
}
