package io.github.opencubicchunks.cubicchunks.core.lighting.phosphor;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.lighting.LightingManager;
import io.github.opencubicchunks.cubicchunks.core.world.IColumnInternal;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.Nullable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/LightingHooks.class */
public class LightingHooks {
    private static final EnumSkyBlock[] ENUM_SKY_BLOCK_VALUES;
    public static final String neighborLightChecksSkyKey = "NeighborLightChecksSky";
    public static final String neighborLightChecksBlockKey = "NeighborLightChecksBlock";
    static final /* synthetic */ boolean $assertionsDisabled;

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/LightingHooks$EnumBoundaryFacing.class */
    public enum EnumBoundaryFacing {
        IN,
        OUT
    }

    static {
        $assertionsDisabled = !LightingHooks.class.desiredAssertionStatus();
        ENUM_SKY_BLOCK_VALUES = EnumSkyBlock.values();
    }

    public static void relightSkylightColumn(World world, Chunk chunk, int localX, int localZ, int height1, int height2) {
        int yMin = Math.min(height1, height2);
        int yMax = Math.max(height1, height2);
        int xBase = Coords.localToBlock(chunk.field_76635_g, localX);
        int zBase = Coords.localToBlock(chunk.field_76647_h, localZ);
        scheduleRelightChecksForColumn(world, chunk, EnumSkyBlock.SKY, xBase, zBase, yMin, yMax);
    }

    public static void scheduleRelightChecksForArea(World world, EnumSkyBlock lightType, int xMin, int yMin, int zMin, int xMax, int yMax, int zMax) {
        for (int x = xMin; x <= xMax; x++) {
            for (int z = zMin; z <= zMax; z++) {
                scheduleRelightChecksForColumn(world, lightType, x, z, yMin, yMax);
            }
        }
    }

    private static void scheduleRelightChecksForColumn(World world, EnumSkyBlock lightType, int x, int z, int yMin, int yMax) {
        scheduleRelightChecksForColumn(world, world.func_72964_e(Coords.blockToCube(x), Coords.blockToCube(z)), lightType, x, z, yMin, yMax);
    }

    private static void scheduleRelightChecksForColumn(World world, Chunk chunk, EnumSkyBlock lightType, int x, int z, int yMin, int yMax) {
        int yMinCube = Coords.blockToCube(yMin);
        int yMaxCube = Coords.blockToCube(yMax);
        Iterable<? extends ICube> cubes = ((IColumn) chunk).getLoadedCubes(yMaxCube, yMinCube);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (ICube cube : cubes) {
            int cubeY = cube.getY();
            int baseY = Coords.cubeToMinBlock(cubeY);
            int minLocalY = 0;
            if (cubeY == yMinCube) {
                minLocalY = Coords.blockToLocal(yMin);
            }
            int maxLocalY = cubeY == yMaxCube ? Coords.blockToLocal(yMax) : 15;
            for (int localY = minLocalY; localY <= maxLocalY; localY++) {
                world.func_180500_c(lightType, pos.func_181079_c(x, baseY + localY, z));
            }
        }
    }

    public static void flagSecBoundaryForUpdate(ICube cube, BlockPos pos, EnumSkyBlock lightType, EnumFacing dir, EnumBoundaryFacing boundaryFacing) {
        flagCubeBoundaryForUpdate(cube, lightType, dir, getQuadrantId(dir, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()), boundaryFacing);
    }

    public static void flagCubeBoundaryForUpdate(ICube cube, EnumSkyBlock lightType, EnumFacing dir, int quadrantId, EnumBoundaryFacing boundaryFacing) {
        LightingManager.CubeLightData info = (LightingManager.CubeLightData) ((Cube) cube).getCubeLightData();
        long flagBit = 1 << getFlagIndex(dir, quadrantId, boundaryFacing);
        if (lightType == EnumSkyBlock.SKY) {
            info.neighborLightChecksSky |= flagBit;
        } else {
            if (!$assertionsDisabled && lightType != EnumSkyBlock.BLOCK) {
                throw new AssertionError();
            }
            info.neighborLightChecksBlock |= flagBit;
        }
        ((Cube) cube).markDirty();
    }

    public static int getFlagIndex(int xOffset, int yOffset, int zOffset, int quadrantId, EnumBoundaryFacing boundaryFacing) {
        int axisId = (xOffset & 1) | ((yOffset & 1) << 1);
        int axisDirection = (xOffset >>> 31) | (yOffset >>> 31) | (zOffset >>> 31);
        int faceId = (axisId << 1) | axisDirection;
        return (faceId << 3) | (quadrantId << 1) | boundaryFacing.ordinal();
    }

    public static int getFlagIndex(EnumFacing dir, int quadrantId, EnumBoundaryFacing boundaryFacing) {
        return getFlagIndex(dir.func_82601_c(), dir.func_96559_d(), dir.func_82599_e(), quadrantId, boundaryFacing);
    }

    private static int getQuadrantId(EnumFacing dir, int x, int y, int z) {
        int x1;
        int x2;
        EnumFacing.Axis axis = dir.func_176740_k();
        if (axis == EnumFacing.Axis.X) {
            x1 = y;
            x2 = z;
        } else if (axis == EnumFacing.Axis.Y) {
            x1 = x;
            x2 = z;
        } else {
            if (!$assertionsDisabled && axis != EnumFacing.Axis.Z) {
                throw new AssertionError();
            }
            x1 = x;
            x2 = y;
        }
        return (Coords.blockToLocal(x1) >> 3) | ((Coords.blockToLocal(x2) >> 3) << 1);
    }

    public static void scheduleRelightChecksForCubeBoundaries(World world, ICube cube) {
        for (EnumFacing dir : EnumFacing.field_82609_l) {
            int xOffset = dir.func_82601_c();
            int yOffset = dir.func_96559_d();
            int zOffset = dir.func_82599_e();
            ICube nCube = world.func_72863_F().getLoadedCube(cube.getX() + xOffset, cube.getY() + yOffset, cube.getZ() + zOffset);
            if (nCube != null) {
                for (EnumSkyBlock lightType : ENUM_SKY_BLOCK_VALUES) {
                    for (int quadrantId = 0; quadrantId < 4; quadrantId++) {
                        mergeFlags(lightType, cube, nCube, dir, quadrantId);
                        mergeFlags(lightType, nCube, cube, dir.func_176734_d(), quadrantId);
                        scheduleRelightChecksForBoundary(world, cube, nCube, lightType, xOffset, yOffset, zOffset, quadrantId);
                        scheduleRelightChecksForBoundary(world, nCube, cube, lightType, -xOffset, -yOffset, -zOffset, quadrantId);
                    }
                }
            }
        }
    }

    private static void mergeFlags(EnumSkyBlock lightType, ICube inCube, ICube outCube, EnumFacing dir, int quadrantId) {
        LightingManager.CubeLightData outCubeLightingData = (LightingManager.CubeLightData) ((Cube) outCube).getCubeLightData();
        LightingManager.CubeLightData inCubeLightingData = (LightingManager.CubeLightData) ((Cube) inCube).getCubeLightData();
        int inIndex = getFlagIndex(dir, quadrantId, EnumBoundaryFacing.IN);
        int outIndex = getFlagIndex(dir.func_176734_d(), quadrantId, EnumBoundaryFacing.OUT);
        if (lightType == EnumSkyBlock.SKY) {
            inCubeLightingData.neighborLightChecksSky |= ((outCubeLightingData.neighborLightChecksSky >> outIndex) & 1) << inIndex;
        } else {
            inCubeLightingData.neighborLightChecksBlock |= ((outCubeLightingData.neighborLightChecksBlock >> outIndex) & 1) << inIndex;
        }
    }

    private static void scheduleRelightChecksForBoundary(World world, ICube cube, @Nullable ICube nCube, EnumSkyBlock lightType, int xOffset, int yOffset, int zOffset, int quadrantId) {
        LightingManager.CubeLightData cubeInfo = (LightingManager.CubeLightData) ((Cube) cube).getCubeLightData();
        int flagIndex = getFlagIndex(xOffset, yOffset, zOffset, quadrantId, EnumBoundaryFacing.IN);
        int flag = (int) (((lightType == EnumSkyBlock.SKY ? cubeInfo.neighborLightChecksSky : cubeInfo.neighborLightChecksBlock) >> flagIndex) & 1);
        if (flag == 0) {
            return;
        }
        if (nCube == null) {
            nCube = world.func_72863_F().getLoadedCube(cube.getX() + xOffset, cube.getY() + yOffset, cube.getZ() + zOffset);
            if (nCube == null) {
                return;
            }
        }
        int reverseIndex = getFlagIndex(-xOffset, -yOffset, -zOffset, quadrantId, EnumBoundaryFacing.OUT);
        if (lightType == EnumSkyBlock.SKY) {
            cubeInfo.neighborLightChecksSky &= (1 << flagIndex) ^ (-1);
        } else {
            cubeInfo.neighborLightChecksBlock &= (1 << flagIndex) ^ (-1);
        }
        LightingManager.CubeLightData nCubeInfo = (LightingManager.CubeLightData) ((Cube) nCube).getCubeLightData();
        if (lightType == EnumSkyBlock.SKY) {
            nCubeInfo.neighborLightChecksSky &= (1 << reverseIndex) ^ (-1);
        } else {
            nCubeInfo.neighborLightChecksBlock &= (1 << reverseIndex) ^ (-1);
        }
        ((Cube) cube).markDirty();
        ((Cube) nCube).markDirty();
        int x1MinLocal = (quadrantId & 1) << 3;
        int x2MinLocal = (quadrantId & 2) << 2;
        int x1MaxLocal = x1MinLocal + 7;
        int x2MaxLocal = x2MinLocal + 7;
        int xMin = cube.getCoords().getMinBlockX();
        int yMin = cube.getCoords().getMinBlockY();
        int zMin = cube.getCoords().getMinBlockZ();
        int xMin2 = xMin + Coords.cubeToMinBlock(xOffset);
        int yMin2 = yMin + Coords.cubeToMinBlock(yOffset);
        int zMin2 = zMin + Coords.cubeToMinBlock(zOffset);
        int xMax = xMin2;
        int yMax = yMin2;
        int zMax = zMin2;
        if (xOffset != 0) {
            yMin2 += x1MinLocal;
            yMax += x1MaxLocal;
            zMin2 += x2MinLocal;
            zMax += x2MaxLocal;
        } else if (yOffset != 0) {
            xMin2 += x1MinLocal;
            xMax += x1MaxLocal;
            zMin2 += x2MinLocal;
            zMax += x2MaxLocal;
        } else {
            if (!$assertionsDisabled && zOffset == 0) {
                throw new AssertionError();
            }
            xMin2 += x1MinLocal;
            xMax += x1MaxLocal;
            yMin2 += x2MinLocal;
            yMax += x2MaxLocal;
        }
        scheduleRelightChecksForArea(world, lightType, xMin2, yMin2, zMin2, xMax, yMax, zMax);
    }

    public static void writeNeighborLightChecksToNBT(ICube cube, NBTTagCompound nbt) {
        LightingManager.CubeLightData cubeLightUpdateInfo = (LightingManager.CubeLightData) ((Cube) cube).getCubeLightData();
        nbt.func_74772_a(neighborLightChecksSkyKey, cubeLightUpdateInfo.neighborLightChecksSky);
        nbt.func_74772_a(neighborLightChecksBlockKey, cubeLightUpdateInfo.neighborLightChecksBlock);
    }

    public static void readNeighborLightChecksFromNBT(ICube cube, NBTTagCompound nbt) {
        LightingManager.CubeLightData cubeLightUpdateInfo = (LightingManager.CubeLightData) ((Cube) cube).getCubeLightData();
        cubeLightUpdateInfo.neighborLightChecksSky = nbt.func_74763_f(neighborLightChecksSkyKey);
        cubeLightUpdateInfo.neighborLightChecksBlock = nbt.func_74763_f(neighborLightChecksBlockKey);
    }

    public static void initSkylightForSection(World world, Chunk chunk, ExtendedBlockStorage section) {
        if (world.field_73011_w.func_191066_m()) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    if (((IColumnInternal) chunk).getTopYWithStaging(x, z) < section.func_76662_d()) {
                        for (int y = 0; y < 16; y++) {
                            section.func_76657_c(x, y, z, EnumSkyBlock.SKY.field_77198_c);
                        }
                    }
                }
            }
        }
    }
}
