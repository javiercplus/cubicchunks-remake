package io.github.opencubicchunks.cubicchunks.core.lighting;

import gnu.trove.set.TIntSet;
import gnu.trove.set.hash.TIntHashSet;
import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/SkyLightUpdateCubeSelector.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
class SkyLightUpdateCubeSelector {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !SkyLightUpdateCubeSelector.class.desiredAssertionStatus();
    }

    private SkyLightUpdateCubeSelector() {
        throw new RuntimeException();
    }

    static TIntSet getCubesY(Chunk column, int localX, int localZ, int minBlockY, int maxBlockY) {
        World world = column.func_177412_p();
        TIntHashSet tIntHashSet = new TIntHashSet();
        if (!world.field_73011_w.func_191066_m()) {
            return tIntHashSet;
        }
        BlockPos mutableBlockPos = new BlockPos.MutableBlockPos(Coords.localToBlock(column.field_76635_g, localX), maxBlockY - 1, Coords.localToBlock(column.field_76647_h, localZ));
        int newMaxBlockY = column.func_76611_b(localX, localZ) - 1;
        int maxCubeY = Coords.blockToCube(newMaxBlockY);
        for (ICube cube : ((IColumn) column).getLoadedCubes()) {
            int cubeY = cube.getY();
            int minCubeBlockY = cubeY * 16;
            if (maxBlockY >= minCubeBlockY) {
                if (cubeY > maxCubeY) {
                    mutableBlockPos.func_181079_c(Coords.localToBlock(cube.getX(), localX), Coords.cubeToMinBlock(cubeY), Coords.localToBlock(cube.getZ(), localZ));
                    if (cube.getLightFor(EnumSkyBlock.SKY, mutableBlockPos) != 15) {
                        tIntHashSet.add(cube.getY());
                    }
                } else if (cubeY == maxCubeY) {
                    tIntHashSet.add(cube.getY());
                    ICube cube2 = ((IColumn) column).getLoadedCube(maxCubeY - 1);
                    if (cube2 != null) {
                        tIntHashSet.add(cube2.getY());
                    }
                } else if (cubeY == maxCubeY - 1) {
                    continue;
                } else {
                    if (!$assertionsDisabled && cubeY >= maxCubeY - 1) {
                        throw new AssertionError();
                    }
                    mutableBlockPos.func_181079_c(Coords.localToBlock(cube.getX(), localX), Coords.cubeToMaxBlock(cubeY), Coords.localToBlock(cube.getZ(), localZ));
                    if (minCubeBlockY + 15 >= minBlockY && cube.getLightFor(EnumSkyBlock.SKY, mutableBlockPos) != 0) {
                        tIntHashSet.add(cube.getY());
                    }
                }
            }
        }
        return tIntHashSet;
    }
}
