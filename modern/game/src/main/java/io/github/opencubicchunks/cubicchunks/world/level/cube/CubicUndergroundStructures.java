package io.github.opencubicchunks.cubicchunks.world.level.cube;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/**
 * Deterministic, cube-local 3D underground structures for the infinite cubic world.
 *
 * <p>Structures are placed on a grid of <b>structure cells</b> whose boundaries align to
 * cube boundaries. Every cube belongs to exactly one cell per structure type, so a cube
 * only needs to derive that cell's parameters from {@code worldSeed} (no global locks, no
 * cascading generation) and write the portion that falls inside itself. Because the
 * geometry is derived from the cell — not the cube — neighbouring cubes in the same cell
 * agree seamlessly.</p>
 */
public final class CubicUndergroundStructures {
    private static final int MINE_CELL_XZ = 3;
    private static final int MINE_CELL_Y = 2;
    private static final double MINE_PROB = 0.45D;

    private static final int DUNGEON_CELL_XZ = 2;
    private static final int DUNGEON_CELL_Y = 1;
    private static final double DUNGEON_PROB = 0.30D;

    private static final int GEODE_CELL_XZ = 4;
    private static final int GEODE_CELL_Y = 2;
    private static final double GEODE_PROB = 0.22D;

    private static final int LAKE_CELL_XZ = 2;
    private static final int LAKE_CELL_Y = 1;
    private static final double LAKE_PROB = 0.30D;

    private static final int ANCIENT_CITY_CELL_XZ = 5;
    private static final int ANCIENT_CITY_CELL_Y = 2;
    private static final double ANCIENT_CITY_PROB = 0.12D;

    private static final int STRONGHOLD_CELL_XZ = 4;
    private static final int STRONGHOLD_CELL_Y = 1;
    private static final double STRONGHOLD_PROB = 0.14D;

    private static final int RUINED_PORTAL_CELL_XZ = 2;
    private static final int RUINED_PORTAL_CELL_Y = 1;
    private static final double RUINED_PORTAL_PROB = 0.18D;

    private static final int TRIAL_CELL_XZ = 3;
    private static final int TRIAL_CELL_Y = 1;
    private static final double TRIAL_PROB = 0.16D;

    /**
     * Bottom of the vanilla build range. Structures only generate in cubes whose top is
     * at or below this Y, leaving the whole vanilla band {@code [-64, 320)} untouched.
     */
    private static final int VANILLA_FLOOR_Y = -64;

    private static final long SALT_MINE = 0x1111L;
    private static final long SALT_DUNGEON = 0x2222L;
    private static final long SALT_GEODE = 0x3333L;
    private static final long SALT_LAKE = 0x4444L;
    private static final long SALT_ANCIENT_CITY = 0x5555L;
    private static final long SALT_STRONGHOLD = 0x6666L;
    private static final long SALT_RUINED_PORTAL = 0x7777L;
    private static final long SALT_TRIAL = 0x8888L;

    private CubicUndergroundStructures() {
    }

    /**
     * Generates every structure intersecting {@code cube}. Returns the number of blocks
     * placed (used by tests); {@code CubeMap} ignores it.
     */
    public static int generate(LevelCube cube, long worldSeed, boolean enabled, double frequency) {
        if (!enabled) {
            return 0;
        }
        int originY = cube.getCloPos().getY() * LevelCube.SIZE;
        if (originY + LevelCube.SIZE > VANILLA_FLOOR_Y) {
            // Only build strictly below the vanilla build range: everything in
            // [VANILLA_FLOOR_Y, +320) is left to Minecraft's native generation so our
            // structures never overlap vanilla ones. A cube qualifies when its top is
            // at or below VANILLA_FLOOR_Y (origY + 16 <= -64, i.e. cubeY <= -5).
            return 0;
        }
        double freq = Math.max(0.0D, Math.min(4.0D, frequency));
        int placed = 0;
        placed += mineshaft(cube, worldSeed, freq);
        placed += dungeon(cube, worldSeed, freq);
        placed += geode(cube, worldSeed, freq);
        placed += lake(cube, worldSeed, freq);
        placed += ancientCity(cube, worldSeed, freq);
        placed += stronghold(cube, worldSeed, freq);
        placed += ruinedPortal(cube, worldSeed, freq);
        placed += trialChambers(cube, worldSeed, freq);
        if (placed > 0) {
            CubicLight.relightEmitters(cube);
        }
        return placed;
    }

    // ---- Mineshaft --------------------------------------------------------------------

    private static int mineshaft(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), MINE_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), MINE_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), MINE_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_MINE);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(MINE_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * MINE_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * MINE_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * MINE_CELL_XZ * LevelCube.SIZE;
        int cellW = MINE_CELL_XZ * LevelCube.SIZE;
        int cellH = MINE_CELL_Y * LevelCube.SIZE;
        int cellD = MINE_CELL_XZ * LevelCube.SIZE;
        if (cellOY >= 32) {
            return 0; // mineshafts only below Y=32
        }
        int floorY = cellOY + 8 + rnd.nextInt(Math.max(1, cellH - 18));
        floorY = Math.min(floorY, 27);
        floorY = Math.max(floorY, cellOY + 4);
        if (floorY + 4 > cellOY + cellH) {
            return 0;
        }
        int centerX = cellOX + cellW / 2 + rnd.nextInt(13) - 6;
        int centerZ = cellOZ + cellD / 2 + rnd.nextInt(13) - 6;
        boolean alongX = rnd.nextBoolean();

        int placed = 0;
        if (alongX) {
            placed += corridor(cube, seed, cellOX + 4, cellOX + cellW - 5, centerZ - 2, centerZ + 2,
                    floorY, true, true);
            placed += corridor(cube, seed, centerX - 2, centerX + 2, cellOZ + 4, cellOZ + cellD - 5,
                    floorY, false, false);
        } else {
            placed += corridor(cube, seed, centerX - 2, centerX + 2, cellOZ + 4, cellOZ + cellD - 5,
                    floorY, false, true);
            placed += corridor(cube, seed, cellOX + 4, cellOX + cellW - 5, centerZ - 2, centerZ + 2,
                    floorY, true, false);
        }

        // A chest at one end of the main corridor.
        placed += chest(cube, cellOX + 6, floorY + 1, centerZ - 1, seed, BuiltInLootTables.ABANDONED_MINESHAFT);

        // Rare cave-spider spawner at the crossing.
        if (rnd.nextDouble() < 0.22D) {
            placed += spawner(cube, centerX, floorY + 1, centerZ, EntityTypes.CAVE_SPIDER, seed);
        }
        return placed;
    }

    private static int corridor(LevelCube cube, long seed, int x0, int x1, int z0, int z1,
                                int floorY, boolean alongX, boolean main) {
        if (x0 > x1 || z0 > z1) {
            return 0;
        }
        int topY = floorY + 3;
        int midZ = (z0 + z1) / 2;
        int midX = (x0 + x1) / 2;
        int ox = cube.getCloPos().getX() * LevelCube.SIZE;
        int oy = cube.getCloPos().getY() * LevelCube.SIZE;
        int oz = cube.getCloPos().getZ() * LevelCube.SIZE;
        int placed = 0;
        for (int wy = floorY; wy <= topY; wy++) {
            int ly = wy - oy;
            if (ly < 0 || ly >= LevelCube.SIZE) {
                continue;
            }
            for (int wx = x0; wx <= x1; wx++) {
                int lx = wx - ox;
                if (lx < 0 || lx >= LevelCube.SIZE) {
                    continue;
                }
                for (int wz = z0; wz <= z1; wz++) {
                    int lz = wz - oz;
                    if (lz < 0 || lz >= LevelCube.SIZE) {
                        continue;
                    }
                    boolean sideWall = alongX ? (wz == z0 || wz == z1) : (wx == x0 || wx == x1);
                    boolean support = alongX ? ((wx - x0) % 7 == 0) : ((wz - z0) % 7 == 0);
                    BlockState state;
                    if (wy == floorY) {
                        boolean rail = alongX ? (wz == midZ) : (wx == midX);
                        state = rail ? Blocks.RAIL.defaultBlockState() : planks(wy);
                    } else if (wy == topY) {
                        state = (support && !sideWall) ? Blocks.OAK_FENCE.defaultBlockState() : planks(wy);
                    } else if (sideWall) {
                        state = (support && wy <= floorY + 2) ? Blocks.OAK_LOG.defaultBlockState() : planks(wy);
                    } else {
                        state = Blocks.AIR.defaultBlockState();
                    }
                    cube.setBlockState(lx, ly, lz, state);
                    placed++;
                    // Wall torches every 11 blocks along the main axis.
                    if (main && wy == floorY + 1) {
                        boolean torch = alongX
                                ? ((wx - x0) % 11 == 3 && (wz == z0 + 1 || wz == z1 - 1))
                                : ((wz - z0) % 11 == 3 && (wx == x0 + 1 || wx == x1 - 1));
                        if (torch) {
                            cube.setBlockState(lx, ly, lz, Blocks.TORCH.defaultBlockState());
                        }
                    }
                    // Occasional cobwebs in the upper corners.
                    if (wy == topY - 1 && sideWall
                            && unit(hash(seed, wx, wy, wz, SALT_MINE ^ 0x55L)) < 0.10D) {
                        cube.setBlockState(lx, ly, lz, Blocks.COBWEB.defaultBlockState());
                    }
                }
            }
        }
        return placed;
    }

    private static BlockState planks(int worldY) {
        return (worldY < -256 ? Blocks.DARK_OAK_PLANKS : Blocks.OAK_PLANKS).defaultBlockState();
    }

    // ---- Dungeon / monster room -------------------------------------------------------

    private static int dungeon(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), DUNGEON_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), DUNGEON_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), DUNGEON_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_DUNGEON);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(DUNGEON_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * DUNGEON_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * DUNGEON_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * DUNGEON_CELL_XZ * LevelCube.SIZE;
        int cellW = DUNGEON_CELL_XZ * LevelCube.SIZE;
        int cellH = DUNGEON_CELL_Y * LevelCube.SIZE;
        int cellD = DUNGEON_CELL_XZ * LevelCube.SIZE;
        if (cellOY >= 40) {
            return 0;
        }
        int w = rnd.nextBoolean() ? 7 : 9;
        int d = rnd.nextBoolean() ? 7 : 9;
        int height = 5;
        int margin = 6;
        if (cellW - 2 * margin - w <= 0 || cellD - 2 * margin - d <= 0) {
            return 0;
        }
        int roomX = cellOX + margin + rnd.nextInt(cellW - 2 * margin - w);
        int roomZ = cellOZ + margin + rnd.nextInt(cellD - 2 * margin - d);
        int roomY = cellOY + 4 + rnd.nextInt(Math.max(1, cellH - height - 8));
        roomY = Math.min(roomY, 38 - height);
        roomY = Math.max(roomY, cellOY + 3);
        if (roomY + height > cellOY + cellH) {
            return 0;
        }

        int ox = cp.getX() * LevelCube.SIZE;
        int oy = cp.getY() * LevelCube.SIZE;
        int oz = cp.getZ() * LevelCube.SIZE;
        int placed = 0;
        for (int wy = roomY; wy < roomY + height; wy++) {
            int ly = wy - oy;
            if (ly < 0 || ly >= LevelCube.SIZE) {
                continue;
            }
            for (int wx = roomX; wx < roomX + w; wx++) {
                int lx = wx - ox;
                if (lx < 0 || lx >= LevelCube.SIZE) {
                    continue;
                }
                for (int wz = roomZ; wz < roomZ + d; wz++) {
                    int lz = wz - oz;
                    if (lz < 0 || lz >= LevelCube.SIZE) {
                        continue;
                    }
                    boolean shell = wy == roomY || wy == roomY + height - 1
                            || wx == roomX || wx == roomX + w - 1
                            || wz == roomZ || wz == roomZ + d - 1;
                    BlockState state = shell ? dungeonWall(wy, hash(seed, wx, wy, wz, SALT_DUNGEON ^ 0x66L))
                            : Blocks.AIR.defaultBlockState();
                    cube.setBlockState(lx, ly, lz, state);
                    placed++;
                }
            }
        }

        int centerX = roomX + w / 2;
        int centerZ = roomZ + d / 2;
        EntityType<?> type = switch (rnd.nextInt(3)) {
            case 0 -> EntityTypes.ZOMBIE;
            case 1 -> EntityTypes.SKELETON;
            default -> EntityTypes.SPIDER;
        };
        placed += spawner(cube, centerX, roomY + 1, centerZ, type, seed);
        placed += chest(cube, roomX + 1, roomY + 1, roomZ + 1, seed, BuiltInLootTables.SIMPLE_DUNGEON);
        placed += chest(cube, roomX + w - 2, roomY + 1, roomZ + d - 2, seed, BuiltInLootTables.SIMPLE_DUNGEON);
        return placed;
    }

    private static BlockState dungeonWall(int worldY, long h) {
        if (worldY < 0) {
            return Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        }
        return unit(h) < 0.4D ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                : Blocks.COBBLESTONE.defaultBlockState();
    }

    // ---- Amethyst geode ---------------------------------------------------------------

    private static int geode(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), GEODE_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), GEODE_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), GEODE_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_GEODE);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(GEODE_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * GEODE_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * GEODE_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * GEODE_CELL_XZ * LevelCube.SIZE;
        int cellW = GEODE_CELL_XZ * LevelCube.SIZE;
        int cellH = GEODE_CELL_Y * LevelCube.SIZE;
        int cellD = GEODE_CELL_XZ * LevelCube.SIZE;
        if (cellOY >= 30) {
            return 0;
        }
        int r = 5 + rnd.nextInt(4); // 5..8
        int cx = cellOX + cellW / 2 + rnd.nextInt(21) - 10;
        int cy = cellOY + cellH / 2;
        int cz = cellOZ + cellD / 2 + rnd.nextInt(21) - 10;
        cy = Math.min(cy, 28 - r);
        int margin = r + 2;
        cx = Math.max(cellOX + margin, Math.min(cx, cellOX + cellW - margin));
        cz = Math.max(cellOZ + margin, Math.min(cz, cellOZ + cellD - margin));
        if (cy - r < cellOY || cy + r >= cellOY + cellH) {
            cy = cellOY + cellH / 2;
        }

        int ox = cp.getX() * LevelCube.SIZE;
        int oy = cp.getY() * LevelCube.SIZE;
        int oz = cp.getZ() * LevelCube.SIZE;
        int outer = r * r;
        int basalt = (r - 1) * (r - 1);
        int calcite = (r - 2) * (r - 2);
        int amethyst = (r - 3) * (r - 3);
        int innerHollow = (r - 4) * (r - 4);
        int placed = 0;
        for (int wy = cy - r; wy <= cy + r; wy++) {
            int ly = wy - oy;
            if (ly < 0 || ly >= LevelCube.SIZE) {
                continue;
            }
            for (int wx = cx - r; wx <= cx + r; wx++) {
                int lx = wx - ox;
                if (lx < 0 || lx >= LevelCube.SIZE) {
                    continue;
                }
                for (int wz = cz - r; wz <= cz + r; wz++) {
                    int lz = wz - oz;
                    if (lz < 0 || lz >= LevelCube.SIZE) {
                        continue;
                    }
                    int dx = wx - cx;
                    int dy = wy - cy;
                    int dz = wz - cz;
                    int distSq = dx * dx + dy * dy + dz * dz;
                    if (distSq > outer) {
                        continue;
                    }
                    BlockState state;
                    if (distSq > basalt) {
                        state = Blocks.SMOOTH_BASALT.defaultBlockState();
                    } else if (distSq > calcite) {
                        state = Blocks.CALCITE.defaultBlockState();
                    } else if (distSq > amethyst) {
                        long bh = hash(seed, wx, wy, wz, SALT_GEODE ^ 0x77L);
                        state = (unit(bh) < 0.12D ? Blocks.BUDDING_AMETHYST : Blocks.AMETHYST_BLOCK)
                                .defaultBlockState();
                    } else if (distSq > innerHollow) {
                        long bh = hash(seed, wx, wy, wz, SALT_GEODE ^ 0x88L);
                        if (unit(bh) < 0.30D) {
                            state = clusterState(wx - cx, wy - cy, wz - cz);
                        } else {
                            state = Blocks.AIR.defaultBlockState();
                        }
                    } else {
                        state = Blocks.AIR.defaultBlockState();
                    }
                    cube.setBlockState(lx, ly, lz, state);
                    placed++;
                }
            }
        }
        return placed;
    }

    private static BlockState clusterState(int dx, int dy, int dz) {
        int ax = Math.abs(dx);
        int ay = Math.abs(dy);
        int az = Math.abs(dz);
        Direction facing;
        if (ax >= ay && ax >= az) {
            facing = dx > 0 ? Direction.EAST : Direction.WEST;
        } else if (ay >= az) {
            facing = dy > 0 ? Direction.UP : Direction.DOWN;
        } else {
            facing = dz > 0 ? Direction.SOUTH : Direction.NORTH;
        }
        return Blocks.AMETHYST_CLUSTER.defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, facing)
                .setValue(AmethystClusterBlock.WATERLOGGED, false);
    }

    // ---- Underground lakes ------------------------------------------------------------

    private static int lake(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), LAKE_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), LAKE_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), LAKE_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_LAKE);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(LAKE_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * LAKE_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * LAKE_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * LAKE_CELL_XZ * LevelCube.SIZE;
        int cellW = LAKE_CELL_XZ * LevelCube.SIZE;
        int cellH = LAKE_CELL_Y * LevelCube.SIZE;
        int cellD = LAKE_CELL_XZ * LevelCube.SIZE;
        int cy = cellOY + cellH / 2;
        if (cy >= 50) {
            return 0; // keep lakes underground
        }
        int rx = 6 + rnd.nextInt(5);
        int rz = 6 + rnd.nextInt(5);
        int ry = 3 + rnd.nextInt(3);
        int cx = cellOX + cellW / 2 + rnd.nextInt(11) - 5;
        int cz = cellOZ + cellD / 2 + rnd.nextInt(11) - 5;
        boolean lava = cy < -32;
        BlockState liquid = (lava ? Blocks.LAVA : Blocks.WATER).defaultBlockState();
        BlockState shell = (cy < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();

        int ox = cp.getX() * LevelCube.SIZE;
        int oy = cp.getY() * LevelCube.SIZE;
        int oz = cp.getZ() * LevelCube.SIZE;
        int placed = 0;
        for (int wy = cy - ry; wy <= cy + ry; wy++) {
            int ly = wy - oy;
            if (ly < 0 || ly >= LevelCube.SIZE) {
                continue;
            }
            for (int wx = cx - rx; wx <= cx + rx; wx++) {
                int lx = wx - ox;
                if (lx < 0 || lx >= LevelCube.SIZE) {
                    continue;
                }
                for (int wz = cz - rz; wz <= cz + rz; wz++) {
                    int lz = wz - oz;
                    if (lz < 0 || lz >= LevelCube.SIZE) {
                        continue;
                    }
                    double nx = (double) (wx - cx) / rx;
                    double ny = (double) (wy - cy) / ry;
                    double nz = (double) (wz - cz) / rz;
                    double norm = nx * nx + ny * ny + nz * nz;
                    BlockState state;
                    if (norm <= 0.55D) {
                        state = (wy <= cy) ? liquid : Blocks.AIR.defaultBlockState();
                    } else if (norm <= 1.0D) {
                        state = shell;
                    } else {
                        continue;
                    }
                    cube.setBlockState(lx, ly, lz, state);
                    placed++;
                }
            }
        }
        return placed;
    }

    // ---- Ancient city ----------------------------------------------------------------

    private static int ancientCity(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), ANCIENT_CITY_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), ANCIENT_CITY_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), ANCIENT_CITY_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_ANCIENT_CITY);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(ANCIENT_CITY_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * ANCIENT_CITY_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * ANCIENT_CITY_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * ANCIENT_CITY_CELL_XZ * LevelCube.SIZE;
        int cellW = ANCIENT_CITY_CELL_XZ * LevelCube.SIZE;
        int cellH = ANCIENT_CITY_CELL_Y * LevelCube.SIZE;
        int cellD = ANCIENT_CITY_CELL_XZ * LevelCube.SIZE;
        int w = 21 + rnd.nextInt(5);
        int d = 21 + rnd.nextInt(5);
        int height = 9;
        int spanX = cellW - w - 8;
        int spanZ = cellD - d - 8;
        if (spanX <= 0 || spanZ <= 0) {
            return 0;
        }
        int minX = cellOX + 4 + rnd.nextInt(spanX);
        int minZ = cellOZ + 4 + rnd.nextInt(spanZ);
        int floorY = cellOY + 8 + rnd.nextInt(Math.max(1, cellH - height - 16));
        if (floorY + height >= -48) {
            return 0; // ancient cities are very deep
        }
        if (floorY < cellOY + 4 || floorY + height > cellOY + cellH - 4) {
            return 0;
        }
        int ox = cp.getX() * LevelCube.SIZE;
        int oy = cp.getY() * LevelCube.SIZE;
        int oz = cp.getZ() * LevelCube.SIZE;
        int maxX = minX + w - 1;
        int maxZ = minZ + d - 1;
        int ceilY = floorY + height - 1;
        int cx = minX + w / 2;
        int cz = minZ + d / 2;
        int placed = 0;

        for (int wy = floorY; wy <= ceilY; wy++) {
            for (int wx = minX; wx <= maxX; wx++) {
                for (int wz = minZ; wz <= maxZ; wz++) {
                    boolean border = wx == minX || wx == maxX || wz == minZ || wz == maxZ
                            || wy == floorY || wy == ceilY;
                    BlockState state;
                    if (!border) {
                        state = Blocks.AIR.defaultBlockState();
                    } else {
                        long bh = hash(seed, wx, wy, wz, SALT_ANCIENT_CITY ^ 0xA1L);
                        double u = unit(bh);
                        if (u < 0.10D) {
                            state = Blocks.SCULK.defaultBlockState();
                        } else if (u < 0.14D && wy != floorY) {
                            state = Blocks.SCULK_VEIN.defaultBlockState();
                        } else if (u < 0.15D && wy != floorY) {
                            state = Blocks.SCULK_SENSOR.defaultBlockState();
                        } else if (u < 0.155D && wy != floorY) {
                            state = Blocks.SCULK_SHRIEKER.defaultBlockState();
                        } else {
                            state = (u < 0.5D ? Blocks.DEEPSLATE_BRICKS : Blocks.POLISHED_DEEPSLATE)
                                    .defaultBlockState();
                        }
                        if (wy == floorY && Math.abs(wz - cz) <= 1) {
                            state = Blocks.DEEPSLATE_TILES.defaultBlockState();
                        }
                    }
                    if (put(cube, ox, oy, oz, wx, wy, wz, state)) {
                        placed++;
                    }
                }
            }
        }

        // Central reinforced-deepslate "portal" monument (5x5 hollow ring).
        for (int wy = floorY + 1; wy <= floorY + 4; wy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) != 2 && Math.abs(dz) != 2) {
                        continue;
                    }
                    if (put(cube, ox, oy, oz, cx + dx, wy, cz + dz,
                            Blocks.REINFORCED_DEEPSLATE.defaultBlockState())) {
                        placed++;
                    }
                }
            }
        }
        placed += chest(cube, cx, floorY + 1, cz, seed, BuiltInLootTables.ANCIENT_CITY);
        placed += chest(cube, minX + 3, floorY + 1, minZ + 3, seed, BuiltInLootTables.ANCIENT_CITY);

        // Soul lanterns on the floor near the corners (light emitters).
        int[][] lanterns = {{minX + 3, minZ + 3}, {maxX - 3, minZ + 3}, {minX + 3, maxZ - 3}, {maxX - 3, maxZ - 3}};
        for (int[] l : lanterns) {
            if (put(cube, ox, oy, oz, l[0], floorY + 1, l[1], Blocks.SOUL_LANTERN.defaultBlockState())) {
                placed++;
            }
        }
        return placed;
    }

    // ---- Stronghold ------------------------------------------------------------------

    private static int stronghold(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), STRONGHOLD_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), STRONGHOLD_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), STRONGHOLD_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_STRONGHOLD);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(STRONGHOLD_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * STRONGHOLD_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * STRONGHOLD_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * STRONGHOLD_CELL_XZ * LevelCube.SIZE;
        int cellW = STRONGHOLD_CELL_XZ * LevelCube.SIZE;
        int cellH = STRONGHOLD_CELL_Y * LevelCube.SIZE;
        int cellD = STRONGHOLD_CELL_XZ * LevelCube.SIZE;
        int w = 15;
        int d = 15;
        int height = 7;
        int spanX = cellW - w - 8;
        int spanZ = cellD - d - 8;
        if (spanX <= 0 || spanZ <= 0) {
            return 0;
        }
        int minX = cellOX + 4 + rnd.nextInt(spanX);
        int minZ = cellOZ + 4 + rnd.nextInt(spanZ);
        int floorY = cellOY + 5 + rnd.nextInt(Math.max(1, cellH - height - 12));
        floorY = Math.min(floorY, 16 - height - 1);
        floorY = Math.max(floorY, cellOY + 2);
        if (floorY + height > cellOY + cellH - 2 || floorY + height >= 16) {
            return 0;
        }
        int ox = cp.getX() * LevelCube.SIZE;
        int oy = cp.getY() * LevelCube.SIZE;
        int oz = cp.getZ() * LevelCube.SIZE;
        int maxX = minX + w - 1;
        int maxZ = minZ + d - 1;
        int ceilY = floorY + height - 1;
        int cx = minX + w / 2;
        int cz = minZ + d / 2;
        int placed = 0;

        for (int wy = floorY; wy <= ceilY; wy++) {
            for (int wx = minX; wx <= maxX; wx++) {
                for (int wz = minZ; wz <= maxZ; wz++) {
                    boolean border = wx == minX || wx == maxX || wz == minZ || wz == maxZ
                            || wy == floorY || wy == ceilY;
                    BlockState state;
                    if (!border) {
                        state = Blocks.AIR.defaultBlockState();
                    } else if (wy == floorY) {
                        state = Blocks.STONE_BRICKS.defaultBlockState();
                    } else {
                        double u = unit(hash(seed, wx, wy, wz, SALT_STRONGHOLD ^ 0xB1L));
                        if (u < 0.20D) {
                            state = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                        } else if (u < 0.32D) {
                            state = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                        } else {
                            state = Blocks.STONE_BRICKS.defaultBlockState();
                        }
                    }
                    if (put(cube, ox, oy, oz, wx, wy, wz, state)) {
                        placed++;
                    }
                }
            }
        }

        // End portal frame ring: 12 frames on a 5x5 perimeter around a 3x3 air core.
        int px = cx;
        int pz = minZ + 3;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if ((Math.abs(dx) == 2) == (Math.abs(dz) == 2)) {
                    continue; // skip corners and the 3x3 interior
                }
                Direction facing = Math.abs(dx) == 2
                        ? (dx > 0 ? Direction.WEST : Direction.EAST)
                        : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
                boolean eye = unit(hash(seed, px + dx, floorY + 1, pz + dz, SALT_STRONGHOLD ^ 0xB2L)) < 0.4D;
                BlockState frame = Blocks.END_PORTAL_FRAME.defaultBlockState()
                        .setValue(EndPortalFrameBlock.FACING, facing)
                        .setValue(EndPortalFrameBlock.HAS_EYE, eye);
                if (put(cube, ox, oy, oz, px + dx, floorY + 1, pz + dz, frame)) {
                    placed++;
                }
            }
        }

        // Library wall + chests.
        int libZ = maxZ - 2;
        for (int wx = minX + 2; wx <= maxX - 2; wx++) {
            for (int wy = floorY + 1; wy <= floorY + 2; wy++) {
                if (put(cube, ox, oy, oz, wx, wy, libZ, Blocks.BOOKSHELF.defaultBlockState())) {
                    placed++;
                }
            }
        }
        placed += chest(cube, minX + 2, floorY + 1, maxZ - 3, seed, BuiltInLootTables.STRONGHOLD_LIBRARY);
        placed += chest(cube, maxX - 2, floorY + 1, maxZ - 3, seed, BuiltInLootTables.STRONGHOLD_LIBRARY);

        // Central lava pool (emitter) with a stone-brick rim already present.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (put(cube, ox, oy, oz, cx + dx, floorY, cz + dz, Blocks.LAVA.defaultBlockState())) {
                    placed++;
                }
                if (put(cube, ox, oy, oz, cx + dx, floorY + 1, cz + dz, Blocks.AIR.defaultBlockState())) {
                    placed++;
                }
            }
        }

        // Silverfish spawner in a corner.
        placed += spawner(cube, maxX - 3, floorY + 1, minZ + 3, EntityTypes.SILVERFISH, seed);

        // A few iron-bar accents near the entrance.
        for (int dz = 1; dz <= 3; dz++) {
            if (put(cube, ox, oy, oz, minX + 1, floorY + 1, minZ + dz, Blocks.IRON_BARS.defaultBlockState())) {
                placed++;
            }
        }
        return placed;
    }

    // ---- Ruined portal ---------------------------------------------------------------

    private static int ruinedPortal(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), RUINED_PORTAL_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), RUINED_PORTAL_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), RUINED_PORTAL_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_RUINED_PORTAL);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(RUINED_PORTAL_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * RUINED_PORTAL_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * RUINED_PORTAL_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * RUINED_PORTAL_CELL_XZ * LevelCube.SIZE;
        int cellW = RUINED_PORTAL_CELL_XZ * LevelCube.SIZE;
        int cellH = RUINED_PORTAL_CELL_Y * LevelCube.SIZE;
        int cellD = RUINED_PORTAL_CELL_XZ * LevelCube.SIZE;
        int cx = cellOX + 12 + rnd.nextInt(Math.max(1, cellW - 24));
        int cz = cellOZ + 12 + rnd.nextInt(Math.max(1, cellD - 24));
        int floorY = cellOY + 6 + rnd.nextInt(Math.max(1, cellH - 16));
        if (floorY + 6 >= 48) {
            return 0;
        }
        int ox = cp.getX() * LevelCube.SIZE;
        int oy = cp.getY() * LevelCube.SIZE;
        int oz = cp.getZ() * LevelCube.SIZE;
        int placed = 0;

        // Platform of netherrack with magma specks.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                long bh = hash(seed, cx + dx, floorY, cz + dz, SALT_RUINED_PORTAL ^ 0xC1L);
                BlockState state = unit(bh) < 0.15D ? Blocks.MAGMA_BLOCK.defaultBlockState()
                        : Blocks.NETHERRACK.defaultBlockState();
                if (put(cube, ox, oy, oz, cx + dx, floorY, cz + dz, state)) {
                    placed++;
                }
            }
        }
        // Incomplete obsidian/crying-obsidian arch.
        for (int wy = floorY + 1; wy <= floorY + 4; wy++) {
            for (int sx : new int[] {cx - 2, cx + 2}) {
                BlockState state = unit(hash(seed, sx, wy, cz, SALT_RUINED_PORTAL ^ 0xC2L)) < 0.35D
                        ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState();
                if (put(cube, ox, oy, oz, sx, wy, cz, state)) {
                    placed++;
                }
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            if (dx == 0) {
                continue; // broken top-center
            }
            if (put(cube, ox, oy, oz, cx + dx, floorY + 5, cz, Blocks.OBSIDIAN.defaultBlockState())) {
                placed++;
            }
        }
        // Accents and loot.
        if (put(cube, ox, oy, oz, cx - 1, floorY + 1, cz - 2, Blocks.GOLD_BLOCK.defaultBlockState())) {
            placed++;
        }
        for (int dx = -3; dx <= 3; dx += 2) {
            if (put(cube, ox, oy, oz, cx + dx, floorY + 1, cz - 3, Blocks.STONE_BRICKS.defaultBlockState())) {
                placed++;
            }
        }
        placed += chest(cube, cx + 1, floorY + 1, cz - 2, seed, BuiltInLootTables.RUINED_PORTAL);
        return placed;
    }

    // ---- Trial chambers (compact) -----------------------------------------------------

    private static int trialChambers(LevelCube cube, long seed, double freq) {
        CloPos cp = cube.getCloPos();
        int cellX = Math.floorDiv(cp.getX(), TRIAL_CELL_XZ);
        int cellY = Math.floorDiv(cp.getY(), TRIAL_CELL_Y);
        int cellZ = Math.floorDiv(cp.getZ(), TRIAL_CELL_XZ);
        long h = hash(seed, cellX, cellY, cellZ, SALT_TRIAL);
        RandomSource rnd = RandomSource.create(h);
        if (rnd.nextDouble() >= clampProb(TRIAL_PROB * freq)) {
            return 0;
        }
        int cellOX = cellX * TRIAL_CELL_XZ * LevelCube.SIZE;
        int cellOY = cellY * TRIAL_CELL_Y * LevelCube.SIZE;
        int cellOZ = cellZ * TRIAL_CELL_XZ * LevelCube.SIZE;
        int cellW = TRIAL_CELL_XZ * LevelCube.SIZE;
        int cellH = TRIAL_CELL_Y * LevelCube.SIZE;
        int cellD = TRIAL_CELL_XZ * LevelCube.SIZE;
        int w = 13;
        int d = 13;
        int height = 7;
        int spanX = cellW - w - 8;
        int spanZ = cellD - d - 8;
        if (spanX <= 0 || spanZ <= 0) {
            return 0;
        }
        int minX = cellOX + 4 + rnd.nextInt(spanX);
        int minZ = cellOZ + 4 + rnd.nextInt(spanZ);
        int floorY = cellOY + 5 + rnd.nextInt(Math.max(1, cellH - height - 12));
        if (floorY + height >= 32) {
            return 0;
        }
        int ox = cp.getX() * LevelCube.SIZE;
        int oy = cp.getY() * LevelCube.SIZE;
        int oz = cp.getZ() * LevelCube.SIZE;
        int maxX = minX + w - 1;
        int maxZ = minZ + d - 1;
        int ceilY = floorY + height - 1;
        int cx = minX + w / 2;
        int cz = minZ + d / 2;
        int placed = 0;
        for (int wy = floorY; wy <= ceilY; wy++) {
            for (int wx = minX; wx <= maxX; wx++) {
                for (int wz = minZ; wz <= maxZ; wz++) {
                    boolean border = wx == minX || wx == maxX || wz == minZ || wz == maxZ
                            || wy == floorY || wy == ceilY;
                    BlockState state;
                    if (!border) {
                        state = Blocks.AIR.defaultBlockState();
                    } else if (wy == floorY) {
                        long bh = hash(seed, wx, floorY, wz, SALT_TRIAL ^ 0xD1L);
                        state = unit(bh) < 0.12D ? Blocks.SUSPICIOUS_GRAVEL.defaultBlockState()
                                : Blocks.TUFF_BRICKS.defaultBlockState();
                    } else {
                        double u = unit(hash(seed, wx, wy, wz, SALT_TRIAL ^ 0xD2L));
                        if (u < 0.55D) {
                            state = Blocks.TUFF_BRICKS.defaultBlockState();
                        } else if (u < 0.8D) {
                            state = Blocks.MUD_BRICKS.defaultBlockState();
                        } else {
                            state = Blocks.TERRACOTTA.defaultBlockState();
                        }
                    }
                    if (put(cube, ox, oy, oz, wx, wy, wz, state)) {
                        placed++;
                    }
                }
            }
        }
        EntityType<?> type = switch (rnd.nextInt(3)) {
            case 0 -> EntityTypes.ZOMBIE;
            case 1 -> EntityTypes.SKELETON;
            default -> EntityTypes.SPIDER;
        };
        placed += spawner(cube, cx, floorY + 1, cz, type, seed);
        placed += chest(cube, minX + 2, floorY + 1, minZ + 2, seed, BuiltInLootTables.TRIAL_CHAMBERS_REWARD);
        placed += chest(cube, maxX - 2, floorY + 1, maxZ - 2, seed, BuiltInLootTables.TRIAL_CHAMBERS_REWARD);
        if (put(cube, ox, oy, oz, maxX - 2, floorY + 1, minZ + 2, Blocks.DECORATED_POT.defaultBlockState())) {
            placed++;
        }
        return placed;
    }

    // ---- Block helpers ----------------------------------------------------------------

    /** Writes {@code state} at world coordinates only if that position falls inside {@code cube}. */
    private static boolean put(LevelCube cube, int ox, int oy, int oz, int wx, int wy, int wz, BlockState state) {
        int lx = wx - ox;
        int ly = wy - oy;
        int lz = wz - oz;
        if (lx < 0 || lx >= LevelCube.SIZE || ly < 0 || ly >= LevelCube.SIZE
                || lz < 0 || lz >= LevelCube.SIZE) {
            return false;
        }
        cube.setBlockState(lx, ly, lz, state);
        return true;
    }

    // ---- Block-entity helpers ---------------------------------------------------------

    private static int chest(LevelCube cube, int wx, int wy, int wz, long seed,
                             net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> table) {
        int ox = cube.getCloPos().getX() * LevelCube.SIZE;
        int oy = cube.getCloPos().getY() * LevelCube.SIZE;
        int oz = cube.getCloPos().getZ() * LevelCube.SIZE;
        int lx = wx - ox;
        int ly = wy - oy;
        int lz = wz - oz;
        if (lx < 0 || lx >= LevelCube.SIZE || ly < 0 || ly >= LevelCube.SIZE
                || lz < 0 || lz >= LevelCube.SIZE) {
            return 0;
        }
        BlockState state = Blocks.CHEST.defaultBlockState();
        cube.setBlockState(lx, ly, lz, state);
        BlockPos pos = new BlockPos(wx, wy, wz);
        ChestBlockEntity chest = new ChestBlockEntity(pos, state);
        chest.setLootTable(table);
        chest.setLootTableSeed(hash(seed, wx, wy, wz, 0xC4E57L));
        cube.setBlockEntity(chest);
        return 1;
    }

    private static int spawner(LevelCube cube, int wx, int wy, int wz, EntityType<?> type, long seed) {
        int ox = cube.getCloPos().getX() * LevelCube.SIZE;
        int oy = cube.getCloPos().getY() * LevelCube.SIZE;
        int oz = cube.getCloPos().getZ() * LevelCube.SIZE;
        int lx = wx - ox;
        int ly = wy - oy;
        int lz = wz - oz;
        if (lx < 0 || lx >= LevelCube.SIZE || ly < 0 || ly >= LevelCube.SIZE
                || lz < 0 || lz >= LevelCube.SIZE) {
            return 0;
        }
        BlockState state = Blocks.SPAWNER.defaultBlockState();
        cube.setBlockState(lx, ly, lz, state);
        BlockPos pos = new BlockPos(wx, wy, wz);
        SpawnerBlockEntity spawner = new SpawnerBlockEntity(pos, state);
        spawner.setEntityId(type, RandomSource.create(hash(seed, wx, wy, wz, 0x5A27L)));
        cube.setBlockEntity(spawner);
        return 1;
    }

    // ---- Deterministic hashing --------------------------------------------------------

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

    private static double clampProb(double p) {
        return p < 0.0D ? 0.0D : (p > 1.0D ? 1.0D : p);
    }
}
