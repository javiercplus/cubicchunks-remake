package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinPathNavigateGround.class */
@MethodsReturnNonnullByDefault
@Mixin({PathNavigateGround.class})
@ParametersAreNonnullByDefault
public abstract class MixinPathNavigateGround extends PathNavigate {
    public MixinPathNavigateGround(EntityLiving entitylivingIn, World worldIn) {
        super(entitylivingIn, worldIn);
    }

    @Overwrite
    public Path func_179680_a(BlockPos posIn) {
        BlockPos pos;
        BlockPos pos2;
        BlockPos pos3;
        if (this.field_75513_b.func_180495_p(posIn).func_185904_a() == Material.field_151579_a) {
            BlockPos blockPosFunc_177977_b = posIn.func_177977_b();
            while (true) {
                pos2 = blockPosFunc_177977_b;
                if (pos2.func_177956_o() <= this.field_75513_b.getMinHeight() || !this.field_75513_b.func_175667_e(pos2) || this.field_75513_b.func_180495_p(pos2).func_185904_a() != Material.field_151579_a) {
                    break;
                }
                blockPosFunc_177977_b = pos2.func_177977_b();
            }
            if (pos2.func_177956_o() > this.field_75513_b.getMinHeight() && this.field_75513_b.func_175667_e(pos2)) {
                return super.func_179680_a(pos2.func_177984_a());
            }
            BlockPos blockPosFunc_177984_a = pos2.func_177984_a();
            while (true) {
                pos3 = blockPosFunc_177984_a;
                if (pos3.func_177956_o() >= this.field_75513_b.getMaxHeight() || !this.field_75513_b.func_175667_e(pos3) || this.field_75513_b.func_180495_p(pos3).func_185904_a() != Material.field_151579_a) {
                    break;
                }
                blockPosFunc_177984_a = pos3.func_177984_a();
            }
            posIn = pos3;
        }
        if (!this.field_75513_b.func_180495_p(posIn).func_185904_a().func_76220_a()) {
            return super.func_179680_a(posIn);
        }
        BlockPos blockPosFunc_177984_a2 = posIn.func_177984_a();
        while (true) {
            pos = blockPosFunc_177984_a2;
            if (pos.func_177956_o() >= this.field_75513_b.getMaxHeight() || !this.field_75513_b.func_175667_e(pos) || !this.field_75513_b.func_180495_p(pos).func_185904_a().func_76220_a()) {
                break;
            }
            blockPosFunc_177984_a2 = pos.func_177984_a();
        }
        if (pos.func_177956_o() >= this.field_75513_b.getMaxHeight() || !this.field_75513_b.func_175667_e(pos)) {
            return super.func_179680_a(posIn);
        }
        return super.func_179680_a(pos);
    }
}
