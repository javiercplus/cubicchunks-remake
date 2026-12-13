package io.github.opencubicchunks.cubicchunks.api.worldgen.populator;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/ICubicPopulator.class */
public interface ICubicPopulator {
    void generate(World world, Random random, CubePos cubePos, Biome biome);
}
