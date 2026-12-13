package io.github.opencubicchunks.cubicchunks.core.world;

import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/ICubicChunkCache.class */
public interface ICubicChunkCache {
    @Nullable
    Cube getCube(BlockPos blockPos);

    boolean isCubic();
}
