package io.github.opencubicchunks.cubicchunks.core.server.chunkio;

import cubicchunks.regionlib.api.region.IRegionProvider;
import cubicchunks.regionlib.impl.EntryLocation2D;
import cubicchunks.regionlib.impl.EntryLocation3D;
import cubicchunks.regionlib.impl.SaveCubeColumns;
import cubicchunks.regionlib.impl.save.SaveSection2D;
import cubicchunks.regionlib.impl.save.SaveSection3D;
import cubicchunks.regionlib.lib.ExtRegion;
import cubicchunks.regionlib.lib.provider.SharedCachedRegionProvider;
import cubicchunks.regionlib.lib.provider.SimpleRegionProvider;
import cubicchunks.regionlib.util.Utils;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.region.ShadowPagingRegion;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.UnpooledByteBufAllocator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/RegionCubeStorage.class */
public class RegionCubeStorage implements ICubicStorage {
    private final Path path;
    private SaveCubeColumns save;

    private static SaveCubeColumns saveForPath(Path path) throws IOException {
        if (CubicChunksConfig.useShadowPagingIO) {
            Utils.createDirectories(path);
            Path part2d = path.resolve("region2d");
            Utils.createDirectories(part2d);
            Path part3d = path.resolve("region3d");
            Utils.createDirectories(part3d);
            SaveSection2D section2d = new SaveSection2D((IRegionProvider<EntryLocation2D>[]) new IRegionProvider[]{new SharedCachedRegionProvider(new SimpleRegionProvider(new EntryLocation2D.Provider(), part2d, (keyProv, r) -> {
                return ShadowPagingRegion.builder().setDirectory(part2d).setRegionKey(r).setKeyProvider(keyProv).setSectorSize(512).build();
            }, (dir, key) -> {
                return Files.exists(dir.resolve(key.getRegionKey().getName()), new LinkOption[0]);
            })), new SharedCachedRegionProvider(new SimpleRegionProvider(new EntryLocation2D.Provider(), part2d, (keyProvider, regionKey) -> {
                return new ExtRegion(part2d, Collections.emptyList(), keyProvider, regionKey);
            }, (dir2, key2) -> {
                return Files.exists(dir2.resolve(key2.getRegionKey().getName() + ".ext"), new LinkOption[0]);
            }))});
            SaveSection3D section3d = new SaveSection3D(new SharedCachedRegionProvider(new SimpleRegionProvider(new EntryLocation3D.Provider(), part3d, (keyProv2, r2) -> {
                return ShadowPagingRegion.builder().setDirectory(part3d).setRegionKey(r2).setKeyProvider(keyProv2).setSectorSize(512).build();
            }, (dir3, key3) -> {
                return Files.exists(dir3.resolve(key3.getRegionKey().getName()), new LinkOption[0]);
            })), new SharedCachedRegionProvider(new SimpleRegionProvider(new EntryLocation3D.Provider(), part3d, (keyProvider2, regionKey2) -> {
                return new ExtRegion(part3d, Collections.emptyList(), keyProvider2, regionKey2);
            }, (dir4, key4) -> {
                return Files.exists(dir4.resolve(key4.getRegionKey().getName() + ".ext"), new LinkOption[0]);
            })));
            return new SaveCubeColumns(section2d, section3d);
        }
        return SaveCubeColumns.create(path);
    }

    public RegionCubeStorage(Path path) throws IOException {
        this.path = (Path) Objects.requireNonNull(path, "path");
        this.save = saveForPath(path);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public boolean columnExists(ChunkPos pos) throws IOException {
        return this.save.getSaveSection2D().hasEntry(new EntryLocation2D(pos.field_77276_a, pos.field_77275_b));
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public boolean cubeExists(CubePos pos) throws IOException {
        return this.save.getSaveSection3D().hasEntry(new EntryLocation3D(pos.getX(), pos.getY(), pos.getZ()));
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public NBTTagCompound readColumn(ChunkPos pos) throws IOException {
        Optional<ByteBuffer> data = this.save.load(new EntryLocation2D(pos.field_77276_a, pos.field_77275_b), true);
        if (data.isPresent()) {
            return CompressedStreamTools.func_74796_a(new ByteArrayInputStream(data.get().array()));
        }
        return null;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public NBTTagCompound readCube(CubePos pos) throws IOException {
        Optional<ByteBuffer> data = this.save.load(new EntryLocation3D(pos.getX(), pos.getY(), pos.getZ()), true);
        if (data.isPresent()) {
            return CompressedStreamTools.func_74796_a(new ByteArrayInputStream(data.get().array()));
        }
        return null;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public void writeColumn(ChunkPos pos, NBTTagCompound nbt) throws IOException {
        ByteBuf compressedBuf = UnpooledByteBufAllocator.DEFAULT.ioBuffer();
        try {
            CompressedStreamTools.func_74799_a(nbt, new ByteBufOutputStream(compressedBuf));
            this.save.save2d(new EntryLocation2D(pos.field_77276_a, pos.field_77275_b), compressedBuf.nioBuffer());
        } finally {
            compressedBuf.release();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public void writeCube(CubePos pos, NBTTagCompound nbt) throws IOException {
        ByteBuf compressedBuf = UnpooledByteBufAllocator.DEFAULT.ioBuffer();
        try {
            CompressedStreamTools.func_74799_a(nbt, new ByteBufOutputStream(compressedBuf));
            this.save.save3d(new EntryLocation3D(pos.getX(), pos.getY(), pos.getZ()), compressedBuf.nioBuffer());
        } finally {
            compressedBuf.release();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public void writeBatch(ICubicStorage.NBTBatch batch) throws IOException {
        Map<EntryLocation2D, ByteBuf> compressedColumns = Collections.emptyMap();
        Map<EntryLocation3D, ByteBuf> compressedCubes = Collections.emptyMap();
        try {
            compressedColumns = compressNBTForBatchWrite(batch.columns, pos -> {
                return new EntryLocation2D(pos.field_77276_a, pos.field_77275_b);
            });
            Map<EntryLocation3D, ByteBuf> compressedCubes2 = compressNBTForBatchWrite(batch.cubes, pos2 -> {
                return new EntryLocation3D(pos2.getX(), pos2.getY(), pos2.getZ());
            });
            if (!compressedColumns.isEmpty()) {
                this.save.save2d((Map) compressedColumns.entrySet().stream().collect(Collectors.toMap((v0) -> {
                    return v0.getKey();
                }, entry -> {
                    return ((ByteBuf) entry.getValue()).nioBuffer();
                })));
            }
            if (!compressedCubes2.isEmpty()) {
                this.save.save3d((Map) compressedCubes2.entrySet().stream().collect(Collectors.toMap((v0) -> {
                    return v0.getKey();
                }, entry2 -> {
                    return ((ByteBuf) entry2.getValue()).nioBuffer();
                })));
            }
            CubicChunks.LOGGER.debug("Saved batch: {} columns and {} cubes", Integer.valueOf(batch.columns.size()), Integer.valueOf(batch.cubes.size()));
            compressedColumns.values().forEach((v0) -> {
                v0.release();
            });
        } finally {
            compressedColumns.values().forEach((v0) -> {
                v0.release();
            });
            compressedCubes.values().forEach((v0) -> {
                v0.release();
            });
        }
    }

    private <KI, KO> Map<KO, ByteBuf> compressNBTForBatchWrite(Map<KI, NBTTagCompound> nbt, Function<KI, KO> keyMappingFunction) throws IOException {
        if (nbt.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            return (Map) nbt.entrySet().parallelStream().collect(Collectors.toMap(entry -> {
                return keyMappingFunction.apply(entry.getKey());
            }, entry2 -> {
                ByteBuf compressedBuf = UnpooledByteBufAllocator.DEFAULT.ioBuffer();
                try {
                    try {
                        CompressedStreamTools.func_74799_a((NBTTagCompound) entry2.getValue(), new ByteBufOutputStream(compressedBuf));
                        ByteBuf byteBufRetain = compressedBuf.retain();
                        compressedBuf.release();
                        return byteBufRetain;
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                } catch (Throwable th) {
                    compressedBuf.release();
                    throw th;
                }
            }));
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public void forEachColumn(Consumer<ChunkPos> callback) throws IOException {
        this.save.getSaveSection2D().forAllKeys(pos -> {
            callback.accept(new ChunkPos(pos.getEntryX(), pos.getEntryZ()));
        });
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage
    public void forEachCube(Consumer<CubePos> callback) throws IOException {
        this.save.getSaveSection3D().forAllKeys(pos -> {
            callback.accept(new CubePos(pos.getEntryX(), pos.getEntryY(), pos.getEntryZ()));
        });
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage, java.io.Flushable
    public void flush() throws IOException {
        this.save.flush();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage, java.lang.AutoCloseable
    public void close() throws IOException {
        this.save.close();
        this.save = null;
    }
}
