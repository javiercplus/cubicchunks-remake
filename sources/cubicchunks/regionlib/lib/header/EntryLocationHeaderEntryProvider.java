package cubicchunks.regionlib.lib.header;

import cubicchunks.regionlib.api.region.header.IHeaderDataEntryProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.lib.RegionEntryLocation;
import java.util.function.ToIntFunction;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/header/EntryLocationHeaderEntryProvider.class */
public class EntryLocationHeaderEntryProvider<K extends IKey<K>> implements IHeaderDataEntryProvider<IntHeaderEntry, K> {
    private IKeyIdToSectorMap<IntHeaderEntry, EntryLocationHeaderEntryProvider<K>, K> sectorMap;
    private ToIntFunction<RegionEntryLocation> pack;

    public EntryLocationHeaderEntryProvider(IKeyIdToSectorMap<IntHeaderEntry, EntryLocationHeaderEntryProvider<K>, K> sectorMap, ToIntFunction<RegionEntryLocation> pack) {
        this.sectorMap = sectorMap;
        this.pack = pack;
    }

    @Override // cubicchunks.regionlib.api.region.header.IHeaderDataEntryProvider
    public int getEntryByteCount() {
        return 4;
    }

    @Override // java.util.function.Function
    public IntHeaderEntry apply(K key) {
        return new IntHeaderEntry(((Integer) this.sectorMap.getEntryLocation(key).map(l -> {
            return Integer.valueOf(this.pack.applyAsInt(l));
        }).orElse(0)).intValue());
    }
}
