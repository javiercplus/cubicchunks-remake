package io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.worldgen.CubePrimer;
import io.github.opencubicchunks.cubicchunks.api.worldgen.structure.ICubicStructureGenerator;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/structure/feature/ICubicFeatureGenerator.class */
public interface ICubicFeatureGenerator extends ICubicStructureGenerator {
    String getStructureName();

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.structure.ICubicStructureGenerator
    void generate(World world, @Nullable CubePrimer cubePrimer, CubePos cubePos);

    boolean generateStructure(World world, Random random, CubePos cubePos);

    boolean isInsideStructure(World world, BlockPos blockPos);

    boolean isPositionInStructure(World world, BlockPos blockPos);

    @Nullable
    BlockPos getNearestStructurePos(World world, BlockPos blockPos, boolean z);
}
