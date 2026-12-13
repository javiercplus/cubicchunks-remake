package io.github.opencubicchunks.cubicchunks.core.lighting;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/ILightBlockAccess.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ILightBlockAccess {
    int getBlockLightOpacity(BlockPos blockPos);

    int getLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos);

    boolean setLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos, int i);

    boolean canSeeSky(BlockPos blockPos);

    int getEmittedLight(BlockPos blockPos, EnumSkyBlock enumSkyBlock);

    void markEdgeNeedLightUpdate(BlockPos blockPos, EnumSkyBlock enumSkyBlock);

    default int computeLightValue(BlockPos pos) {
        if (canSeeSky(pos)) {
            return 15;
        }
        int lightSubtract = getBlockLightOpacity(pos);
        if (lightSubtract < 1) {
            lightSubtract = 1;
        }
        if (lightSubtract >= 15) {
            return 0;
        }
        BlockPos.PooledMutableBlockPos currentPos = BlockPos.PooledMutableBlockPos.func_185346_s();
        int maxValue = 0;
        for (EnumFacing enumfacing : EnumFacing.field_82609_l) {
            currentPos.func_189533_g(pos).func_189536_c(enumfacing);
            int currentValue = getLightFor(EnumSkyBlock.SKY, currentPos) - lightSubtract;
            if (currentValue > maxValue) {
                maxValue = currentValue;
            }
            if (maxValue >= 14) {
                return maxValue;
            }
        }
        currentPos.func_185344_t();
        return maxValue;
    }

    default boolean hasNeighborsAccessible(BlockPos pos) {
        return true;
    }

    default int getLightFromNeighbors(EnumSkyBlock type, BlockPos pos, BlockPos.MutableBlockPos scratchPos) {
        int blockLightOpacity = getBlockLightOpacity(pos);
        if (blockLightOpacity > 15) {
            return 0;
        }
        int max = 0;
        for (EnumFacing direction : EnumFacing.field_82609_l) {
            scratchPos.func_189533_g(pos);
            scratchPos.func_189536_c(direction);
            int light = getLightFor(type, scratchPos);
            if (light > max) {
                max = light;
                if (max >= 15) {
                    break;
                }
            }
        }
        int decrease = Math.max(1, blockLightOpacity);
        return Math.max(0, max - decrease);
    }
}
