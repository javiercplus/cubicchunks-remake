package io.github.opencubicchunks.cubicchunks.core.network;

import gnu.trove.TShortCollection;
import gnu.trove.iterator.TIntIterator;
import gnu.trove.set.hash.TIntHashSet;
import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.client.CubeProviderClient;
import io.github.opencubicchunks.cubicchunks.core.util.AddressTools;
import io.github.opencubicchunks.cubicchunks.core.world.ClientHeightMap;
import io.github.opencubicchunks.cubicchunks.core.world.cube.BlankCube;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import io.netty.buffer.ByteBuf;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/PacketCubeBlockChange.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class PacketCubeBlockChange implements IMessage {
    int[] heightValues;
    CubePos cubePos;
    short[] localAddresses;
    IBlockState[] blockStates;

    public PacketCubeBlockChange() {
    }

    public PacketCubeBlockChange(Cube cube, TShortCollection localAddresses) {
        this.cubePos = cube.getCoords();
        this.localAddresses = localAddresses.toArray();
        this.blockStates = new IBlockState[localAddresses.size()];
        TIntHashSet tIntHashSet = new TIntHashSet();
        for (int i = localAddresses.size() - 1; i >= 0; i--) {
            short s = this.localAddresses[i];
            int x = AddressTools.getLocalX(s);
            int y = AddressTools.getLocalY(s);
            int z = AddressTools.getLocalZ(s);
            this.blockStates[i] = cube.getBlockState(x, y, z);
            tIntHashSet.add(AddressTools.getLocalAddress(x, z));
        }
        this.heightValues = new int[tIntHashSet.size()];
        int i2 = 0;
        TIntIterator it = tIntHashSet.iterator();
        while (it.hasNext()) {
            int v = it.next();
            int height = cube.getColumn().getTopYWithStaging(Coords.blockToLocal(v), Coords.blockToLocal(v));
            this.heightValues[i2] = v | (height << 8);
            i2++;
        }
    }

    public void fromBytes(ByteBuf in) {
        this.cubePos = new CubePos(in.readInt(), in.readInt(), in.readInt());
        int i = in.readShort();
        this.localAddresses = new short[i];
        this.blockStates = new IBlockState[i];
        for (int i2 = 0; i2 < i; i2++) {
            this.localAddresses[i2] = in.readShort();
            this.blockStates[i2] = (IBlockState) Block.field_176229_d.func_148745_a(ByteBufUtils.readVarInt(in, 4));
        }
        int numHmapChanges = in.readUnsignedByte();
        this.heightValues = new int[numHmapChanges];
        for (int i3 = 0; i3 < numHmapChanges; i3++) {
            this.heightValues[i3] = in.readInt();
        }
    }

    public void toBytes(ByteBuf out) {
        out.writeInt(this.cubePos.getX());
        out.writeInt(this.cubePos.getY());
        out.writeInt(this.cubePos.getZ());
        out.writeShort(this.localAddresses.length);
        for (int i = 0; i < this.localAddresses.length; i++) {
            out.writeShort(this.localAddresses[i]);
            ByteBufUtils.writeVarInt(out, Block.field_176229_d.func_148747_b(this.blockStates[i]), 4);
        }
        out.writeByte(this.heightValues.length);
        for (int v : this.heightValues) {
            out.writeInt(v);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/PacketCubeBlockChange$Handler.class */
    public static class Handler extends AbstractClientMessageHandler<PacketCubeBlockChange> {
        @Override // io.github.opencubicchunks.cubicchunks.core.network.AbstractMessageHandler
        @Nullable
        public void handleClientMessage(World world, EntityPlayer player, PacketCubeBlockChange packet, MessageContext ctx) {
            WorldClient worldClient = (WorldClient) world;
            CubeProviderClient cubeCache = (CubeProviderClient) worldClient.func_72863_F();
            Cube cube = cubeCache.getCube(packet.cubePos);
            if (cube instanceof BlankCube) {
                CubicChunks.LOGGER.error("Ignored block update to blank cube {}", packet.cubePos);
                return;
            }
            ClientHeightMap index = (ClientHeightMap) cube.getColumn().getOpacityIndex();
            for (int hmapUpdate : packet.heightValues) {
                int x = hmapUpdate & 15;
                int z = (hmapUpdate >> 4) & 15;
                int height = hmapUpdate >> 8;
                index.setHeight(x, z, height);
            }
            for (int i = 0; i < packet.localAddresses.length; i++) {
                BlockPos pos = cube.localAddressToBlockPos(packet.localAddresses[i]);
                worldClient.func_73031_a(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
                worldClient.func_180501_a(pos, packet.blockStates[i], 3);
            }
            cube.getTileEntityMap().values().forEach((v0) -> {
                v0.func_145836_u();
            });
        }
    }
}
