package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeStatus;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CubeSerializableDataTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void roundTripsSectionsStatusAndHeightmap() {
        LevelCube cube = new LevelCube(CloPos.cube(1, 2, 3), factory);
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        cube.setBlockState(0, 0, 0, stone);
        cube.setBlockState(16, 0, 0, dirt);
        cube.setBlockState(0, 16, 0, gold);
        cube.setBlockState(0, 0, 16, Blocks.DIAMOND_BLOCK.defaultBlockState());
        cube.setBlockLight(0, 0, 0, lightLayer(15, 1, 2, 3));
        cube.setSkyLight(0, 0, 0, lightLayer(12, 4, 5, 6));
        cube.setStatus(CubeStatus.FEATURES);
        LevelCube loaded = CubeSerializableData.parse(CubeSerializableData.copyOf(cube).write(), factory);

        assertEquals(stone, loaded.getBlockState(0, 0, 0));
        assertEquals(dirt, loaded.getBlockState(16, 0, 0));
        assertEquals(gold, loaded.getBlockState(0, 16, 0));
        assertEquals(Blocks.DIAMOND_BLOCK.defaultBlockState(), loaded.getBlockState(0, 0, 16));
        assertEquals(CubeStatus.FEATURES, loaded.getStatus());
        assertEquals(15, loaded.getBlockLight(0, 0, 0).get(1, 2, 3));
        assertEquals(12, loaded.getSkyLight(0, 0, 0).get(4, 5, 6));
        assertArrayEquals(cube.getHeightmap(), loaded.getHeightmap());
    }

    private static DataLayer lightLayer(int value, int x, int y, int z) {
        DataLayer layer = new DataLayer();
        layer.set(x, y, z, value);
        return layer;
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
}
