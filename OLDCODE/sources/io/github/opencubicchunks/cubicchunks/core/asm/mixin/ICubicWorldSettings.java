package io.github.opencubicchunks.cubicchunks.core.asm.mixin;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/ICubicWorldSettings.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubicWorldSettings {
    boolean isCubic();

    void setCubic(boolean z);
}
