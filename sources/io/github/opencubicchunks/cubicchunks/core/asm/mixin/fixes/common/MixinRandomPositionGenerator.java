package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinRandomPositionGenerator.class */
@MethodsReturnNonnullByDefault
@Mixin({RandomPositionGenerator.class})
@ParametersAreNonnullByDefault
public class MixinRandomPositionGenerator {
    @Overwrite
    private static BlockPos func_191378_a(BlockPos pos, EntityCreature entity) {
        BlockPos currentPos;
        if (!entity.field_70170_p.func_180495_p(pos).func_185904_a().func_76220_a()) {
            return pos;
        }
        BlockPos blockPosFunc_177984_a = pos.func_177984_a();
        while (true) {
            currentPos = blockPosFunc_177984_a;
            if (currentPos.func_177956_o() >= entity.field_70170_p.func_72800_K() || !entity.field_70170_p.func_175667_e(currentPos) || !entity.field_70170_p.func_180495_p(currentPos).func_185904_a().func_76220_a()) {
                break;
            }
            blockPosFunc_177984_a = currentPos.func_177984_a();
        }
        if (!entity.field_70170_p.func_175667_e(currentPos)) {
            return pos;
        }
        return currentPos;
    }
}
