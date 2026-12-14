package io.github.opencubicchunks.cubicchunks.world.level.cube;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.NoiseColumn;

/**
 * Bounded LRU cache of 2D surface-column data keyed by {@code ChunkPos.pack(cubeX, cubeZ)}.
 * Avoids recomputing {@code getBaseColumn} and {@code findSurface} across multiple vertical
 * cubes in the same column while keeping memory strictly bounded.
 */
public final class CubicColumnCache {
    public static final int DEFAULT_MAX_COLUMNS = 512;

    public record ColumnData(NoiseColumn[] columns, int[] surfaceY) {
    }

    private final int maxEntries;
    private final Long2ObjectLinkedOpenHashMap<ColumnData> cache;

    public CubicColumnCache() {
        this(DEFAULT_MAX_COLUMNS);
    }

    public CubicColumnCache(int maxEntries) {
        this.maxEntries = Math.max(1, maxEntries);
        this.cache = new Long2ObjectLinkedOpenHashMap<>(this.maxEntries + 1, 0.75F);
    }

    public synchronized ColumnData get(int cubeX, int cubeZ) {
        long key = ChunkPos.pack(cubeX, cubeZ);
        return this.cache.getAndMoveToFirst(key);
    }

    public synchronized void put(int cubeX, int cubeZ, ColumnData data) {
        long key = ChunkPos.pack(cubeX, cubeZ);
        this.cache.putAndMoveToFirst(key, data);
        while (this.cache.size() > this.maxEntries) {
            this.cache.removeLast();
        }
    }

    public synchronized int size() {
        return this.cache.size();
    }

    public synchronized void clear() {
        this.cache.clear();
    }
}
