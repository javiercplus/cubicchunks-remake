package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.storage.CubeRegionStorage;
import io.github.opencubicchunks.cubicchunks.world.level.cube.storage.CubeWriteQueue;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.levelgen.NoiseColumn;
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

/** Regression and performance tests for column LRU caching, light fast-paths, and batch cube I/O. */
class CubicPerformanceTest {
    private static RegistryAccess registryAccess;
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        registryAccess = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        factory = createFactory();
    }

    @Test
    void columnCacheIsBoundedLruAndDeterministicAcrossVerticalCubes() {
        CubicColumnCache cache = new CubicColumnCache(64);
        CubicColumnCache.ColumnData first = new CubicColumnCache.ColumnData(new NoiseColumn[0], new int[]{64});
        cache.put(0, 0, first);

        // Querying 64 vertical cubes in the same (0, 0) column hits the exact same cached entry
        for (int cubeY = -32; cubeY < 32; cubeY++) {
            assertSame(first, cache.get(0, 0));
        }

        // Inserting 128 distinct columns keeps size strictly bounded to 64
        for (int i = 1; i <= 128; i++) {
            cache.put(i, i * 2, new CubicColumnCache.ColumnData(new NoiseColumn[0], new int[]{i}));
        }
        assertEquals(64, cache.size());
        assertNull(cache.get(0, 0), "oldest column must be evicted");
        assertNotNull(cache.get(128, 256), "newest column must remain cached");
    }

    @Test
    void relightEmittersSkipsHomogeneousSectionsAndLightsEmitters() {
        LevelCube cube = new LevelCube(CloPos.cube(0, -100, 0), factory);
        // Fill section 0 with stone and place a glowstone in section 1; sections 2..7 remain all-air
        BlockState stone = Blocks.STONE.defaultBlockState();
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    cube.setBlockState(x, y, z, stone);
                }
            }
        }
        cube.setBlockState(20, 20, 20, Blocks.GLOWSTONE.defaultBlockState());
        CubicLight.relightEmitters(cube);

        assertEquals(0, cube.getBlockLightAt(0, 0, 0));
        assertEquals(15, cube.getBlockLightAt(20, 20, 20));
        assertEquals(14, cube.getBlockLightAt(21, 20, 20));
    }

    @Test
    void batchWriteQueuePersistsAndReloads64CubesWithoutLoss(@TempDir Path dir) throws IOException {
        CubeRegionStorage storage = new CubeRegionStorage(dir);
        CubeWriteQueue queue = new CubeWriteQueue(storage);
        for (int i = 0; i < 64; i++) {
            CloPos pos = CloPos.cube(i & 3, -100 - i, (i >> 2) & 3);
            LevelCube cube = new LevelCube(pos, factory);
            cube.setBlockState(1, 2, 3, Blocks.DIAMOND_BLOCK.defaultBlockState());
            cube.setDirty(true);
            queue.queue(cube, registryAccess);
        }
        queue.flush();
        assertEquals(0, queue.pendingCount());

        for (int i = 0; i < 64; i++) {
            CloPos pos = CloPos.cube(i & 3, -100 - i, (i >> 2) & 3);
            LevelCube loaded = storage.load(pos, factory, registryAccess);
            assertNotNull(loaded, "Cube " + pos + " must be persisted");
            assertEquals(Blocks.DIAMOND_BLOCK.defaultBlockState(), loaded.getBlockState(1, 2, 3));
        }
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
        return new PalettedContainerFactory(blockStrategy, air, blockCodec, biome, biomeStrategy, null, biomeStrategy, null);
    }
}
