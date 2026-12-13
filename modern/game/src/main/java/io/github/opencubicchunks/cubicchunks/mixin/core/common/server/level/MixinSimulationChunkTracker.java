package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import io.github.opencubicchunks.cubicchunks.MarkableAsCubic;
import io.github.opencubicchunks.cubicchunks.server.level.CubicTicketStorage;
import io.github.opencubicchunks.cubicchunks.server.level.CubicTicketStorageHolder;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import net.minecraft.server.level.SimulationChunkTracker;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimulationChunkTracker.class)
public abstract class MixinSimulationChunkTracker extends MixinChunkTracker {
    private static final int CC_MAX_LEVEL = SimulationChunkTracker.MAX_LEVEL;

    @Shadow @Final private TicketStorage ticketStorage;
    @Shadow @Final protected Long2ByteMap chunks;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void cc_init(TicketStorage ticketStorage, CallbackInfo ci) {
        this.cc_cubicTickets().addListener((pos, loadingLevel, simulationLevel) -> {
            if (((MarkableAsCubic) this).cc_isCubic()) {
                int level = simulationLevel == Integer.MAX_VALUE ? CC_MAX_LEVEL : simulationLevel;
                int current = Byte.toUnsignedInt(this.chunks.get(pos));
                ((net.minecraft.server.level.ChunkTracker) (Object) this).update(pos, level, level < current);
            }
        });
    }

    @Unique
    private CubicTicketStorage cc_cubicTickets() {
        return ((CubicTicketStorageHolder) this.ticketStorage).cubicchunks$getTicketStorage();
    }

    @Inject(method = "getLevelFromSource(J)I", at = @At("HEAD"), cancellable = true)
    private void cc_getLevelFromSource(long pos, CallbackInfoReturnable<Integer> cir) {
        if (((MarkableAsCubic) this).cc_isCubic()) {
            cir.setReturnValue(this.cc_cubicTickets().getTicketLevelAt(pos, true));
        }
    }

    @Inject(method = "getLevel(J)I", at = @At("HEAD"), cancellable = true)
    private void cc_getLevel(long pos, CallbackInfoReturnable<Integer> cir) {
        if (((MarkableAsCubic) this).cc_isCubic()) {
            cir.setReturnValue(Byte.toUnsignedInt(this.chunks.get(pos)));
        }
    }

    @Inject(method = "setLevel(JI)V", at = @At("HEAD"), cancellable = true)
    private void cc_setLevel(long pos, int level, CallbackInfo ci) {
        if (((MarkableAsCubic) this).cc_isCubic()) {
            if (level >= CC_MAX_LEVEL) {
                this.chunks.remove(pos);
            } else {
                this.chunks.put(pos, (byte) level);
            }
            ci.cancel();
        }
    }
}
