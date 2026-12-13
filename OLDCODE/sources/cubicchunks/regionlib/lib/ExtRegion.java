package cubicchunks.regionlib.lib;

import cubicchunks.regionlib.UnsupportedDataException;
import cubicchunks.regionlib.api.region.IRegion;
import cubicchunks.regionlib.api.region.header.IHeaderDataEntry;
import cubicchunks.regionlib.api.region.header.IHeaderDataEntryProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.api.region.key.IKeyProvider;
import cubicchunks.regionlib.api.region.key.RegionKey;
import cubicchunks.regionlib.util.CheckedConsumer;
import cubicchunks.regionlib.util.Utils;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Optional;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/ExtRegion.class */
public class ExtRegion<K extends IKey<K>> implements IRegion<K> {
    private final Path directory;
    private final List<IHeaderDataEntryProvider<?, K>> headerData;
    private final IKeyProvider<K> keyProvider;
    private final RegionKey regionKey;
    private final int totalHeaderSize;
    private final BitSet exists;
    private boolean initialized;

    /* JADX WARN: Bottom block not found for handler: all -> 0x00e6 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public ExtRegion(java.nio.file.Path r7, java.util.List<cubicchunks.regionlib.api.region.header.IHeaderDataEntryProvider<?, K>> r8, cubicchunks.regionlib.api.region.key.IKeyProvider<K> r9, cubicchunks.regionlib.api.region.key.RegionKey r10) throws java.io.IOException {
        /*
            Method dump skipped, instruction units count: 275
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: cubicchunks.regionlib.lib.ExtRegion.<init>(java.nio.file.Path, java.util.List, cubicchunks.regionlib.api.region.key.IKeyProvider, cubicchunks.regionlib.api.region.key.RegionKey):void");
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public void writeValue(K key, ByteBuffer value) throws IOException {
        if (value == null && (!this.initialized || this.exists.isEmpty() || !this.exists.get(key.getId()))) {
            return;
        }
        if (!this.initialized) {
            Utils.createDirectories(this.directory);
            this.initialized = true;
        }
        String fileName = String.valueOf(key.getId());
        Path file = this.directory.resolve(fileName);
        if (!Files.exists(file, new LinkOption[0])) {
            if (value == null) {
                this.exists.clear(key.getId());
                return;
            }
        } else if (value == null) {
            Files.delete(file);
            this.exists.clear(key.getId());
            return;
        }
        Path tmpFile = this.directory.resolve(fileName + ".tmp");
        List<ByteBuffer> buffers = new ArrayList<>(this.headerData.size() + 1);
        for (IHeaderDataEntryProvider<?, K> h : this.headerData) {
            IHeaderDataEntry entry = (IHeaderDataEntry) h.apply(key);
            ByteBuffer buf = ByteBuffer.allocate(h.getEntryByteCount());
            entry.write(buf);
            buf.flip();
            buffers.add(buf);
        }
        buffers.add(value);
        GatheringByteChannel channel = FileChannel.open(tmpFile, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.DSYNC);
        Throwable th = null;
        try {
            Utils.writeFully(channel, (ByteBuffer[]) buffers.toArray(new ByteBuffer[0]));
            if (channel != null) {
                if (0 != 0) {
                    try {
                        channel.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                } else {
                    channel.close();
                }
            }
            Files.move(tmpFile, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            this.exists.set(key.getId());
        } catch (Throwable th3) {
            if (channel != null) {
                if (0 != 0) {
                    try {
                        channel.close();
                    } catch (Throwable th4) {
                        th.addSuppressed(th4);
                    }
                } else {
                    channel.close();
                }
            }
            throw th3;
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public void writeSpecial(K key, Object marker) throws IOException {
        throw new UnsupportedOperationException("ExtRegion doesn't support special values");
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public Optional<ByteBuffer> readValue(K key) throws IOException {
        if (!this.initialized || !this.exists.get(key.getId())) {
            return Optional.empty();
        }
        Path file = this.directory.resolve(String.valueOf(key.getId()));
        if (!Files.exists(file, new LinkOption[0])) {
            this.exists.set(key.getId(), false);
            return Optional.empty();
        }
        SeekableByteChannel channel = Files.newByteChannel(file, new OpenOption[0]);
        Throwable th = null;
        try {
            long size = channel.size();
            if (size > 2147483647L) {
                throw new UnsupportedDataException("Size " + size + " is too big");
            }
            ByteBuffer buf = ByteBuffer.wrap(new byte[(int) (size - ((long) this.totalHeaderSize))]);
            Utils.readFully(channel.position(this.totalHeaderSize), buf);
            buf.rewind();
            Optional<ByteBuffer> optionalOf = Optional.of(buf);
            if (channel != null) {
                if (0 != 0) {
                    try {
                        channel.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                } else {
                    channel.close();
                }
            }
            return optionalOf;
        } catch (Throwable th3) {
            if (channel != null) {
                if (0 != 0) {
                    try {
                        channel.close();
                    } catch (Throwable th4) {
                        th.addSuppressed(th4);
                    }
                } else {
                    channel.close();
                }
            }
            throw th3;
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public boolean hasValue(K key) {
        return this.exists.get(key.getId());
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public void forEachKey(CheckedConsumer<? super K, IOException> cons) throws IOException {
        try {
            this.exists.stream().mapToObj(i -> {
                return this.keyProvider.fromRegionAndId(this.regionKey, i);
            }).forEach(x -> {
                try {
                    cons.accept(x);
                } catch (IOException ex) {
                    throw new UncheckedIOException(ex);
                }
            });
        } catch (UncheckedIOException ex) {
            throw ex.getCause();
        }
    }

    @Override // java.io.Flushable
    public void flush() throws IOException {
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
    }
}
