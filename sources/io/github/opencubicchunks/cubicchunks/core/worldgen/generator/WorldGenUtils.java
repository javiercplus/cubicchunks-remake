package io.github.opencubicchunks.cubicchunks.core.worldgen.generator;

import io.github.opencubicchunks.cubicchunks.api.world.IMinMaxHeight;
import java.util.Random;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/worldgen/generator/WorldGenUtils.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class WorldGenUtils {
    public static IBlockState getRandomBedrockReplacement(World world, Random rand, IBlockState state, int blockY, int bedrockLevels, boolean topBedrock, boolean bottomBedrock) {
        int heightBelowTop;
        int heightAboveBottom;
        if (bottomBedrock && (heightAboveBottom = blockY - ((IMinMaxHeight) world).getMinHeight()) < bedrockLevels) {
            int bedrockChance = Math.max(1, heightAboveBottom + 1);
            if (rand.nextInt(bedrockChance) == 0) {
                return Blocks.field_150357_h.func_176223_P();
            }
        }
        if (topBedrock && (heightBelowTop = (((IMinMaxHeight) world).getMaxHeight() - blockY) - 1) < bedrockLevels) {
            int bedrockChance2 = Math.max(1, heightBelowTop + 1);
            if (rand.nextInt(bedrockChance2) == 0) {
                return Blocks.field_150357_h.func_176223_P();
            }
        }
        return state;
    }
}
