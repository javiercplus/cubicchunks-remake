package io.github.opencubicchunks.cubicchunks.api.world;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.chunk.Chunk;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/ICubeProvider.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubeProvider {
    @Nullable
    ICube getLoadedCube(int i, int i2, int i3);

    @Nullable
    ICube getLoadedCube(CubePos cubePos);

    ICube getCube(int i, int i2, int i3);

    ICube getCube(CubePos cubePos);

    @Nullable
    Chunk getLoadedColumn(int i, int i2);

    Chunk provideColumn(int i, int i2);
}
