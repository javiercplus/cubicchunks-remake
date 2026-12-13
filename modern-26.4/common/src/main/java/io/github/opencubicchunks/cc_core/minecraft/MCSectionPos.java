package io.github.opencubicchunks.cc_core.minecraft;

import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Loader-agnostic stand-in for {@code net.minecraft.core.SectionPos}. */
public class MCSectionPos extends MCVec3i {
    private MCSectionPos(int x, int y, int z) {
        super(x, y, z);
    }

    public static MCSectionPos of(int x, int y, int z) {
        return new MCSectionPos(x, y, z);
    }

    public static MCSectionPos of(long packed) {
        return new MCSectionPos(
                (int) (packed >> 42),
                (int) (packed << 44 >> 44),
                (int) (packed << 22 >> 42));
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }

    public static long asLong(int x, int y, int z) {
        long packed = 0L;
        packed |= ((long) x & 0x3FFFFFL) << 42;
        packed |= (long) y & 0xFFFFFL;
        packed |= ((long) z & 0x3FFFFFL) << 20;
        return packed;
    }

    public static Stream<MCSectionPos> cube(MCSectionPos center, int radius) {
        int minX = center.getX() - radius;
        int minY = center.getY() - radius;
        int minZ = center.getZ() - radius;
        int size = radius * 2 + 1;
        return IntStream.range(0, size * size * size).mapToObj(index -> {
            int dx = index % size;
            int dy = (index / size) % size;
            int dz = index / (size * size);
            return of(minX + dx, minY + dy, minZ + dz);
        });
    }
}
