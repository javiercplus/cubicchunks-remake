package io.github.opencubicchunks.cubicchunks.world.level.cube;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Deterministic, cube-local 3D underground biomes for cubes strictly below the vanilla floor
 * ({@code originY + SIZE <= -64}). The biome is picked randomly (hash of the 3D region cell and
 * world seed) among {@code DEEP_DARK}, {@code DRIPSTONE_CAVES}, {@code LUSH_CAVES} and
 * {@code SULFUR_CAVES}, independently of {@link CubicUndergroundStructures}.
 *
 * <p>The biome holder is written into every section's biome palette (so it is serialised by
 * {@code CubePayload}/{@code LevelChunkSection.write} and drives F3, fog and mob spawning), and the
 * cave is decorated with that biome's blocks. Because this runs before the structure pass, cave
 * decoration can never block or overwrite the eight underground structure types.</p>
 */
public final class CubicUndergroundBiomes {
    /** Bottom of the vanilla build range; decoration only happens below this. */
    private static final int VANILLA_FLOOR_Y = -64;
    /** Region cell size in cubes (2 cubes = 64 blocks), matching the "~64-96 block" spec. */
    private static final int CELL_CUBES = 2;

    private static final int SIZE = LevelCube.SIZE;

    /** Order must match the {@code biomeHolders} array the caller supplies. */
    public enum Type {
        DEEP_DARK,
        DRIPSTONE_CAVES,
        LUSH_CAVES,
        SULFUR_CAVES,
        /** Plain stone/deepslate cavern: no invasive decoration, just vanilla-like caves. */
        CLASSIC_CAVES
    }

    /** Fraction of regions that are neutral classic caves; the rest is split evenly. */
    private static final double CLASSIC_FRACTION = 0.42D;

    private CubicUndergroundBiomes() {
    }

    /**
     * Decorates {@code cube} if it lies entirely below the vanilla floor and the feature is on.
     *
     * @param biomeHolders optional array indexed by {@link Type#ordinal()} with the real biome
     *                     holders (may contain {@code null} to skip biome assignment, e.g. in tests)
     * @return the number of blocks placed
     */
    public static int decorate(LevelCube cube, long worldSeed, boolean enabled, Holder<Biome>[] biomeHolders) {
        int originY = cube.getCloPos().getY() * SIZE;
        if (!enabled || originY + SIZE > VANILLA_FLOOR_Y) {
            return 0;
        }
        CloPos cp = cube.getCloPos();
        Type type = biomeType(worldSeed, cp.getX(), cp.getY(), cp.getZ());

        if (biomeHolders != null && type.ordinal() < biomeHolders.length && biomeHolders[type.ordinal()] != null) {
            assignBiome(cube, biomeHolders[type.ordinal()]);
        }

        int placed = switch (type) {
            case DEEP_DARK -> deepDark(cube, worldSeed);
            case DRIPSTONE_CAVES -> dripstone(cube, worldSeed);
            case LUSH_CAVES -> lush(cube, worldSeed);
            case SULFUR_CAVES -> sulfur(cube, worldSeed);
            // Classic caves are intentionally left undecorated (fast path, no block scan).
            case CLASSIC_CAVES -> 0;
        };
        if (placed > 0 && (type == Type.LUSH_CAVES || type == Type.SULFUR_CAVES)) {
            // Glow berries / froglights / magma: recompute block light immediately.
            CubicLight.relightEmitters(cube);
        }
        return placed;
    }

    /** Deterministic weighted biome choice for the cube at {@code (cubeX, cubeY, cubeZ)}. */
    public static Type biomeType(long worldSeed, int cubeX, int cubeY, int cubeZ) {
        int cellX = Math.floorDiv(cubeX, CELL_CUBES);
        int cellY = Math.floorDiv(cubeY, CELL_CUBES);
        int cellZ = Math.floorDiv(cubeZ, CELL_CUBES);
        long h = hash(worldSeed, cellX, cellY, cellZ, 0x51AB1E5L);
        double u = unit(h);
        if (u < CLASSIC_FRACTION) {
            return Type.CLASSIC_CAVES;
        }
        // Remaining [CLASSIC_FRACTION, 1) is split evenly across the four special biomes.
        double t = (u - CLASSIC_FRACTION) / (1.0D - CLASSIC_FRACTION);
        int index = Math.min(3, (int) (t * 4.0D));
        return switch (index) {
            case 0 -> Type.DEEP_DARK;
            case 1 -> Type.DRIPSTONE_CAVES;
            case 2 -> Type.LUSH_CAVES;
            default -> Type.SULFUR_CAVES;
        };
    }

    private static void assignBiome(LevelCube cube, Holder<Biome> holder) {
        for (int y = 0; y < SIZE; y += 4) {
            for (int x = 0; x < SIZE; x += 4) {
                for (int z = 0; z < SIZE; z += 4) {
                    cube.setNoiseBiome(x, y, z, holder);
                }
            }
        }
    }

    // ---- DEEP_DARK -------------------------------------------------------------------

    private static int deepDark(LevelCube cube, long seed) {
        int placed = 0;
        int baseX = cube.getCloPos().getX() * SIZE;
        int baseY = cube.getCloPos().getY() * SIZE;
        int baseZ = cube.getCloPos().getZ() * SIZE;
        BlockState sculk = Blocks.SCULK.defaultBlockState();
        BlockState vein = Blocks.SCULK_VEIN.defaultBlockState();
        BlockState sensor = Blocks.SCULK_SENSOR.defaultBlockState();
        BlockState shrieker = Blocks.SCULK_SHRIEKER.defaultBlockState();
        BlockState catalyst = Blocks.SCULK_CATALYST.defaultBlockState();
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                for (int z = 0; z < SIZE; z++) {
                    if (!exposedSolid(cube, x, y, z)) {
                        continue;
                    }
                    double u = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD1L));
                    BlockState state;
                    if (u < 0.30D) {
                        state = sculk;
                    } else if (u < 0.42D) {
                        state = vein;
                    } else if (u < 0.435D) {
                        state = sensor;
                    } else if (u < 0.44D) {
                        state = shrieker;
                    } else if (u < 0.47D) {
                        state = catalyst;
                    } else {
                        continue;
                    }
                    if (cube.setBlockState(x, y, z, state) != null) {
                        placed++;
                    }
                }
            }
        }
        return placed;
    }

    // ---- DRIPSTONE_CAVES -------------------------------------------------------------

    private static int dripstone(LevelCube cube, long seed) {
        int placed = 0;
        int baseX = cube.getCloPos().getX() * SIZE;
        int baseY = cube.getCloPos().getY() * SIZE;
        int baseZ = cube.getCloPos().getZ() * SIZE;
        BlockState dripstone = Blocks.DRIPSTONE_BLOCK.defaultBlockState();
        BlockState stalactite = Blocks.POINTED_DRIPSTONE.defaultBlockState()
                .setValue(SpeleothemBlock.TIP_DIRECTION, Direction.DOWN);
        BlockState stalagmite = Blocks.POINTED_DRIPSTONE.defaultBlockState()
                .setValue(SpeleothemBlock.TIP_DIRECTION, Direction.UP);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                for (int z = 0; z < SIZE; z++) {
                    BlockState state = cube.getBlockState(x, y, z);
                    if (state.isAir() || !state.getFluidState().isEmpty()) {
                        continue;
                    }
                    double u = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD2L));
                    // Abundant copper veins replace deepslate/stone bodies.
                    if (state.is(Blocks.DEEPSLATE) || state.is(Blocks.STONE)) {
                        if (u < 0.010D) {
                            if (cube.setBlockState(x, y, z, Blocks.RAW_COPPER_BLOCK.defaultBlockState()) != null) {
                                placed++;
                            }
                            continue;
                        }
                        if (u < 0.075D) {
                            if (cube.setBlockState(x, y, z,
                                    Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState()) != null) {
                                placed++;
                            }
                            continue;
                        }
                    }
                    boolean floor = air(cube, x, y + 1, z);
                    boolean ceiling = air(cube, x, y - 1, z);
                    if (floor && u < 0.55D) {
                        if (cube.setBlockState(x, y, z, dripstone) != null) {
                            placed++;
                        }
                        // Stalagmite growing up from the floor.
                        if (unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD3L)) < 0.5D
                                && air(cube, x, y + 1, z)) {
                            if (cube.setBlockState(x, y + 1, z, stalagmite) != null) {
                                placed++;
                            }
                        }
                    } else if (ceiling && unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD4L)) < 0.45D) {
                        // Stalactite hanging from the ceiling into the air cell below.
                        if (air(cube, x, y - 1, z)) {
                            if (cube.setBlockState(x, y - 1, z, stalactite) != null) {
                                placed++;
                            }
                        }
                    }
                    // Small water puddles under stalactites.
                    if (air(cube, x, y + 1, z) && isPocket(cube, x, y + 1, z)
                            && unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD5L)) < 0.08D) {
                        if (cube.setBlockState(x, y + 1, z, Blocks.WATER.defaultBlockState()) != null) {
                            placed++;
                        }
                    }
                }
            }
        }
        return placed;
    }

    // ---- LUSH_CAVES ------------------------------------------------------------------

    private static int lush(LevelCube cube, long seed) {
        int placed = 0;
        int baseX = cube.getCloPos().getX() * SIZE;
        int baseY = cube.getCloPos().getY() * SIZE;
        int baseZ = cube.getCloPos().getZ() * SIZE;
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState carpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState caveVines = Blocks.CAVE_VINES_PLANT.defaultBlockState()
                .setValue(CaveVines.BERRIES, Boolean.TRUE);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                for (int z = 0; z < SIZE; z++) {
                    BlockState state = cube.getBlockState(x, y, z);
                    if (state.isAir() || !state.getFluidState().isEmpty()) {
                        continue;
                    }
                    double u = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD6L));
                    if (air(cube, x, y + 1, z)) {
                        // Floor surfaces become mossy.
                        if (u < 0.6D && cube.setBlockState(x, y, z, moss) != null) {
                            placed++;
                        }
                        double u2 = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD7L));
                        if (u2 < 0.10D && cube.setBlockState(x, y + 1, z, carpet) != null) {
                            placed++;
                        } else if (u2 < 0.16D && cube.setBlockState(x, y + 1, z,
                                Blocks.AZALEA.defaultBlockState()) != null) {
                            placed++;
                        } else if (u2 < 0.19D && cube.setBlockState(x, y + 1, z,
                                Blocks.FLOWERING_AZALEA.defaultBlockState()) != null) {
                            placed++;
                        } else if (u2 < 0.24D && cube.setBlockState(x, y + 1, z,
                                Blocks.SMALL_DRIPLEAF.defaultBlockState()) != null) {
                            placed++;
                        }
                    }
                    if (air(cube, x, y - 1, z)) {
                        // Ceiling: hanging roots, spore blossoms and glow-berry vines.
                        double u3 = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD8L));
                        if (u3 < 0.08D && cube.setBlockState(x, y - 1, z,
                                Blocks.HANGING_ROOTS.defaultBlockState()) != null) {
                            placed++;
                        } else if (u3 < 0.11D && cube.setBlockState(x, y - 1, z,
                                Blocks.SPORE_BLOSSOM.defaultBlockState()) != null) {
                            placed++;
                        } else if (u3 < 0.30D && cube.setBlockState(x, y - 1, z, caveVines) != null) {
                            placed++;
                        }
                        if (u3 > 0.9D && cube.setBlockState(x, y, z, Blocks.ROOTED_DIRT.defaultBlockState()) != null) {
                            placed++;
                        }
                    }
                    // Shallow water puddles ringed with clay.
                    if (air(cube, x, y + 1, z) && isPocket(cube, x, y + 1, z)
                            && unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xD9L)) < 0.35D) {
                        if (cube.setBlockState(x, y + 1, z, Blocks.WATER.defaultBlockState()) != null) {
                            placed++;
                        }
                        if (cube.setBlockState(x, y, z, Blocks.CLAY.defaultBlockState()) != null) {
                            placed++;
                        }
                        if (air(cube, x, y + 2, z) && unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xDAL)) < 0.4D) {
                            if (cube.setBlockState(x, y + 2, z, Blocks.BIG_DRIPLEAF.defaultBlockState()) != null) {
                                placed++;
                            }
                        }
                    }
                }
            }
        }
        return placed;
    }

    // ---- SULFUR_CAVES ----------------------------------------------------------------

    private static int sulfur(LevelCube cube, long seed) {
        int placed = 0;
        int baseX = cube.getCloPos().getX() * SIZE;
        int baseY = cube.getCloPos().getY() * SIZE;
        int baseZ = cube.getCloPos().getZ() * SIZE;
        BlockState[] palette = {
                Blocks.SULFUR.defaultBlockState(),
                Blocks.SULFUR.defaultBlockState(),
                Blocks.SULFUR_BRICKS.defaultBlockState(),
                Blocks.CINNABAR.defaultBlockState(),
                Blocks.CINNABAR_BRICKS.defaultBlockState(),
                Blocks.SMOOTH_BASALT.defaultBlockState(),
                Blocks.TUFF.defaultBlockState(),
                Blocks.POTENT_SULFUR.defaultBlockState()
        };
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                for (int z = 0; z < SIZE; z++) {
                    BlockState state = cube.getBlockState(x, y, z);
                    if (state.isAir() || !state.getFluidState().isEmpty()) {
                        continue;
                    }
                    double u = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xDBL));
                    if (u < 0.55D && (state.is(Blocks.DEEPSLATE) || state.is(Blocks.STONE)
                            || state.is(Blocks.TUFF))) {
                        BlockState pick = palette[(int) Math.floorMod(
                                hash(seed, baseX + x, baseY + y, baseZ + z, 0xDCL), palette.length)];
                        if (cube.setBlockState(x, y, z, pick) != null) {
                            placed++;
                        }
                    }
                    boolean floor = air(cube, x, y + 1, z);
                    if (floor) {
                        double u2 = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xDDL));
                        if (u2 < 0.12D && cube.setBlockState(x, y + 1, z,
                                Blocks.SULFUR_SPIKE.defaultBlockState()) != null) {
                            placed++;
                        }
                        // Glowing sulfur deposit replacing the floor (a visible light source).
                        if (u2 >= 0.12D && u2 < 0.18D) {
                            BlockState deposit = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xDFL)) < 0.5D
                                    ? Blocks.OCHRE_FROGLIGHT.defaultBlockState()
                                    : Blocks.MAGMA_BLOCK.defaultBlockState();
                            if (cube.setBlockState(x, y, z, deposit) != null) {
                                placed++;
                            }
                        } else if (isPocket(cube, x, y + 1, z)
                                && unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xDEL)) < 0.30D) {
                            // Sulfur spring: a shallow water pocket over a glowing deposit.
                            BlockState deposit = unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xDFL)) < 0.5D
                                    ? Blocks.OCHRE_FROGLIGHT.defaultBlockState()
                                    : Blocks.MAGMA_BLOCK.defaultBlockState();
                            if (cube.setBlockState(x, y, z, deposit) != null) {
                                placed++;
                            }
                            if (cube.setBlockState(x, y + 1, z, Blocks.WATER.defaultBlockState()) != null) {
                                placed++;
                            }
                        }
                    }
                    // Red cinnabar veins.
                    if ((state.is(Blocks.DEEPSLATE) || state.is(Blocks.STONE))
                            && unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xE0L)) < 0.05D) {
                        if (cube.setBlockState(x, y, z,
                                unit(hash(seed, baseX + x, baseY + y, baseZ + z, 0xE1L)) < 0.5D
                                        ? Blocks.REDSTONE_BLOCK.defaultBlockState()
                                        : Blocks.CINNABAR.defaultBlockState()) != null) {
                            placed++;
                        }
                    }
                }
            }
        }
        return placed;
    }

    // ---- Helpers ---------------------------------------------------------------------

    private static boolean inRange(int v) {
        return v >= 0 && v < SIZE;
    }

    private static boolean air(LevelCube cube, int x, int y, int z) {
        return inRange(x) && inRange(y) && inRange(z) && cube.getBlockState(x, y, z).isAir();
    }

    /** A solid, non-fluid block that touches at least one air cell (a cave surface). */
    private static boolean exposedSolid(LevelCube cube, int x, int y, int z) {
        BlockState state = cube.getBlockState(x, y, z);
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        return air(cube, x + 1, y, z) || air(cube, x - 1, y, z)
                || air(cube, x, y + 1, z) || air(cube, x, y - 1, z)
                || air(cube, x, y, z + 1) || air(cube, x, y, z - 1);
    }

    /**
     * True when {@code (x,y,z)} is an air cell with a solid floor and solid walls on all four
     * horizontal sides, so placing a single water source there cannot flood the cave.
     */
    private static boolean isPocket(LevelCube cube, int x, int y, int z) {
        if (!inRange(x) || !inRange(y) || !inRange(z)) {
            return false;
        }
        if (!cube.getBlockState(x, y, z).isAir()) {
            return false;
        }
        if (!solid(cube, x, y - 1, z)) {
            return false;
        }
        return solid(cube, x + 1, y, z) && solid(cube, x - 1, y, z)
                && solid(cube, x, y, z + 1) && solid(cube, x, y, z - 1);
    }

    private static boolean solid(LevelCube cube, int x, int y, int z) {
        if (!inRange(x) || !inRange(y) || !inRange(z)) {
            return false;
        }
        BlockState state = cube.getBlockState(x, y, z);
        return !state.isAir() && state.getFluidState().isEmpty();
    }

    // ---- Deterministic hashing -------------------------------------------------------

    private static long hash(long seed, int a, int b, int c, long salt) {
        long h = seed ^ (salt * 0x9E3779B97F4A7C15L);
        h = (h ^ (a & 0xFFFFFFFFL)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (b & 0xFFFFFFFFL)) * 0x94D049BB133111EBL;
        h = (h ^ (c & 0xFFFFFFFFL)) * 0xBF58476D1CE4E5B9L;
        h ^= h >>> 30;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 27;
        h *= 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return h;
    }

    private static double unit(long h) {
        return (h >>> 11) * 0x1.0p-53;
    }
}
