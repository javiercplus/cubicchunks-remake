package io.github.opencubicchunks.cubicchunks.api.worldgen;

import io.github.opencubicchunks.cubicchunks.api.util.Box;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/ICubeGenerator.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubeGenerator {
    public static final Box RECOMMENDED_FULL_POPULATOR_REQUIREMENT = new Box(-1, -1, -1, 0, 0, 0);
    public static final Box RECOMMENDED_GENERATE_POPULATOR_REQUIREMENT = new Box(1, 1, 1, 0, 0, 0);
    public static final Box NO_REQUIREMENT = new Box(0, 0, 0, 0, 0, 0);

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/ICubeGenerator$GeneratorReadyState.class */
    public enum GeneratorReadyState {
        READY,
        WAITING,
        FAIL
    }

    @Deprecated
    CubePrimer generateCube(int i, int i2, int i3);

    void generateColumn(Chunk chunk);

    void populate(ICube iCube);

    Box getFullPopulationRequirements(ICube iCube);

    Box getPopulationPregenerationRequirements(ICube iCube);

    void recreateStructures(ICube iCube);

    void recreateStructures(Chunk chunk);

    List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos);

    @Nullable
    BlockPos getClosestStructure(String str, BlockPos blockPos, boolean z);

    default CubePrimer generateCube(int cubeX, int cubeY, int cubeZ, CubePrimer primer) {
        return generateCube(cubeX, cubeY, cubeZ);
    }

    default Optional<CubePrimer> tryGenerateCube(int cubeX, int cubeY, int cubeZ, CubePrimer primer, boolean forceGenerate) {
        return Optional.of(generateCube(cubeX, cubeY, cubeZ, primer));
    }

    default Optional<Chunk> tryGenerateColumn(World world, int columnX, int columnZ, ChunkPrimer primer, boolean forceGenerate) {
        Chunk column = new Chunk(world, columnX, columnZ);
        generateColumn(column);
        return Optional.of(column);
    }

    default boolean supportsConcurrentCubeGeneration() {
        return false;
    }

    default boolean supportsConcurrentColumnGeneration() {
        return false;
    }

    default GeneratorReadyState pollAsyncCubeGenerator(int cubeX, int cubeY, int cubeZ) {
        return GeneratorReadyState.READY;
    }

    default GeneratorReadyState pollAsyncColumnGenerator(int chunkX, int chunkZ) {
        return GeneratorReadyState.READY;
    }

    default GeneratorReadyState pollAsyncCubePopulator(int cubeX, int cubeY, int cubeZ) {
        return GeneratorReadyState.READY;
    }
}
