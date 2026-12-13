package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import java.nio.file.Path;
import java.util.function.BooleanSupplier;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicChunkMapHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public abstract class MixinChunkMap implements CubicChunkMapHolder {
    private static final Logger CC_LOGGER = LoggerFactory.getLogger("cubicchunks");

    @Shadow @Final private ServerLevel level;
    @Unique private CubeMap cc_cubeMap;

    @Override
    public CubeMap cubicchunks$getCubeMap() {
        return CubicLevels.isCubicLevel(this.level) ? this.cc_getOrCreateCubeMap() : null;
    }

    @Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("HEAD"))
    private void cc_tickCubeMap(BooleanSupplier hasTime, CallbackInfo ci) {
        if (CubicLevels.isCubicLevel(this.level)) {
            this.cc_getOrCreateCubeMap().tick();
        }
    }

    @Inject(method = "saveAllChunks(Z)V", at = @At("HEAD"))
    private void cc_saveCubeMap(boolean flush, CallbackInfo ci) {
        if (this.cc_cubeMap != null) {
            this.cc_cubeMap.saveAll(flush);
        }
    }

    @Inject(method = "move", at = @At("TAIL"))
    private void cc_movePlayer(ServerPlayer player, CallbackInfo ci) {
        if (CubicLevels.isCubicLevel(this.level)) {
            this.cc_getOrCreateCubeMap().updatePlayerPosition(player);
        }
    }

    @Inject(method = "updatePlayerStatus", at = @At("TAIL"))
    private void cc_updatePlayerStatus(ServerPlayer player, boolean added, CallbackInfo ci) {
        if (CubicLevels.isCubicLevel(this.level)) {
            this.cc_getOrCreateCubeMap().updatePlayerPosition(player);
        }
    }

    @Unique
    private CubeMap cc_getOrCreateCubeMap() {
        if (this.cc_cubeMap == null) {
            this.cc_cubeMap = new CubeMap(this.level, cc_storageDir());
            CC_LOGGER.info("CubicChunks: CubeMap attached to ChunkMap for {} (vanilla column trackers retained)",
                    this.level.dimension().identifier());
        }
        return this.cc_cubeMap;
    }

    @Unique
    private Path cc_storageDir() {
        String dimension = this.level.dimension().identifier().toString().replace(':', '/');
        return this.level.getServer()
                .getWorldPath(LevelResource.ROOT)
                .resolve("cubicchunks")
                .resolve("cubes")
                .resolve(dimension);
    }
}
