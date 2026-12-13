package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.storage.CubeRegionStorage;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CubeLayer11Test {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void randomTickSelectorCoversExtremeHeights() {
        LevelCube high = new LevelCube(CloPos.cube(0, 500 >> 5, 0), factory);
        LevelCube low = new LevelCube(CloPos.cube(0, -200 >> 5, 0), factory);

        List<BlockPos> highPositions = new ArrayList<>();
        CubeMap.forEachRandomTickPosition(high, RandomSource.create(1234L), 3, (pos, state) -> highPositions.add(pos));
        assertEquals(8 * 3, highPositions.size());
        assertTrue(highPositions.stream().allMatch(p -> p.getY() >= 480 && p.getY() <= 511));
        assertTrue(highPositions.stream().allMatch(p -> p.getX() >= 0 && p.getX() <= 31));

        List<BlockPos> lowPositions = new ArrayList<>();
        CubeMap.forEachRandomTickPosition(low, RandomSource.create(99L), 3, (pos, state) -> lowPositions.add(pos));
        assertEquals(8 * 3, lowPositions.size());
        assertTrue(lowPositions.stream().allMatch(p -> p.getY() >= -224 && p.getY() <= -193));
    }

    @Test
    void vegetationIsDeterministicAtExtremeHeights() {
        LevelCube first = grassCube(CloPos.cube(0, 15, 0));
        LevelCube second = grassCube(CloPos.cube(0, 15, 0));
        CubeMap.decorateCube(first, RandomSource.create(42L));
        CubeMap.decorateCube(second, RandomSource.create(42L));

        List<BlockState> a = snapshot(first);
        List<BlockState> b = snapshot(second);
        assertEquals(a, b, "vegetation must be deterministic for a fixed seed");
        assertTrue(a.stream().anyMatch(state -> state.is(Blocks.SHORT_GRASS) || state.is(Blocks.DANDELION)
                || state.is(Blocks.POPPY) || state.is(Blocks.OAK_LOG) || state.is(Blocks.OAK_LEAVES)),
                "expected some vegetation on an exposed grass surface");
    }

    @Test
    void blockEntitiesPersistOnDiskAtExtremeHeights(@TempDir Path dir) throws Exception {
        HolderLookup.Provider provider = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        CubeRegionStorage storage = new CubeRegionStorage(dir);
        verifyChestRoundTrip(storage, provider, new BlockPos(0, 500, 0));
        verifyChestRoundTrip(storage, provider, new BlockPos(0, -200, 0));
    }

    private static void verifyChestRoundTrip(CubeRegionStorage storage, HolderLookup.Provider provider,
                                             BlockPos worldPos) throws Exception {
        int shift = io.github.opencubicchunks.cc_core.api.CubicConstants.SIZE_BITS;
        CloPos cloPos = CloPos.cube(worldPos.getX() >> shift, worldPos.getY() >> shift, worldPos.getZ() >> shift);
        LevelCube cube = new LevelCube(cloPos, factory);
        BlockState chestState = Blocks.CHEST.defaultBlockState();
        int mask = LevelCube.SIZE - 1;
        cube.setBlockState(worldPos.getX() & mask, worldPos.getY() & mask, worldPos.getZ() & mask, chestState);

        ChestBlockEntity chest = new ChestBlockEntity(worldPos, chestState);
        ResourceKey<LootTable> lootTable = ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath("minecraft", "chests/simple_dungeon"));
        chest.setLootTable(lootTable);
        chest.setLootTableSeed(12345L);
        cube.setBlockEntity(chest);
        storage.save(cube, provider);

        LevelCube loaded = storage.load(cloPos, factory, provider);
        assertNotNull(loaded);
        BlockEntity blockEntity = loaded.getBlockEntity(worldPos);
        assertTrue(blockEntity instanceof ChestBlockEntity, "chest should be restored at " + worldPos);
        ChestBlockEntity loadedChest = (ChestBlockEntity) blockEntity;
        assertEquals(lootTable, loadedChest.getLootTable());
        assertEquals(12345L, loadedChest.getLootTableSeed());
    }

    private static LevelCube grassCube(CloPos pos) {
        LevelCube cube = new LevelCube(pos, factory);
        for (int z = 0; z < LevelCube.SIZE; z++) {
            for (int x = 0; x < LevelCube.SIZE; x++) {
                for (int y = 0; y <= 30; y++) {
                    BlockState state = y == 30 ? Blocks.GRASS_BLOCK.defaultBlockState()
                            : y >= 27 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState();
                    cube.setBlockState(x, y, z, state);
                }
            }
        }
        return cube;
    }

    private static List<BlockState> snapshot(LevelCube cube) {
        List<BlockState> states = new ArrayList<>();
        for (int y = 0; y < LevelCube.SIZE; y++) {
            for (int z = 0; z < LevelCube.SIZE; z++) {
                for (int x = 0; x < LevelCube.SIZE; x++) {
                    states.add(cube.getBlockState(x, y, z));
                }
            }
        }
        return states;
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
