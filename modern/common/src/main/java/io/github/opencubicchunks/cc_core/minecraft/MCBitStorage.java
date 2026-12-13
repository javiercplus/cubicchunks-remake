package io.github.opencubicchunks.cc_core.minecraft;

/**
 * Loader-agnostic packed bit storage, equivalent in behaviour to the parts of
 * {@code net.minecraft.util.SimpleBitStorage} used by cc_core.
 */
public class MCBitStorage {
    private final int bits;
    private final int size;
    private final int valuesPerLong;
    private final long mask;
    private final long[] data;

    public MCBitStorage(int bits, int size) {
        this(bits, size, new long[requiredLongs(bits, size)]);
    }

    public MCBitStorage(int bits, int size, long[] data) {
        if (bits < 1 || bits > 32) {
            throw new IllegalArgumentException("Unsupported bit width: " + bits);
        }
        if (size < 0) {
            throw new IllegalArgumentException("Negative size: " + size);
        }
        this.bits = bits;
        this.size = size;
        this.valuesPerLong = 64 / bits;
        this.mask = (1L << bits) - 1L;
        int required = requiredLongs(bits, size);
        if (data.length != required) {
            throw new IllegalArgumentException("Expected " + required + " longs, got " + data.length);
        }
        this.data = data;
    }

    private static int requiredLongs(int bits, int size) {
        int valuesPerLong = 64 / bits;
        return (size + valuesPerLong - 1) / valuesPerLong;
    }

    public int get(int index) {
        checkIndex(index);
        int cell = index / this.valuesPerLong;
        int offset = (index - cell * this.valuesPerLong) * this.bits;
        return (int) ((this.data[cell] >>> offset) & this.mask);
    }

    public void set(int index, int value) {
        checkIndex(index);
        int cell = index / this.valuesPerLong;
        int offset = (index - cell * this.valuesPerLong) * this.bits;
        this.data[cell] = (this.data[cell] & ~(this.mask << offset))
                | (((long) value & this.mask) << offset);
    }

    public int getSize() {
        return this.size;
    }

    public int getBits() {
        return this.bits;
    }

    public long[] getRaw() {
        return this.data;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException("Index " + index + " outside [0, " + this.size + ")");
        }
    }
}
