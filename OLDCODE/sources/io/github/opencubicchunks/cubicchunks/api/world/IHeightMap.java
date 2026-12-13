package io.github.opencubicchunks.cubicchunks.api.world;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/IHeightMap.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface IHeightMap {
    void onOpacityChange(int i, int i2, int i3, int i4);

    int getTopBlockY(int i, int i2);

    @Deprecated
    int getTopBlockYBelow(int i, int i2, int i3);

    int getLowestTopBlockY();

    default boolean isOccluded(int localX, int blockY, int localZ) {
        return blockY <= getTopBlockY(localX, localZ);
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/IHeightMap$HeightMap.class */
    public static final class HeightMap {
        private int[] data;

        public HeightMap(int[] heightmap) {
            this.data = heightmap;
        }

        public int get(int index) {
            return this.data[index] - 1;
        }

        public void set(int index, int value) {
            this.data[index] = value + 1;
        }

        public void increment(int index) {
            int[] iArr = this.data;
            iArr[index] = iArr[index] + 1;
        }

        public void decrement(int index) {
            int[] iArr = this.data;
            iArr[index] = iArr[index] - 1;
        }
    }
}
