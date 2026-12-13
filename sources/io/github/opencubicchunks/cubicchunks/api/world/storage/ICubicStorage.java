package io.github.opencubicchunks.cubicchunks.api.world.storage;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import java.io.Flushable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/storage/ICubicStorage.class */
@ParametersAreNonnullByDefault
public interface ICubicStorage extends Flushable, AutoCloseable {
    boolean columnExists(ChunkPos chunkPos) throws IOException;

    boolean cubeExists(CubePos cubePos) throws IOException;

    NBTTagCompound readColumn(ChunkPos chunkPos) throws IOException;

    NBTTagCompound readCube(CubePos cubePos) throws IOException;

    void writeColumn(ChunkPos chunkPos, NBTTagCompound nBTTagCompound) throws IOException;

    void writeCube(CubePos cubePos, NBTTagCompound nBTTagCompound) throws IOException;

    void forEachColumn(Consumer<ChunkPos> consumer) throws IOException;

    void forEachCube(Consumer<CubePos> consumer) throws IOException;

    @Override // java.io.Flushable
    void flush() throws IOException;

    @Override // java.lang.AutoCloseable
    void close() throws IOException;

    @Nonnull
    default PosBatch existsBatch(PosBatch positions) throws IOException {
        try {
            return new PosBatch((Set) positions.columns.parallelStream().filter(pos -> {
                try {
                    return columnExists(pos);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }).collect(Collectors.toSet()), (Set) positions.cubes.parallelStream().filter(pos2 -> {
                try {
                    return cubeExists(pos2);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }).collect(Collectors.toSet()));
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    @Nonnull
    default NBTBatch readBatch(PosBatch positions) throws IOException {
        try {
            return new NBTBatch((Map) positions.columns.parallelStream().collect(Collectors.toConcurrentMap(pos -> {
                return pos;
            }, pos2 -> {
                try {
                    return readColumn(pos2);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            })), (Map) positions.cubes.parallelStream().collect(Collectors.toConcurrentMap(pos3 -> {
                return pos3;
            }, pos4 -> {
                try {
                    return readCube(pos4);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            })));
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    default void writeBatch(NBTBatch batch) throws IOException {
        try {
            batch.columns.entrySet().parallelStream().forEach(entry -> {
                try {
                    writeColumn((ChunkPos) entry.getKey(), (NBTTagCompound) entry.getValue());
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
            batch.cubes.entrySet().parallelStream().forEach(entry2 -> {
                try {
                    writeCube((CubePos) entry2.getKey(), (NBTTagCompound) entry2.getValue());
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/storage/ICubicStorage$PosBatch.class */
    public static class PosBatch {
        public final Set<ChunkPos> columns;
        public final Set<CubePos> cubes;

        public PosBatch(Set<ChunkPos> columns, Set<CubePos> cubes) {
            this.columns = (Set) Objects.requireNonNull(columns, "columns");
            this.cubes = (Set) Objects.requireNonNull(cubes, "cubes");
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/storage/ICubicStorage$NBTBatch.class */
    public static class NBTBatch {
        public final Map<ChunkPos, NBTTagCompound> columns;
        public final Map<CubePos, NBTTagCompound> cubes;

        public NBTBatch(Map<ChunkPos, NBTTagCompound> columns, Map<CubePos, NBTTagCompound> cubes) {
            this.columns = (Map) Objects.requireNonNull(columns, "columns");
            this.cubes = (Map) Objects.requireNonNull(cubes, "cubes");
        }
    }
}
