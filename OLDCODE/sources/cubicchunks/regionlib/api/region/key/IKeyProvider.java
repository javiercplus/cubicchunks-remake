package cubicchunks.regionlib.api.region.key;

import cubicchunks.regionlib.api.region.key.IKey;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/api/region/key/IKeyProvider.class */
public interface IKeyProvider<K extends IKey<K>> {
    K fromRegionAndId(RegionKey regionKey, int i) throws IllegalArgumentException;

    int getKeyCount(RegionKey regionKey);

    boolean isValid(RegionKey regionKey);
}
