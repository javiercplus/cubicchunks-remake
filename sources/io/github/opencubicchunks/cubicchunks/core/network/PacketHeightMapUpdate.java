package io.github.opencubicchunks.cubicchunks.core.network;

import com.google.common.base.Preconditions;
import gnu.trove.list.TByteList;
import gnu.trove.list.TIntList;
import gnu.trove.list.array.TByteArrayList;
import gnu.trove.list.array.TIntArrayList;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.client.CubeProviderClient;
import io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager;
import io.github.opencubicchunks.cubicchunks.core.util.AddressTools;
import io.github.opencubicchunks.cubicchunks.core.world.ClientHeightMap;
import io.github.opencubicchunks.cubicchunks.core.world.IColumnInternal;
import io.netty.buffer.ByteBuf;
import java.util.BitSet;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/PacketHeightMapUpdate.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class PacketHeightMapUpdate implements IMessage {
    private ChunkPos chunk;
    private TByteList updates;
    private TIntList heights;

    public PacketHeightMapUpdate() {
    }

    public PacketHeightMapUpdate(BitSet updates, Chunk chunk) {
        this.chunk = chunk.func_76632_l();
        this.updates = new TByteArrayList();
        this.heights = new TIntArrayList();
        int iNextSetBit = updates.nextSetBit(0);
        while (true) {
            int i = iNextSetBit;
            if (i >= 0) {
                this.updates.add((byte) i);
                this.heights.add(((IColumnInternal) chunk).getTopYWithStaging(AddressTools.getLocalX(i), AddressTools.getLocalZ(i)));
                iNextSetBit = updates.nextSetBit(i + 1);
            } else {
                return;
            }
        }
    }

    public void fromBytes(ByteBuf buf) {
        this.chunk = new ChunkPos(buf.readInt(), buf.readInt());
        int size = buf.readUnsignedByte();
        this.updates = new TByteArrayList(size);
        this.heights = new TIntArrayList(size);
        for (int i = 0; i < size; i++) {
            this.updates.add(buf.readByte());
            this.heights.add(ByteBufUtils.readVarInt(buf, 5));
        }
    }

    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.chunk.field_77276_a);
        buf.writeInt(this.chunk.field_77275_b);
        buf.writeByte(this.updates.size());
        for (int i = 0; i < this.updates.size(); i++) {
            buf.writeByte(this.updates.get(i) & 255);
            ByteBufUtils.writeVarInt(buf, this.heights.get(i), 5);
        }
    }

    ChunkPos getColumnPos() {
        return (ChunkPos) Preconditions.checkNotNull(this.chunk);
    }

    TByteList getUpdates() {
        return this.updates;
    }

    TIntList getHeights() {
        return this.heights;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/PacketHeightMapUpdate$Handler.class */
    public static class Handler extends AbstractClientMessageHandler<PacketHeightMapUpdate> {
        @Override // io.github.opencubicchunks.cubicchunks.core.network.AbstractMessageHandler
        public void handleClientMessage(World world, EntityPlayer player, PacketHeightMapUpdate message, MessageContext ctx) {
            ICubicWorldInternal.Client worldClient = (ICubicWorldInternal.Client) world;
            CubeProviderClient cubeCache = worldClient.getCubeCache();
            int columnX = message.getColumnPos().field_77276_a;
            int columnZ = message.getColumnPos().field_77275_b;
            IColumn iColumnProvideColumn = cubeCache.provideColumn(columnX, columnZ);
            if (iColumnProvideColumn instanceof EmptyChunk) {
                CubicChunks.LOGGER.error("Ignored block update to blank column {}", message.getColumnPos());
                return;
            }
            ClientHeightMap index = (ClientHeightMap) iColumnProvideColumn.getOpacityIndex();
            ILightingManager lm = worldClient.getLightingManager();
            int size = message.getUpdates().size();
            for (int i = 0; i < size; i++) {
                int packed = message.getUpdates().get(i) & 255;
                int x = AddressTools.getLocalX(packed);
                int z = AddressTools.getLocalZ(packed);
                int height = message.getHeights().get(i);
                int oldHeight = index.getTopBlockY(x, z);
                index.setHeight(x, z, height);
                lm.updateLightBetween(iColumnProvideColumn, x, oldHeight, height, z);
            }
        }
    }
}
