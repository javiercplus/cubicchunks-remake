package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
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

class CubicUndergroundBiomesTest {
    private static final long SEED = 0xC0FFEE_1234L;
    private static PalettedContainerFactory factory;
    /** The biome holder the test factory maps every id to; identity-checkable after assignment. */
    private static Holder<Biome> testBiome;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void allFiveBiomesAppearBelowMinus64() {
        Map<CubicUndergroundBiomes.Type, CloPos> sample = new EnumMap<>(CubicUndergroundBiomes.Type.class);
        outer:
        for (int y = -3; y >= -40; y--) {
            for (int x = -8; x <= 8; x++) {
                for (int z = -8; z <= 8; z++) {
                    CubicUndergroundBiomes.Type type = CubicUndergroundBiomes.biomeType(SEED, x, y, z);
                    sample.putIfAbsent(type, CloPos.cube(x, y, z));
                    if (sample.size() == CubicUndergroundBiomes.Type.values().length) {
                        break outer;
                    }
                }
            }
        }
        assertEquals(CubicUndergroundBiomes.Type.values().length, sample.size(),
                "expected all five underground biomes in the sampled deep region");

        for (Map.Entry<CubicUndergroundBiomes.Type, CloPos> entry : sample.entrySet()) {
            LevelCube cube = new LevelCube(entry.getValue(), factory);
            buildCaveTerrain(cube);
            int placed = CubicUndergroundBiomes.decorate(cube, SEED, true, null);
            if (entry.getKey() == CubicUndergroundBiomes.Type.CLASSIC_CAVES) {
                assertEquals(0, placed, "classic caves must not be decorated");
                assertTrue(!hasAnyBiomeMarker(cube), "classic caves must stay clean");
            } else {
                assertTrue(placed > 0, entry.getKey() + " should decorate a cave cube");
                assertTrue(matchesBiome(entry.getKey(), cube),
                        entry.getKey() + " decoration is missing its signature blocks");
            }
        }
    }

    @Test
    void biomeWeightsAreBalanced() {
        int total = 0;
        Map<CubicUndergroundBiomes.Type, Integer> counts = new EnumMap<>(CubicUndergroundBiomes.Type.class);
        for (CubicUndergroundBiomes.Type type : CubicUndergroundBiomes.Type.values()) {
            counts.put(type, 0);
        }
        for (int cellX = -40; cellX <= 40; cellX++) {
            for (int cellY = -3; cellY >= -24; cellY--) {
                for (int cellZ = -40; cellZ <= 40; cellZ++) {
                    CubicUndergroundBiomes.Type type = CubicUndergroundBiomes.biomeType(SEED, cellX * 2, cellY * 2, cellZ * 2);
                    counts.merge(type, 1, Integer::sum);
                    total++;
                }
            }
        }
        double classic = counts.get(CubicUndergroundBiomes.Type.CLASSIC_CAVES) / (double) total;
        assertTrue(classic >= 0.36D && classic <= 0.50D,
                "classic fraction should be ~40-45%, was " + classic);
        for (CubicUndergroundBiomes.Type type : CubicUndergroundBiomes.Type.values()) {
            if (type == CubicUndergroundBiomes.Type.CLASSIC_CAVES) {
                continue;
            }
            double fraction = counts.get(type) / (double) total;
            assertTrue(fraction >= 0.10D && fraction <= 0.20D,
                    type + " fraction should be ~14-15%, was " + fraction);
        }
    }

    @Test
    void biomeHolderIsWrittenIntoTheSections() {
        CloPos pos = deepCubeOfType(CubicUndergroundBiomes.Type.DEEP_DARK);
        LevelCube cube = new LevelCube(pos, factory);
        buildCaveTerrain(cube);
        Holder<Biome>[] holders = new Holder[CubicUndergroundBiomes.Type.values().length];
        for (int i = 0; i < holders.length; i++) {
            holders[i] = testBiome;
        }
        CubicUndergroundBiomes.decorate(cube, SEED, true, holders);
        for (int y = 0; y < LevelCube.SIZE; y += 8) {
            for (int x = 0; x < LevelCube.SIZE; x += 8) {
                for (int z = 0; z < LevelCube.SIZE; z += 8) {
                    assertEquals(testBiome, cube.getBiomeAt(x, y, z),
                            "biome holder must be stored in the section palette");
                }
            }
        }
    }

    @Test
    void disabledTogglePlacesNothing() {
        CloPos pos = deepCubeOfType(CubicUndergroundBiomes.Type.LUSH_CAVES);
        LevelCube cube = new LevelCube(pos, factory);
        buildCaveTerrain(cube);
        assertEquals(0, CubicUndergroundBiomes.decorate(cube, SEED, false, null));
        assertTrue(!hasAnyBiomeMarker(cube), "disabled biomes must not add any decoration");
    }

    @Test
    void vanillaBandIsNeverTouched() {
        for (int y = -2; y <= 4; y++) {
            LevelCube cube = new LevelCube(CloPos.cube(3, y, 7), factory);
            buildCaveTerrain(cube);
            assertEquals(0, CubicUndergroundBiomes.decorate(cube, SEED, true, null),
                    "cube at Y=" + (y * LevelCube.SIZE) + " is inside/above the vanilla band");
            assertTrue(!hasAnyBiomeMarker(cube), "vanilla-band cube must stay untouched");
        }
    }

    @Test
    void biomesDoNotChangeStructureGeneration() {
        int checked = 0;
        for (int y = -4; y >= -10; y -= 2) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    CloPos pos = CloPos.cube(x, y, z);

                    LevelCube withBiomes = new LevelCube(pos, factory);
                    buildCaveTerrain(withBiomes);
                    CubicUndergroundBiomes.decorate(withBiomes, SEED, true, null);
                    int structuresAfterBiomes = CubicUndergroundStructures.generate(withBiomes, SEED, true, 1.0D);

                    LevelCube plain = new LevelCube(pos, factory);
                    buildCaveTerrain(plain);
                    int structuresAlone = CubicUndergroundStructures.generate(plain, SEED, true, 1.0D);

                    assertEquals(structuresAlone, structuresAfterBiomes,
                            "biome decoration must not change structure placement at " + pos);
                    checked++;
                }
            }
        }
        assertTrue(checked > 0);
    }

    // ---- helpers ---------------------------------------------------------------------

    private static CloPos deepCubeOfType(CubicUndergroundBiomes.Type wanted) {
        for (int y = -3; y >= -40; y--) {
            for (int x = -8; x <= 8; x++) {
                for (int z = -8; z <= 8; z++) {
                    if (CubicUndergroundBiomes.biomeType(SEED, x, y, z) == wanted) {
                        return CloPos.cube(x, y, z);
                    }
                }
            }
        }
        throw new IllegalStateException("no deep cube of type " + wanted);
    }

    /** Solid stone with a central air cavity so every decoration type has cave surfaces. */
    private static void buildCaveTerrain(LevelCube cube) {
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        int size = LevelCube.SIZE;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    cube.setBlockState(x, y, z, stone);
                }
            }
        }
        int lo = size / 4;
        int hi = size - size / 4;
        for (int y = lo; y < hi; y++) {
            for (int x = lo; x < hi; x++) {
                for (int z = lo; z < hi; z++) {
                    cube.setBlockState(x, y, z, air);
                }
            }
        }
    }

    private static boolean hasAnyBiomeMarker(LevelCube cube) {
        for (int y = 0; y < LevelCube.SIZE; y++) {
            for (int x = 0; x < LevelCube.SIZE; x++) {
                for (int z = 0; z < LevelCube.SIZE; z++) {
                    Block b = cube.getBlockState(x, y, z).getBlock();
                    if (isMarker(b)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isMarker(Block b) {
        return b == Blocks.SCULK || b == Blocks.SCULK_VEIN || b == Blocks.SCULK_SENSOR
                || b == Blocks.SCULK_SHRIEKER || b == Blocks.SCULK_CATALYST
                || b == Blocks.POINTED_DRIPSTONE || b == Blocks.DEEPSLATE_COPPER_ORE
                || b == Blocks.RAW_COPPER_BLOCK || b == Blocks.MOSS_BLOCK
                || b == Blocks.CAVE_VINES_PLANT || b == Blocks.CAVE_VINES
                || b == Blocks.SPORE_BLOSSOM || b == Blocks.SULFUR || b == Blocks.SULFUR_BRICKS
                || b == Blocks.POTENT_SULFUR || b == Blocks.CINNABAR
                || b == Blocks.OCHRE_FROGLIGHT || b == Blocks.MAGMA_BLOCK;
    }

    private static boolean matchesBiome(CubicUndergroundBiomes.Type type, LevelCube cube) {
        boolean sculk = false;
        boolean pointed = false;
        boolean copper = false;
        boolean moss = false;
        boolean vines = false;
        boolean blossom = false;
        boolean sulfur = false;
        boolean deposit = false;
        for (int y = 0; y < LevelCube.SIZE; y++) {
            for (int x = 0; x < LevelCube.SIZE; x++) {
                for (int z = 0; z < LevelCube.SIZE; z++) {
                    Block b = cube.getBlockState(x, y, z).getBlock();
                    sculk |= b == Blocks.SCULK || b == Blocks.SCULK_VEIN || b == Blocks.SCULK_SENSOR
                            || b == Blocks.SCULK_SHRIEKER || b == Blocks.SCULK_CATALYST;
                    pointed |= b == Blocks.POINTED_DRIPSTONE;
                    copper |= b == Blocks.DEEPSLATE_COPPER_ORE || b == Blocks.RAW_COPPER_BLOCK;
                    moss |= b == Blocks.MOSS_BLOCK;
                    vines |= b == Blocks.CAVE_VINES_PLANT || b == Blocks.CAVE_VINES;
                    blossom |= b == Blocks.SPORE_BLOSSOM;
                    sulfur |= b == Blocks.SULFUR || b == Blocks.SULFUR_BRICKS
                            || b == Blocks.POTENT_SULFUR || b == Blocks.CINNABAR
                            || b == Blocks.SULFUR_SPIKE;
                    deposit |= b == Blocks.OCHRE_FROGLIGHT || b == Blocks.MAGMA_BLOCK;
                }
            }
        }
        return switch (type) {
            case DEEP_DARK -> sculk;
            case DRIPSTONE_CAVES -> pointed && copper;
            case LUSH_CAVES -> moss && vines && blossom;
            case SULFUR_CAVES -> sulfur && deposit;
            case CLASSIC_CAVES -> !(sculk || pointed || copper || moss || vines || blossom || sulfur || deposit);
        };
    }

    private static PalettedContainerFactory createFactory() {
        Strategy<BlockState> blockStrategy = Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY);
        BlockState air = Blocks.AIR.defaultBlockState();
        var blockCodec = PalettedContainer.codecRW(BlockState.CODEC, blockStrategy, air);

        testBiome = Holder.direct(null);
        IdMap<Holder<Biome>> biomeIds = new IdMap<>() {
            @Override public int getId(Holder<Biome> value) {
                return 0;
            }

            @Override public Holder<Biome> byId(int id) {
                return testBiome;
            }

            @Override public int size() {
                return 1;
            }

            @Override public Iterator<Holder<Biome>> iterator() {
                return List.of(testBiome).iterator();
            }
        };
        Strategy<Holder<Biome>> biomeStrategy = Strategy.createForBiomes(biomeIds);
        return new PalettedContainerFactory(blockStrategy, air, blockCodec, biomeStrategy, testBiome, null);
    }
}
