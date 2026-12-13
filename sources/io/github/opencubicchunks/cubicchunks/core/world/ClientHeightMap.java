package io.github.opencubicchunks.cubicchunks.core.world;

import com.google.common.base.Throwables;
import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.IHeightMap;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/ClientHeightMap.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ClientHeightMap implements IHeightMap {
    private final Chunk column;
    private final IHeightMap.HeightMap hmap;
    private int heightMapLowest = Coords.NO_HEIGHT;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !ClientHeightMap.class.desiredAssertionStatus();
    }

    public ClientHeightMap(Chunk column, int[] heightmap) {
        this.column = column;
        this.hmap = new IHeightMap.HeightMap(heightmap);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.IHeightMap
    public void onOpacityChange(int localX, int blockY, int localZ, int opacity) {
        writeNewTopBlockY(localX, blockY, localZ, opacity, getTopBlockY(localX, localZ));
    }

    private void writeNewTopBlockY(int localX, int changeY, int localZ, int newOpacity, int oldTopY) {
        if (addedTopBlock(changeY, newOpacity, oldTopY)) {
            setHeight(localX, localZ, changeY);
            return;
        }
        if (!changedTopToTransparent(changeY, newOpacity, oldTopY)) {
            return;
        }
        if (!$assertionsDisabled && newOpacity == 0 && oldTopY < changeY) {
            throw new AssertionError("Changed transparent block into transparent!");
        }
        int newTop = oldTopY - 1;
        while (this.column.func_177437_b(new BlockPos(localX, newTop, localZ)) == 0 && newTop > oldTopY - 64) {
            newTop--;
        }
        setHeight(localX, localZ, newTop);
    }

    private boolean changedTopToTransparent(int changeY, int newOpacity, int oldTopY) {
        return newOpacity == 0 && changeY == oldTopY;
    }

    private boolean addedTopBlock(int changeY, int newOpacity, int oldTopY) {
        return changeY > oldTopY && newOpacity != 0;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.IHeightMap
    public int getTopBlockY(int localX, int localZ) {
        return this.hmap.get(getIndex(localX, localZ));
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.IHeightMap
    public int getLowestTopBlockY() {
        if (this.heightMapLowest == -2147483616) {
            this.heightMapLowest = Integer.MAX_VALUE;
            for (int i = 0; i < 256; i++) {
                if (this.hmap.get(i) < this.heightMapLowest) {
                    this.heightMapLowest = this.hmap.get(i);
                }
            }
        }
        return this.heightMapLowest;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.IHeightMap
    public int getTopBlockYBelow(int localX, int localZ, int blockY) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public void setHeight(int localX, int localZ, int height) {
        this.hmap.set(getIndex(localX, localZ), height);
    }

    public byte[] getData() {
        try {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            for (int i = 0; i < 256; i++) {
                out.writeInt(this.hmap.get(i));
            }
            out.close();
            return buf.toByteArray();
        } catch (IOException e) {
            Throwables.throwIfUnchecked(e);
            throw new AssertionError();
        }
    }

    public void loadData(PacketBuffer in) {
        for (int i = 0; i < 256; i++) {
            this.hmap.set(i, in.readInt());
        }
    }

    private static int getIndex(int localX, int localZ) {
        return (localZ << 4) | localX;
    }
}
