package io.github.opencubicchunks.cubicchunks.api.util;

import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import java.util.Random;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/util/Coords.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class Coords {
    public static final int NO_HEIGHT = -2147483616;
    public static final int BIOMES_PER_CUBE = 64;

    public static BlockPos midPos(BlockPos p1, BlockPos p2) {
        return new BlockPos((p1.func_177958_n() >> 1) + (p2.func_177958_n() >> 1) + (p1.func_177958_n() & p2.func_177958_n() & 1), (p1.func_177956_o() >> 1) + (p2.func_177956_o() >> 1) + (p1.func_177956_o() & p2.func_177956_o() & 1), (p1.func_177952_p() >> 1) + (p2.func_177952_p() >> 1) + (p1.func_177952_p() & p2.func_177952_p() & 1));
    }

    public static int blockToLocal(int val) {
        return val & 15;
    }

    public static int blockToCube(int val) {
        return val >> 4;
    }

    public static int blockCeilToCube(int val) {
        return -((-val) >> 4);
    }

    @Deprecated
    public static int blockToBiome(int val) {
        return (val & 14) >> 1;
    }

    public static int blockToLocalBiome3d(int val) {
        return (val & 15) >> 2;
    }

    public static int blockToBiome3d(int val) {
        return val >> 2;
    }

    public static int biome3dToMinBlock(int val) {
        return val << 2;
    }

    public static int biome3dToBlock(int val, int localBlock) {
        return (val << 2) | localBlock;
    }

    public static int localToBlock(int cubeVal, int localVal) {
        return cubeToMinBlock(cubeVal) + localVal;
    }

    public static int cubeToMinBlock(int val) {
        return val << 4;
    }

    public static int cubeToMaxBlock(int val) {
        return cubeToMinBlock(val) + 15;
    }

    public static int getCubeXForEntity(Entity entity) {
        return blockToCube(MathHelper.func_76128_c(entity.field_70165_t));
    }

    public static int getCubeZForEntity(Entity entity) {
        return blockToCube(MathHelper.func_76128_c(entity.field_70161_v));
    }

    public static int getCubeYForEntity(Entity entity) {
        return blockToCube(MathHelper.func_76128_c(entity.field_70163_u));
    }

    public static BlockPos getCubeCenter(ICube cube) {
        return new BlockPos(cubeToMinBlock(cube.getX()) | 8, cubeToMinBlock(cube.getY()) | 8, cubeToMinBlock(cube.getZ()) | 8);
    }

    public static int blockToCube(double blockPos) {
        return blockToCube(MathHelper.func_76128_c(blockPos));
    }

    public static int cubeToCenterBlock(int cubeVal) {
        return localToBlock(cubeVal, 8);
    }

    public static int getMinCubePopulationPos(int coord) {
        return localToBlock(blockToCube(coord - 8), 8);
    }

    public static long coordsSeedHash(long seed, int x, int y, int z) {
        long hash = (41 * 3) + seed;
        return (41 * ((41 * ((41 * hash) + ((long) x))) + ((long) y))) + ((long) z);
    }

    public static Random coordsSeedRandom(long seed, int x, int y, int z) {
        return new Random(coordsSeedHash(seed, x, y, z));
    }
}
