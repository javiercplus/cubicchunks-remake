package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.common;

import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.NodeProcessor;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/common/MixinPathNavigate.class */
@MethodsReturnNonnullByDefault
@Mixin({PathNavigate.class})
@ParametersAreNonnullByDefault
public abstract class MixinPathNavigate {

    @Shadow
    protected EntityLiving field_75515_a;

    @Shadow
    protected NodeProcessor field_179695_a;

    @Shadow
    protected Path field_75514_c;

    @Shadow
    protected World field_75513_b;

    @Shadow
    protected abstract Vec3d func_75502_i();

    @Redirect(method = {"getPathToPos"}, at = @At(value = "NEW", target = "net/minecraft/world/ChunkCache"))
    private ChunkCache newChunkCacheToPosRedirect(World worldIn, BlockPos posFromIn, BlockPos posToIn, int subIn, BlockPos target) {
        int x1 = (int) this.field_75515_a.field_70165_t;
        int y1 = (int) this.field_75515_a.field_70163_u;
        int z1 = (int) this.field_75515_a.field_70161_v;
        int x2 = target.func_177958_n();
        int y2 = target.func_177956_o();
        int z2 = target.func_177952_p();
        return new ChunkCache(worldIn, new BlockPos(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2)), new BlockPos(Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)), 4);
    }

    @Redirect(method = {"getPathToEntityLiving"}, at = @At(value = "NEW", target = "net/minecraft/world/ChunkCache"))
    private ChunkCache newChunkCacheToLivingRedirect(World worldIn, BlockPos posFromIn, BlockPos posToIn, int subIn, Entity target) {
        int x1 = (int) this.field_75515_a.field_70165_t;
        int y1 = (int) this.field_75515_a.field_70163_u;
        int z1 = (int) this.field_75515_a.field_70161_v;
        int x2 = (int) target.field_70165_t;
        int y2 = (int) target.field_70163_u;
        int z2 = (int) target.field_70161_v;
        return new ChunkCache(worldIn, new BlockPos(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2)), new BlockPos(Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)), 4);
    }

    @Inject(method = {"pathFollow"}, at = {@At("HEAD")})
    private void pathFollowInitWalkNodeProcessor(CallbackInfo ci) {
        Vec3d vec1 = func_75502_i();
        Vec3d vec2 = this.field_75514_c.func_75881_a(this.field_75515_a, this.field_75514_c.func_75874_d() - 1);
        int x1 = (int) vec1.field_72450_a;
        int y1 = (int) vec1.field_72448_b;
        int z1 = (int) vec1.field_72449_c;
        int x2 = (int) vec2.field_72450_a;
        int y2 = (int) vec2.field_72448_b;
        int z2 = (int) vec2.field_72449_c;
        if (x2 - x1 > 256) {
            CubicChunks.LOGGER.warn("ChunkCache X size requested by WalkNodeProcessor is too big! Capped to 256");
            x2 = x1 + 256;
        } else if (x1 - x2 > 256) {
            CubicChunks.LOGGER.warn("ChunkCache X size requested by WalkNodeProcessor is too big! Capped to 256");
            x2 = x1 - 256;
        }
        if (z2 - z1 > 256) {
            CubicChunks.LOGGER.warn("ChunkCache Z size requested by WalkNodeProcessor is too big! Capped to 256");
            z2 = z1 + 256;
        } else if (z1 - z2 > 256) {
            CubicChunks.LOGGER.warn("ChunkCache Z size requested by WalkNodeProcessor is too big! Capped to 256");
            z2 = z1 - 256;
        }
        if (y2 - y1 > 256) {
            CubicChunks.LOGGER.warn("ChunkCache Y size requested by WalkNodeProcessor is too big! Capped to 256");
            y2 = y1 + 256;
        } else if (y1 - y2 > 256) {
            CubicChunks.LOGGER.warn("ChunkCache Y size requested by WalkNodeProcessor is too big! Capped to 256");
            y2 = y1 - 256;
        }
        ChunkCache chunkCache = new ChunkCache(this.field_75513_b, new BlockPos(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2)), new BlockPos(Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)), 4);
        this.field_179695_a.func_186315_a(chunkCache, this.field_75515_a);
    }

    @Inject(method = {"pathFollow"}, at = {@At("RETURN")})
    private void pathFollowShutWalkNodeProcessor(CallbackInfo ci) {
        this.field_179695_a.func_176163_a();
    }
}
