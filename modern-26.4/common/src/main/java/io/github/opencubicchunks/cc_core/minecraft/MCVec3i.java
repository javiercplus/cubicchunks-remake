package io.github.opencubicchunks.cc_core.minecraft;

import java.util.Objects;

/**
 * Loader-agnostic 3D integer vector used by cc_core.
 *
 * <p>In CubicChunks2 this class is a {@code @Header} stub transformed at build
 * time so it becomes {@code net.minecraft.core.Vec3i}. The common module keeps
 * a functional value type instead, which makes the core testable without a
 * Minecraft classpath. The loader integration layer converts between this type
 * and the vanilla one.</p>
 */
public class MCVec3i {
    private final int x;
    private final int y;
    private final int z;

    public MCVec3i(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MCVec3i other)) {
            return false;
        }
        return this.x == other.x && this.y == other.y && this.z == other.z;
    }

    @Override
    public int hashCode() {
        return (this.y + this.z * 31) * 31 + this.x;
    }

    @Override
    public String toString() {
        return "MCVec3i[" + this.x + ", " + this.y + ", " + this.z + "]";
    }
}
