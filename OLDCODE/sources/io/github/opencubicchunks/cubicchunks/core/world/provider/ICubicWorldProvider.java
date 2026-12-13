package io.github.opencubicchunks.cubicchunks.core.world.provider;

import io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/provider/ICubicWorldProvider.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubicWorldProvider {
    @Nullable
    ICubeGenerator createCubeGenerator();

    int getOriginalActualHeight();

    World getWorld();
}
