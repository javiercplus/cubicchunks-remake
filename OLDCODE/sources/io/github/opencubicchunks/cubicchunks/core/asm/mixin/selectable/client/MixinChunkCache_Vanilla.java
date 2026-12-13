package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.client;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/client/MixinChunkCache_Vanilla.class */
@MethodsReturnNonnullByDefault
@Mixin({ChunkCache.class})
@ParametersAreNonnullByDefault
public abstract class MixinChunkCache_Vanilla {

    @Shadow
    public World field_72815_e;

    @Shadow
    protected int field_72818_a;

    @Shadow
    protected int field_72816_b;

    @Shadow
    protected Chunk[][] field_72817_c;

    @Shadow(remap = false)
    abstract boolean withinBounds(int i, int i2);

    @Inject(method = {"getBiome"}, at = {@At("HEAD")}, cancellable = true)
    private void getBiome(BlockPos pos, CallbackInfoReturnable<Biome> cir) {
        ICubicWorld cworld = this.field_72815_e;
        if (!cworld.isCubicWorld()) {
            return;
        }
        int chunkX = Coords.blockToCube(pos.func_177958_n()) - this.field_72818_a;
        int chunkZ = Coords.blockToCube(pos.func_177952_p()) - this.field_72816_b;
        if (!withinBounds(chunkX, chunkZ)) {
            cir.setReturnValue(Biomes.field_76772_c);
        } else {
            ICube cube = this.field_72817_c[chunkX][chunkZ].getCube(Coords.blockToCube(pos.func_177956_o()));
            cir.setReturnValue(cube.getBiome(pos));
        }
    }
}
