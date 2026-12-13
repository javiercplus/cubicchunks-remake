package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.common;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.GetCollisionBoxesEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/common/MixinWorld_SlowCollisionCheck.class */
@Mixin({World.class})
public abstract class MixinWorld_SlowCollisionCheck implements ICubicWorld {
    @Shadow
    public abstract boolean func_191503_g(Entity entity);

    @Shadow
    public abstract WorldBorder func_175723_af();

    @Shadow
    public abstract boolean func_175667_e(BlockPos blockPos);

    @Shadow
    public abstract IBlockState func_180495_p(BlockPos blockPos);

    /* JADX WARN: Code duplicated, block: B:25:0x00a0  */
    @Overwrite(constraints = "MC_FORGE(23)")
    private boolean func_191504_a(@Nullable Entity entity, AxisAlignedBB aabb, boolean flagArg, @Nullable List<AxisAlignedBB> aabbList) {
        boolean z;
        int minX = MathHelper.func_76128_c(aabb.field_72340_a) - 1;
        int maxX = MathHelper.func_76143_f(aabb.field_72336_d) + 1;
        int minY = MathHelper.func_76128_c(aabb.field_72338_b) - 1;
        int maxY = MathHelper.func_76143_f(aabb.field_72337_e) + 1;
        int minZ = MathHelper.func_76128_c(aabb.field_72339_c) - 1;
        int maxZ = MathHelper.func_76143_f(aabb.field_72334_f) + 1;
        WorldBorder worldborder = func_175723_af();
        boolean entityOutsideOfBorder = entity != null && entity.func_174832_aS();
        boolean entityInsideOfBorder = entity != null && func_191503_g(entity);
        IBlockState iblockstate = Blocks.field_150348_b.func_176223_P();
        BlockPos.PooledMutableBlockPos pos = BlockPos.PooledMutableBlockPos.func_185346_s();
        for (int x = minX; x < maxX; x++) {
            int z2 = minZ;
            while (z2 < maxZ) {
                if (x != minX) {
                    try {
                        if (x == maxX - 1) {
                            z = true;
                        } else {
                            z = false;
                        }
                    } catch (Throwable th) {
                        pos.func_185344_t();
                        throw th;
                    }
                } else {
                    z = true;
                }
                boolean isXboundary = z;
                boolean isZBoundary = z2 == minZ || z2 == maxZ - 1;
                if ((!isXboundary || !isZBoundary) && isBlockColumnLoaded(pos.func_181079_c(x, 64, z2))) {
                    for (int y = minY; y < maxY; y++) {
                        if (((!isXboundary && !isZBoundary) || y != maxY - 1) && func_175667_e(pos.func_181079_c(x, y, z2))) {
                            if (flagArg) {
                                if (x < -30000000 || x >= 30000000 || z2 < -30000000 || z2 >= 30000000) {
                                    pos.func_185344_t();
                                    return true;
                                }
                            } else if (entity != null && entityOutsideOfBorder == entityInsideOfBorder) {
                                entity.func_174821_h(!entityInsideOfBorder);
                            }
                            pos.func_181079_c(x, y, z2);
                            IBlockState iblockstate1 = (flagArg || worldborder.func_177746_a(pos) || !entityInsideOfBorder) ? func_180495_p(pos) : iblockstate;
                            iblockstate1.func_185908_a((World) this, pos, aabb, aabbList, entity, false);
                            MinecraftForge.EVENT_BUS.post(new GetCollisionBoxesEvent((World) this, (Entity) null, aabb, aabbList));
                            if (flagArg && !aabbList.isEmpty()) {
                                pos.func_185344_t();
                                return true;
                            }
                        }
                    }
                }
                z2++;
            }
        }
        pos.func_185344_t();
        return !aabbList.isEmpty();
    }
}
