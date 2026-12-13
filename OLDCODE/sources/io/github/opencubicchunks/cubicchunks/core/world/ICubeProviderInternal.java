package io.github.opencubicchunks.cubicchunks.core.world;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/ICubeProviderInternal.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubeProviderInternal extends ICubeProvider {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/ICubeProviderInternal$Server.class */
    public interface Server extends ICubeProviderInternal {
        ICubeIO getCubeIO();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    @Nullable
    Cube getLoadedCube(int i, int i2, int i3);

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    @Nullable
    Cube getLoadedCube(CubePos cubePos);

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    Cube getCube(int i, int i2, int i3);

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    Cube getCube(CubePos cubePos);
}
