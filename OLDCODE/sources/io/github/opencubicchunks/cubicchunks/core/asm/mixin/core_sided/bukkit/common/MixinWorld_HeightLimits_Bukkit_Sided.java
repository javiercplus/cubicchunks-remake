package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core_sided.bukkit.common;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core_sided/bukkit/common/MixinWorld_HeightLimits_Bukkit_Sided.class */
@Mixin({World.class})
public abstract class MixinWorld_HeightLimits_Bukkit_Sided implements ICubicWorld {
    static final /* synthetic */ boolean $assertionsDisabled;

    @Shadow
    protected abstract boolean func_175680_a(int i, int i2, boolean z);

    @Shadow
    public abstract boolean func_175668_a(BlockPos blockPos, boolean z);

    static {
        $assertionsDisabled = !MixinWorld_HeightLimits_Bukkit_Sided.class.desiredAssertionStatus();
    }

    @Redirect(method = {"addEntity"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isChunkLoaded(IIZ)Z"), remap = false)
    private boolean addEntity_isChunkLoaded(World world, int chunkX, int chunkZ, boolean allowEmpty, Entity ent) {
        if (!$assertionsDisabled && this != world) {
            throw new AssertionError();
        }
        if (isCubicWorld()) {
            return func_175668_a(new BlockPos(Coords.cubeToMinBlock(chunkX), ent.field_70163_u, Coords.cubeToMinBlock(chunkZ)), allowEmpty);
        }
        return func_175680_a(chunkX, chunkZ, allowEmpty);
    }
}
