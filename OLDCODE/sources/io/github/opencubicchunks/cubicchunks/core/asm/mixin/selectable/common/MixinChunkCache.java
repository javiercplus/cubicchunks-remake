package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.common;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldType;
import io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal;
import io.github.opencubicchunks.cubicchunks.core.world.ICubicChunkCache;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.util.Constants;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/common/MixinChunkCache.class */
@MethodsReturnNonnullByDefault
@Mixin({ChunkCache.class})
@ParametersAreNonnullByDefault
public class MixinChunkCache implements ICubicChunkCache {

    @Shadow
    public World field_72815_e;

    @Nonnull
    private Cube[][][] cubes;
    private int originX;
    private int originY;
    private int originZ;
    private int dx;
    private int dy;
    private int dz;
    boolean isCubic = false;
    private IBlockState air = Blocks.field_150350_a.func_176223_P();

    @Inject(method = {Constants.CTOR}, at = {@At("RETURN")})
    private void initChunkCache(World worldIn, BlockPos posFromIn, BlockPos posToIn, int subIn, CallbackInfo ci) {
        if (worldIn == null || !((ICubicWorld) worldIn).isCubicWorld() || !(worldIn.func_175624_G() instanceof ICubicWorldType)) {
            return;
        }
        this.isCubic = true;
        CubePos start = CubePos.fromBlockCoords(posFromIn.func_177982_a(-subIn, -subIn, -subIn));
        CubePos end = CubePos.fromBlockCoords(posToIn.func_177982_a(subIn, subIn, subIn));
        this.dx = Math.abs(end.getX() - start.getX()) + 1;
        this.dy = Math.abs(end.getY() - start.getY()) + 1;
        this.dz = Math.abs(end.getZ() - start.getZ()) + 1;
        ICubeProviderInternal prov = worldIn.func_72863_F();
        this.cubes = new Cube[this.dx][this.dy][this.dz];
        this.originX = Math.min(start.getX(), end.getX());
        this.originY = Math.min(start.getY(), end.getY());
        this.originZ = Math.min(start.getZ(), end.getZ());
        for (int relativeCubeX = 0; relativeCubeX < this.dx; relativeCubeX++) {
            for (int relativeCubeZ = 0; relativeCubeZ < this.dz; relativeCubeZ++) {
                for (int relativeCubeY = 0; relativeCubeY < this.dy; relativeCubeY++) {
                    Cube cube = prov.getCube(this.originX + relativeCubeX, this.originY + relativeCubeY, this.originZ + relativeCubeZ);
                    this.cubes[relativeCubeX][relativeCubeY][relativeCubeZ] = cube;
                }
            }
        }
    }

    @Inject(method = {"getBlockState"}, at = {@At("HEAD")}, cancellable = true)
    private void getBlockState(BlockPos pos, CallbackInfoReturnable<IBlockState> cir) {
        if (!this.isCubic) {
            return;
        }
        Cube cube = getCube(pos);
        if (cube == null) {
            cir.setReturnValue(this.air);
        } else {
            cir.setReturnValue(cube.getBlockState(pos));
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.ICubicChunkCache
    @Nullable
    public Cube getCube(BlockPos pos) {
        if (!this.isCubic) {
            return null;
        }
        int blockX = pos.func_177958_n();
        int blockY = pos.func_177956_o();
        int blockZ = pos.func_177952_p();
        int cubeX = Coords.blockToCube(blockX) - this.originX;
        int cubeY = Coords.blockToCube(blockY) - this.originY;
        int cubeZ = Coords.blockToCube(blockZ) - this.originZ;
        if (cubeX < 0 || cubeX >= this.dx || cubeY < 0 || cubeY >= this.dy || cubeZ < 0 || cubeZ >= this.dz) {
            return null;
        }
        return this.cubes[cubeX][cubeY][cubeZ];
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.ICubicChunkCache
    public boolean isCubic() {
        return this.isCubic;
    }
}
