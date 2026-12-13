package io.github.opencubicchunks.cubicchunks.core.world;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICubeProviderServer;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import java.util.Objects;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/SpawnPlaceFinder.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public final class SpawnPlaceFinder {
    private static final int MIN_FREE_SPACE_SPAWN = 32;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !SpawnPlaceFinder.class.desiredAssertionStatus();
    }

    private SpawnPlaceFinder() {
        throw new Error();
    }

    public static BlockPos getRandomizedSpawnPoint(World world) {
        int spawnFuzz;
        BlockPos ret = world.func_175694_M();
        CubicChunks.LOGGER.trace("Finding spawnpoint starting from {}", ret);
        boolean isAdventure = world.func_72912_H().func_76077_q() == GameType.ADVENTURE;
        if (world instanceof WorldServer) {
            spawnFuzz = world.func_175624_G().getSpawnFuzz((WorldServer) world, (MinecraftServer) Objects.requireNonNull(world.func_73046_m()));
        } else {
            spawnFuzz = 1;
        }
        int border = MathHelper.func_76128_c(world.func_175723_af().func_177729_b(ret.func_177958_n(), ret.func_177952_p()));
        if (border < spawnFuzz) {
            spawnFuzz = border;
        }
        if (!world.field_73011_w.func_177495_o() && !isAdventure && spawnFuzz != 0) {
            if (spawnFuzz < 2) {
                spawnFuzz = 2;
            }
            int spawnFuzzHalf = spawnFuzz / 2;
            CubicChunks.LOGGER.trace("Running bisect with spawn fizz {}", Integer.valueOf(spawnFuzz));
            BlockPos ret2 = getTopBlockBisect(world, ret.func_177982_a(world.field_73012_v.nextInt(spawnFuzzHalf) - spawnFuzz, 0, world.field_73012_v.nextInt(spawnFuzzHalf) - spawnFuzz));
            if (ret2 == null) {
                ret = world.func_175694_M();
                CubicChunks.LOGGER.trace("No spawnpoint place found starting at {}, spawning at {}", ret, ret);
            } else {
                ret = ret2.func_177984_a();
            }
        }
        return ret;
    }

    @Nullable
    public static BlockPos getTopBlockBisect(World world, BlockPos pos) {
        BlockPos minPos;
        BlockPos maxPos;
        if (findNonEmpty(world, pos) == null) {
            CubicChunks.LOGGER.trace("Starting bisect with empty space at init {}", pos);
            maxPos = pos;
            minPos = findMinPos(world, pos);
            CubicChunks.LOGGER.trace("Found minPos {} and maxPos {}", minPos, maxPos);
        } else {
            CubicChunks.LOGGER.trace("Starting bisect without empty space at init {}", pos);
            minPos = pos;
            maxPos = findMaxPos(world, pos);
            CubicChunks.LOGGER.trace("Found minPos {} and maxPos {}", minPos, maxPos);
        }
        if (minPos == null || maxPos == null) {
            CubicChunks.LOGGER.error("No suitable spawn found, using original input {} (min={}, max={})", pos, minPos, maxPos);
            return pos;
        }
        if ($assertionsDisabled || (findNonEmpty(world, maxPos) == null && findNonEmpty(world, minPos) != null)) {
            return bisect(world, minPos.func_177979_c(MIN_FREE_SPACE_SPAWN), maxPos.func_177981_b(MIN_FREE_SPACE_SPAWN));
        }
        throw new AssertionError();
    }

    @Nullable
    private static BlockPos bisect(World world, BlockPos min, BlockPos max) {
        while (min.func_177956_o() < max.func_177956_o() - 1) {
            CubicChunks.LOGGER.trace("Bisect step with min={}, max={}", min, max);
            BlockPos middle = middleY(min, max);
            if (findNonEmpty(world, middle) != null) {
                min = middle;
            } else {
                max = middle;
            }
        }
        return findNonEmpty(world, min);
    }

    private static BlockPos middleY(BlockPos min, BlockPos max) {
        return new BlockPos(min.func_177958_n(), (int) ((((long) min.func_177956_o()) + ((long) max.func_177956_o())) >> 1), min.func_177952_p());
    }

    @Nullable
    private static BlockPos findMinPos(World world, BlockPos pos) {
        double d = 16.0d;
        while (true) {
            double dy = d;
            if (findNonEmpty(world, inWorldUp(world, pos, -dy)) != null) {
                return inWorldUp(world, pos, -dy);
            }
            if (dy > 2.147483647E9d) {
                CubicChunks.LOGGER.trace("Error finding spawn point: can't find solid start height at {}", pos);
                return null;
            }
            d = dy * 2.0d;
        }
    }

    @Nullable
    private static BlockPos findMaxPos(World world, BlockPos pos) {
        double d = 16.0d;
        while (true) {
            double dy = d;
            if (findNonEmpty(world, inWorldUp(world, pos, dy)) == null) {
                return inWorldUp(world, pos, dy);
            }
            if (dy > 2.147483647E9d) {
                CubicChunks.LOGGER.trace("Error finding spawn point: can't find non-solid end height at {}", pos);
                return null;
            }
            d = dy * 2.0d;
        }
    }

    @Nullable
    private static BlockPos findNonEmpty(World world, BlockPos pos) {
        BlockPos pos2 = pos.func_177979_c(MIN_FREE_SPACE_SPAWN);
        int i = 0;
        while (i < 64) {
            ((ICubicWorldServer) world).getCubeCache().getCubeNow(Coords.blockToCube(pos2.func_177958_n()), Coords.blockToCube(pos2.func_177956_o()), Coords.blockToCube(pos2.func_177952_p()), ICubeProviderServer.Requirement.POPULATE);
            if (!world.func_180495_p(pos2).isSideSolid(world, pos2, EnumFacing.UP)) {
                i++;
                pos2 = pos2.func_177984_a();
            } else {
                return pos2;
            }
        }
        return null;
    }

    private static BlockPos inWorldUp(World world, BlockPos original, double up) {
        int y = (int) (((double) original.func_177956_o()) + up);
        return new BlockPos(original.func_177958_n(), MathHelper.func_76125_a(y, ((ICubicWorld) world).getMinHeight(), ((ICubicWorld) world).getMaxHeight()), original.func_177952_p());
    }
}
