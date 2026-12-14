package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Off-thread writer for {@link LevelCube}s. Cubes are serialized to an in-memory
 * {@link CompoundTag} on the calling (server) thread and only the GZIP compression + disk
 * write is delegated to the I/O pool. {@link #flush()} waits for all pending writes so the
 * world is fully persisted on shutdown without ever blocking the periodic autosave tick.
 */
public final class CubeWriteQueue {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks");

    private final CubeRegionStorage storage;
    private final Executor executor;
    private final List<CompletableFuture<Void>> pending = new ArrayList<>();

    public CubeWriteQueue(CubeRegionStorage storage) {
        this(storage, newIoPool());
    }

    CubeWriteQueue(CubeRegionStorage storage, Executor executor) {
        this.storage = storage;
        this.executor = executor;
    }

    private static ExecutorService newIoPool() {
        return Executors.newFixedThreadPool(2, runnable -> {
            Thread thread = new Thread(runnable, "cubichunks-io");
            thread.setDaemon(true);
            return thread;
        });
    }

    /** Snapshot the cube and queue its NBT encoding + disk write off-thread; returns immediately. */
    public void queue(LevelCube cube, HolderLookup.Provider provider) {
        this.pending.removeIf(CompletableFuture::isDone);
        CubeSerializableData snapshot = CubeSerializableData.copyOf(cube);
        CloPos pos = cube.getCloPos();
        this.pending.add(CompletableFuture.runAsync(() -> {
            try {
                CompoundTag tag = snapshot.write(provider);
                this.storage.writeTag(tag, pos);
            } catch (IOException e) {
                LOGGER.error("Failed to write cube {}", pos, e);
            }
        }, this.executor));
    }

    /** Block until every queued write has completed (used on world close). */
    public void flush() {
        CompletableFuture.allOf(this.pending.toArray(new CompletableFuture[0])).join();
        this.pending.clear();
    }

    /** Number of writes that have not completed yet. */
    public int pendingCount() {
        this.pending.removeIf(CompletableFuture::isDone);
        return this.pending.size();
    }
}
