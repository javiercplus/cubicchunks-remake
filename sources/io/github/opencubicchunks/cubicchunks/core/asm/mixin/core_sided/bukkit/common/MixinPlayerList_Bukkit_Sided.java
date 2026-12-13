package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core_sided.bukkit.common;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.bukkit.Location;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core_sided/bukkit/common/MixinPlayerList_Bukkit_Sided.class */
@MethodsReturnNonnullByDefault
@Mixin({PlayerList.class})
@ParametersAreNonnullByDefault
public abstract class MixinPlayerList_Bukkit_Sided {
    @Redirect(method = {"playerLoggedOut(Lnet/minecraft/entity/player/EntityPlayerMP;)Ljava/lang/String;"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;markDirty()V", ordinal = 0), require = 1)
    private void setChunkModifiedOnPlayerLoggedOut(Chunk chunkIn, EntityPlayerMP playerIn) {
        World world = (ICubicWorldInternal) playerIn.func_71121_q();
        if (world.isCubicWorld()) {
            world.getCubeFromCubeCoords(playerIn.field_70176_ah, playerIn.field_70162_ai, playerIn.field_70164_aj).markDirty();
        } else {
            world.func_72964_e(playerIn.field_70176_ah, playerIn.field_70164_aj).func_76630_e();
        }
    }

    @Inject(method = {"moveToWorld(Lnet/minecraft/entity/player/EntityPlayerMP;IZLorg/bukkit/Location;Z)Lnet/minecraft/entity/player/EntityPlayerMP;"}, at = {@At(value = "INVOKE", target = "Lnet/minecraft/world/gen/ChunkProviderServer;provideChunk(II)Lnet/minecraft/world/chunk/Chunk;")})
    private void createPlayerChunk(EntityPlayerMP playerIn, int dimension, boolean conqueredEnd, Location location, boolean avoidSuffocation, CallbackInfoReturnable<EntityPlayerMP> cir) {
        if (!playerIn.field_70170_p.isCubicWorld()) {
            return;
        }
        for (int dCubeY = -8; dCubeY <= 8; dCubeY++) {
            playerIn.field_70170_p.getCubeFromBlockCoords(playerIn.func_180425_c().func_177981_b(Coords.cubeToMinBlock(dCubeY)));
        }
    }

    @ModifyConstant(method = {"moveToWorld(Lnet/minecraft/entity/player/EntityPlayerMP;IZLorg/bukkit/Location;Z)Lnet/minecraft/entity/player/EntityPlayerMP;"}, constant = {@Constant(doubleValue = 256.0d)}, remap = false)
    private double getMaxHeight(double _256, EntityPlayerMP playerIn, int dimension, boolean conqueredEnd, Location location, boolean avoidSuffocation) {
        if (!playerIn.field_70170_p.func_175667_e(new BlockPos(playerIn))) {
            return Double.NEGATIVE_INFINITY;
        }
        return playerIn.field_70170_p.getMaxHeight();
    }
}
