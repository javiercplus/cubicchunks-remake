package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.entity.ICubicEntityTracker;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketEntityAttach;
import net.minecraft.network.play.server.SPacketSetPassengers;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.util.Constants;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinEntityTracker.class */
@Mixin({EntityTracker.class})
public class MixinEntityTracker implements ICubicEntityTracker {

    @Shadow
    @Final
    private Set<EntityTrackerEntry> field_72793_b;
    private int maxVertTrackingDistanceThreshold;

    @Inject(method = {Constants.CTOR}, at = {@At("RETURN")})
    private void onConstruct(WorldServer world, CallbackInfo ci) {
        setVertViewDistance(world.func_73046_m().func_184103_al().getVerticalViewDistance());
    }

    @Redirect(method = {"track(Lnet/minecraft/entity/Entity;IIZ)V"}, at = @At(value = "NEW", target = "net/minecraft/entity/EntityTrackerEntry"))
    private EntityTrackerEntry onCreateEntry(Entity entityIn, int rangeIn, int maxRangeIn, int updateFrequencyIn, boolean sendVelocityUpdatesIn) {
        ICubicEntityTracker.Entry entityTrackerEntry = new EntityTrackerEntry(entityIn, rangeIn, maxRangeIn, updateFrequencyIn, sendVelocityUpdatesIn);
        entityTrackerEntry.setMaxVertRange(this.maxVertTrackingDistanceThreshold);
        return entityTrackerEntry;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.entity.ICubicEntityTracker
    public void sendLeashedEntitiesInCube(EntityPlayerMP player, ICube cubeIn) {
        for (EntityTrackerEntry entitytrackerentry : this.field_72793_b) {
            EntityLiving entityLivingFunc_187260_b = entitytrackerentry.func_187260_b();
            if (entityLivingFunc_187260_b != player && ((Entity) entityLivingFunc_187260_b).field_70176_ah == cubeIn.getX() && ((Entity) entityLivingFunc_187260_b).field_70164_aj == cubeIn.getZ() && ((Entity) entityLivingFunc_187260_b).field_70162_ai == cubeIn.getY()) {
                entitytrackerentry.func_73117_b(player);
                if ((entityLivingFunc_187260_b instanceof EntityLiving) && entityLivingFunc_187260_b.func_110166_bE() != null) {
                    player.field_71135_a.func_147359_a(new SPacketEntityAttach(entityLivingFunc_187260_b, entityLivingFunc_187260_b.func_110166_bE()));
                }
                if (!entityLivingFunc_187260_b.func_184188_bt().isEmpty()) {
                    player.field_71135_a.func_147359_a(new SPacketSetPassengers(entityLivingFunc_187260_b));
                }
            }
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.entity.ICubicEntityTracker
    public void setVertViewDistance(int viewDistance) {
        this.maxVertTrackingDistanceThreshold = (viewDistance - 1) * 16;
        Iterator<EntityTrackerEntry> it = this.field_72793_b.iterator();
        while (it.hasNext()) {
            ((EntityTrackerEntry) it.next()).setMaxVertRange(this.maxVertTrackingDistanceThreshold);
        }
    }
}
