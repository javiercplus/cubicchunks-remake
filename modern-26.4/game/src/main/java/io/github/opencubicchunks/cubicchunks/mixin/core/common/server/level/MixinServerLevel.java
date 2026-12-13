package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import io.github.opencubicchunks.cubicchunks.network.CubicNetworking;
import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla {@code ServerLevel.destroyBlockProgress} broadcasts a
 * {@code ClientboundBlockDestructionPacket}, which packs BlockPos into a long whose Y is only
 * 12 bits ({@code [-2048, 2047]}). For deeper/higher cubic positions that truncates the Y and
 * the client draws the crack overlay at the wrong place (or not at all).
 *
 * <p>For out-of-range Y we instead send our own varint payload and skip the vanilla broadcast.</p>
 */
@Mixin(ServerLevel.class)
public abstract class MixinServerLevel {

    @Inject(method = "destroyBlockProgress", at = @At("HEAD"), cancellable = true)
    private void cc_destroyBlockProgress(int breakerId, BlockPos pos, int progress, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (!CubicLevels.isCubicLevel(self) || CubicRuntime.fitsVanillaBlockPosPacking(pos.getY())) {
            return;
        }
        for (ServerPlayer player : self.players()) {
            // Mirror vanilla: the breaker sees its own locally predicted overlay.
            if (player.getId() != breakerId) {
                CubicNetworking.sendBlockDestruction(player, breakerId, pos, progress);
            }
        }
        ci.cancel();
    }
}
