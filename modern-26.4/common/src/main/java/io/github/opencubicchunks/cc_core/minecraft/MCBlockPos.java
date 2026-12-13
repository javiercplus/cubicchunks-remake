package io.github.opencubicchunks.cc_core.minecraft;

/** Loader-agnostic stand-in for {@code net.minecraft.core.BlockPos}. */
public class MCBlockPos extends MCVec3i {
    public MCBlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }

    public static long asLong(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    public MCBlockPos above() {
        return above(1);
    }

    public MCBlockPos above(int distance) {
        return new MCBlockPos(getX(), getY() + distance, getZ());
    }

    public MCBlockPos below() {
        return below(1);
    }

    public MCBlockPos below(int distance) {
        return new MCBlockPos(getX(), getY() - distance, getZ());
    }
}
