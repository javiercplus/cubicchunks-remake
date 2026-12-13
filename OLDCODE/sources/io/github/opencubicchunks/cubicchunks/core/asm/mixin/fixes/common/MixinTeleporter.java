package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import java.util.Random;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinTeleporter.class */
@MethodsReturnNonnullByDefault
@Mixin(value = {Teleporter.class}, priority = 900)
@ParametersAreNonnullByDefault
public class MixinTeleporter {

    @Shadow
    @Final
    protected WorldServer field_85192_a;

    @Shadow
    @Final
    protected Random field_77187_a;

    @Redirect(method = {"placeInExistingPortal"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;add(III)Lnet/minecraft/util/math/BlockPos;"), slice = @Slice(from = @At(value = "NEW", target = "(Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/math/BlockPos;"), to = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;down()Lnet/minecraft/util/math/BlockPos;")))
    private BlockPos makeTopStartPos(BlockPos orig, int dx, int dy, int dz, Entity entity, float rotationYaw) {
        if (this.field_85192_a.isCubicWorld()) {
            return orig.func_177982_a(dx, 128, dz);
        }
        return orig.func_177982_a(dx, dy, dz);
    }

    @ModifyConstant(method = {"placeInExistingPortal"}, constant = {@Constant(intValue = 0, expandZeroConditions = {Constant.Condition.GREATER_THAN_OR_EQUAL_TO_ZERO}, ordinal = 1)})
    private int getScanBottomY(int zero, Entity entity, float rotationYaw) {
        if (this.field_85192_a.isCubicWorld()) {
            return MathHelper.func_76128_c(entity.field_70163_u - 128.0d);
        }
        return zero;
    }

    @Overwrite
    public boolean func_85188_a(Entity entityIn) {
        double distanceToPortal = -1.0d;
        int x = MathHelper.func_76128_c(entityIn.field_70165_t);
        int y = MathHelper.func_76128_c(entityIn.field_70163_u);
        int z = MathHelper.func_76128_c(entityIn.field_70161_v);
        int x1 = x;
        int y1 = y;
        int z1 = z;
        int searchFromY = 70;
        int searchToY = this.field_85192_a.func_72940_L() - 1;
        if (this.field_85192_a.isCubicWorld()) {
            searchFromY = y1 - 128;
            searchToY = y1 + 128;
        }
        int verticalPlane = 0;
        int random = this.field_77187_a.nextInt(4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int ix = x - 16; ix <= x + 16; ix++) {
            double dX = (((double) ix) + 0.5d) - entityIn.field_70165_t;
            for (int iz = z - 16; iz <= z + 16; iz++) {
                double dZ = (((double) iz) + 0.5d) - entityIn.field_70161_v;
                for (int minDepth = 3; minDepth >= 1; minDepth -= 2) {
                    int iy = searchToY;
                    while (iy >= searchFromY) {
                        if (this.field_85192_a.func_175623_d(pos.func_181079_c(ix, iy, iz))) {
                            while (this.field_85192_a.func_175623_d(pos)) {
                                iy--;
                                pos.func_181079_c(ix, iy - 1, iz);
                                if (this.field_85192_a.func_189509_E(pos)) {
                                    break;
                                }
                            }
                            for (int verticalPlaneSelector = random; verticalPlaneSelector < random + 4; verticalPlaneSelector++) {
                                int xPlane = verticalPlaneSelector % 2;
                                int zPlane = 1 - xPlane;
                                if (verticalPlaneSelector % 4 >= 2) {
                                    xPlane = -xPlane;
                                    zPlane = -zPlane;
                                }
                                for (int depth = 0; depth < minDepth; depth++) {
                                    for (int width = 0; width < 4; width++) {
                                        for (int height = -1; height < 4; height++) {
                                            int ix1 = ix + ((width - 1) * xPlane) + (depth * zPlane);
                                            int iy1 = iy + height;
                                            int iz1 = (iz + ((width - 1) * zPlane)) - (depth * xPlane);
                                            pos.func_181079_c(ix1, iy1, iz1);
                                            if ((height < 0 && !this.field_85192_a.func_180495_p(pos).func_185904_a().func_76220_a()) || (height >= 0 && !this.field_85192_a.func_175623_d(pos))) {
                                                break;
                                            }
                                        }
                                    }
                                }
                                double dY = (((double) iy) + 0.5d) - entityIn.field_70163_u;
                                double distanceToPortal1 = (dX * dX) + (dY * dY) + (dZ * dZ);
                                if (distanceToPortal < 0.0d || distanceToPortal1 < distanceToPortal) {
                                    distanceToPortal = distanceToPortal1;
                                    x1 = ix;
                                    y1 = iy;
                                    z1 = iz;
                                    verticalPlane = verticalPlaneSelector % 4;
                                }
                            }
                        }
                        iy--;
                    }
                }
            }
        }
        int xPlane2 = verticalPlane % 2;
        int zPlane2 = 1 - xPlane2;
        if (verticalPlane % 4 >= 2) {
            xPlane2 = -xPlane2;
            zPlane2 = -zPlane2;
        }
        if (distanceToPortal < 0.0d) {
            for (int depth2 = -1; depth2 <= 1; depth2++) {
                for (int width2 = 1; width2 < 3; width2++) {
                    int height2 = -1;
                    while (height2 < 3) {
                        int ix2 = x1 + ((width2 - 1) * xPlane2) + (depth2 * zPlane2);
                        int iy2 = y1 + height2;
                        int iz2 = (z1 + ((width2 - 1) * zPlane2)) - (depth2 * xPlane2);
                        boolean isBase = height2 < 0;
                        this.field_85192_a.func_175656_a(new BlockPos(ix2, iy2, iz2), isBase ? Blocks.field_150343_Z.func_176223_P() : Blocks.field_150350_a.func_176223_P());
                        height2++;
                    }
                }
            }
        }
        IBlockState portal = Blocks.field_150427_aO.func_176223_P().func_177226_a(BlockPortal.field_176550_a, xPlane2 == 0 ? EnumFacing.Axis.Z : EnumFacing.Axis.X);
        int width3 = 0;
        while (width3 < 4) {
            int height3 = -1;
            while (height3 < 4) {
                int ix3 = x1 + ((width3 - 1) * xPlane2);
                int iy3 = y1 + height3;
                int iz3 = z1 + ((width3 - 1) * zPlane2);
                boolean isFrame = width3 == 0 || width3 == 3 || height3 == -1 || height3 == 3;
                this.field_85192_a.func_180501_a(new BlockPos(ix3, iy3, iz3), isFrame ? Blocks.field_150343_Z.func_176223_P() : portal, 2);
                height3++;
            }
            width3++;
        }
        for (int width4 = 0; width4 < 4; width4++) {
            for (int height4 = -1; height4 < 4; height4++) {
                int ix4 = x1 + ((width4 - 1) * xPlane2);
                int iy4 = y1 + height4;
                int iz4 = z1 + ((width4 - 1) * zPlane2);
                BlockPos blockpos = new BlockPos(ix4, iy4, iz4);
                this.field_85192_a.func_175685_c(blockpos, this.field_85192_a.func_180495_p(blockpos).func_177230_c(), false);
            }
        }
        return true;
    }
}
