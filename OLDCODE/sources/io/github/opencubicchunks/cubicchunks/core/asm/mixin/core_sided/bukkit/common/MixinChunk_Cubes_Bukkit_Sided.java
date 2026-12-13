package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core_sided.bukkit.common;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.api.world.IMinMaxHeight;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core_sided/bukkit/common/MixinChunk_Cubes_Bukkit_Sided.class */
@Mixin(value = {Chunk.class}, priority = 999)
public abstract class MixinChunk_Cubes_Bukkit_Sided {
    @ModifyConstant(method = {"<init>(Lnet/minecraft/world/World;II)V"}, constant = {@Constant(intValue = ICube.SIZE)}, slice = {@Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/world/chunk/Chunk;neighbors:I", remap = false), to = @At(value = "FIELD", target = "Lnet/minecraft/world/chunk/Chunk;storageArrays:[Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;", opcode = 181))})
    private int modifySectionArrayLength(int sixteen, World worldIn, int x, int z) {
        if (worldIn == null) {
            return sixteen;
        }
        if (!((ICubicWorld) worldIn).isCubicWorld()) {
            IMinMaxHeight y = (IMinMaxHeight) worldIn;
            return Coords.blockToCube(y.getMaxHeight()) - Coords.blockToCube(y.getMinHeight());
        }
        return sixteen;
    }
}
