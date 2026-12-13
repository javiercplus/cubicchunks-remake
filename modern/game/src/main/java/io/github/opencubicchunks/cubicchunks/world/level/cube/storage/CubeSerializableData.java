package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeStatus;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainerRO;

/**
 * Serialization for a 3D cube.
 *
 * <p>The heavy data (8 paletted sections + biomes + light + heightmap) is packed with the
 * game's own binary section codecs into a single {@code byte[]} stored under
 * {@code ByteArrayTag("Data")}. This avoids the previous sparse per-block NBT (one
 * {@code CompoundTag}+{@code ShortTag} per solid block) that allocated millions of objects
 * for a dense deep cube and caused {@code OutOfMemoryError} when saving on pause. The old
 * sparse {@code sections} list is still parsed for backward compatibility.</p>
 */
public final class CubeSerializableData {
    private static final int FORMAT_VERSION = 1;
    private static final int LIGHT_ABSENT = 0;
    private static final int LIGHT_UNIFORM = 1;
    private static final int LIGHT_RAW = 2;

    private final CloPos pos;
    private final CubeStatus status;
    private final List<SectionData3D> sections;
    private final int[] heightmap;
    private final PalettedContainerFactory factory;
    private final LevelCube cube;

    private CubeSerializableData(CloPos pos, CubeStatus status, List<SectionData3D> sections, int[] heightmap,
                                 PalettedContainerFactory factory, LevelCube cube) {
        this.pos = pos;
        this.status = status;
        this.sections = sections;
        this.heightmap = heightmap;
        this.factory = factory;
        this.cube = cube;
    }

    public static CubeSerializableData copyOf(LevelCube cube) {
        List<SectionData3D> sections = new ArrayList<>();
        for (int sy = 0; sy < LevelCube.SECTIONS_PER_AXIS; sy++) {
            for (int sz = 0; sz < LevelCube.SECTIONS_PER_AXIS; sz++) {
                for (int sx = 0; sx < LevelCube.SECTIONS_PER_AXIS; sx++) {
                    sections.add(new SectionData3D(sx, sy, sz, cube.getSection(sx, sy, sz),
                            cube.getBiomes(sx, sy, sz), cube.getBlockLight(sx, sy, sz), cube.getSkyLight(sx, sy, sz)));
                }
            }
        }
        return new CubeSerializableData(cube.getCloPos(), cube.getStatus(), sections, cube.getHeightmap(),
                cube.getFactory(), cube);
    }

    public CompoundTag write(HolderLookup.Provider provider) {
        CompoundTag tag = write();
        tag.put("blockEntities", blockEntitiesToTag(this.cube, provider));
        return tag;
    }

    public static ListTag blockEntitiesToTag(LevelCube cube, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        int mask = LevelCube.SIZE - 1;
        for (BlockEntity blockEntity : cube.getBlockEntities().values()) {
            BlockPos pos = blockEntity.getBlockPos();
            BlockState state = cube.getBlockState(pos.getX() & mask, pos.getY() & mask, pos.getZ() & mask);
            if (!state.hasBlockEntity() || !blockEntity.isValidBlockState(state)) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putInt("x", pos.getX());
            entry.putInt("y", pos.getY());
            entry.putInt("z", pos.getZ());
            entry.put("data", blockEntity.saveWithFullMetadata(provider));
            list.add(entry);
        }
        return list;
    }

    public static void blockEntitiesFromTag(LevelCube cube, ListTag list, HolderLookup.Provider provider) {
        if (provider == null) {
            return;
        }
        int mask = LevelCube.SIZE - 1;
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompoundOrEmpty(i);
            BlockPos pos = entry.contains("y")
                    ? new BlockPos(entry.getIntOr("x", 0), entry.getIntOr("y", 0), entry.getIntOr("z", 0))
                    : BlockPos.of(entry.getLongOr("pos", 0L));
            Tag dataTag = entry.get("data");
            if (!(dataTag instanceof CompoundTag data)) {
                continue;
            }
            BlockState state = cube.getBlockState(pos.getX() & mask, pos.getY() & mask, pos.getZ() & mask);
            if (!state.hasBlockEntity()) {
                continue;
            }
            BlockEntity blockEntity = BlockEntity.loadStatic(pos, state, data, provider);
            if (blockEntity != null && blockEntity.isValidBlockState(state) && blockEntity.getType().isValid(state)) {
                cube.setBlockEntity(blockEntity);
            }
        }
    }

    /** Compact compound: position/status + one {@code Data} byte[] with all sections. */
    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("x", this.pos.getX());
        tag.putInt("y", this.pos.getY());
        tag.putInt("z", this.pos.getZ());
        tag.putString("status", this.status.name());
        tag.putByteArray("Data", this.encodeSections());
        if (this.factory.biomeContainerCodec() != null) {
            ListTag biomes = new ListTag();
            for (SectionData3D data : this.sections) {
                if (data.biomes() == null) {
                    continue;
                }
                CompoundTag biomeEntry = new CompoundTag();
                biomeEntry.putByte("sx", (byte) data.sx());
                biomeEntry.putByte("sy", (byte) data.sy());
                biomeEntry.putByte("sz", (byte) data.sz());
                biomeEntry.put("data", writeBiomes(data.biomes()));
                biomes.add(biomeEntry);
            }
            tag.put("biomes", biomes);
        }
        return tag;
    }

    private byte[] encodeSections() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeVarInt(FORMAT_VERSION);
            buf.writeVarInt(this.sections.size());
            for (SectionData3D data : this.sections) {
                buf.writeByte(data.sx());
                buf.writeByte(data.sy());
                buf.writeByte(data.sz());
                // Blocks: RLE over global block-state ids (compact for dense deep cubes and
                // independent of the PalettedContainerFactory's palette round-trip).
                writeBlocksRle(buf, data.section());
                writeLight(buf, data.blockLight());
                writeLight(buf, data.skyLight());
            }
            buf.writeVarIntArray(this.heightmap);
            byte[] out = new byte[buf.readableBytes()];
            buf.readBytes(out);
            return out;
        } finally {
            buf.release();
        }
    }

    private static void writeBlocksRle(FriendlyByteBuf buf, LevelChunkSection section) {
        int total = 4096;
        java.util.List<BlockState> palette = new java.util.ArrayList<>();
        java.util.Map<BlockState, Integer> paletteIndex = new java.util.HashMap<>();
        int[] ids = new int[total];
        for (int i = 0; i < total; i++) {
            BlockState state = localState(section, i);
            Integer id = paletteIndex.get(state);
            if (id == null) {
                id = palette.size();
                palette.add(state);
                paletteIndex.put(state, id);
            }
            ids[i] = id;
        }
        buf.writeVarInt(palette.size());
        for (BlockState state : palette) {
            buf.writeNbt(BlockState.CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow());
        }
        int i = 0;
        while (i < total) {
            int value = ids[i];
            int run = 1;
            i++;
            while (i < total && ids[i] == value) {
                run++;
                i++;
            }
            buf.writeVarInt(run);
            buf.writeVarInt(value);
        }
    }

    private static void readBlocksRle(FriendlyByteBuf buf, LevelChunkSection section) {
        int paletteSize = buf.readVarInt();
        BlockState[] palette = new BlockState[paletteSize];
        for (int p = 0; p < paletteSize; p++) {
            palette[p] = BlockState.CODEC.parse(NbtOps.INSTANCE, buf.readNbt(NbtAccounter.unlimitedHeap())).getOrThrow();
        }
        int total = 4096;
        int index = 0;
        while (index < total) {
            int run = buf.readVarInt();
            int value = buf.readVarInt();
            BlockState state = palette[value];
            for (int i = 0; i < run && index < total; i++, index++) {
                section.setBlockState(index & 15, (index >> 8) & 15, (index >> 4) & 15, state);
            }
        }
    }

    private static BlockState localState(LevelChunkSection section, int index) {
        return section.getBlockState(index & 15, (index >> 8) & 15, (index >> 4) & 15);
    }

    private static void writeLight(FriendlyByteBuf buf, DataLayer layer) {
        if (layer == null || layer.isEmpty()) {
            buf.writeByte(LIGHT_ABSENT);
            return;
        }
        byte[] data = layer.getData();
        byte first = data[0];
        boolean uniform = true;
        for (int i = 1; i < data.length; i++) {
            if (data[i] != first) {
                uniform = false;
                break;
            }
        }
        if (uniform) {
            buf.writeByte(LIGHT_UNIFORM);
            buf.writeByte(first);
        } else {
            buf.writeByte(LIGHT_RAW);
            buf.writeByteArray(data);
        }
    }

    private static DataLayer readLight(FriendlyByteBuf buf) {
        int mode = buf.readByte() & 0xFF;
        if (mode == LIGHT_ABSENT) {
            return null;
        }
        if (mode == LIGHT_UNIFORM) {
            byte value = buf.readByte();
            byte[] raw = new byte[DataLayer.SIZE];
            Arrays.fill(raw, value);
            return new DataLayer(raw);
        }
        return new DataLayer(buf.readByteArray());
    }

    public static LevelCube parse(CompoundTag tag, PalettedContainerFactory factory) {
        return parse(tag, factory, null);
    }

    public static LevelCube parse(CompoundTag tag, PalettedContainerFactory factory, HolderLookup.Provider provider) {
        CloPos pos = CloPos.cube(tag.getIntOr("x", 0), tag.getIntOr("y", 0), tag.getIntOr("z", 0));
        LevelCube cube = new LevelCube(pos, factory);
        try {
            cube.setStatus(CubeStatus.valueOf(tag.getStringOr("status", CubeStatus.FULL.name())));
        } catch (IllegalArgumentException ignored) {
            cube.setStatus(CubeStatus.FULL);
        }
        byte[] data = tag.getByteArray("Data").orElse(null);
        if (data != null) {
            decodeSections(cube, data);
            ListTag biomes = tag.getListOrEmpty("biomes");
            for (int i = 0; i < biomes.size(); i++) {
                CompoundTag entry = biomes.getCompoundOrEmpty(i);
                Tag biomeTag = entry.get("data");
                if (biomeTag != null) {
                    readBiomes(cube, entry.getByteOr("sx", (byte) 0), entry.getByteOr("sy", (byte) 0),
                            entry.getByteOr("sz", (byte) 0), biomeTag);
                }
            }
        } else {
            parseSparse(tag, cube);
        }
        blockEntitiesFromTag(cube, tag.getListOrEmpty("blockEntities"), provider);
        cube.setDirty(false);
        return cube;
    }

    private static void decodeSections(LevelCube cube, byte[] data) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            int version = buf.readVarInt();
            int count = buf.readVarInt();
            for (int i = 0; i < count; i++) {
                int sx = buf.readByte();
                int sy = buf.readByte();
                int sz = buf.readByte();
                LevelChunkSection section = cube.getSection(sx, sy, sz);
                readBlocksRle(buf, section);
                DataLayer blockLight = readLight(buf);
                if (blockLight != null) {
                    cube.setBlockLight(sx, sy, sz, blockLight);
                }
                DataLayer skyLight = readLight(buf);
                if (skyLight != null) {
                    cube.setSkyLight(sx, sy, sz, skyLight);
                }
            }
            cube.setHeightmap(buf.readVarIntArray());
        } finally {
            buf.release();
        }
    }

    private static void parseSparse(CompoundTag tag, LevelCube cube) {
        tag.getIntArray("heightmap").ifPresent(cube::setHeightmap);
        ListTag sections = tag.getListOrEmpty("sections");
        for (int i = 0; i < sections.size(); i++) {
            CompoundTag sectionTag = sections.getCompoundOrEmpty(i);
            int sx = sectionTag.getIntOr("sx", 0);
            int sy = sectionTag.getIntOr("sy", 0);
            int sz = sectionTag.getIntOr("sz", 0);
            ListTag blocks = sectionTag.getListOrEmpty("blocks");
            LevelChunkSection section = cube.getSection(sx, sy, sz);
            sectionTag.getByteArray("blockLight").ifPresent(bytes -> cube.setBlockLight(sx, sy, sz, new DataLayer(bytes)));
            sectionTag.getByteArray("skyLight").ifPresent(bytes -> cube.setSkyLight(sx, sy, sz, new DataLayer(bytes)));
            Tag biomeTag = sectionTag.get("biomes");
            if (biomeTag != null) {
                readBiomes(cube, sx, sy, sz, biomeTag);
            }
            for (int j = 0; j < blocks.size(); j++) {
                CompoundTag blockTag = blocks.getCompoundOrEmpty(j);
                int index = blockTag.getShortOr("pos", (short) 0) & 0xFFFF;
                Tag stateTag = blockTag.get("state");
                if (stateTag == null) {
                    continue;
                }
                BlockState state = BlockState.CODEC.parse(NbtOps.INSTANCE, stateTag).getOrThrow();
                section.setBlockState(index & 15, (index >> 8) & 15, (index >> 4) & 15, state);
            }
        }
    }

    private Tag writeBiomes(PalettedContainer<Holder<Biome>> biomes) {
        return this.factory.biomeContainerCodec()
                .encodeStart(NbtOps.INSTANCE, biomes)
                .getOrThrow();
    }

    private static void readBiomes(LevelCube cube, int sx, int sy, int sz, Tag biomeTag) {
        PalettedContainerFactory factory = cube.getFactory();
        if (factory.biomeContainerCodec() == null) {
            return;
        }
        PalettedContainerRO<Holder<Biome>> decoded = factory.biomeContainerCodec()
                .parse(NbtOps.INSTANCE, biomeTag)
                .getOrThrow();
        PalettedContainer<Holder<Biome>> target = cube.getBiomes(sx, sy, sz);
        for (int y = 0; y < 4; y++) {
            for (int z = 0; z < 4; z++) {
                for (int x = 0; x < 4; x++) {
                    target.set(x, y, z, decoded.get(x, y, z));
                }
            }
        }
    }

    public CloPos pos() {
        return this.pos;
    }

    public CubeStatus status() {
        return this.status;
    }

    public record SectionData3D(int sx, int sy, int sz, LevelChunkSection section,
                                PalettedContainer<Holder<Biome>> biomes,
                                DataLayer blockLight, DataLayer skyLight) {
    }
}
