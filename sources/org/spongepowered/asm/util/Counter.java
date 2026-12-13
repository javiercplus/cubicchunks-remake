package org.spongepowered.asm.util;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/util/Counter.class */
public final class Counter {
    public int value;

    public boolean equals(Object obj) {
        return obj != null && obj.getClass() == Counter.class && ((Counter) obj).value == this.value;
    }

    public int hashCode() {
        return this.value;
    }
}
