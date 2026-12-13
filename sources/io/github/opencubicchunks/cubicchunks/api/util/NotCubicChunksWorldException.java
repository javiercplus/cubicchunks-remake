package io.github.opencubicchunks.cubicchunks.api.util;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/util/NotCubicChunksWorldException.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class NotCubicChunksWorldException extends RuntimeException {
    public NotCubicChunksWorldException() {
    }

    public NotCubicChunksWorldException(String message) {
        super(message);
    }

    public NotCubicChunksWorldException(String message, Throwable cause) {
        super(message, cause);
    }

    public NotCubicChunksWorldException(Throwable cause) {
        super(cause);
    }

    protected NotCubicChunksWorldException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
