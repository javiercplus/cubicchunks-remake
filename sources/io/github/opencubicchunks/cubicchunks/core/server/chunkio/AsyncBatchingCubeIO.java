package io.github.opencubicchunks.cubicchunks.core.server.chunkio;

import com.google.common.base.Preconditions;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge.AsyncWorldIOExecutor;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.datafix.FixTypes;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.ThreadedFileIOBase;
import net.minecraftforge.fml.common.FMLCommonHandler;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/AsyncBatchingCubeIO.class */
public class AsyncBatchingCubeIO implements ICubeIO {
    protected final World world;
    protected final ICubicStorage storage;
    protected final ReadWriteLock lock = new ReentrantReadWriteLock();
    protected final Map<ChunkPos, NBTTagCompound> pendingColumns = new ConcurrentHashMap();
    protected final Map<CubePos, NBTTagCompound> pendingCubes = new ConcurrentHashMap();
    protected volatile boolean open = true;

    public AsyncBatchingCubeIO(World world, ICubicStorage storage) throws IOException {
        this.world = (World) Objects.requireNonNull(world, "world");
        this.storage = (ICubicStorage) Objects.requireNonNull(storage, "storage");
    }

    protected void ensureOpen() {
        Preconditions.checkState(this.open, "already closed?!?");
    }

    public ICubicStorage getStorage() {
        return this.storage;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public boolean columnExists(int columnX, int columnZ) {
        ChunkPos pos = new ChunkPos(columnX, columnZ);
        this.lock.readLock().lock();
        try {
            try {
                ensureOpen();
                return this.pendingColumns.containsKey(pos) || this.storage.columnExists(pos);
            } catch (IOException e) {
                CubicChunks.LOGGER.catching(e);
                return false;
            }
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public boolean cubeExists(int cubeX, int cubeY, int cubeZ) {
        CubePos pos = new CubePos(cubeX, cubeY, cubeZ);
        this.lock.readLock().lock();
        try {
            try {
                ensureOpen();
                return this.pendingCubes.containsKey(pos) || this.storage.cubeExists(pos);
            } catch (IOException e) {
                CubicChunks.LOGGER.catching(e);
                return false;
            }
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public ICubeIO.PartialData<Chunk> loadColumnNbt(int chunkX, int chunkZ) throws IOException {
        ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        this.lock.readLock().lock();
        try {
            ensureOpen();
            NBTTagCompound nbt = this.pendingColumns.get(pos);
            if (nbt == null) {
                nbt = this.storage.readColumn(pos);
            }
            if (nbt != null) {
                nbt = FMLCommonHandler.instance().getDataFixer().func_188257_a(FixTypes.CHUNK, nbt);
            }
            return new ICubeIO.PartialData<>(null, nbt);
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public ICubeIO.PartialData<ICube> loadCubeNbt(Chunk column, int cubeY) throws IOException {
        CubePos pos = new CubePos(column.field_76635_g, cubeY, column.field_76647_h);
        this.lock.readLock().lock();
        try {
            ensureOpen();
            NBTTagCompound nbt = this.pendingCubes.get(pos);
            if (nbt == null) {
                nbt = this.storage.readCube(pos);
            }
            return new ICubeIO.PartialData<>(null, nbt);
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public void saveColumn(Chunk column) {
        this.lock.readLock().lock();
        try {
            ensureOpen();
            this.pendingColumns.put(column.func_76632_l(), IONbtWriter.write(column));
            column.func_177427_f(false);
            ThreadedFileIOBase.func_178779_a().func_75735_a(this);
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public void saveCube(Cube cube) {
        this.world.getLightingManager().processUpdates();
        this.lock.readLock().lock();
        try {
            ensureOpen();
            this.pendingCubes.put(cube.getCoords(), IONbtWriter.write(cube));
            cube.markSaved();
            ThreadedFileIOBase.func_178779_a().func_75735_a(this);
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public int getPendingColumnCount() {
        this.lock.readLock().lock();
        try {
            ensureOpen();
            return this.pendingColumns.size();
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public int getPendingCubeCount() {
        this.lock.readLock().lock();
        try {
            ensureOpen();
            return this.pendingCubes.size();
        } finally {
            this.lock.readLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO, java.io.Flushable
    public void flush() throws IOException {
        this.lock.writeLock().lock();
        try {
            ensureOpen();
            drainQueueBlocking();
            this.storage.flush();
        } catch (InterruptedException e) {
            CubicChunks.LOGGER.catching(e);
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO, java.lang.AutoCloseable
    public void close() throws IOException {
        AsyncWorldIOExecutor.shutdownNowBlocking();
        this.lock.writeLock().lock();
        try {
            ensureOpen();
            drainQueueBlocking();
            this.storage.close();
            this.open = false;
        } catch (InterruptedException e) {
            CubicChunks.LOGGER.catching(e);
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    protected void drainQueueBlocking() throws InterruptedException {
        while (true) {
            ThreadedFileIOBase.func_178779_a().func_75735_a(this);
            ThreadedFileIOBase.func_178779_a().func_75734_a();
            if (this.pendingColumns.isEmpty() && this.pendingCubes.isEmpty()) {
                return;
            }
        }
    }

    public boolean func_75814_c() {
        try {
            Object2ObjectOpenHashMap object2ObjectOpenHashMap = new Object2ObjectOpenHashMap(this.pendingColumns.size());
            Map<ChunkPos, NBTTagCompound> map = this.pendingColumns;
            object2ObjectOpenHashMap.getClass();
            map.forEach((v1, v2) -> {
                r1.put(v1, v2);
            });
            Object2ObjectOpenHashMap object2ObjectOpenHashMap2 = new Object2ObjectOpenHashMap(this.pendingCubes.size());
            Map<CubePos, NBTTagCompound> map2 = this.pendingCubes;
            object2ObjectOpenHashMap2.getClass();
            map2.forEach((v1, v2) -> {
                r1.put(v1, v2);
            });
            this.storage.writeBatch(new ICubicStorage.NBTBatch(Collections.unmodifiableMap(object2ObjectOpenHashMap), Collections.unmodifiableMap(object2ObjectOpenHashMap2)));
            Map<ChunkPos, NBTTagCompound> map3 = this.pendingColumns;
            map3.getClass();
            object2ObjectOpenHashMap.forEach((v1, v2) -> {
                r1.remove(v1, v2);
            });
            Map<CubePos, NBTTagCompound> map4 = this.pendingCubes;
            map4.getClass();
            object2ObjectOpenHashMap2.forEach((v1, v2) -> {
                r1.remove(v1, v2);
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return (this.pendingColumns.isEmpty() && this.pendingCubes.isEmpty()) ? false : true;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public void loadColumnAsyncPart(ICubeIO.PartialData<Chunk> info, int chunkX, int chunkZ) {
        if (info.getNbt() == null) {
            return;
        }
        Chunk chunk = IONbtReader.readColumn(this.world, chunkX, chunkZ, info.getNbt());
        info.setObject(chunk);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public void loadColumnSyncPart(ICubeIO.PartialData<Chunk> info) {
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public void loadCubeAsyncPart(ICubeIO.PartialData<ICube> info, Chunk column, int cubeY) {
        if (info.getNbt() == null) {
            return;
        }
        Cube cube = IONbtReader.readCubeAsyncPart(column, column.field_76635_g, cubeY, column.field_76647_h, info.getNbt());
        info.setObject(cube);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO
    public void loadCubeSyncPart(ICubeIO.PartialData<ICube> info) {
        IONbtReader.readCubeSyncPart((Cube) info.object, this.world, info.nbt);
    }
}
