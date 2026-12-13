package io.github.opencubicchunks.cubicchunks.core.asm.optifine;

import io.github.opencubicchunks.cubicchunks.api.world.ICube;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/optifine/IOptifineRenderChunk.class */
public interface IOptifineRenderChunk {
    ICube getCube();

    boolean isCubic();

    int getRegionX();

    int getRegionY();
}
