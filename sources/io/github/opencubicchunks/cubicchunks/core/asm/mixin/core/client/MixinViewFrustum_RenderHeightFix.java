package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import java.util.function.BooleanSupplier;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinViewFrustum_RenderHeightFix.class */
@MethodsReturnNonnullByDefault
@Mixin({ViewFrustum.class})
@ParametersAreNonnullByDefault
public class MixinViewFrustum_RenderHeightFix {

    @Shadow
    @Final
    protected World field_178167_b;

    @Shadow
    public RenderChunk[] field_178164_f;

    @Shadow
    protected int field_178165_d;

    @Shadow
    protected int field_178168_c;

    @Shadow
    protected int field_178166_e;

    @Unique
    private int cubicchunks_oldViewX = Integer.MAX_VALUE;

    @Unique
    private int cubicchunks_oldViewY = Integer.MAX_VALUE;

    @Unique
    private int cubicchunks_oldViewZ = Integer.MAX_VALUE;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !MixinViewFrustum_RenderHeightFix.class.desiredAssertionStatus();
    }

    @Inject(method = {"updateChunkPositions"}, at = {@At("HEAD")}, cancellable = true, require = 1)
    private void updateChunkPositionsInject(double viewEntityX, double viewEntityZ, CallbackInfo cbi) {
        if (!this.field_178167_b.isCubicWorld()) {
            return;
        }
        Entity view = Minecraft.func_71410_x().func_175606_aa();
        int viewX = Coords.blockToCube(view.field_70165_t);
        int viewY = Coords.blockToCube(view.field_70163_u);
        int viewZ = Coords.blockToCube(view.field_70161_v);
        int dx = this.field_178165_d;
        int dy = this.field_178168_c;
        int dz = this.field_178166_e;
        RenderChunk[] chunks = this.field_178164_f;
        int minX = viewX - (dx >> 1);
        int minY = viewY - (dy >> 1);
        int minZ = viewZ - (dz >> 1);
        int px = MathHelper.func_76137_a(minX, dx) * dx;
        int py = MathHelper.func_76137_a(minY, dy) * dy;
        int pz = MathHelper.func_76137_a(minZ, dz) * dz;
        long changeX = ((long) viewX) - ((long) this.cubicchunks_oldViewX);
        long changeY = ((long) viewY) - ((long) this.cubicchunks_oldViewY);
        long changeZ = ((long) viewZ) - ((long) this.cubicchunks_oldViewZ);
        this.cubicchunks_oldViewX = viewX;
        this.cubicchunks_oldViewY = viewY;
        this.cubicchunks_oldViewZ = viewZ;
        if (Math.abs(changeX) <= 1 && Math.abs(changeY) <= 1 && Math.abs(changeZ) <= 1) {
            if (changeX != 0) {
                int xIndex = Math.floorMod(changeX < 0 ? minX - px : (minX - px) - 1, dx);
                int blockX = cubicchunks_getBlockCoord(xIndex, dx, px, minX);
                for (int zIndex = 0; zIndex < dz; zIndex++) {
                    int blockZ = cubicchunks_getBlockCoord(zIndex, dz, pz, minZ);
                    int idxZ = zIndex * dy * dx;
                    for (int yIndex = 0; yIndex < dy; yIndex++) {
                        int blockY = cubicchunks_getBlockCoord(yIndex, dy, py, minY);
                        int idxYZ = idxZ + (yIndex * dx);
                        chunks[idxYZ + xIndex].func_189562_a(blockX, blockY, blockZ);
                    }
                }
            }
            if (changeY != 0) {
                int yIndex2 = Math.floorMod(changeY < 0 ? minY - py : (minY - py) - 1, dy);
                int blockY2 = cubicchunks_getBlockCoord(yIndex2, dy, py, minY);
                for (int zIndex2 = 0; zIndex2 < dz; zIndex2++) {
                    int blockZ2 = cubicchunks_getBlockCoord(zIndex2, dz, pz, minZ);
                    int idxZ2 = zIndex2 * dy * dx;
                    int idxYZ2 = idxZ2 + (yIndex2 * dx);
                    for (int xIndex2 = 0; xIndex2 < dx; xIndex2++) {
                        int blockX2 = cubicchunks_getBlockCoord(xIndex2, dx, px, minX);
                        chunks[idxYZ2 + xIndex2].func_189562_a(blockX2, blockY2, blockZ2);
                    }
                }
            }
            if (changeZ != 0) {
                int zIndex3 = Math.floorMod(changeZ < 0 ? minZ - pz : (minZ - pz) - 1, dz);
                int blockZ3 = cubicchunks_getBlockCoord(zIndex3, dz, pz, minZ);
                int idxZ3 = zIndex3 * dy * dx;
                for (int yIndex3 = 0; yIndex3 < dy; yIndex3++) {
                    int blockY3 = cubicchunks_getBlockCoord(yIndex3, dy, py, minY);
                    int idxYZ3 = idxZ3 + (yIndex3 * dx);
                    for (int xIndex3 = 0; xIndex3 < dx; xIndex3++) {
                        int blockX3 = cubicchunks_getBlockCoord(xIndex3, dx, px, minX);
                        chunks[idxYZ3 + xIndex3].func_189562_a(blockX3, blockY3, blockZ3);
                    }
                }
            }
            if (!$assertionsDisabled) {
                BooleanSupplier booleanSupplier = () -> {
                    for (int zIndex4 = 0; zIndex4 < dz; zIndex4++) {
                        int blockZ4 = cubicchunks_getBlockCoord(zIndex4, dz, pz, minZ);
                        int idxZ4 = zIndex4 * dy * dx;
                        for (int yIndex4 = 0; yIndex4 < dy; yIndex4++) {
                            int blockY4 = cubicchunks_getBlockCoord(yIndex4, dy, py, minY);
                            int idxYZ4 = idxZ4 + (yIndex4 * dx);
                            for (int xIndex4 = 0; xIndex4 < dx; xIndex4++) {
                                int blockX4 = cubicchunks_getBlockCoord(xIndex4, dx, px, minX);
                                BlockPos pos = chunks[idxYZ4 + xIndex4].func_178568_j();
                                if (pos.func_177958_n() != blockX4 || pos.func_177956_o() != blockY4 || pos.func_177952_p() != blockZ4) {
                                    return false;
                                }
                            }
                        }
                    }
                    return true;
                };
                if (!booleanSupplier.getAsBoolean()) {
                    throw new AssertionError("Not all RenderChunks are in the correct position!");
                }
            }
        } else {
            for (int zIndex4 = 0; zIndex4 < dz; zIndex4++) {
                int blockZ4 = cubicchunks_getBlockCoord(zIndex4, dz, pz, minZ);
                int idxZ4 = zIndex4 * dy * dx;
                for (int yIndex4 = 0; yIndex4 < dy; yIndex4++) {
                    int blockY4 = cubicchunks_getBlockCoord(yIndex4, dy, py, minY);
                    int idxYZ4 = idxZ4 + (yIndex4 * dx);
                    for (int xIndex4 = 0; xIndex4 < dx; xIndex4++) {
                        int blockX4 = cubicchunks_getBlockCoord(xIndex4, dx, px, minX);
                        chunks[idxYZ4 + xIndex4].func_189562_a(blockX4, blockY4, blockZ4);
                    }
                }
            }
        }
        cbi.cancel();
    }

    @Unique
    private static int cubicchunks_getBlockCoord(int index, int d, int p, int min) {
        int coord = p + index;
        if (coord < min) {
            coord += d;
        }
        return coord << 4;
    }

    @Inject(method = {"getRenderChunk"}, at = {@At("HEAD")}, cancellable = true, require = 1)
    private void getRenderChunkInject(BlockPos pos, CallbackInfoReturnable<RenderChunk> cbi) {
        if (!this.field_178167_b.isCubicWorld()) {
            return;
        }
        int x = Coords.blockToCube(pos.func_177958_n());
        int y = Coords.blockToCube(pos.func_177956_o());
        int z = Coords.blockToCube(pos.func_177952_p());
        int x2 = x % this.field_178165_d;
        if (x2 < 0) {
            x2 += this.field_178165_d;
        }
        int y2 = y % this.field_178168_c;
        if (y2 < 0) {
            y2 += this.field_178168_c;
        }
        int z2 = z % this.field_178166_e;
        if (z2 < 0) {
            z2 += this.field_178166_e;
        }
        int index = (((z2 * this.field_178168_c) + y2) * this.field_178165_d) + x2;
        RenderChunk renderChunk = this.field_178164_f[index];
        cbi.setReturnValue(renderChunk);
    }
}
