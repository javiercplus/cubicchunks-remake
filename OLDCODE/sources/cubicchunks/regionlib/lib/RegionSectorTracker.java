package cubicchunks.regionlib.lib;

import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.lib.header.IKeyIdToSectorMap;
import java.io.IOException;
import java.nio.channels.SeekableByteChannel;
import java.util.BitSet;
import java.util.Optional;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/RegionSectorTracker.class */
public class RegionSectorTracker<K extends IKey<K>> {
    private final BitSet usedSectors;
    private IKeyIdToSectorMap<?, ?, K> sectorMap;

    public RegionSectorTracker(BitSet usedSectors, IKeyIdToSectorMap<?, ?, K> sectorMap) {
        this.usedSectors = usedSectors;
        this.sectorMap = sectorMap;
    }

    public void removeKey(K key) throws IOException {
        Optional<RegionEntryLocation> existing = this.sectorMap.getEntryLocation(key);
        RegionEntryLocation loc = new RegionEntryLocation(0, 0);
        this.sectorMap.setOffsetAndSize(key, loc);
        updateUsedSectorsFor(existing.orElse(null), loc);
    }

    public RegionEntryLocation reserveForKey(K key, int requestedSize) throws IOException {
        Optional<RegionEntryLocation> existing = this.sectorMap.getEntryLocation(key);
        RegionEntryLocation found = findSectorFor(existing.orElse(null), requestedSize);
        this.sectorMap.setOffsetAndSize(key, found);
        updateUsedSectorsFor(existing.orElse(null), found);
        return found;
    }

    private RegionEntryLocation findSectorFor(RegionEntryLocation oldSector, int requestedSize) {
        int oldSectorSize = oldSector == null ? 0 : oldSector.getSize();
        if (requestedSize <= oldSectorSize) {
            return oldSector.withSize(requestedSize);
        }
        int oldSectorOffset = oldSector == null ? 0 : oldSector.getOffset();
        boolean isEnough = true;
        for (int i = oldSectorOffset + oldSectorSize; i < oldSectorOffset + requestedSize; i++) {
            if (!isSectorFree(i)) {
                isEnough = false;
                break;
            }
        }
        if (isEnough) {
            return oldSector.withSize(requestedSize);
        }
        return findNextFree(requestedSize);
    }

    private RegionEntryLocation findNextFree(int requestedSize) {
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

    private void updateUsedSectorsFor(RegionEntryLocation oldSectorLocation, RegionEntryLocation newSectorLocation) {
        if (oldSectorLocation != null) {
            int oldOffset = oldSectorLocation.getOffset();
            int oldSize = oldSectorLocation.getSize();
            for (int i = 0; i < oldSize; i++) {
                this.usedSectors.set(oldOffset + i, false);
            }
        }
        if (newSectorLocation != null) {
            int newOffset = newSectorLocation.getOffset();
            int newSize = newSectorLocation.getSize();
            for (int i2 = 0; i2 < newSize; i2++) {
                this.usedSectors.set(newOffset + i2, true);
            }
        }
    }

    private boolean isSectorFree(int sector) {
        return !this.usedSectors.get(sector);
    }

    public static <L extends IKey<L>> RegionSectorTracker<L> fromFile(SeekableByteChannel file, IKeyIdToSectorMap<?, ?, L> sectorMap, int reservedSectors, int sectorSize) throws IOException {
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
        return new RegionSectorTracker<>(usedSectors, sectorMap);
    }
}
