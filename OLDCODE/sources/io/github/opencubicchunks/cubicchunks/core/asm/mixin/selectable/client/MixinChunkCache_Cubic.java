package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.client;

import io.github.opencubicchunks.cubicchunks.core.world.ICubicChunkCache;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/client/MixinChunkCache_Cubic.class */
@MethodsReturnNonnullByDefault
@Mixin({ChunkCache.class})
@ParametersAreNonnullByDefault
public abstract class MixinChunkCache_Cubic implements ICubicChunkCache {

    @Shadow
    public World field_72815_e;

    @Inject(method = {"getBiome"}, at = {@At("HEAD")}, cancellable = true)
    private void getBiome(BlockPos pos, CallbackInfoReturnable<Biome> cir) {
        if (!isCubic()) {
            return;
        }
        Cube cube = getCube(pos);
        if (cube == null) {
            cir.setReturnValue(Biomes.field_76772_c);
        } else {
            cir.setReturnValue(cube.getBiome(pos));
        }
    }
}
