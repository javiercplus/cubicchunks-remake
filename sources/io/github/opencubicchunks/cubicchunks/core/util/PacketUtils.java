package io.github.opencubicchunks.cubicchunks.core.util;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.BlockPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/PacketUtils.class */
public class PacketUtils {
    private static final int MASK_6 = 63;
    private static final int MASK_7 = 127;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !PacketUtils.class.desiredAssertionStatus();
    }

    public static void write(ByteBuf buf, BlockPos pos) {
        writeSignedVarInt(buf, pos.func_177958_n());
        writeSignedVarInt(buf, pos.func_177956_o());
        writeSignedVarInt(buf, pos.func_177952_p());
    }

    public static BlockPos readBlockPos(ByteBuf buf) {
        return new BlockPos(readSignedVarInt(buf), readSignedVarInt(buf), readSignedVarInt(buf));
    }

    public static void write(ByteBuf buf, CubePos pos) {
        writeSignedVarInt(buf, pos.getX());
        writeSignedVarInt(buf, pos.getY());
        writeSignedVarInt(buf, pos.getZ());
    }

    public static CubePos readCubePos(ByteBuf buf) {
        return new CubePos(readSignedVarInt(buf), readSignedVarInt(buf), readSignedVarInt(buf));
    }

    public static void writeSignedVarInt(ByteBuf buf, int i) {
        int signBit = (i >>> 31) << 6;
        int val = i < 0 ? i ^ (-1) : i;
        if (!$assertionsDisabled && val < 0) {
            throw new AssertionError();
        }
        int i2 = (val & MASK_6) | signBit;
        int i3 = val >> 6;
        int val2 = i3;
        writeVarIntByte(buf, i2, i3 > 0);
        while (val2 > 0) {
            int i4 = val2 & MASK_7;
            int i5 = val2 >> 7;
            val2 = i5;
            writeVarIntByte(buf, i4, i5 > 0);
        }
    }

    public static int readSignedVarInt(ByteBuf buf) {
        int b = buf.readUnsignedByte();
        boolean sign = ((b >> 6) & 1) != 0;
        int val = 0 | (b & MASK_6);
        int shift = 6;
        while ((b & 128) != 0) {
            if (shift > 32) {
                throw new RuntimeException("VarInt too big");
            }
            b = buf.readUnsignedByte();
            val |= (b & MASK_7) << shift;
            shift += 7;
        }
        return sign ? val ^ (-1) : val;
    }

    private static void writeVarIntByte(ByteBuf buf, int i, boolean hasMore) {
        buf.writeByte(i | (hasMore ? 128 : 0));
    }
}
