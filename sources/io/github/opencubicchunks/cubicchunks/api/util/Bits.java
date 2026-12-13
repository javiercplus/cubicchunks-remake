package io.github.opencubicchunks.cubicchunks.api.util;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/util/Bits.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class Bits {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Bits.class.desiredAssertionStatus();
    }

    public static long packUnsignedToLong(int unsigned, int size, int offset) {
        return packSignedToLong(unsigned, size, offset);
    }

    public static long packSignedToLong(int signed, int size, int offset) {
        long result = signed & getMask(size);
        return result << offset;
    }

    public static int packUnsignedToInt(int unsigned, int size, int offset) {
        return packSignedToInt(unsigned, size, offset);
    }

    public static int packSignedToInt(int signed, int size, int offset) {
        int result = signed & getMask(size);
        return result << offset;
    }

    public static int unpackUnsigned(long packed, int size, int offset) {
        return ((int) (packed >> offset)) & getMask(size);
    }

    public static int unpackSigned(long packed, int size, int offset) {
        int complementOffset = (64 - offset) - size;
        return (int) (((packed << complementOffset) >> complementOffset) >> offset);
    }

    public static int unpackUnsigned(int packed, int size, int offset) {
        return (packed >> offset) & getMask(size);
    }

    public static int unpackSigned(int packed, int size, int offset) {
        int complementOffset = (64 - offset) - size;
        return ((packed << complementOffset) >> complementOffset) >> offset;
    }

    public static int getMask(int size) {
        if ($assertionsDisabled || (size > 0 && size < 32)) {
            return (-1) >>> (32 - size);
        }
        throw new AssertionError();
    }

    public static int getMinSigned(int size) {
        return -(1 << (size - 1));
    }

    public static int getMaxSigned(int size) {
        return (1 << (size - 1)) - 1;
    }

    public static int getMaxUnsigned(int size) {
        return (1 << size) - 1;
    }
}
