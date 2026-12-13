package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.opencubicchunks.cc_core.world.heightmap.surfacetrackertree.SurfaceTrackerLeaf;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import java.util.Iterator;
import java.util.List;

import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LevelCubeTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    private static PalettedContainerFactory createFactory() {
        Strategy<BlockState> blockStrategy = Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY);
        BlockState air = Blocks.AIR.defaultBlockState();
        var blockCodec = PalettedContainer.codecRW(BlockState.CODEC, blockStrategy, air);

        Holder<Biome> biome = Holder.direct(null);
        IdMap<Holder<Biome>> biomeIds = new IdMap<>() {
            @Override public int getId(Holder<Biome> value) {
                return 0;
            }

            @Override public Holder<Biome> byId(int id) {
                return biome;
            }

            @Override public int size() {
                return 1;
            }

            @Override public Iterator<Holder<Biome>> iterator() {
                return List.of(biome).iterator();
            }
        };
        Strategy<Holder<Biome>> biomeStrategy = Strategy.createForBiomes(biomeIds);
        return new PalettedContainerFactory(blockStrategy, air, blockCodec, biomeStrategy, biome, null);
    }

    @Test
    void readsAndWritesBlocks() {
        LevelCube cube = new LevelCube(CloPos.cube(2, 3, 4), factory);
        assertTrue(cube.isEmpty());

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState old = cube.setBlockState(0, 0, 0, stone);
        assertEquals(Blocks.AIR.defaultBlockState(), old);
        assertEquals(stone, cube.getBlockState(0, 0, 0));
        assertFalse(cube.isEmpty());

        BlockState water = Blocks.WATER.defaultBlockState();
        cube.setBlockState(15, 15, 15, water);
        assertEquals(water, cube.getBlockState(15, 15, 15));
        assertEquals(water.getFluidState(), cube.getFluidState(15, 15, 15));
        assertNotNull(cube.getNoiseBiome(0, 0, 0));
    }

    @Test
    void spansMultipleSections() {
        LevelCube cube = new LevelCube(CloPos.cube(0, 0, 0), factory);
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        cube.setBlockState(0, 0, 0, stone);
        cube.setBlockState(16, 0, 0, dirt);
        cube.setBlockState(0, 16, 0, dirt);
        cube.setBlockState(0, 0, 16, dirt);
        assertEquals(stone, cube.getBlockState(0, 0, 0));
        assertEquals(dirt, cube.getBlockState(16, 0, 0));
        assertEquals(dirt, cube.getBlockState(0, 16, 0));
        assertEquals(dirt, cube.getBlockState(0, 0, 16));
        assertEquals(LevelCube.SECTIONS_PER_AXIS * LevelCube.SECTIONS_PER_AXIS * LevelCube.SECTIONS_PER_AXIS,
                cube.getSections().length);
    }

    @Test
    void notifiesHeightmapLeaf() {
        LevelCube cube = new LevelCube(CloPos.cube(0, 1, 0), factory);
        SurfaceTrackerLeaf leaf = new SurfaceTrackerLeaf(1, null, (byte) 0);
        cube.sectionLoaded(leaf, 0, 0);
        cube.setBlockState(2, 3, 4, Blocks.STONE.defaultBlockState());
        assertEquals(LevelCube.SIZE + 3, cube.getHighest(2, 4, (byte) 0));
    }

    @Test
    void rejectsOutOfBoundsLocalCoordinates() {
        LevelCube cube = new LevelCube(CloPos.cube(0, 0, 0), factory);
        assertThrows(IndexOutOfBoundsException.class, () -> cube.getBlockState(LevelCube.SIZE, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> cube.getBlockState(0, -1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> cube.getNoiseBiome(4, 0, 0));
    }

    @Test
    void heightmapAndGenerationStatus() {
        CloPos pos = CloPos.cube(0, 3, 0);
        ProtoCube cube = new ProtoCube(pos, factory);
        assertEquals(CubeStatus.EMPTY, cube.getStatus());
        cube.updateStatus(CubeStatus.TERRAIN);
        assertEquals(CubeStatus.TERRAIN, cube.getStatus());

        cube.setBlockState(1, 5, 2, Blocks.STONE.defaultBlockState());
        assertEquals(3 * LevelCube.SIZE + 5, cube.getHighest(1, 2, (byte) 0));
        assertEquals(3, cube.getSourceY());
    }
}
