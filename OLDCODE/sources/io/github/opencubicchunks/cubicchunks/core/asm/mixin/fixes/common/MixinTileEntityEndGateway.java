package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.tileentity.TileEntityEndGateway;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinTileEntityEndGateway.class */
@MethodsReturnNonnullByDefault
@Mixin({TileEntityEndGateway.class})
@ParametersAreNonnullByDefault
public class MixinTileEntityEndGateway {
    @Redirect(method = {"findExitPortal"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getTopFilledSegment()I"))
    private int getChunkTopFilledSegmentExitFromPortal(Chunk chunk) {
        int top = chunk.func_76625_h();
        if (top < 0) {
            return 0;
        }
        return top;
    }

    @Redirect(method = {"findSpawnpointInChunk"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getTopFilledSegment()I"))
    private static int getChunkTopFilledSegmentFindSpawnpoint(Chunk chunk) {
        int top = chunk.func_76625_h();
        if (top < 0) {
            return 0;
        }
        return top;
    }

    @Overwrite
    private static Chunk func_184301_a(World world, Vec3d pos) {
        IColumn iColumnFunc_72964_e = world.func_72964_e(MathHelper.func_76128_c(pos.field_72450_a / 16.0d), MathHelper.func_76128_c(pos.field_72449_c / 16.0d));
        if (iColumnFunc_72964_e.func_177412_p().isCubicWorld()) {
            for (int cubeY = 0; cubeY < 16; cubeY++) {
                iColumnFunc_72964_e.getCube(cubeY);
            }
        }
        return iColumnFunc_72964_e;
    }
}
