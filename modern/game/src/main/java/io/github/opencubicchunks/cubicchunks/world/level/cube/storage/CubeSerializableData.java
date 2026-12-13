package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import java.util.ArrayList;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeStatus;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainerRO;

/**
 * Base NBT serialization for a 3D cube. It stores per-section block-state ids
 * (16x16x16 = 4096 ints), cube status and heightmap. Biomes/light persistence
 * is intentionally left for the next storage iteration.
 */
public final class CubeSerializableData {
    private static final int SECTION_BLOCKS = 4096;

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
        for (BlockEntity blockEntity : cube.getBlockEntities().values()) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("pos", blockEntity.getBlockPos().asLong());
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
            BlockPos pos = BlockPos.of(entry.getLongOr("pos", 0L));
            Tag dataTag = entry.get("data");
            if (!(dataTag instanceof CompoundTag data)) {
                continue;
            }
            BlockState state = cube.getBlockState(pos.getX() & mask, pos.getY() & mask, pos.getZ() & mask);
            BlockEntity blockEntity = BlockEntity.loadStatic(pos, state, data, provider);
            if (blockEntity != null) {
                cube.setBlockEntity(blockEntity);
            }
        }
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("x", this.pos.getX());
        tag.putInt("y", this.pos.getY());
        tag.putInt("z", this.pos.getZ());
        tag.putString("status", this.status.name());
        tag.putIntArray("heightmap", this.heightmap);

        ListTag sectionList = new ListTag();
        for (SectionData3D data : this.sections) {
            CompoundTag sectionTag = new CompoundTag();
            sectionTag.putInt("sx", data.sx());
            sectionTag.putInt("sy", data.sy());
            sectionTag.putInt("sz", data.sz());
            sectionTag.put("blocks", writeBlocks(data.section()));
            if (this.factory.biomeContainerCodec() != null && data.biomes() != null) {
                sectionTag.put("biomes", writeBiomes(data.biomes()));
            }
            sectionTag.putByteArray("blockLight", data.blockLight().getData());
            sectionTag.putByteArray("skyLight", data.skyLight().getData());
            sectionList.add(sectionTag);
        }
        tag.put("sections", sectionList);
        return tag;
    }

    public static LevelCube parse(CompoundTag tag, PalettedContainerFactory factory) {
        return parse(tag, factory, null);
    }

    public static LevelCube parse(CompoundTag tag, PalettedContainerFactory factory, HolderLookup.Provider provider) {
        CloPos pos = CloPos.cube(
                tag.getIntOr("x", 0),
                tag.getIntOr("y", 0),
                tag.getIntOr("z", 0));
        LevelCube cube = new LevelCube(pos, factory);
        try {
            cube.setStatus(CubeStatus.valueOf(tag.getStringOr("status", CubeStatus.FULL.name())));
        } catch (IllegalArgumentException ignored) {
            cube.setStatus(CubeStatus.FULL);
        }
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
                int x = index & 15;
                int z = (index >> 4) & 15;
                int y = (index >> 8) & 15;
                section.setBlockState(x, y, z, state);
            }
        }
        blockEntitiesFromTag(cube, tag.getListOrEmpty("blockEntities"), provider);
        return cube;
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

    private static ListTag writeBlocks(LevelChunkSection section) {
        ListTag blocks = new ListTag();
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockState state = section.getBlockState(x, y, z);
                    if (state.isAir()) {
                        continue;
                    }
                    CompoundTag blockTag = new CompoundTag();
                    blockTag.putShort("pos", (short) ((y << 8) | (z << 4) | x));
                    blockTag.put("state", BlockState.CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow());
                    blocks.add(blockTag);
                }
            }
        }
        return blocks;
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
