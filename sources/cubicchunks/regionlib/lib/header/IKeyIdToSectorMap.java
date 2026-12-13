package cubicchunks.regionlib.lib.header;

import cubicchunks.regionlib.api.region.header.IHeaderDataEntry;
import cubicchunks.regionlib.api.region.header.IHeaderDataEntryProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.lib.RegionEntryLocation;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/header/IKeyIdToSectorMap.class */
public interface IKeyIdToSectorMap<H extends IHeaderDataEntry, P extends IHeaderDataEntryProvider<H, K>, K extends IKey<K>> extends Iterable<RegionEntryLocation> {
    boolean isSpecial(RegionEntryLocation regionEntryLocation);

    Optional<Function<K, ByteBuffer>> trySpecialValue(K k);

    Optional<RegionEntryLocation> getEntryLocation(int i);

    Optional<BiConsumer<K, ByteBuffer>> setOffsetAndSize(K k, RegionEntryLocation regionEntryLocation) throws IOException;

    void setSpecial(K k, Object obj);

    P headerEntryProvider();

    default Optional<RegionEntryLocation> getEntryLocation(K key) {
        return getEntryLocation(key.getId());
    }
}
