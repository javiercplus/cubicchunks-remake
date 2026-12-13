package io.github.opencubicchunks.cubicchunks.core.lighting;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.MathUtil;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.world.IColumnInternal;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import org.apache.commons.lang3.tuple.ImmutablePair;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/FirstLightProcessor.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class FirstLightProcessor {
    private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

    public void diffuseSkylight(ICube cube) {
        ILightingManager lm = cube.getWorld().getLightingManager();
        Iterable<? extends BlockPos.MutableBlockPos> allBlocks = BlockPos.func_177975_b(cube.getCoords().getMinBlockPos(), cube.getCoords().getMaxBlockPos());
        for (BlockPos.MutableBlockPos pos : allBlocks) {
            if (cube.getBlockState(pos).getLightValue(cube.getWorld(), pos) > 0) {
                lm.checkLightFor(EnumSkyBlock.BLOCK, pos);
            }
        }
        if (!cube.getWorld().field_73011_w.func_191066_m()) {
            return;
        }
        int[][] minBlockYArr = new int[16][16];
        int[][] maxBlockYArr = new int[16][16];
        int minBlockX = Coords.cubeToMinBlock(cube.getX());
        int maxBlockX = Coords.cubeToMaxBlock(cube.getX());
        int minBlockZ = Coords.cubeToMinBlock(cube.getZ());
        int maxBlockZ = Coords.cubeToMaxBlock(cube.getZ());
        int minMinHeight = Integer.MAX_VALUE;
        int maxMaxHeight = Integer.MIN_VALUE;
        IColumnInternal column = cube.getColumn();
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int height = column.getTopYWithStaging(localX, localZ);
                int maxY = cube.getCoords().getMaxBlockY();
                int maxCubeBlockY = cube.getCoords().getMaxBlockY();
                int minCubeBlockX = cube.getCoords().getMinBlockX();
                int minCubeBlockZ = cube.getCoords().getMinBlockZ();
                this.mutablePos.func_181079_c(minCubeBlockX + localX, 0, minCubeBlockZ + localZ);
                int minInstantFill = Integer.MIN_VALUE;
                int maxInstantFill = Integer.MIN_VALUE;
                if (cube.getStorage() != null && localX != 0 && localX != 15 && localZ != 0 && localZ != 15 && maxCubeBlockY > height) {
                    int h1 = column.getTopYWithStaging(localX + 1, localZ);
                    int h2 = column.getTopYWithStaging(localX - 1, localZ);
                    int h3 = column.getTopYWithStaging(localX, localZ + 1);
                    int h4 = column.getTopYWithStaging(localX, localZ - 1);
                    int maxNeighbor = MathUtil.max(h1, h2, h3, h4) + 1;
                    int maxCurr = height + 2;
                    minInstantFill = MathUtil.max(maxCurr, maxNeighbor, cube.getCoords().getMinBlockY());
                    maxInstantFill = maxCubeBlockY;
                }
                if (height < maxY) {
                    int minCubeBlockY = cube.getCoords().getMinBlockY();
                    int minY = Math.max(height, minCubeBlockY);
                    for (int yPos = minY; yPos <= maxY; yPos++) {
                        this.mutablePos.func_185336_p(yPos);
                        if (yPos >= minInstantFill && yPos <= maxInstantFill) {
                            cube.setLightFor(EnumSkyBlock.SKY, this.mutablePos, 15);
                        } else {
                            lm.checkLightFor(EnumSkyBlock.SKY, this.mutablePos);
                        }
                    }
                }
                ImmutablePair<Integer, Integer> minMaxLightUpdateY = getMinMaxLightUpdateY(cube, localX, localZ);
                int min = minMaxLightUpdateY == null ? Integer.MAX_VALUE : ((Integer) minMaxLightUpdateY.getLeft()).intValue();
                int max = minMaxLightUpdateY == null ? Integer.MIN_VALUE : ((Integer) minMaxLightUpdateY.getRight()).intValue();
                minBlockYArr[localX][localZ] = min;
                maxBlockYArr[localX][localZ] = max;
                minMinHeight = Math.min(min, minMinHeight);
                maxMaxHeight = Math.max(max, maxMaxHeight);
            }
        }
        Iterable<? extends ICube> cubes = column.getLoadedCubes(Coords.blockToCube(maxMaxHeight), Coords.blockToCube(Integer.MIN_VALUE));
        for (ICube otherCube : cubes) {
            int minCubeBlockY2 = otherCube.getCoords().getMinBlockY();
            int maxCubeBlockY2 = otherCube.getCoords().getMaxBlockY();
            for (int blockX = minBlockX; blockX <= maxBlockX; blockX++) {
                for (int blockZ = minBlockZ; blockZ <= maxBlockZ; blockZ++) {
                    int minBlockY = minBlockYArr[blockX - minBlockX][blockZ - minBlockZ];
                    int maxBlockY = maxBlockYArr[blockX - minBlockX][blockZ - minBlockZ];
                    if (minBlockY <= maxBlockY && MathUtil.rangesIntersect(minBlockY, maxBlockY, minCubeBlockY2, maxCubeBlockY2) && (otherCube == cube || otherCube.isInitialLightingDone())) {
                        this.mutablePos.func_181079_c(blockX, this.mutablePos.func_177956_o(), blockZ);
                        if (!diffuseSkylightInBlockColumn(lm, otherCube, this.mutablePos, minBlockY, maxBlockY)) {
                            throw new IllegalStateException("Check light failed at " + this.mutablePos + "!");
                        }
                    }
                }
            }
        }
    }

    private boolean diffuseSkylightInBlockColumn(ILightingManager lm, ICube cube, BlockPos.MutableBlockPos pos, int minBlockY, int maxBlockY) {
        int cubeMinBlockY = Coords.cubeToMinBlock(cube.getY());
        int cubeMaxBlockY = Coords.cubeToMaxBlock(cube.getY());
        int maxBlockYInCube = Math.min(cubeMaxBlockY, maxBlockY);
        int minBlockYInCube = Math.max(cubeMinBlockY, minBlockY);
        for (int blockY = maxBlockYInCube; blockY >= minBlockYInCube; blockY--) {
            pos.func_185336_p(blockY);
            if (needsSkylightUpdate(cube, pos)) {
                lm.checkLightFor(EnumSkyBlock.SKY, pos);
            }
        }
        return true;
    }

    private static boolean needsSkylightUpdate(ICube cube, BlockPos.MutableBlockPos pos) {
        return cube.getBlockState(pos).getLightOpacity(cube.getWorld(), pos) < 15;
    }

    @Nullable
    private static ImmutablePair<Integer, Integer> getMinMaxLightUpdateY(ICube cube, int localX, int localZ) {
        IColumn column = cube.getColumn();
        int heightMax = ((IColumnInternal) column).getTopYWithStaging(localX, localZ);
        int cubeY = cube.getY();
        if (Coords.blockToCube(heightMax) < cubeY) {
            return null;
        }
        int previousMaxHeight = column.getOpacityIndex().getTopBlockY(localX, localZ);
        return new ImmutablePair<>(Integer.valueOf(previousMaxHeight), Integer.valueOf(heightMax));
    }
}
