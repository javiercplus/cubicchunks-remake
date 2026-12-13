package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import net.minecraft.util.BitArray;
import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.IBlockStatePalette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/IBlockStateContainer.class */
@Mixin({BlockStateContainer.class})
public interface IBlockStateContainer {
    @Accessor
    BitArray getStorage();

    @Accessor
    IBlockStatePalette getPalette();
}
