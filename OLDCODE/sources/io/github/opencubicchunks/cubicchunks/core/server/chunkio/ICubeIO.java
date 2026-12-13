package io.github.opencubicchunks.cubicchunks.core.server.chunkio;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.worldgen.CubeGeneratorsRegistry;
import io.github.opencubicchunks.cubicchunks.api.worldgen.LoadingData;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.io.Flushable;
import java.io.IOException;
import java.util.Collection;
import java.util.function.BiConsumer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.IThreadedFileIO;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/ICubeIO.class */
public interface ICubeIO extends Flushable, AutoCloseable, IThreadedFileIO {
    @Override // java.io.Flushable
    void flush() throws IOException;

    void close() throws IOException;

    PartialData<Chunk> loadColumnNbt(int i, int i2) throws IOException;

    void loadColumnAsyncPart(PartialData<Chunk> partialData, int i, int i2);

    void loadColumnSyncPart(PartialData<Chunk> partialData);

    PartialData<ICube> loadCubeNbt(Chunk chunk, int i) throws IOException;

    void loadCubeAsyncPart(PartialData<ICube> partialData, Chunk chunk, int i);

    void loadCubeSyncPart(PartialData<ICube> partialData);

    void saveColumn(Chunk chunk);

    void saveCube(Cube cube);

    boolean cubeExists(int i, int i2, int i3);

    boolean columnExists(int i, int i2);

    int getPendingColumnCount();

    int getPendingCubeCount();

    default PartialData<Chunk> loadColumnAsyncPart(World world, int chunkX, int chunkZ) throws IOException {
        PartialData<Chunk> data = loadColumnNbt(chunkX, chunkZ);
        Collection<BiConsumer<? super World, ? super LoadingData<ChunkPos>>> asyncCallbacks = CubeGeneratorsRegistry.getColumnAsyncLoadingCallbacks();
        if (!asyncCallbacks.isEmpty()) {
            ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
            LoadingData<ChunkPos> chunkLoadingData = new LoadingData<>(chunkPos, data.getNbt());
            asyncCallbacks.forEach(cons -> {
                cons.accept(world, chunkLoadingData);
            });
            data.setNbt(chunkLoadingData.getNbt());
        }
        loadColumnAsyncPart(data, chunkX, chunkZ);
        return data;
    }

    default PartialData<ICube> loadCubeAsyncPart(Chunk column, int cubeY) throws IOException {
        PartialData<ICube> data = loadCubeNbt(column, cubeY);
        Collection<BiConsumer<? super World, ? super LoadingData<CubePos>>> asyncCallbacks = CubeGeneratorsRegistry.getCubeAsyncLoadingCallbacks();
        if (!asyncCallbacks.isEmpty()) {
            CubePos cubePos = new CubePos(column.field_76635_g, cubeY, column.field_76647_h);
            LoadingData<CubePos> chunkLoadingData = new LoadingData<>(cubePos, data.getNbt());
            asyncCallbacks.forEach(cons -> {
                cons.accept(column.func_177412_p(), chunkLoadingData);
            });
            data.setNbt(chunkLoadingData.getNbt());
        }
        loadCubeAsyncPart(data, column, cubeY);
        return data;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/ICubeIO$PartialData.class */
    public static class PartialData<T> {
        NBTTagCompound nbt;
        T object;

        public PartialData(T object, NBTTagCompound nbt) {
            this.object = object;
            this.nbt = nbt;
        }

        public T getObject() {
            return this.object;
        }

        public void setObject(T obj) {
            this.object = obj;
        }

        public NBTTagCompound getNbt() {
            return this.nbt;
        }

        public void setNbt(NBTTagCompound nbt) {
            this.nbt = nbt;
        }
    }
}
