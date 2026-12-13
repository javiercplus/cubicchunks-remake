package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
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
import org.junit.jupiter.api.io.TempDir;

class CubeRegionStorageTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void persistsExtremeHeightCubesToDisk(@TempDir Path dir) throws IOException {
        CubeRegionStorage storage = new CubeRegionStorage(dir);
        CloPos highPos = CloPos.cube(0, 512 >> 5, 0);
        CloPos lowPos = CloPos.cube(0, -256 >> 5, 0);

        LevelCube high = new LevelCube(highPos, factory);
        high.setBlockState(1, 512 & 31, 2, Blocks.GOLD_BLOCK.defaultBlockState());
        LevelCube low = new LevelCube(lowPos, factory);
        low.setBlockState(3, -256 & 31, 4, Blocks.DIAMOND_BLOCK.defaultBlockState());

        HolderLookup.Provider provider = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        storage.save(high, provider);
        storage.save(low, provider);

        LevelCube highLoaded = storage.load(highPos, factory, provider);
        LevelCube lowLoaded = storage.load(lowPos, factory, provider);
        assertNotNull(highLoaded);
        assertNotNull(lowLoaded);
        assertEquals(Blocks.GOLD_BLOCK.defaultBlockState(), highLoaded.getBlockState(1, 512 & 31, 2));
        assertEquals(Blocks.DIAMOND_BLOCK.defaultBlockState(), lowLoaded.getBlockState(3, -256 & 31, 4));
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
