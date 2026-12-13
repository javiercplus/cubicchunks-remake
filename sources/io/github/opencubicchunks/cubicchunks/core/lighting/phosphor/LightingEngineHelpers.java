package io.github.opencubicchunks.cubicchunks.core.lighting.phosphor;

import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.IBlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/LightingEngineHelpers.class */
public class LightingEngineHelpers {
    private static final IBlockState DEFAULT_BLOCK_STATE = Blocks.field_150350_a.func_176223_P();

    static IBlockState posToState(BlockPos pos, ICube chunk) {
        return posToState(pos, chunk.getStorage());
    }

    static IBlockState posToState(BlockPos pos, ExtendedBlockStorage section) {
        IBlockState state;
        int x = pos.func_177958_n();
        int y = pos.func_177956_o();
        int z = pos.func_177952_p();
        if (section != Chunk.field_186036_a) {
            IBlockStateContainer data = section.func_186049_g();
            int i = data.getStorage().func_188142_a(((y & 15) << 8) | ((z & 15) << 4) | (x & 15));
            if (i != 0 && (state = data.getPalette().func_186039_a(i)) != null) {
                return state;
            }
        }
        return DEFAULT_BLOCK_STATE;
    }
}
