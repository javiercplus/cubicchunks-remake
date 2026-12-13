package io.github.opencubicchunks.cc_core.minecraft;

/** Loader-agnostic stand-in for {@code net.minecraft.world.level.ChunkPos}. */
public class MCChunkPos {
    public final int x;
    public final int z;

    public MCChunkPos(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public long toLong() {
        return asLong(this.x, this.z);
    }

    public static long asLong(int x, int z) {
        return ((long) x & 0xFFFFFFFFL) | (((long) z & 0xFFFFFFFFL) << 32);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MCChunkPos other)) {
            return false;
        }
        return this.x == other.x && this.z == other.z;
    }

    @Override
    public int hashCode() {
        return 31 * this.x + this.z;
    }

    @Override
    public String toString() {
        return "MCChunkPos[" + this.x + ", " + this.z + "]";
    }
}
