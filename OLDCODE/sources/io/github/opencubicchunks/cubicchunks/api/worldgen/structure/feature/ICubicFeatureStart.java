package io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.util.XYZAddressable;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/structure/feature/ICubicFeatureStart.class */
public interface ICubicFeatureStart extends XYZAddressable {
    int getChunkPosY();

    void initCubic(World world, int i);

    CubePos getCubePos();

    boolean isCubic();
}
