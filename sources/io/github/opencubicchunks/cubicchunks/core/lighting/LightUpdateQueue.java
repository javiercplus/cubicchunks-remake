package io.github.opencubicchunks.cubicchunks.core.lighting;

import io.github.opencubicchunks.cubicchunks.api.util.Bits;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.util.math.BlockPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/LightUpdateQueue.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
class LightUpdateQueue {
    private static final boolean DEBUG = true;
    private static final int QUEUE_PART_SIZE = 65536;
    private static final int POS_BITS = 8;
    private static final int POS_X_OFFSET = 0;
    private static final int POS_Y_OFFSET = 8;
    private static final int POS_Z_OFFSET = 16;
    private static final int VALUE_BITS = 4;
    private static final int DISTANCE_BITS = 4;
    private static final int VALUE_OFFSET = 24;
    private static final int DISTANCE_OFFSET = 28;
    static final int MIN_VALUE = 0;
    static final int MIN_DISTANCE = 0;

    @Nonnull
    private final ArrayQueueSegment start = new ArrayQueueSegment(QUEUE_PART_SIZE);

    @Nullable
    private ArrayQueueSegment currentReadQueue;

    @Nullable
    private ArrayQueueSegment currentWriteQueue;
    private int currentReadIndex;
    private int nextWriteIndex;
    private int absoluteIndexRead;
    private int absoluteIndexWrite;
    private int lastWrittenAbsoluteIndexBeforeReset;
    private int centerX;
    private int centerY;
    private int centerZ;
    private int readValue;
    private int readDistance;
    private int readX;
    private int readY;
    private int readZ;
    private boolean isBeforeReset;
    static final int MIN_POS = Bits.getMinSigned(8);
    static final int MAX_POS = Bits.getMaxSigned(8);
    static final int MAX_VALUE = Bits.getMaxUnsigned(4);
    static final int MAX_DISTANCE = Bits.getMaxUnsigned(4);

    LightUpdateQueue() {
    }

    void begin(BlockPos pos) {
        begin(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
    }

    void begin(int centerX, int centerY, int centerZ) {
        if (this.currentReadQueue != null) {
            throw new IllegalStateException("Called begin() in unclean state! Did you forget to call end()?");
        }
        this.currentWriteQueue = this.start;
        this.nextWriteIndex = 0;
        this.absoluteIndexWrite = 0;
        resetIndex();
        this.centerX = centerX;
        this.centerY = centerY;
        this.centerZ = centerZ;
    }

    void resetIndex() {
        this.currentReadQueue = this.start;
        this.currentReadIndex = -1;
        this.lastWrittenAbsoluteIndexBeforeReset = this.absoluteIndexWrite - 1;
        this.absoluteIndexRead = -1;
    }

    void put(BlockPos pos, int value, int distance) {
        put(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), value, distance);
    }

    void put(int x, int y, int z, int value, int distance) {
        int x2 = x - this.centerX;
        int y2 = y - this.centerY;
        int z2 = z - this.centerZ;
        if (x2 < MIN_POS || x2 > MAX_POS || y2 < MIN_POS || y2 > MAX_POS || z2 < MIN_POS || z2 > MAX_POS) {
            throw new IndexOutOfBoundsException("Position is out of bounds: (" + (x2 + this.centerX) + ", " + (y2 + this.centerY) + ", " + (z2 + this.centerZ) + "), minPos is: (" + (this.centerX + MIN_POS) + ", " + (this.centerY + MIN_POS) + ", " + (this.centerZ + MIN_POS) + "), maxPos is: (" + (this.centerX + MAX_POS) + ", " + (this.centerY + MAX_POS) + ", " + (this.centerZ + MAX_POS) + ")");
        }
        if (value < 0 || value > MAX_VALUE) {
            throw new RuntimeException("Value is out of bounds: " + value + ", minValue is: 0, maxValue is: " + MAX_VALUE);
        }
        int packed = Bits.packSignedToInt(x2, 8, 0) | Bits.packSignedToInt(y2, 8, 8) | Bits.packSignedToInt(z2, 8, 16) | Bits.packSignedToInt(value, 4, VALUE_OFFSET) | Bits.packSignedToInt(distance, 4, DISTANCE_OFFSET);
        putPacked(packed);
    }

    private void putPacked(int packedValue) {
        this.currentWriteQueue.data[this.nextWriteIndex] = packedValue;
        this.nextWriteIndex++;
        this.absoluteIndexWrite++;
        if (this.nextWriteIndex >= QUEUE_PART_SIZE) {
            this.nextWriteIndex = 0;
            if (this.currentWriteQueue.next == null) {
                this.currentWriteQueue.next = new ArrayQueueSegment(QUEUE_PART_SIZE);
                CubicChunks.LOGGER.debug("Adding LightUpdateQueue segment to " + this);
            }
            this.currentWriteQueue = this.currentWriteQueue.next;
        }
    }

    int getValue() {
        return this.readValue;
    }

    int getDistance() {
        return this.readDistance;
    }

    int getX() {
        return this.readX;
    }

    int getY() {
        return this.readY;
    }

    int getZ() {
        return this.readZ;
    }

    BlockPos getPos() {
        return new BlockPos(this.readX, this.readY, this.readZ);
    }

    boolean isBeforeReset() {
        return this.isBeforeReset;
    }

    public boolean next() {
        this.currentReadIndex++;
        this.absoluteIndexRead++;
        if (this.currentReadIndex >= QUEUE_PART_SIZE) {
            if (this.currentReadQueue.next == null) {
                return false;
            }
            this.currentReadQueue = this.currentReadQueue.next;
            this.currentReadIndex = 0;
        }
        if (this.currentReadQueue == this.currentWriteQueue && this.currentReadIndex >= this.nextWriteIndex) {
            return false;
        }
        int packed = this.currentReadQueue.data[this.currentReadIndex];
        this.readX = this.centerX + Bits.unpackSigned(packed, 8, 0);
        this.readY = this.centerY + Bits.unpackSigned(packed, 8, 8);
        this.readZ = this.centerZ + Bits.unpackSigned(packed, 8, 16);
        this.readValue = Bits.unpackUnsigned(packed, 4, VALUE_OFFSET);
        this.readDistance = Bits.unpackUnsigned(packed, 4, DISTANCE_OFFSET);
        this.isBeforeReset = this.absoluteIndexRead <= this.lastWrittenAbsoluteIndexBeforeReset;
        return true;
    }

    void end() {
        if (this.currentReadQueue == null) {
            throw new IllegalStateException("Called end() without corresponding begin()!");
        }
        this.currentReadQueue = null;
        this.currentWriteQueue = null;
        this.currentReadIndex = 0;
        this.nextWriteIndex = 0;
        this.centerX = Integer.MAX_VALUE;
        this.centerY = Integer.MAX_VALUE;
        this.centerZ = Integer.MAX_VALUE;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/LightUpdateQueue$ArrayQueueSegment.class */
    private static class ArrayQueueSegment {
        private int[] data;

        @Nullable
        private ArrayQueueSegment next;

        ArrayQueueSegment(int initSize) {
            this.data = new int[initSize];
        }
    }
}
