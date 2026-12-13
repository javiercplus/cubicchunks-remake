package io.github.opencubicchunks.cubicchunks.world.level.cube;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cc_core.utils.Coords;
import io.github.opencubicchunks.cc_core.world.heightmap.HeightmapStorage;
import io.github.opencubicchunks.cc_core.world.heightmap.surfacetrackertree.SurfaceTrackerLeaf;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;

/**
 * Concrete cube backed by {@code DIAMETER_IN_SECTIONS^3} {@link LevelChunkSection}s
 * (8 sections / 32x32x32 blocks with the default diameter of 2).
 */
public class LevelCube implements CubeAccess {
    public static final int SIZE = CubicConstants.DIAMETER_IN_BLOCKS;
    public static final int MAX_LOCAL = SIZE - 1;
    public static final int SECTIONS_PER_AXIS = CubicConstants.DIAMETER_IN_SECTIONS;
    public static final int SECTION_MASK = 15;
    private static final Heightmap.Types[] HEIGHTMAP_TYPES = Heightmap.Types.values();

    private final CloPos pos;
    private final PalettedContainerFactory factory;
    private final LevelChunkSection[] sections = new LevelChunkSection[CubicConstants.SECTION_COUNT];
    private final PalettedContainer<Holder<Biome>>[] biomes = new PalettedContainer[CubicConstants.SECTION_COUNT];
    private final Map<BlockPos, BlockEntity> blockEntities = new HashMap<>();
    private final SurfaceTrackerLeaf[][] heightmapLeaves = new SurfaceTrackerLeaf[HEIGHTMAP_TYPES.length][CubicConstants.CHUNK_COUNT];
    private final SurfaceTrackerLeaf[] lightHeightmapLeaves = new SurfaceTrackerLeaf[CubicConstants.CHUNK_COUNT];
    private final DataLayer[] blockLight = new DataLayer[CubicConstants.SECTION_COUNT];
    private final DataLayer[] skyLight = new DataLayer[CubicConstants.SECTION_COUNT];
    private final int[] heightmap = new int[SIZE * SIZE];
    private CubeStatus status = CubeStatus.FULL;
    /** True when the cube differs from what is on disk and needs persisting. */
    private boolean dirty = true;
    @Nullable private HeightmapStorage heightmapStorage;

    public LevelCube(CloPos pos, PalettedContainerFactory factory) {
        if (!pos.isCube()) {
            throw new IllegalArgumentException("LevelCube requires a cube CloPos, got column: " + pos);
        }
        this.pos = pos;
        this.factory = factory;
        Arrays.fill(this.heightmap, Integer.MIN_VALUE);
        for (int i = 0; i < this.sections.length; i++) {
            this.biomes[i] = factory.createForBiomes();
            this.sections[i] = new LevelChunkSection(factory.createForBlockStates(), this.biomes[i]);
            this.blockLight[i] = new DataLayer();
            this.skyLight[i] = new DataLayer();
        }
    }

    public PalettedContainerFactory getFactory() {
        return this.factory;
    }

    public PalettedContainer<Holder<Biome>> getBiomes(int sectionX, int sectionY, int sectionZ) {
        return this.biomes[sectionIndex(sectionX, sectionY, sectionZ)];
    }

    @Override
    public CloPos getCloPos() {
        return this.pos;
    }

    @Override
    public LevelChunkSection[] getSections() {
        return this.sections;
    }

    @Override
    public LevelChunkSection getSection(int sectionX, int sectionY, int sectionZ) {
        checkSection(sectionX, sectionY, sectionZ);
        return this.sections[Coords.blockToIndex(sectionX << 4, sectionY << 4, sectionZ << 4)];
    }

    @Override
    public BlockState getBlockState(int localX, int localY, int localZ) {
        checkLocal(localX, localY, localZ);
        return sectionFor(localX, localY, localZ).getBlockState(localX & SECTION_MASK, localY & SECTION_MASK, localZ & SECTION_MASK);
    }

    @Override
    public BlockState setBlockState(int localX, int localY, int localZ, BlockState state) {
        checkLocal(localX, localY, localZ);
        BlockState old = sectionFor(localX, localY, localZ)
                .setBlockState(localX & SECTION_MASK, localY & SECTION_MASK, localZ & SECTION_MASK, state);
        if (old != state) {
            this.dirty = true;
            int globalY = this.pos.getY() * SIZE + localY;
            if (!this.blockEntities.isEmpty()) {
                BlockPos worldPos = new BlockPos(
                        this.pos.getX() * SIZE + localX,
                        globalY,
                        this.pos.getZ() * SIZE + localZ);
                BlockEntity existing = this.blockEntities.get(worldPos);
                if (existing != null && (!state.hasBlockEntity() || !existing.isValidBlockState(state))) {
                    this.removeBlockEntity(worldPos);
                }
            }
            int heightIndex = localX + localZ * SIZE;
            if (!state.isAir() && globalY > this.heightmap[heightIndex]) {
                this.heightmap[heightIndex] = globalY;
            } else if (state.isAir() && globalY == this.heightmap[heightIndex]) {
                this.heightmap[heightIndex] = Integer.MIN_VALUE;
            }
            int column = Coords.columnToColumnIndex(localX >> 4, localZ >> 4);
            for (int type = 0; type < this.heightmapLeaves.length; type++) {
                SurfaceTrackerLeaf leaf = this.heightmapLeaves[type][column];
                if (leaf != null) {
                    leaf.onSetBlock(localX, globalY, localZ,
                            heightmapType -> HEIGHTMAP_TYPES[heightmapType].isOpaque().test(state));
                }
            }
            SurfaceTrackerLeaf lightLeaf = this.lightHeightmapLeaves[column];
            if (lightLeaf != null) {
                lightLeaf.onSetBlock(localX, globalY, localZ, heightmapType -> false);
            }
        }
        return old;
    }

    @Override
    public FluidState getFluidState(int localX, int localY, int localZ) {
        checkLocal(localX, localY, localZ);
        return sectionFor(localX, localY, localZ).getFluidState(localX & SECTION_MASK, localY & SECTION_MASK, localZ & SECTION_MASK);
    }

    @Override
    public Holder<Biome> getNoiseBiome(int localX, int localY, int localZ) {
        checkBiomeLocal(localX, localY, localZ);
        return sectionFor(localX << 2, localY << 2, localZ << 2).getNoiseBiome(localX, localY, localZ);
    }

    public void setNoiseBiome(int localX, int localY, int localZ, Holder<Biome> biome) {
        checkLocal(localX, localY, localZ);
        int sectionIndex = Coords.blockToIndex(localX, localY, localZ);
        this.biomes[sectionIndex].set((localX & SECTION_MASK) >> 2, (localY & SECTION_MASK) >> 2, (localZ & SECTION_MASK) >> 2, biome);
    }

    public Holder<Biome> getBiomeAt(int localX, int localY, int localZ) {
        checkLocal(localX, localY, localZ);
        int sectionIndex = Coords.blockToIndex(localX, localY, localZ);
        return this.biomes[sectionIndex].get((localX & SECTION_MASK) >> 2, (localY & SECTION_MASK) >> 2, (localZ & SECTION_MASK) >> 2);
    }

    @Override
    public boolean isEmpty() {
        for (LevelChunkSection section : this.sections) {
            if (!section.hasOnlyAir()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return Collections.unmodifiableMap(this.blockEntities);
    }

    @Override
    @Nullable
    public BlockEntity getBlockEntity(BlockPos worldPos) {
        return this.blockEntities.get(worldPos);
    }

    @Override
    public void setBlockEntity(BlockEntity blockEntity) {
        this.blockEntities.put(blockEntity.getBlockPos().immutable(), blockEntity);
    }

    @Override
    public void removeBlockEntity(BlockPos worldPos) {
        BlockEntity removed = this.blockEntities.remove(worldPos);
        if (removed != null) {
            removed.setRemoved();
        }
    }

    public void setHeightmapStorage(@Nullable HeightmapStorage storage) {
        this.heightmapStorage = storage;
    }

    @Nullable
    public HeightmapStorage getHeightmapStorage() {
        return this.heightmapStorage;
    }

    public SurfaceTrackerLeaf[][] getHeightmapLeaves() {
        return this.heightmapLeaves;
    }

    public SurfaceTrackerLeaf[] getLightHeightmapLeaves() {
        return this.lightHeightmapLeaves;
    }

    @Override
    public void sectionLoaded(SurfaceTrackerLeaf leaf, int localSectionX, int localSectionZ) {
        int column = Coords.columnToColumnIndex(localSectionX, localSectionZ);
        if (leaf.getRawType() == -1) {
            this.lightHeightmapLeaves[column] = leaf;
        } else {
            this.heightmapLeaves[leaf.getRawType()][column] = leaf;
        }
    }

    @Override
    public void unloadSource(HeightmapStorage storage) {
        for (int column = 0; column < this.heightmapLeaves[0].length; column++) {
            int localSectionX = Coords.columnIndexToLocalX(column);
            int localSectionZ = Coords.columnIndexToLocalZ(column);
            int sectionX = this.pos.getX() * SECTIONS_PER_AXIS + localSectionX;
            int sectionZ = this.pos.getZ() * SECTIONS_PER_AXIS + localSectionZ;
            for (SurfaceTrackerLeaf[] leaves : this.heightmapLeaves) {
                SurfaceTrackerLeaf leaf = leaves[column];
                if (leaf != null) {
                    leaf.sourceUnloaded(sectionX, sectionZ, storage);
                    leaves[column] = null;
                }
            }
            SurfaceTrackerLeaf light = this.lightHeightmapLeaves[column];
            if (light != null) {
                light.sourceUnloaded(sectionX, sectionZ, storage);
                this.lightHeightmapLeaves[column] = null;
            }
        }
    }

    @Override
    public int getHighest(int localX, int localZ, byte heightmapType) {
        checkLocalXZ(localX, localZ);
        if (heightmapType >= 0 && heightmapType < HEIGHTMAP_TYPES.length) {
            int column = Coords.columnToColumnIndex(localX >> 4, localZ >> 4);
            SurfaceTrackerLeaf leaf = this.heightmapLeaves[heightmapType][column];
            if (leaf != null) {
                return leaf.getHeight(localX, localZ);
            }
        }
        int stored = this.heightmap[localX + localZ * SIZE];
        if (stored != Integer.MIN_VALUE) {
            return stored;
        }
        for (int y = MAX_LOCAL; y >= 0; y--) {
            if (!getBlockState(localX, y, localZ).isAir()) {
                return this.pos.getY() * SIZE + y;
            }
        }
        return Integer.MIN_VALUE;
    }

    @Override
    public int getSourceY() {
        return this.pos.getY();
    }

    /** Block light nibble at cube-local coordinates {@code [0, SIZE)}. */
    public int getBlockLightAt(int localX, int localY, int localZ) {
        DataLayer layer = this.blockLight[Coords.blockToIndex(localX, localY, localZ)];
        return layer == null ? 0 : layer.get(localX & SECTION_MASK, localY & SECTION_MASK, localZ & SECTION_MASK);
    }

    /** Writes a block light nibble at cube-local coordinates, allocating the layer on demand. */
    public void setBlockLightAt(int localX, int localY, int localZ, int value) {
        int index = Coords.blockToIndex(localX, localY, localZ);
        DataLayer layer = this.blockLight[index];
        if (layer == null) {
            layer = new DataLayer();
            this.blockLight[index] = layer;
        }
        layer.set(localX & SECTION_MASK, localY & SECTION_MASK, localZ & SECTION_MASK, value & 0xF);
    }

    /** Sky light nibble at cube-local coordinates {@code [0, SIZE)}. */
    public int getSkyLightAt(int localX, int localY, int localZ) {
        DataLayer layer = this.skyLight[Coords.blockToIndex(localX, localY, localZ)];
        return layer == null ? 0 : layer.get(localX & SECTION_MASK, localY & SECTION_MASK, localZ & SECTION_MASK);
    }

    public DataLayer getBlockLight(int sectionX, int sectionY, int sectionZ) {
        return this.blockLight[sectionIndex(sectionX, sectionY, sectionZ)];
    }

    public DataLayer getSkyLight(int sectionX, int sectionY, int sectionZ) {
        return this.skyLight[sectionIndex(sectionX, sectionY, sectionZ)];
    }

    public DataLayer getBlockLightByIndex(int index) {
        return this.blockLight[index];
    }

    public DataLayer getSkyLightByIndex(int index) {
        return this.skyLight[index];
    }

    public void setBlockLightByIndex(int index, DataLayer layer) {
        this.blockLight[index] = layer;
    }

    public void setSkyLightByIndex(int index, DataLayer layer) {
        this.skyLight[index] = layer;
    }

    public void setBlockLight(int sectionX, int sectionY, int sectionZ, DataLayer layer) {
        this.blockLight[sectionIndex(sectionX, sectionY, sectionZ)] = layer;
    }

    public void setSkyLight(int sectionX, int sectionY, int sectionZ, DataLayer layer) {
        this.skyLight[sectionIndex(sectionX, sectionY, sectionZ)] = layer;
    }

    private static int sectionIndex(int sectionX, int sectionY, int sectionZ) {
        return Coords.blockToIndex(sectionX << 4, sectionY << 4, sectionZ << 4);
    }

    public int[] getHeightmap() {
        return this.heightmap.clone();
    }

    public void setHeightmap(int[] values) {
        if (values.length != this.heightmap.length) {
            throw new IllegalArgumentException("Expected " + this.heightmap.length + " height values, got " + values.length);
        }
        System.arraycopy(values, 0, this.heightmap, 0, values.length);
    }

    public CubeStatus getStatus() {
        return this.status;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void setStatus(CubeStatus status) {
        this.status = status;
    }

    public void updateStatus(CubeStatus status) {
        if (status.isOrAfter(this.status)) {
            this.status = status;
        }
    }

    private LevelChunkSection sectionFor(int localX, int localY, int localZ) {
        return this.sections[Coords.blockToIndex(localX, localY, localZ)];
    }

    private static void checkLocal(int x, int y, int z) {
        if (x < 0 || x >= SIZE || y < 0 || y >= SIZE || z < 0 || z >= SIZE) {
            throw new IndexOutOfBoundsException("Local cube coordinates out of range: " + x + ", " + y + ", " + z);
        }
    }

    private static void checkLocalXZ(int x, int z) {
        if (x < 0 || x >= SIZE || z < 0 || z >= SIZE) {
            throw new IndexOutOfBoundsException("Local cube XZ out of range: " + x + ", " + z);
        }
    }

    private static void checkBiomeLocal(int localX, int localY, int localZ) {
        if (localX < 0 || localX > 3 || localY < 0 || localY > 3 || localZ < 0 || localZ > 3) {
            throw new IndexOutOfBoundsException("Local biome coordinates out of range: " + localX + ", " + localY + ", " + localZ);
        }
    }

    private static void checkSection(int x, int y, int z) {
        if (x < 0 || x >= SECTIONS_PER_AXIS || y < 0 || y >= SECTIONS_PER_AXIS || z < 0 || z >= SECTIONS_PER_AXIS) {
            throw new IndexOutOfBoundsException("Local section coordinates out of range: " + x + ", " + y + ", " + z);
        }
    }
}
