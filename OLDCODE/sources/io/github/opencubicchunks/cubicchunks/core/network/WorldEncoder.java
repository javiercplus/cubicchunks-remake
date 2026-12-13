package io.github.opencubicchunks.cubicchunks.core.network;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager;
import io.github.opencubicchunks.cubicchunks.core.util.AddressTools;
import io.github.opencubicchunks.cubicchunks.core.world.ClientHeightMap;
import io.github.opencubicchunks.cubicchunks.core.world.IColumnInternal;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/WorldEncoder.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
class WorldEncoder {
    WorldEncoder() {
    }

    static void encodeCubes(PacketBuffer out, Collection<Cube> cubes) {
        cubes.forEach(cube -> {
            byte flags = 0;
            if (cube.isEmpty()) {
                flags = (byte) (0 | 1);
            }
            if (cube.getStorage() != null) {
                flags = (byte) (flags | 2);
            }
            if (cube.getBiomeArray() != null) {
                flags = (byte) (flags | 4);
            }
            out.writeByte(flags);
        });
        cubes.forEach(cube2 -> {
            if (!cube2.isEmpty()) {
                cube2.getStorage().func_186049_g().func_186009_b(out);
            }
        });
        cubes.forEach(cube3 -> {
            if (cube3.getStorage() != null) {
                out.writeBytes(cube3.getStorage().func_76661_k().func_177481_a());
            }
        });
        cubes.forEach(cube4 -> {
            if (cube4.getStorage() != null && cube4.getWorld().field_73011_w.func_191066_m()) {
                out.writeBytes(cube4.getStorage().func_76671_l().func_177481_a());
            }
        });
        cubes.forEach(cube5 -> {
            if (!cube5.isEmpty()) {
                cube5.getColumn().writeHeightmapDataForClient(out);
            }
        });
        cubes.forEach(cube6 -> {
            if (cube6.getBiomeArray() != null) {
                out.writeBytes(cube6.getBiomeArray());
            }
        });
    }

    static void encodeColumn(PacketBuffer out, Chunk column) {
        out.writeBytes(column.func_76605_m());
        ((IColumnInternal) column).writeHeightmapDataForClient(out);
    }

    static void decodeColumn(PacketBuffer in, Chunk column) {
        in.readBytes(column.func_76605_m());
        if (in.readableBytes() > 0) {
            ((IColumnInternal) column).loadClientHeightmapData(in);
        }
    }

    static void decodeCube(PacketBuffer in, List<Cube> cubes) {
        cubes.stream().filter((v0) -> {
            return Objects.nonNull(v0);
        }).forEach((v0) -> {
            v0.setClientCube();
        });
        boolean[] isEmpty = new boolean[cubes.size()];
        boolean[] hasStorage = new boolean[cubes.size()];
        boolean[] hasCustomBiomeMap = new boolean[cubes.size()];
        for (int i = 0; i < cubes.size(); i++) {
            byte flags = in.readByte();
            isEmpty[i] = (flags & 1) != 0 || cubes.get(i) == null;
            hasStorage[i] = ((flags & 2) == 0 || cubes.get(i) == null) ? false : true;
            hasCustomBiomeMap[i] = ((flags & 4) == 0 || cubes.get(i) == null) ? false : true;
        }
        for (int i2 = 0; i2 < cubes.size(); i2++) {
            if (hasStorage[i2]) {
                Cube cube = cubes.get(i2);
                ExtendedBlockStorage storage = new ExtendedBlockStorage(Coords.cubeToMinBlock(cube.getY()), cube.getWorld().field_73011_w.func_191066_m());
                cube.setStorageFromSave(storage);
            }
        }
        for (int i3 = 0; i3 < cubes.size(); i3++) {
            if (!isEmpty[i3]) {
                cubes.get(i3).getStorage().func_186049_g().func_186010_a(in);
            }
        }
        for (int i4 = 0; i4 < cubes.size(); i4++) {
            if (hasStorage[i4]) {
                byte[] data = cubes.get(i4).getStorage().func_76661_k().func_177481_a();
                in.readBytes(data);
            }
        }
        for (int i5 = 0; i5 < cubes.size(); i5++) {
            if (hasStorage[i5] && cubes.get(i5).getWorld().field_73011_w.func_191066_m()) {
                byte[] data2 = cubes.get(i5).getStorage().func_76671_l().func_177481_a();
                in.readBytes(data2);
            }
        }
        int[] oldHeights = new int[256];
        for (int i6 = 0; i6 < cubes.size(); i6++) {
            if (!isEmpty[i6]) {
                Cube cube2 = cubes.get(i6);
                ILightingManager lm = cube2.getWorld().getLightingManager();
                IColumnInternal column = cube2.getColumn();
                ClientHeightMap coi = (ClientHeightMap) column.getOpacityIndex();
                for (int dx = 0; dx < 16; dx++) {
                    for (int dz = 0; dz < 16; dz++) {
                        oldHeights[AddressTools.getLocalAddress(dx, dz)] = coi.getTopBlockY(dx, dz);
                    }
                }
                column.loadClientHeightmapData(in);
                for (int dx2 = 0; dx2 < 16; dx2++) {
                    for (int dz2 = 0; dz2 < 16; dz2++) {
                        int oldY = oldHeights[AddressTools.getLocalAddress(dx2, dz2)];
                        int newY = coi.getTopBlockY(dx2, dz2);
                        if (oldY != newY) {
                            lm.updateLightBetween(cube2.getColumn(), dx2, oldY, newY, dz2);
                        }
                    }
                }
                cube2.getStorage().func_76672_e();
            }
        }
        for (int i7 = 0; i7 < cubes.size(); i7++) {
            if (hasCustomBiomeMap[i7]) {
                Cube cube3 = cubes.get(i7);
                byte[] blockBiomeArray = new byte[64];
                in.readBytes(blockBiomeArray);
                cube3.setBiomeArray(blockBiomeArray);
            }
        }
    }

    static int getEncodedSize(Chunk column) {
        return column.func_76605_m().length + 1024;
    }

    static int getEncodedSize(Collection<Cube> cubes) {
        int size = 0 + cubes.size();
        for (Cube cube : cubes) {
            if (!cube.isEmpty()) {
                size += cube.getStorage().func_186049_g().func_186018_a();
            }
            if (cube.getStorage() != null) {
                size += cube.getStorage().func_76661_k().func_177481_a().length;
                if (cube.getWorld().field_73011_w.func_191066_m()) {
                    size += cube.getStorage().func_76671_l().func_177481_a().length;
                }
            }
        }
        int size2 = size + (1024 * cubes.size());
        Iterator<Cube> it = cubes.iterator();
        while (it.hasNext()) {
            byte[] biomeArray = it.next().getBiomeArray();
            if (biomeArray != null) {
                size2 += biomeArray.length;
            }
        }
        return size2;
    }

    static ByteBuf createByteBufForWrite(byte[] data) {
        ByteBuf bytebuf = Unpooled.wrappedBuffer(data);
        bytebuf.writerIndex(0);
        return bytebuf;
    }

    static ByteBuf createByteBufForRead(byte[] data) {
        ByteBuf bytebuf = Unpooled.wrappedBuffer(data);
        bytebuf.readerIndex(0);
        return bytebuf;
    }
}
