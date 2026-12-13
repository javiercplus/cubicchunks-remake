package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/IChunkProviderClient.class */
@Mixin({ChunkProviderClient.class})
public interface IChunkProviderClient {
    @Accessor
    Long2ObjectMap<Chunk> getLoadedChunks();
}
