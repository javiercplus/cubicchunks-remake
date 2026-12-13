package io.github.opencubicchunks.cubicchunks.mixin.core.common.world.level;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.util.CubicLightMath;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicChunkMapHolder;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Routes block reads/writes whose Y lies outside the vanilla build range to the
 * per-level CubeMap, so cubic storage can serve arbitrary heights while vanilla
 * 2D columns keep working inside [getMinY(), getMaxY()).
 */
@Mixin(Level.class)
public abstract class MixinLevel {

    @Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
    private void cc_getBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        CubeMap map = this.cc_cubeMapFor(pos.getY());
        if (map != null) {
            cir.setReturnValue(map.getBlockState(pos));
            return;
        }
        LevelCube clientCube = this.cc_clientCubeFor(pos);
        if (clientCube != null) {
            cir.setReturnValue(clientCube.getBlockState(local(pos.getX()), local(pos.getY()), local(pos.getZ())));
        }
    }

    @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
    private void cc_getFluidState(BlockPos pos, CallbackInfoReturnable<FluidState> cir) {
        CubeMap map = this.cc_cubeMapFor(pos.getY());
        if (map != null) {
            cir.setReturnValue(map.getFluidState(pos));
            return;
        }
        LevelCube clientCube = this.cc_clientCubeFor(pos);
        if (clientCube != null) {
            cir.setReturnValue(clientCube.getFluidState(local(pos.getX()), local(pos.getY()), local(pos.getZ())));
        }
    }

    @Inject(method = "getBlockEntity", at = @At("HEAD"), cancellable = true)
    private void cc_getBlockEntity(BlockPos pos, CallbackInfoReturnable<BlockEntity> cir) {
        CubeMap map = this.cc_cubeMapFor(pos.getY());
        if (map != null) {
            cir.setReturnValue(map.getBlockEntity(pos));
            return;
        }
        LevelCube clientCube = this.cc_clientCubeFor(pos);
        if (clientCube != null) {
            cir.setReturnValue(clientCube.getBlockEntity(pos));
        }
    }

    @Inject(method = "setBlockEntity", at = @At("HEAD"), cancellable = true)
    private void cc_setBlockEntity(BlockEntity blockEntity, CallbackInfo ci) {
        BlockPos pos = blockEntity.getBlockPos();
        CubeMap map = this.cc_cubeMapFor(pos.getY());
        if (map != null) {
            map.setBlockEntity(blockEntity);
            ci.cancel();
            return;
        }
        LevelCube clientCube = this.cc_clientCubeFor(pos);
        if (clientCube != null) {
            clientCube.setBlockEntity(blockEntity);
            ci.cancel();
        }
    }

    @Inject(method = "removeBlockEntity", at = @At("HEAD"), cancellable = true)
    private void cc_removeBlockEntity(BlockPos pos, CallbackInfo ci) {
        CubeMap map = this.cc_cubeMapFor(pos.getY());
        if (map != null) {
            map.removeBlockEntity(pos);
            ci.cancel();
            return;
        }
        LevelCube clientCube = this.cc_clientCubeFor(pos);
        if (clientCube != null) {
            clientCube.removeBlockEntity(pos);
            ci.cancel();
        }
    }

    @Inject(method = "setBlock", at = @At("HEAD"), cancellable = true)
    private void cc_setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft,
                             CallbackInfoReturnable<Boolean> cir) {
        CubeMap map = this.cc_cubeMapFor(pos.getY());
        if (map != null) {
            cir.setReturnValue(map.setBlock(pos, state));
            return;
        }
        LevelCube clientCube = this.cc_clientCubeFor(pos);
        if (clientCube != null
                && CubicClientCubes.setBlockLocal(pos.getX(), pos.getY(), pos.getZ(), state)) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Cubic-mode {@code isInWorldBounds}: allow arbitrary Y within the horizontal limit.
     *
     * <p>We deliberately do NOT override {@code isOutsideBuildHeight}: Sodium (and other
     * section-index-based renderers) call it to decide whether a section index is valid,
     * and forcing it to {@code false} for out-of-range Y makes them index arrays with
     * {@code getSectionIndexFromSectionY(y) == -1} (crash). Build-height bypass is applied
     * only at the interaction entry points (packet redirects + this method).</p>
     */
    @Inject(method = "isInWorldBounds", at = @At("HEAD"), cancellable = true)
    private void cc_isInWorldBounds(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (CubicRuntime.isCubicEnabled()) {
            Level self = (Level) (Object) this;
            boolean inBounds = CubicRuntime.isInsideWorldHorizontal(pos.getX(), pos.getZ())
                    && !CubicRuntime.isOutsideBuildHeight(pos.getY(), self.getMinY(), self.getMaxY());
            cir.setReturnValue(inBounds);
        }
    }

    /** Reports out-of-range cubic positions as loaded once their cube is present in memory. */
    @Inject(method = "isLoaded", at = @At("HEAD"), cancellable = true)
    private void cc_isLoaded(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        LevelCube clientCube = this.cc_clientCubeFor(pos);
        if (clientCube != null) {
            cir.setReturnValue(true);
            return;
        }
        CubeMap map = this.cc_cubeMapFor(pos.getY());
        if (map != null) {
            int shift = CubicConstants.SIZE_BITS;
            CloPos cloPos = CloPos.cube(pos.getX() >> shift, pos.getY() >> shift, pos.getZ() >> shift);
            cir.setReturnValue(map.hasLoadedCube(cloPos));
        }
    }

    @Unique
    private LevelCube cc_clientCubeFor(BlockPos pos) {
        Object self = this;
        if (!CubicRuntime.isCubicEnabled() || self instanceof ServerLevel) {
            return null;
        }
        Level level = (Level) self;
        int y = pos.getY();
        if (y >= level.getMinY() && y < level.getMaxY()) {
            return null;
        }
        int shift = CubicConstants.SIZE_BITS;
        return CubicClientCubes.get(CloPos.cube(pos.getX() >> shift, y >> shift, pos.getZ() >> shift).asLong());
    }

    /**
     * Loaded cube for a position outside the vanilla range, without forcing generation.
     * Server reads go through the {@code CubeMap}; client reads go through the streamed
     * {@link CubicClientCubes} cache. Returns {@code null} for in-range positions.
     */
    @Unique
    private LevelCube cc_peekCubeFor(BlockPos pos) {
        Object self = this;
        Level level = (Level) self;
        int y = pos.getY();
        if (y >= level.getMinY() && y < level.getMaxY()) {
            return null;
        }
        int shift = CubicConstants.SIZE_BITS;
        CloPos cloPos = CloPos.cube(pos.getX() >> shift, y >> shift, pos.getZ() >> shift);
        if (self instanceof ServerLevel) {
            CubeMap map = this.cc_cubeMapFor(y);
            return map == null ? null : map.peekLoadedCube(cloPos);
        }
        return CubicClientCubes.get(cloPos.asLong());
    }

    // ---- FASE 1: real light + biome for cubic positions -------------------------------

    /**
     * Overrides the {@code BlockAndLightGetter.getBrightness} default so entity/block
     * models outside {@code [minY, maxY)} are no longer rendered black. This becomes a
     * real override on {@code Level}, covering both {@code ClientLevel} and
     * {@code ServerLevel}.
     */
    public int getBrightness(LightLayer layer, BlockPos pos) {
        Level level = (Level) (Object) this;
        if (CubicRuntime.isCubicEnabled()) {
            int y = pos.getY();
            if (y < level.getMinY() || y >= level.getMaxY()) {
                LevelCube cube = this.cc_peekCubeFor(pos);
                int lx = pos.getX() & (LevelCube.SIZE - 1);
                int ly = y & (LevelCube.SIZE - 1);
                int lz = pos.getZ() & (LevelCube.SIZE - 1);
                if (layer == LightLayer.SKY) {
                    int nibble = cube == null ? 0 : cube.getSkyLightAt(lx, ly, lz);
                    return CubicLightMath.skyBrightness(y, level.getMinY(), level.getMaxY(), cube != null, nibble);
                }
                int nibble = cube == null ? 0 : cube.getBlockLightAt(lx, ly, lz);
                return CubicLightMath.blockBrightness(cube != null, nibble);
            }
        }
        return level.getLightEngine().getLayerListener(layer).getLightValue(pos);
    }

    public int getRawBrightness(BlockPos pos, int ambientDarkening) {
        Level level = (Level) (Object) this;
        if (CubicRuntime.isCubicEnabled()) {
            int y = pos.getY();
            if (y < level.getMinY() || y >= level.getMaxY()) {
                int sky = this.getBrightness(LightLayer.SKY, pos);
                int block = this.getBrightness(LightLayer.BLOCK, pos);
                return CubicLightMath.rawBrightness(sky, block, ambientDarkening);
            }
        }
        return level.getLightEngine().getRawBrightness(pos, ambientDarkening);
    }

    /** Routes biome lookups outside the vanilla range to the stored cube biome. */
    public Holder<Biome> getBiome(BlockPos pos) {
        Level level = (Level) (Object) this;
        if (CubicRuntime.isCubicEnabled()) {
            int y = pos.getY();
            if (y < level.getMinY() || y >= level.getMaxY()) {
                LevelCube cube = this.cc_peekCubeFor(pos);
                if (cube != null) {
                    return cube.getBiomeAt(pos.getX() & (LevelCube.SIZE - 1), y & (LevelCube.SIZE - 1),
                            pos.getZ() & (LevelCube.SIZE - 1));
                }
                int clampedY = Mth.clamp(y, level.getMinY(), level.getMaxY() - 1);
                return level.getBiomeManager().getBiome(new BlockPos(pos.getX(), clampedY, pos.getZ()));
            }
        }
        return level.getBiomeManager().getBiome(pos);
    }

    /** Routes quart-space biome lookups (generation/spawn) to the stored cube biome. */
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
        Level level = (Level) (Object) this;
        int resolvedQuartY = quartY;
        if (CubicRuntime.isCubicEnabled()) {
            int blockY = quartY << 2;
            if (blockY < level.getMinY() || blockY >= level.getMaxY()) {
                int blockX = quartX << 2;
                int blockZ = quartZ << 2;
                LevelCube cube = this.cc_peekCubeFor(new BlockPos(blockX, blockY, blockZ));
                if (cube != null) {
                    return cube.getBiomeAt(blockX & (LevelCube.SIZE - 1), blockY & (LevelCube.SIZE - 1),
                            blockZ & (LevelCube.SIZE - 1));
                }
                resolvedQuartY = Mth.clamp(quartY, level.getMinY() >> 2, (level.getMaxY() - 1) >> 2);
            }
        }
        ChunkAccess chunk = level.getChunk(QuartPos.toSection(quartX), QuartPos.toSection(quartZ),
                ChunkStatus.BIOMES, false);
        return chunk == null ? level.getUncachedNoiseBiome(quartX, resolvedQuartY, quartZ)
                : chunk.getNoiseBiome(quartX, resolvedQuartY, quartZ);
    }

    @Unique
    private static int local(int coord) {
        return coord & (LevelCube.SIZE - 1);
    }

    @Unique
    private CubeMap cc_cubeMapFor(int y) {
        Object self = this;
        if (!CubicRuntime.isCubicEnabled() || !(self instanceof ServerLevel level)) {
            return null;
        }
        if (y >= level.getMinY() && y < level.getMaxY()) {
            return null;
        }
        return ((CubicChunkMapHolder) ((ServerChunkCache) level.getChunkSource()).chunkMap)
                .cubicchunks$getCubeMap();
    }
}
