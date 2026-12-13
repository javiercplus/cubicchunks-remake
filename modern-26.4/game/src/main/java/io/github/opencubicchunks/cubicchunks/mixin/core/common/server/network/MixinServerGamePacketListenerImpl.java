package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.network;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicChunkMapHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets block placement and breaking reach arbitrary Y in cubic mode, flushes block deltas
 * before prediction acks, and replaces vanilla's false-positive {@code standing on air}
 * support-block resend with {@link CubeMap#rescueFloorIfNeeded(ServerPlayer)}.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListenerImpl {

    @Shadow public ServerPlayer player;

    @Redirect(method = "handleUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMaxY()I"))
    private int cc_useItemOnMaxY(ServerLevel level) {
        return CubicLevels.isCubicLevel(level) ? CubicRuntime.CUBIC_MAX_Y : level.getMaxY();
    }

    @Redirect(method = "handleUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMinY()I"))
    private int cc_useItemOnMinY(ServerLevel level) {
        return CubicLevels.isCubicLevel(level) ? CubicRuntime.CUBIC_MIN_Y : level.getMinY();
    }

    @Redirect(method = "handlePlayerAction",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getMaxY()I"))
    private int cc_playerActionMaxY(ServerLevel level) {
        return CubicLevels.isCubicLevel(level) ? CubicRuntime.CUBIC_MAX_Y : level.getMaxY();
    }

    @Inject(method = {"handlePlayerAction", "handleUseItemOn"}, at = @At("RETURN"))
    private void cc_flushBlockUpdates(CallbackInfo ci) {
        if (this.player == null || !CubicLevels.isCubicLevel(this.player.level())) {
            return;
        }
        CubeMap cubeMap = ((CubicChunkMapHolder) ((ServerChunkCache) this.player.level().getChunkSource()).chunkMap)
                .cubicchunks$getCubeMap();
        if (cubeMap != null) {
            cubeMap.flushBlockUpdates();
        }
    }

    @Inject(method = "forceSendPlayerSupportBlocks", at = @At("HEAD"), cancellable = true)
    private void cc_forceSendPlayerSupportBlocks(CallbackInfo ci) {
        if (this.player == null || !CubicLevels.isCubicLevel(this.player.level())) {
            return;
        }
        ServerLevel level = this.player.level();
        BlockPos belowPos = this.player.blockPosition().below();
        int y = belowPos.getY();
        if (y < level.getMinY() || y >= level.getMaxY()) {
            CubeMap cubeMap = ((CubicChunkMapHolder) ((ServerChunkCache) level.getChunkSource()).chunkMap)
                    .cubicchunks$getCubeMap();
            if (cubeMap != null) {
                cubeMap.rescueFloorIfNeeded(this.player);
            }
            ci.cancel();
            return;
        }
        if (!level.getBlockState(belowPos).isAir()) {
            ci.cancel();
        }
    }
}
