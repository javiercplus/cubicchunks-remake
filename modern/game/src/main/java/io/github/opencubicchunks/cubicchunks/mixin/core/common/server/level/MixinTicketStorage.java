package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import io.github.opencubicchunks.cubicchunks.server.level.CubicTicketStorage;
import io.github.opencubicchunks.cubicchunks.server.level.CubicTicketStorageHolder;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mixin(TicketStorage.class)
public abstract class MixinTicketStorage implements CubicTicketStorageHolder {
    private static final Logger CC_LOGGER = LoggerFactory.getLogger("cubicchunks");
    @Unique private final CubicTicketStorage cc_cubicTicketStorage = new CubicTicketStorage();

    @Inject(method = "<init>()V", at = @At("RETURN"))
    private void cc_init(CallbackInfo ci) {
        CC_LOGGER.info("CubicChunks: TicketStorage mixin applied");
        if (CubicRuntime.isCubicEnabled()) {
            CC_LOGGER.info("CubicChunks: cubic TicketStorage side-store attached");
        }
    }

    @Override
    public CubicTicketStorage cubicchunks$getTicketStorage() {
        return this.cc_cubicTicketStorage;
    }

    @Inject(method = "purgeStaleTickets(Lnet/minecraft/server/level/ChunkMap;)V", at = @At("HEAD"))
    private void cc_tickCubicTickets(ChunkMap chunkMap, CallbackInfo ci) {
        this.cc_cubicTicketStorage.tick();
    }

    @Inject(method = "shouldKeepDimensionActive()Z", at = @At("HEAD"), cancellable = true)
    private void cc_shouldKeepDimensionActive(CallbackInfoReturnable<Boolean> cir) {
        if (this.cc_cubicTicketStorage.shouldKeepDimensionActive()) {
            cir.setReturnValue(true);
        }
    }
}
