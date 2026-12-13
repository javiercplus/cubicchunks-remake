package io.github.opencubicchunks.cubicchunks.core.server.chunkio.region;

import cubicchunks.regionlib.MultiUnsupportedDataException;
import cubicchunks.regionlib.UnsupportedDataException;
import cubicchunks.regionlib.api.region.IRegion;
import cubicchunks.regionlib.api.region.header.IHeaderDataEntry;
import cubicchunks.regionlib.api.region.header.IHeaderDataEntryProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.api.region.key.IKeyProvider;
import cubicchunks.regionlib.api.region.key.RegionKey;
import cubicchunks.regionlib.lib.RegionEntryLocation;
import cubicchunks.regionlib.lib.header.IKeyIdToSectorMap;
import cubicchunks.regionlib.lib.header.IntPackedSectorMap;
import cubicchunks.regionlib.util.CheckedConsumer;
import cubicchunks.regionlib.util.CorruptedDataException;
import cubicchunks.regionlib.util.Utils;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;
import net.minecraft.util.Tuple;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/region/ShadowPagingRegion.class */
public class ShadowPagingRegion<K extends IKey<K>> implements IRegion<K> {
    private static final int ZERO_BYTEBUFFER_CAPACITY = 4096;
    private static final ByteBuffer ZERO_BYTEBUFFER;
    private final FileChannel file;
    private final IHeaderDataEntryProvider<?, K> headerEntryProvider;
    private final RegionKey regionKey;
    private final IKeyProvider<K> keyProvider;
    private final int sectorSize;
    private final SectorTracker<K> sectorTracker;
    private final ReadWriteLock dataLock;
    private final ReadWriteLock reserveSectorsLock;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !ShadowPagingRegion.class.desiredAssertionStatus();
        ZERO_BYTEBUFFER = ByteBuffer.allocateDirect(4096).asReadOnlyBuffer();
    }

    private static ByteBuffer[] zeroes(int length) {
        ByteBuffer[] arr = new ByteBuffer[Math.floorDiv(length - 1, 4096) + 1];
        for (int i = 0; i < arr.length; i++) {
            int remaining = length - (i * 4096);
            arr[i] = (ByteBuffer) ZERO_BYTEBUFFER.duplicate().clear().limit(Math.min(remaining, 4096));
        }
        return arr;
    }

    private static void zeroes(int length, List<ByteBuffer> target) {
        int count = Math.floorDiv(length - 1, 4096) + 1;
        for (int i = 0; i < count; i++) {
            int remaining = length - (i * 4096);
            target.add((ByteBuffer) ZERO_BYTEBUFFER.duplicate().clear().limit(Math.min(remaining, 4096)));
        }
    }

    private ShadowPagingRegion(FileChannel file, SectorTracker<K> sectorTracker, IHeaderDataEntryProvider<?, K> headerEntryProvider, RegionKey regionKey, IKeyProvider<K> keyProvider, int sectorSize) {
        this.dataLock = new ReentrantReadWriteLock();
        this.reserveSectorsLock = new ReentrantReadWriteLock();
        this.file = file;
        this.headerEntryProvider = headerEntryProvider;
        this.regionKey = regionKey;
        this.keyProvider = keyProvider;
        this.sectorSize = sectorSize;
        this.sectorTracker = sectorTracker;
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public void writeValue(K key, ByteBuffer value) throws IOException {
        CubicChunks.LOGGER.warn("Using slow non-batch write at {} in {}", key, this.regionKey.getName());
        writeValues(Collections.singletonMap(key, value));
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public void writeValues(Map<K, ByteBuffer> entries) throws IOException {
        if (entries.isEmpty()) {
            return;
        }
        List<UnsupportedDataException.WithKey> exceptions = new ArrayList<>();
        Map<K, Optional<RegionEntryLocation>> pendingHeaderUpdates = new HashMap<>(entries.size());
        Map<K, RegionEntryLocation> entryLocationsToUse = new HashMap<>(entries.size());
        Lock sectorLock = this.reserveSectorsLock.writeLock();
        Lock mainLock = this.dataLock.writeLock();
        sectorLock.lock();
        mainLock.lock();
        try {
            reserveHeaderEntriesPass(entries, exceptions, pendingHeaderUpdates, entryLocationsToUse);
            sectorLock.unlock();
            try {
                boolean shouldFlush = writeDataPass(entries, exceptions, entryLocationsToUse);
                if (shouldFlush) {
                    this.file.force(true);
                }
                doPendingHeaderUpdatesPass(pendingHeaderUpdates);
                if (!exceptions.isEmpty()) {
                    throw new MultiUnsupportedDataException(exceptions);
                }
                mainLock.unlock();
            } catch (Throwable th) {
                mainLock.unlock();
                throw th;
            }
        } catch (Throwable th2) {
            sectorLock.unlock();
            throw th2;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void reserveHeaderEntriesPass(Map<K, ByteBuffer> entries, List<UnsupportedDataException.WithKey> exceptions, Map<K, Optional<RegionEntryLocation>> pendingHeaderUpdates, Map<K, RegionEntryLocation> map) throws IOException {
        Optional<RegionEntryLocation> prevLocation;
        for (Map.Entry<K, ByteBuffer> entry : entries.entrySet()) {
            K key = entry.getKey();
            ByteBuffer value = entry.getValue();
            if (value == null) {
                prevLocation = null;
            } else {
                int size = value.remaining();
                int sizeWithSizeInfo = size + 4;
                int numSectors = getSectorNumber(sizeWithSizeInfo);
                Tuple<RegionEntryLocation, RegionEntryLocation> headerUpdate = this.sectorTracker.reserveForKey(key, numSectors);
                prevLocation = Optional.ofNullable(headerUpdate.func_76341_a());
                map.put(key, headerUpdate.func_76340_b());
            }
            try {
                pendingHeaderUpdates.put(key, prevLocation);
            } catch (UnsupportedDataException e) {
                exceptions.add(new UnsupportedDataException.WithKey(e, key));
            }
        }
    }

    private boolean writeDataPass(Map<K, ByteBuffer> entries, List<UnsupportedDataException.WithKey> exceptions, Map<K, RegionEntryLocation> entryLocationsToUse) throws IOException {
        boolean shouldFlush = false;
        List<ByteBuffer> tempBuffers = new ArrayList<>();
        ByteBuffer lengthPrefixBuffer = ByteBuffer.allocate(4);
        for (Map.Entry<K, ByteBuffer> entry : entries.entrySet()) {
            K key = entry.getKey();
            ByteBuffer value = entry.getValue();
            if (value != null) {
                try {
                    int size = value.remaining();
                    int bytesOffset = entryLocationsToUse.get(key).getOffset() * this.sectorSize;
                    tempBuffers.clear();
                    tempBuffers.add(((ByteBuffer) lengthPrefixBuffer.clear()).putInt(0, size));
                    tempBuffers.add(value);
                    if ((lengthPrefixBuffer.capacity() + value.remaining()) % this.sectorSize != 0) {
                        zeroes(this.sectorSize - ((lengthPrefixBuffer.capacity() + value.remaining()) % this.sectorSize), tempBuffers);
                    }
                    if (!$assertionsDisabled && tempBuffers.stream().mapToInt((v0) -> {
                        return v0.remaining();
                    }).sum() != entryLocationsToUse.get(key).getSize() * this.sectorSize) {
                        throw new AssertionError();
                    }
                    Utils.writeFully(this.file.position(bytesOffset), (ByteBuffer[]) tempBuffers.toArray(new ByteBuffer[0]));
                    shouldFlush = true;
                } catch (UnsupportedDataException e) {
                    exceptions.add(new UnsupportedDataException.WithKey(e, key));
                }
            }
        }
        return shouldFlush;
    }

    private void doPendingHeaderUpdatesPass(Map<K, Optional<RegionEntryLocation>> pendingHeaderUpdates) throws IOException {
        if (!pendingHeaderUpdates.isEmpty()) {
            for (Map.Entry<K, Optional<RegionEntryLocation>> entry : pendingHeaderUpdates.entrySet()) {
                K key = entry.getKey();
                Optional<RegionEntryLocation> prevLocation = entry.getValue();
                if (prevLocation == null) {
                    this.sectorTracker.removeKey(key);
                } else {
                    this.sectorTracker.updateUsedSectorsFor(prevLocation.orElse(null), null);
                }
                updateHeaders(key);
            }
            this.file.force(true);
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public void writeSpecial(K key, Object marker) throws IOException {
        Lock sectorLock = this.reserveSectorsLock.writeLock();
        Lock mainLock = this.dataLock.writeLock();
        sectorLock.lock();
        mainLock.lock();
        try {
            this.sectorTracker.setSpecial(key, marker);
            updateHeaders(key);
            this.file.force(false);
        } finally {
            mainLock.unlock();
            sectorLock.unlock();
        }
    }

    private void updateHeaders(K key) throws IOException {
        int entryByteCount = this.headerEntryProvider.getEntryByteCount();
        ByteBuffer buf = ByteBuffer.allocate(entryByteCount);
        ((IHeaderDataEntry) this.headerEntryProvider.apply(key)).write(buf);
        buf.flip();
        Utils.writeFully(this.file.position(((long) key.getId()) * ((long) entryByteCount)), buf);
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public Optional<ByteBuffer> readValue(K key) throws IOException {
        Lock sectorLock = this.reserveSectorsLock.readLock();
        Lock mainLock = this.dataLock.readLock();
        try {
            try {
                sectorLock.lock();
                Function<K, ByteBuffer> specialValue = this.sectorTracker.trySpecialValue(key).orElse(null);
                if (specialValue != null) {
                    Optional<ByteBuffer> optionalOf = Optional.of(specialValue.apply(key));
                    sectorLock.unlock();
                    if (0 != 0) {
                        mainLock.unlock();
                    }
                    return optionalOf;
                }
                Optional<RegionEntryLocation> entryLocation = this.sectorTracker.getEntryLocation(key);
                if (!entryLocation.isPresent()) {
                    Optional<ByteBuffer> optionalEmpty = Optional.empty();
                    sectorLock.unlock();
                    if (0 != 0) {
                        mainLock.unlock();
                    }
                    return optionalEmpty;
                }
                mainLock.lock();
                Optional<ByteBuffer> optionalDoReadKey = doReadKey(key);
                sectorLock.unlock();
                if (1 != 0) {
                    mainLock.unlock();
                }
                return optionalDoReadKey;
            } catch (UncheckedIOException e) {
                throw e.getCause();
            }
        } catch (Throwable th) {
            sectorLock.unlock();
            if (0 != 0) {
                mainLock.unlock();
            }
            throw th;
        }
    }

    private Optional<ByteBuffer> doReadKey(K key) {
        try {
            Optional<RegionEntryLocation> entryLocation = this.sectorTracker.getEntryLocation(key);
            if (!entryLocation.isPresent()) {
                return Optional.empty();
            }
            RegionEntryLocation loc = entryLocation.get();
            int sectorOffset = loc.getOffset();
            int sectorCount = loc.getSize();
            ByteBuffer buf = ByteBuffer.allocate(4);
            long position = ((long) sectorOffset) * ((long) this.sectorSize);
            readFully(this.file, buf, position);
            int dataLength = buf.getInt(0);
            if (dataLength > sectorCount * this.sectorSize) {
                throw new CorruptedDataException("Expected data size max " + (sectorCount * this.sectorSize) + " but found " + dataLength);
            }
            ByteBuffer bytes = ByteBuffer.allocate(dataLength);
            readFully(this.file, bytes, position + 4);
            bytes.flip();
            return Optional.of(bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public boolean hasValue(K key) {
        this.reserveSectorsLock.readLock().lock();
        try {
            return this.sectorTracker.trySpecialValue(key).isPresent() || this.sectorTracker.getEntryLocation(key).isPresent();
        } finally {
            this.reserveSectorsLock.readLock().unlock();
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegion
    public void forEachKey(CheckedConsumer<? super K, IOException> cons) throws IOException {
        this.reserveSectorsLock.writeLock().lock();
        this.dataLock.writeLock().lock();
        try {
            int keyCount = this.keyProvider.getKeyCount(this.regionKey);
            for (int id = 0; id < keyCount; id++) {
                int idFinal = id;
                IKey iKey = (IKey) this.sectorTracker.getEntryLocation(id).map(loc -> {
                    return this.keyProvider.fromRegionAndId(this.regionKey, idFinal);
                }).orElse(null);
                if (iKey != null) {
                    cons.accept(iKey);
                }
            }
        } finally {
            this.dataLock.writeLock().unlock();
            this.reserveSectorsLock.writeLock().unlock();
        }
    }

    private int getSectorNumber(int bytes) {
        return ceilDiv(bytes, this.sectorSize);
    }

    @Override // java.io.Flushable
    public void flush() throws IOException {
        this.reserveSectorsLock.writeLock().lock();
        this.dataLock.writeLock().lock();
        try {
            boolean fileLengthChanged = false | ensureSectorSizeAligned();
            this.file.force(fileLengthChanged | erasePendingSectors());
        } finally {
            this.dataLock.writeLock().unlock();
            this.reserveSectorsLock.writeLock().unlock();
        }
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        this.reserveSectorsLock.writeLock().lock();
        this.dataLock.writeLock().lock();
        try {
            FileChannel file = this.file;
            Throwable th = null;
            try {
                ensureSectorSizeAligned();
                erasePendingSectors();
                if (file != null) {
                    if (0 != 0) {
                        try {
                            file.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    } else {
                        file.close();
                    }
                }
                this.dataLock.writeLock().unlock();
                this.reserveSectorsLock.writeLock().unlock();
            } catch (Throwable th3) {
                if (file != null) {
                    if (0 != 0) {
                        try {
                            file.close();
                        } catch (Throwable th4) {
                            th.addSuppressed(th4);
                        }
                    } else {
                        file.close();
                    }
                }
                throw th3;
            }
        } catch (Throwable th5) {
            this.dataLock.writeLock().unlock();
            this.reserveSectorsLock.writeLock().unlock();
            throw th5;
        }
    }

    private boolean ensureSectorSizeAligned() throws IOException {
        long fileSize = this.file.size();
        if (fileSize % ((long) this.sectorSize) != 0) {
            this.file.position(fileSize);
            int extra = (int) (((long) this.sectorSize) - (fileSize % ((long) this.sectorSize)));
            Utils.writeFully(this.file, zeroes(extra));
            if ($assertionsDisabled || this.file.size() % ((long) this.sectorSize) == 0) {
                return true;
            }
            throw new AssertionError();
        }
        return false;
    }

    private boolean erasePendingSectors() throws IOException {
        for (RegionEntryLocation range : this.sectorTracker.getAllSectorsPendingErasure()) {
            this.file.position(((long) range.getOffset()) * ((long) this.sectorSize));
            Utils.writeFully(this.file, zeroes(Math.multiplyExact(range.getSize(), this.sectorSize)));
            this.sectorTracker.markSectorsErased(range);
        }
        long expectedFileSize = ((long) this.sectorTracker.getSectorsLength()) * ((long) this.sectorSize);
        long actualFileSize = this.file.size();
        if (!$assertionsDisabled && expectedFileSize > actualFileSize) {
            throw new AssertionError("region file is too short???");
        }
        if (actualFileSize > expectedFileSize) {
            this.file.truncate(expectedFileSize);
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int ceilDiv(int x, int y) {
        return -Math.floorDiv(-x, y);
    }

    public static <L extends IKey<L>> Builder<L> builder() {
        return new Builder<>();
    }

    public static void readFully(FileChannel src, ByteBuffer data, long position) throws IOException {
        while (data.hasRemaining()) {
            src.read(data, position);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/region/ShadowPagingRegion$Builder.class */
    public static class Builder<K extends IKey<K>> {
        private Path directory;
        private int sectorSize = 512;
        private RegionKey regionKey;
        private IKeyProvider<K> keyProvider;

        public Builder<K> setDirectory(Path path) {
            this.directory = path;
            return this;
        }

        public Builder<K> setRegionKey(RegionKey key) {
            this.regionKey = key;
            return this;
        }

        public Builder<K> setKeyProvider(IKeyProvider<K> keyProvider) {
            this.keyProvider = keyProvider;
            return this;
        }

        public Builder<K> setSectorSize(int sectorSize) {
            this.sectorSize = sectorSize;
            return this;
        }

        public ShadowPagingRegion<K> build() throws IOException {
            FileChannel file = FileChannel.open(this.directory.resolve(this.regionKey.getName()), StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
            int entryMapSectors = ShadowPagingRegion.ceilDiv(this.keyProvider.getKeyCount(this.regionKey) * 4, this.sectorSize);
            IntPackedSectorMap<K> sectorMap = IntPackedSectorMap.readOrCreate(file, this.keyProvider.getKeyCount(this.regionKey), new ArrayList());
            SectorTracker<K> regionSectorTracker = SectorTracker.fromFile(file, sectorMap, entryMapSectors, this.sectorSize);
            return new ShadowPagingRegion<>(file, regionSectorTracker, sectorMap.headerEntryProvider(), this.regionKey, this.keyProvider, this.sectorSize);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/region/ShadowPagingRegion$SectorTracker.class */
    private static class SectorTracker<K extends IKey<K>> {
        private final BitSet usedSectors;
        private final IKeyIdToSectorMap<?, ?, K> sectorMap;
        private final BitSet sectorsPendingErasure = new BitSet();
        static final /* synthetic */ boolean $assertionsDisabled;

        static {
            $assertionsDisabled = !ShadowPagingRegion.class.desiredAssertionStatus();
        }

        private SectorTracker(BitSet usedSectors, IKeyIdToSectorMap<?, ?, K> sectorMap) {
            this.usedSectors = usedSectors;
            this.sectorMap = sectorMap;
        }

        public Optional<RegionEntryLocation> getEntryLocation(int id) {
            return this.sectorMap.getEntryLocation(id);
        }

        public Optional<RegionEntryLocation> getEntryLocation(K key) {
            return this.sectorMap.getEntryLocation(key);
        }

        public void setSpecial(K key, Object obj) throws IOException {
            removeKey(key);
            this.sectorMap.setSpecial(key, obj);
        }

        public Optional<Function<K, ByteBuffer>> trySpecialValue(K key) {
            return this.sectorMap.trySpecialValue(key);
        }

        public void removeKey(K key) throws IOException {
            Optional<RegionEntryLocation> existing = this.sectorMap.getEntryLocation(key);
            RegionEntryLocation loc = new RegionEntryLocation(0, 0);
            this.sectorMap.setOffsetAndSize(key, loc);
            updateUsedSectorsFor(existing.orElse(null), loc);
        }

        public Tuple<RegionEntryLocation, RegionEntryLocation> reserveForKey(K key, int requestedSize) throws IOException {
            Optional<RegionEntryLocation> existing = this.sectorMap.getEntryLocation(key);
            RegionEntryLocation found = findFree(requestedSize);
            this.sectorMap.setOffsetAndSize(key, found);
            updateUsedSectorsFor(null, found);
            return new Tuple<>(existing.orElse(null), found);
        }

        private RegionEntryLocation findFree(int requestedSize) {
            int nextClear;
            int runSize;
            int next = 0;
            do {
                nextClear = this.usedSectors.nextClearBit(next);
                int nextUsed = this.usedSectors.nextSetBit(nextClear);
                next = nextUsed;
                runSize = nextUsed < 0 ? Integer.MAX_VALUE : nextUsed - nextClear;
            } while (runSize < requestedSize);
            return new RegionEntryLocation(nextClear, requestedSize);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateUsedSectorsFor(RegionEntryLocation oldSectorLocation, RegionEntryLocation newSectorLocation) {
            if (oldSectorLocation != null) {
                int oldOffset = oldSectorLocation.getOffset();
                this.usedSectors.set(oldOffset, oldOffset + oldSectorLocation.getSize(), false);
                this.sectorsPendingErasure.set(oldOffset, oldOffset + oldSectorLocation.getSize(), true);
            }
            if (newSectorLocation != null) {
                int newOffset = newSectorLocation.getOffset();
                this.usedSectors.set(newOffset, newOffset + newSectorLocation.getSize(), true);
                this.sectorsPendingErasure.set(newOffset, newOffset + newSectorLocation.getSize(), false);
            }
        }

        public List<RegionEntryLocation> getAllSectorsPendingErasure() {
            List<RegionEntryLocation> out = new ArrayList<>();
            int next = 0;
            while (true) {
                int next2 = this.sectorsPendingErasure.nextSetBit(next);
                if (next2 >= 0) {
                    int rangeEnd = this.sectorsPendingErasure.nextClearBit(next2);
                    out.add(new RegionEntryLocation(next2, rangeEnd - next2));
                    next = rangeEnd;
                } else {
                    return out;
                }
            }
        }

        public void markSectorsErased(RegionEntryLocation range) {
            if (!$assertionsDisabled && (!this.sectorsPendingErasure.get(range.getOffset()) || this.sectorsPendingErasure.nextClearBit(range.getOffset()) != range.getSize() + range.getOffset())) {
                throw new AssertionError("the given range isn't pending erasure");
            }
            this.sectorsPendingErasure.clear(range.getOffset(), range.getOffset() + range.getSize());
        }

        public int getSectorsLength() {
            return this.usedSectors.length();
        }

        private boolean isSectorFree(int sector) {
            return !this.usedSectors.get(sector);
        }

        public static <L extends IKey<L>> SectorTracker<L> fromFile(SeekableByteChannel file, IKeyIdToSectorMap<?, ?, L> sectorMap, int reservedSectors, int sectorSize) throws IOException {
            BitSet usedSectors = new BitSet(Math.max((int) (file.size() / ((long) sectorSize)), reservedSectors));
            for (int i = 0; i < reservedSectors; i++) {
                usedSectors.set(i, true);
            }
            for (RegionEntryLocation loc : sectorMap) {
                if (!sectorMap.isSpecial(loc)) {
                    int offset = loc.getOffset();
                    int size = loc.getSize();
                    for (int i2 = 0; i2 < size; i2++) {
                        usedSectors.set(offset + i2);
                    }
                }
            }
            return new SectorTracker<>(usedSectors, sectorMap);
        }
    }
}
