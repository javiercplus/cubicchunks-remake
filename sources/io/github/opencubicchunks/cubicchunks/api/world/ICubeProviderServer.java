package io.github.opencubicchunks.cubicchunks.api.world;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.chunk.Chunk;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/ICubeProviderServer.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubeProviderServer extends ICubeProvider {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/ICubeProviderServer$Requirement.class */
    public enum Requirement {
        GET_CACHED,
        LOAD,
        GENERATE,
        POPULATE,
        LIGHT
    }

    @Nullable
    Chunk getColumn(int i, int i2, Requirement requirement);

    @Nullable
    ICube getCube(int i, int i2, int i3, Requirement requirement);

    @Nullable
    ICube getCubeNow(int i, int i2, int i3, Requirement requirement);

    boolean isCubeGenerated(int i, int i2, int i3);
}
