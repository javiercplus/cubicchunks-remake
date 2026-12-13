package cubicchunks.regionlib.impl;

import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.api.region.key.IKeyProvider;
import cubicchunks.regionlib.api.region.key.RegionKey;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/impl/EntryLocation3D.class */
public class EntryLocation3D implements IKey<EntryLocation3D> {
    private static final int LOC_BITS = 4;
    private static final int LOC_BITMASK = 15;
    public static final int ENTRIES_PER_REGION = 4096;
    private final int entryX;
    private final int entryY;
    private final int entryZ;

    public EntryLocation3D(int entryX, int entryY, int entryZ) {
        this.entryX = entryX;
        this.entryY = entryY;
        this.entryZ = entryZ;
    }

    public int getEntryX() {
        return this.entryX;
    }

    public int getEntryY() {
        return this.entryY;
    }

    public int getEntryZ() {
        return this.entryZ;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EntryLocation3D that = (EntryLocation3D) o;
        return this.entryX == that.entryX && this.entryY == that.entryY && this.entryZ == that.entryZ;
    }

    public int hashCode() {
        int result = this.entryX;
        return (31 * ((31 * result) + this.entryY)) + this.entryZ;
    }

    @Override // cubicchunks.regionlib.api.region.key.IKey
    public RegionKey getRegionKey() {
        int regX = this.entryX >> 4;
        int regY = this.entryY >> 4;
        int regZ = this.entryZ >> 4;
        return new RegionKey(regX + "." + regY + "." + regZ + ".3dr");
    }

    @Override // cubicchunks.regionlib.api.region.key.IKey
    public int getId() {
        return ((this.entryX & LOC_BITMASK) << 8) | ((this.entryY & LOC_BITMASK) << 4) | (this.entryZ & LOC_BITMASK);
    }

    public String toString() {
        return "EntryLocation3D{entryX=" + this.entryX + ", entryY=" + this.entryY + ", entryZ=" + this.entryZ + '}';
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/impl/EntryLocation3D$Provider.class */
    public static class Provider implements IKeyProvider<EntryLocation3D> {
        @Override // cubicchunks.regionlib.api.region.key.IKeyProvider
        public EntryLocation3D fromRegionAndId(RegionKey regionKey, int id) throws IllegalArgumentException {
            if (!isValid(regionKey)) {
                throw new IllegalArgumentException("Invalid name " + regionKey.getName());
            }
            String[] s = regionKey.getName().split("\\.");
            int relativeX = id >>> 8;
            int relativeY = (id >>> 4) & EntryLocation3D.LOC_BITMASK;
            int relativeZ = id & EntryLocation3D.LOC_BITMASK;
            return new EntryLocation3D((Integer.parseInt(s[0]) << 4) | relativeX, (Integer.parseInt(s[1]) << 4) | relativeY, (Integer.parseInt(s[2]) << 4) | relativeZ);
        }

        @Override // cubicchunks.regionlib.api.region.key.IKeyProvider
        public int getKeyCount(RegionKey key) {
            return EntryLocation3D.ENTRIES_PER_REGION;
        }

        @Override // cubicchunks.regionlib.api.region.key.IKeyProvider
        public boolean isValid(RegionKey key) {
            return key.getName().matches("-?\\d+\\.-?\\d+\\.-?\\d+\\.3dr");
        }
    }
}
