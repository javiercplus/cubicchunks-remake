package io.github.opencubicchunks.cubicchunks.api.world;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/IMinMaxHeight.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface IMinMaxHeight {
    default int getMinHeight() {
        return 0;
    }

    default int getMaxHeight() {
        return 256;
    }
}
