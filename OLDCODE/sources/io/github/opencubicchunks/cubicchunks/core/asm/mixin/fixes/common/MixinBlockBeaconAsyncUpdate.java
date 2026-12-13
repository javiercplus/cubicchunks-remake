package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubeProviderServer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinBlockBeaconAsyncUpdate.class */
@Mixin(targets = {"net.minecraft.block.BlockBeacon$1"})
public class MixinBlockBeaconAsyncUpdate {

    @Shadow(remap = false, aliases = {"field_180358_a"})
    @Final
    World val$worldIn;

    @Shadow(remap = false, aliases = {"field_180357_b"})
    @Final
    BlockPos val$glassPos;

    @Inject(method = {"run"}, at = {@At("HEAD")}, cancellable = true)
    private void runCubicChunks(CallbackInfo ci) {
        if (!this.val$worldIn.isCubicWorld()) {
            return;
        }
        ci.cancel();
        int blockX = this.val$glassPos.func_177958_n();
        int blockZ = this.val$glassPos.func_177952_p();
        int blockY = this.val$glassPos.func_177956_o();
        int cubeX = Coords.blockToCube(blockX);
        int cubeZ = Coords.blockToCube(blockZ);
        int cubeY = Coords.blockToCube(this.val$glassPos.func_177956_o());
        ICubeProviderServer cubeProvider = this.val$worldIn.getCubeCache();
        ICube cube = cubeProvider.getCube(cubeX, cubeY, cubeZ, ICubeProviderServer.Requirement.GET_CACHED);
        while (true) {
            ICube cube2 = cube;
            if (cube2 != null) {
                BlockPos blockpos = new BlockPos(blockX, blockY, blockZ);
                if (cube2.getColumn().func_177444_d(blockpos)) {
                    IBlockState block = cube2.getBlockState(blockpos);
                    if (block.func_177230_c() == Blocks.field_150461_bJ) {
                        this.val$worldIn.func_152344_a(() -> {
                            TileEntityBeacon tileEntityBeaconFunc_175625_s = this.val$worldIn.func_175625_s(blockpos);
                            if (tileEntityBeaconFunc_175625_s instanceof TileEntityBeacon) {
                                tileEntityBeaconFunc_175625_s.func_174908_m();
                                this.val$worldIn.func_175641_c(blockpos, Blocks.field_150461_bJ, 1, 0);
                            }
                        });
                    }
                    blockY--;
                    int cubeY2 = Coords.blockToCube(blockY);
                    cube = cubeProvider.getCube(cubeX, cubeY2, cubeZ, ICubeProviderServer.Requirement.GET_CACHED);
                } else {
                    return;
                }
            } else {
                return;
            }
        }
    }
}
