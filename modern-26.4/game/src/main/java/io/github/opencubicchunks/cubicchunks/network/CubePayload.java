package io.github.opencubicchunks.cubicchunks.network;

import java.util.Arrays;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.storage.CubeSerializableData;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeStatus;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;

/**
 * Server -> client full cube using the native binary section codecs
 * ({@link LevelChunkSection#write} = blocks + biomes) instead of sparse NBT.
 */
public record CubePayload(LevelCube cube) implements CustomPacketPayload {
    public static final Type<CubePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("cubichunks_remake", "cube"));

    private static final int FLAG_BLOCK_LIGHT = 1;
    private static final int FLAG_SKY_LIGHT = 2;

    public static final StreamCodec<RegistryFriendlyByteBuf, CubePayload> STREAM_CODEC = StreamCodec.of(
            CubePayload::encode,
            CubePayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, CubePayload payload) {
        LevelCube cube = payload.cube;
        buf.writeLong(cube.getCloPos().asLong());
        buf.writeByte(cube.getStatus().ordinal());
        buf.writeVarInt(cube.getSections().length);
        for (LevelChunkSection section : cube.getSections()) {
            section.write(buf);
        }
        for (int i = 0; i < cube.getSections().length; i++) {
            DataLayer blockLight = cube.getBlockLightByIndex(i);
            DataLayer skyLight = cube.getSkyLightByIndex(i);
            int flags = 0;
            if (blockLight != null && !blockLight.isEmpty()) {
                flags |= FLAG_BLOCK_LIGHT;
            }
            if (skyLight != null && !skyLight.isEmpty()) {
                flags |= FLAG_SKY_LIGHT;
            }
            buf.writeByte(flags);
            if ((flags & FLAG_BLOCK_LIGHT) != 0) {
                writeLight(buf, blockLight);
            }
            if ((flags & FLAG_SKY_LIGHT) != 0) {
                writeLight(buf, skyLight);
            }
        }
        buf.writeVarIntArray(cube.getHeightmap());
        CompoundTag blockEntities = new CompoundTag();
        blockEntities.put("blockEntities", CubeSerializableData.blockEntitiesToTag(cube,
                (HolderLookup.Provider) buf.registries()));
        buf.writeNbt(blockEntities);
    }

    private static CubePayload decode(RegistryFriendlyByteBuf buf) {
        return decodeWithFactory(buf, PalettedContainerFactory.create((RegistryAccess) buf.registries()));
    }

    public static CubePayload decodeWithFactory(RegistryFriendlyByteBuf buf, PalettedContainerFactory factory) {
        CloPos pos = CloPos.fromLong(buf.readLong());
        CubeStatus status = CubeStatus.values()[buf.readByte() & 0xFF];
        int sectionCount = buf.readVarInt();
        LevelCube cube = new LevelCube(pos, factory);
        LevelChunkSection[] sections = cube.getSections();
        if (sectionCount != sections.length) {
            throw new IllegalStateException("Expected " + sections.length + " cube sections, got " + sectionCount);
        }
        for (LevelChunkSection section : sections) {
            section.read(buf);
        }
        for (int i = 0; i < sectionCount; i++) {
            int flags = buf.readByte() & 0xFF;
            if ((flags & FLAG_BLOCK_LIGHT) != 0) {
                cube.setBlockLightByIndex(i, readLight(buf));
            }
            if ((flags & FLAG_SKY_LIGHT) != 0) {
                cube.setSkyLightByIndex(i, readLight(buf));
            }
        }
        cube.setHeightmap(buf.readVarIntArray());
        Tag blockEntityTag = buf.readNbt(NbtAccounter.create(16L * 1024 * 1024));
        if (blockEntityTag instanceof CompoundTag compound) {
            CubeSerializableData.blockEntitiesFromTag(cube, compound.getListOrEmpty("blockEntities"),
                    (HolderLookup.Provider) buf.registries());
        }
        cube.setStatus(status);
        return new CubePayload(cube);
    }

    private static void writeLight(RegistryFriendlyByteBuf buf, DataLayer layer) {
        byte[] data = layer.getData();
        int first = data[0] & 0xFF;
        boolean uniform = true;
        for (int i = 1; i < data.length; i++) {
            if ((data[i] & 0xFF) != first) {
                uniform = false;
                break;
            }
        }
        if (uniform) {
            buf.writeByte(0);
            buf.writeByte(first);
        } else {
            buf.writeByte(1);
            buf.writeByteArray(data);
        }
    }

    private static DataLayer readLight(RegistryFriendlyByteBuf buf) {
        int mode = buf.readByte() & 0xFF;
        if (mode == 0) {
            byte value = buf.readByte();
            byte[] raw = new byte[DataLayer.SIZE];
            Arrays.fill(raw, value);
            return new DataLayer(raw);
        }
        return new DataLayer(buf.readByteArray());
    }

    public static CubePayload of(LevelCube cube) {
        return new CubePayload(cube);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
