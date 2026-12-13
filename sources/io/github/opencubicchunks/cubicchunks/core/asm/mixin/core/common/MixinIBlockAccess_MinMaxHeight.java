package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import io.github.opencubicchunks.cubicchunks.api.world.IMinMaxHeight;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinIBlockAccess_MinMaxHeight.class */
@MethodsReturnNonnullByDefault
@Mixin({IBlockAccess.class})
@ParametersAreNonnullByDefault
public interface MixinIBlockAccess_MinMaxHeight extends IMinMaxHeight {
}
