package cubicchunks.regionlib.lib;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/RegionEntryLocation.class */
public class RegionEntryLocation {
    private final int offset;
    private final int size;

    public RegionEntryLocation(int offset, int size) {
        this.offset = offset;
        this.size = size;
    }

    public int getOffset() {
        return this.offset;
    }

    public int getSize() {
        return this.size;
    }

    public RegionEntryLocation withSize(int size) {
        return new RegionEntryLocation(getOffset(), size);
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RegionEntryLocation that = (RegionEntryLocation) o;
        return this.offset == that.offset && this.size == that.size;
    }

    public int hashCode() {
        int result = this.offset;
        return (31 * result) + this.size;
    }
}
