package cubicchunks.regionlib.api.region.key;

import cubicchunks.regionlib.api.region.key.IKey;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/api/region/key/IKey.class */
public interface IKey<K extends IKey<K>> {
    int getId();

    RegionKey getRegionKey();
}
