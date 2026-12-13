package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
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

class CubicUndergroundStructuresTest {
    private static final long SEED = 0xC0FFEE_1234L;
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void undergroundStructuresAppearInDeepCubes() {
        BlockPos mine = null;
        BlockPos dungeon = null;
        BlockPos geode = null;
        BlockPos lava = null;
        BlockPos ancientCity = null;
        BlockPos stronghold = null;
        BlockPos ruinedPortal = null;
        BlockPos trial = null;
        int scanned = 0;
        outer:
        for (int y = -3; y >= -14; y--) {
            for (int x = -14; x <= 14; x++) {
                for (int z = -14; z <= 14; z++) {
                    CloPos pos = CloPos.cube(x, y, z);
                    LevelCube cube = new LevelCube(pos, factory);
                    int placed = CubicUndergroundStructures.generate(cube, SEED, true, 1.0D);
                    if (placed == 0) {
                        continue;
                    }
                    scanned++;
                    boolean[] flags = scan(cube);
                    if (mine == null && flags[0]) {
                        mine = new BlockPos(x, y, z);
                    }
                    if (dungeon == null && flags[1]) {
                        dungeon = new BlockPos(x, y, z);
                    }
                    if (geode == null && flags[2]) {
                        geode = new BlockPos(x, y, z);
                    }
                    if (lava == null && flags[3]) {
                        lava = new BlockPos(x, y, z);
                    }
                    if (ancientCity == null && flags[4]) {
                        ancientCity = new BlockPos(x, y, z);
                    }
                    if (stronghold == null && flags[5]) {
                        stronghold = new BlockPos(x, y, z);
                    }
                    if (ruinedPortal == null && flags[6]) {
                        ruinedPortal = new BlockPos(x, y, z);
                    }
                    if (trial == null && flags[7]) {
                        trial = new BlockPos(x, y, z);
                    }
                    if (mine != null && dungeon != null && geode != null && lava != null
                            && ancientCity != null && stronghold != null && ruinedPortal != null
                            && trial != null) {
                        break outer;
                    }
                }
            }
        }

        assertNotNull(mine, "expected at least one abandoned mineshaft (planks/rails/fences); scanned " + scanned);
        assertNotNull(dungeon, "expected at least one monster room (spawner + chests); scanned " + scanned);
        assertNotNull(geode, "expected at least one amethyst geode (calcite + amethyst); scanned " + scanned);
        assertNotNull(lava, "expected at least one underground lava lake; scanned " + scanned);
        assertNotNull(ancientCity, "expected at least one ancient city (reinforced deepslate + sculk); scanned " + scanned);
        assertNotNull(stronghold, "expected at least one stronghold (end portal frame + stone bricks); scanned " + scanned);
        assertNotNull(ruinedPortal, "expected at least one ruined portal (crying obsidian + netherrack); scanned " + scanned);
        assertNotNull(trial, "expected at least one trial chamber (tuff bricks); scanned " + scanned);

        // Disabling the toggle must produce an empty cube at the same coordinates.
        for (BlockPos coord : new BlockPos[] {mine, dungeon, geode, lava, ancientCity, stronghold, ruinedPortal, trial}) {
            LevelCube disabled = new LevelCube(CloPos.cube(coord.getX(), coord.getY(), coord.getZ()), factory);
            int placed = CubicUndergroundStructures.generate(disabled, SEED, false, 1.0D);
            assertTrue(placed == 0, "disabled generator must place nothing");
            assertTrue(disabled.isEmpty(), "disabled generator must leave the cube empty");
        }
    }

    @Test
    void undergroundStructuresRespectVanillaRange() {
        // Cubes are LevelCube.SIZE blocks tall (32 by default), so derive the cubeY boundary
        // from the size instead of assuming 16. A cube qualifies for structures only when its
        // top is at or below Y=-64: originY + SIZE <= -64.
        int size = LevelCube.SIZE;
        int vanillaFloor = -64;
        int firstDeepCubeY = Math.floorDiv(vanillaFloor - size, size);
        assertTrue(firstDeepCubeY * size + size <= vanillaFloor,
                "first deep cube must fit entirely below the vanilla floor");
        assertTrue((firstDeepCubeY + 1) * size + size > vanillaFloor,
                "the next cube up must touch the vanilla band");

        // Every cube at or above the vanilla floor (Y >= -64 up through the band) is untouched.
        for (int y = firstDeepCubeY + 1; y <= firstDeepCubeY + 10; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    LevelCube cube = new LevelCube(CloPos.cube(x, y, z), factory);
                    int placed = CubicUndergroundStructures.generate(cube, SEED, true, 4.0D);
                    assertTrue(placed == 0,
                            "vanilla-range cube " + x + "," + y + "," + z + " must not be modified");
                    assertTrue(cube.isEmpty(),
                            "vanilla-range cube " + x + "," + y + "," + z + " must stay empty");
                }
            }
        }

        // Strictly below -64 structures must still generate.
        int placedBelow = 0;
        for (int y = firstDeepCubeY; y >= firstDeepCubeY - 8 && placedBelow == 0; y--) {
            for (int x = -8; x <= 8 && placedBelow == 0; x++) {
                for (int z = -8; z <= 8; z++) {
                    LevelCube cube = new LevelCube(CloPos.cube(x, y, z), factory);
                    placedBelow += CubicUndergroundStructures.generate(cube, SEED, true, 1.0D);
                    if (placedBelow > 0) {
                        break;
                    }
                }
            }
        }
        assertTrue(placedBelow > 0, "structures must still generate strictly below Y=-64");
    }

    @Test
    void configExposesUndergroundStructureToggleAndFrequency() {
        CubicChunksConfig config = CubicChunksConfig.defaults();
        assertTrue(config.generateUndergroundStructures(), "default enabled");
        config.setGenerateUndergroundStructures(false);
        assertFalse(config.generateUndergroundStructures());
        config.setUndergroundStructureFrequency(2.0D);
        assertTrue(config.undergroundStructureFrequency() == 2.0D);
        config.setUndergroundStructureFrequency(-5.0D);
        assertTrue(config.undergroundStructureFrequency() == 0.0D);
        config.setUndergroundStructureFrequency(99.0D);
        assertTrue(config.undergroundStructureFrequency() == 4.0D);
        assertTrue(config.generateUndergroundBiomes(), "biomes default enabled");
        config.setGenerateUndergroundBiomes(false);
        assertFalse(config.generateUndergroundBiomes());
        assertTrue(config.undergroundOreDensity() == 1.0D, "ore density default 1.0");
        config.setUndergroundOreDensity(5.0D);
        assertTrue(config.undergroundOreDensity() == 5.0D);
        config.setUndergroundOreDensity(-2.0D);
        assertTrue(config.undergroundOreDensity() == 0.0D);
        config.setUndergroundOreDensity(99.0D);
        assertTrue(config.undergroundOreDensity() == 5.0D);
    }

    /** @return flags {mineshaft, dungeon, geode, lava, ancientCity, stronghold, ruinedPortal, trial} */
    private static boolean[] scan(LevelCube cube) {
        boolean mine = false;
        boolean dungeon = false;
        boolean calcite = false;
        boolean amethyst = false;
        boolean lava = false;
        boolean reinforced = false;
        boolean sculk = false;
        boolean endFrame = false;
        boolean stoneBricks = false;
        boolean cryingObsidian = false;
        boolean netherrack = false;
        boolean tuffBricks = false;
        for (int y = 0; y < LevelCube.SIZE; y++) {
            for (int x = 0; x < LevelCube.SIZE; x++) {
                for (int z = 0; z < LevelCube.SIZE; z++) {
                    BlockState s = cube.getBlockState(x, y, z);
                    Block b = s.getBlock();
                    if (b == Blocks.RAIL || b == Blocks.OAK_FENCE
                            || b == Blocks.OAK_PLANKS || b == Blocks.DARK_OAK_PLANKS) {
                        mine = true;
                    }
                    if (b == Blocks.SPAWNER) {
                        dungeon = true;
                    }
                    if (b == Blocks.CALCITE) {
                        calcite = true;
                    }
                    if (b == Blocks.AMETHYST_BLOCK || b == Blocks.BUDDING_AMETHYST) {
                        amethyst = true;
                    }
                    if (b == Blocks.LAVA) {
                        lava = true;
                    }
                    if (b == Blocks.REINFORCED_DEEPSLATE) {
                        reinforced = true;
                    }
                    if (b == Blocks.SCULK || b == Blocks.SCULK_VEIN
                            || b == Blocks.SCULK_SENSOR || b == Blocks.SCULK_SHRIEKER) {
                        sculk = true;
                    }
                    if (b == Blocks.END_PORTAL_FRAME) {
                        endFrame = true;
                    }
                    if (b == Blocks.STONE_BRICKS) {
                        stoneBricks = true;
                    }
                    if (b == Blocks.CRYING_OBSIDIAN) {
                        cryingObsidian = true;
                    }
                    if (b == Blocks.NETHERRACK) {
                        netherrack = true;
                    }
                    if (b == Blocks.TUFF_BRICKS) {
                        tuffBricks = true;
                    }
                }
            }
        }
        return new boolean[] {
                mine, dungeon, calcite && amethyst, lava,
                reinforced && sculk, endFrame && stoneBricks,
                cryingObsidian && netherrack, tuffBricks
        };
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
