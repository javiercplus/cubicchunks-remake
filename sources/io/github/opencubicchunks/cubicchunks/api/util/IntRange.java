package io.github.opencubicchunks.cubicchunks.api.util;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/util/IntRange.class */
public class IntRange {
    private final int min;
    private final int max;

    public IntRange(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public static IntRange single(int i) {
        return new IntRange(i, i);
    }

    public static IntRange of(int a, int b) {
        return new IntRange(Math.min(a, b), Math.max(a, b));
    }

    public int getMin() {
        return this.min;
    }

    public int getMax() {
        return this.max;
    }

    public String toString() {
        return "IntRange{min=" + this.min + ", max=" + this.max + '}';
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        IntRange intRange = (IntRange) o;
        return this.min == intRange.min && this.max == intRange.max;
    }

    public int hashCode() {
        int result = this.min;
        return (31 * result) + this.max;
    }
}
