package cubicchunks.regionlib.api.region.key;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/api/region/key/RegionKey.class */
public class RegionKey {
    private String name;

    public RegionKey(String name) {
        if (name == null) {
            throw new NullPointerException("name");
        }
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RegionKey regionKey = (RegionKey) o;
        if (!this.name.equals(regionKey.name)) {
            return false;
        }
        return true;
    }

    public int hashCode() {
        return this.name.hashCode();
    }
}
