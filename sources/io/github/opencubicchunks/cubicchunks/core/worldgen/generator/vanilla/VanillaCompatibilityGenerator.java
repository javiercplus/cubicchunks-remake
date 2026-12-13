package io.github.opencubicchunks.cubicchunks.core.worldgen.generator.vanilla;

import io.github.opencubicchunks.cubicchunks.api.util.Box;
import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.api.worldgen.CubeGeneratorsRegistry;
import io.github.opencubicchunks.cubicchunks.api.worldgen.CubePrimer;
import io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.IGameRegistry;
import io.github.opencubicchunks.cubicchunks.core.util.CompatHandler;
import io.github.opencubicchunks.cubicchunks.core.worldgen.WorldgenHangWatchdog;
import io.github.opencubicchunks.cubicchunks.core.worldgen.generator.WorldGenUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/worldgen/generator/vanilla/VanillaCompatibilityGenerator.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class VanillaCompatibilityGenerator implements ICubeGenerator {
    private int worldHeightCubes;

    @Nonnull
    private final IChunkGenerator vanilla;

    @Nonnull
    private final World world;
    private Chunk lastChunk;
    private boolean optimizationHack;
    private Biome[] biomes;
    static final /* synthetic */ boolean $assertionsDisabled;
    private boolean isInit = false;

    @Nonnull
    private IBlockState extensionBlockBottom = Blocks.field_150348_b.func_176223_P();

    @Nonnull
    private IBlockState extensionBlockTop = Blocks.field_150350_a.func_176223_P();
    private boolean hasTopBedrock = false;
    private boolean hasBottomBedrock = true;

    static {
        $assertionsDisabled = !VanillaCompatibilityGenerator.class.desiredAssertionStatus();
    }

    public VanillaCompatibilityGenerator(IChunkGenerator vanilla, World world) {
        this.vanilla = vanilla;
        this.world = world;
    }

    private void tryInit(IChunkGenerator vanilla, World world) {
        if (this.isInit) {
            return;
        }
        this.isInit = true;
        this.lastChunk = vanilla.func_185932_a(0, 0);
        int worldHeightBlocks = ((ICubicWorld) world).getMaxGenerationHeight();
        this.worldHeightCubes = worldHeightBlocks / 16;
        Map<IBlockState, Integer> blockHistogramBottom = new HashMap<>();
        Map<IBlockState, Integer> blockHistogramTop = new HashMap<>();
        ExtendedBlockStorage bottomEBS = this.lastChunk.func_76587_i()[0];
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 3; y++) {
                    IBlockState blockState = bottomEBS == null ? Blocks.field_150350_a.func_176223_P() : bottomEBS.func_177485_a(x, y, z);
                    int count = blockHistogramBottom.getOrDefault(blockState, 0).intValue();
                    blockHistogramBottom.put(blockState, Integer.valueOf(count + 1));
                }
                for (int y2 = worldHeightBlocks - 1; y2 > worldHeightBlocks - 4; y2--) {
                    int localY = Coords.blockToLocal(y2);
                    ExtendedBlockStorage ebs = this.lastChunk.func_76587_i()[Coords.blockToCube(y2)];
                    IBlockState blockState2 = ebs == null ? Blocks.field_150350_a.func_176223_P() : ebs.func_177485_a(x, localY, z);
                    int count2 = blockHistogramTop.getOrDefault(blockState2, 0).intValue();
                    blockHistogramTop.put(blockState2, Integer.valueOf(count2 + 1));
                }
            }
        }
        CubicChunks.LOGGER.debug("Block histograms: \nTop: " + blockHistogramTop + "\nBottom: " + blockHistogramBottom);
        int topcount = 0;
        for (Map.Entry<IBlockState, Integer> entry : blockHistogramBottom.entrySet()) {
            if (entry.getValue().intValue() > topcount && entry.getKey().func_177230_c() != Blocks.field_150357_h) {
                this.extensionBlockBottom = entry.getKey();
                topcount = entry.getValue().intValue();
            }
        }
        this.hasBottomBedrock = blockHistogramBottom.getOrDefault(Blocks.field_150357_h.func_176223_P(), 0).intValue() > 0;
        CubicChunks.LOGGER.info("Detected filler block " + this.extensionBlockBottom.func_177230_c().func_149739_a() + " from layers [0, 2], bedrock=" + this.hasBottomBedrock);
        int topcount2 = 0;
        for (Map.Entry<IBlockState, Integer> entry2 : blockHistogramTop.entrySet()) {
            if (entry2.getValue().intValue() > topcount2 && entry2.getKey().func_177230_c() != Blocks.field_150357_h) {
                this.extensionBlockTop = entry2.getKey();
                topcount2 = entry2.getValue().intValue();
            }
        }
        this.hasTopBedrock = blockHistogramTop.getOrDefault(Blocks.field_150357_h.func_176223_P(), 0).intValue() > 0;
        CubicChunks.LOGGER.info("Detected filler block " + this.extensionBlockTop.func_177230_c().func_149739_a() + " from layers [" + (worldHeightBlocks - 3) + ", " + (worldHeightBlocks - 1) + "], bedrock=" + this.hasTopBedrock);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public void generateColumn(Chunk column) {
        this.biomes = this.world.func_72959_q().func_76933_b(this.biomes, Coords.cubeToMinBlock(column.field_76635_g), Coords.cubeToMinBlock(column.field_76647_h), 16, 16);
        byte[] abyte = column.func_76605_m();
        for (int i = 0; i < abyte.length; i++) {
            abyte[i] = (byte) Biome.func_185362_a(this.biomes[i]);
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public void recreateStructures(Chunk column) {
        this.vanilla.func_180514_a(column, column.field_76635_g, column.field_76647_h);
    }

    private Random getCubeSpecificRandom(int cubeX, int cubeY, int cubeZ) {
        Random rand = new Random(this.world.func_72905_C());
        rand.setSeed(rand.nextInt() ^ cubeX);
        rand.setSeed(rand.nextInt() ^ cubeZ);
        rand.setSeed(rand.nextInt() ^ cubeY);
        return rand;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public CubePrimer generateCube(int cubeX, int cubeY, int cubeZ) {
        return generateCube(cubeX, cubeY, cubeZ, new CubePrimer());
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public CubePrimer generateCube(int cubeX, int cubeY, int cubeZ, CubePrimer primer) {
        IBlockState state;
        try {
            WorldgenHangWatchdog.startWorldGen();
            tryInit(this.vanilla, this.world);
            Random rand = new Random(this.world.func_72905_C());
            rand.setSeed(rand.nextInt() ^ cubeX);
            rand.setSeed(rand.nextInt() ^ cubeZ);
            if (cubeY < 0 || cubeY >= this.worldHeightCubes) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                            primer.setBlockState(x, y, z, WorldGenUtils.getRandomBedrockReplacement(this.world, rand, cubeY < 0 ? this.extensionBlockBottom : this.extensionBlockTop, Coords.localToBlock(cubeY, y), 5, this.hasTopBedrock, this.hasBottomBedrock));
                        }
                    }
                }
            } else {
                if (this.lastChunk.field_76635_g != cubeX || this.lastChunk.field_76647_h != cubeZ) {
                    if (CubicChunksConfig.optimizedCompatibilityGenerator) {
                        ICubicWorldInternal.CompatGenerationScope ignored = this.world.doCompatibilityGeneration();
                        Throwable th = null;
                        try {
                            this.lastChunk = this.vanilla.func_185932_a(cubeX, cubeZ);
                            ChunkPrimer chunkPrimer = this.lastChunk.getCompatGenerationPrimer();
                            if (chunkPrimer == null) {
                                CubicChunks.LOGGER.error("Optimized compatibility generation failed, disabling...");
                                CubicChunksConfig.optimizedCompatibilityGenerator = false;
                            } else {
                                replaceBedrock(chunkPrimer, rand);
                            }
                            if (ignored != null) {
                                if (0 != 0) {
                                    try {
                                        ignored.close();
                                    } catch (Throwable th2) {
                                        th.addSuppressed(th2);
                                    }
                                } else {
                                    ignored.close();
                                }
                            }
                        } catch (Throwable th3) {
                            if (ignored != null) {
                                if (0 != 0) {
                                    try {
                                        ignored.close();
                                    } catch (Throwable th4) {
                                        th.addSuppressed(th4);
                                    }
                                } else {
                                    ignored.close();
                                }
                            }
                            throw th3;
                        }
                    } else {
                        this.lastChunk = this.vanilla.func_185932_a(cubeX, cubeZ);
                    }
                }
                if (!this.optimizationHack) {
                    this.optimizationHack = true;
                    for (int y2 = this.worldHeightCubes - 1; y2 >= 0; y2--) {
                        if (y2 != cubeY) {
                            this.world.getCubeFromCubeCoords(cubeX, y2, cubeZ);
                        }
                    }
                    this.optimizationHack = false;
                }
                ChunkPrimer chunkPrimer2 = this.lastChunk.getCompatGenerationPrimer();
                if (chunkPrimer2 != null) {
                    CubePrimerWrapper cubePrimerWrapper = new CubePrimerWrapper(chunkPrimer2, cubeY);
                    WorldgenHangWatchdog.endWorldGen();
                    return cubePrimerWrapper;
                }
                ExtendedBlockStorage storage = this.lastChunk.func_76587_i()[cubeY];
                if (this.world.getMaxHeight() == 16) {
                    if (cubeY != 0) {
                        storage = null;
                    } else {
                        storage = this.lastChunk.func_76587_i()[4];
                    }
                }
                if (storage != null && !storage.func_76663_a()) {
                    for (int y3 = 0; y3 < 16; y3++) {
                        int blockY = Coords.localToBlock(cubeY, y3);
                        for (int z2 = 0; z2 < 16; z2++) {
                            for (int x2 = 0; x2 < 16; x2++) {
                                IBlockState state2 = storage.func_177485_a(x2, y3, z2);
                                if (state2 == Blocks.field_150357_h.func_176223_P()) {
                                    if (y3 < 8) {
                                        state = this.extensionBlockBottom;
                                    } else {
                                        state = this.extensionBlockTop;
                                    }
                                    primer.setBlockState(x2, y3, z2, WorldGenUtils.getRandomBedrockReplacement(this.world, rand, state, blockY, 5, this.hasTopBedrock, this.hasBottomBedrock));
                                } else {
                                    primer.setBlockState(x2, y3, z2, WorldGenUtils.getRandomBedrockReplacement(this.world, rand, state2, blockY, 5, this.hasTopBedrock, this.hasBottomBedrock));
                                }
                            }
                        }
                    }
                }
            }
            WorldgenHangWatchdog.endWorldGen();
            return primer;
        } catch (Throwable th5) {
            WorldgenHangWatchdog.endWorldGen();
            throw th5;
        }
    }

    private void replaceBedrock(ChunkPrimer chunkPrimer, Random rand) {
        for (int y = 0; y < 8; y++) {
            replaceBedrockAtLayer(chunkPrimer, rand, y);
        }
        int startY = Coords.localToBlock(this.worldHeightCubes - 1, 8);
        int endY = Coords.cubeToMinBlock(this.worldHeightCubes);
        for (int y2 = startY; y2 < endY; y2++) {
            replaceBedrockAtLayer(chunkPrimer, rand, y2);
        }
    }

    private void replaceBedrockAtLayer(ChunkPrimer chunkPrimer, Random rand, int y) {
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                IBlockState state = chunkPrimer.func_177856_a(x, y, z);
                if (state == Blocks.field_150357_h.func_176223_P()) {
                    if (y < 64) {
                        chunkPrimer.func_177855_a(x, y, z, WorldGenUtils.getRandomBedrockReplacement(this.world, rand, this.extensionBlockBottom, y, 5, this.hasTopBedrock, this.hasBottomBedrock));
                    } else {
                        chunkPrimer.func_177855_a(x, y, z, WorldGenUtils.getRandomBedrockReplacement(this.world, rand, this.extensionBlockTop, y, 5, this.hasTopBedrock, this.hasBottomBedrock));
                    }
                }
            }
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public void populate(ICube cube) {
        try {
            WorldgenHangWatchdog.startWorldGen();
            tryInit(this.vanilla, this.world);
            Random rand = getCubeSpecificRandom(cube.getX(), cube.getY(), cube.getZ());
            CubeGeneratorsRegistry.populateVanillaCubic(this.world, rand, cube);
            if (cube.getY() >= 0 && cube.getY() < this.worldHeightCubes) {
                if (cube.getY() >= 0 && cube.getY() < this.worldHeightCubes) {
                    for (int y = this.worldHeightCubes - 1; y >= 0; y--) {
                        try {
                            this.world.getCubeFromCubeCoords(cube.getX(), y, cube.getZ()).setPopulated(true);
                        } catch (Throwable th) {
                            CompatHandler.afterPopulate(this.world);
                            throw th;
                        }
                    }
                    try {
                        CompatHandler.beforePopulate(this.world, this.vanilla);
                        this.vanilla.func_185931_b(cube.getX(), cube.getZ());
                        CompatHandler.afterPopulate(this.world);
                    } catch (IllegalArgumentException ex) {
                        StackTraceElement[] stack = ex.getStackTrace();
                        if (stack == null || stack.length < 1 || !stack[0].getClassName().equals(Random.class.getName()) || !stack[0].getMethodName().equals("nextInt")) {
                            throw ex;
                        }
                        CubicChunks.LOGGER.error("Error while populating. Likely known mod issue, ignoring...", ex);
                        CompatHandler.afterPopulate(this.world);
                    }
                    applyModGenerators(cube.getX(), cube.getZ(), this.world, this.vanilla, this.world.func_72863_F());
                }
                WorldgenHangWatchdog.endWorldGen();
                return;
            }
            WorldgenHangWatchdog.endWorldGen();
        } catch (Throwable th2) {
            WorldgenHangWatchdog.endWorldGen();
            throw th2;
        }
    }

    private void applyModGenerators(int x, int z, World world, IChunkGenerator vanillaGen, IChunkProvider provider) {
        List<IWorldGenerator> generators = IGameRegistry.getSortedGeneratorList();
        if (generators == null) {
            IGameRegistry.computeGenerators();
            generators = IGameRegistry.getSortedGeneratorList();
            if (!$assertionsDisabled && generators == null) {
                throw new AssertionError();
            }
        }
        long worldSeed = world.func_72905_C();
        Random fmlRandom = new Random(worldSeed);
        long xSeed = fmlRandom.nextLong() >> 3;
        long zSeed = fmlRandom.nextLong() >> 3;
        long chunkSeed = ((xSeed * ((long) x)) + (zSeed * ((long) z))) ^ worldSeed;
        for (IWorldGenerator generator : generators) {
            fmlRandom.setSeed(chunkSeed);
            try {
                CompatHandler.beforeGenerate(world, generator);
                generator.generate(fmlRandom, x, z, world, vanillaGen, provider);
                CompatHandler.afterGenerate(world);
            } catch (Throwable th) {
                CompatHandler.afterGenerate(world);
                throw th;
            }
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public Box getFullPopulationRequirements(ICube cube) {
        if (cube.getY() >= 0 && cube.getY() < this.worldHeightCubes) {
            return new Box(-1, -cube.getY(), -1, 0, (this.worldHeightCubes - cube.getY()) - 1, 0);
        }
        return NO_REQUIREMENT;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public Box getPopulationPregenerationRequirements(ICube cube) {
        if (cube.getY() >= 0 && cube.getY() < this.worldHeightCubes) {
            return new Box(0, -cube.getY(), 0, 1, (this.worldHeightCubes - cube.getY()) - 1, 1);
        }
        return NO_REQUIREMENT;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public void recreateStructures(ICube cube) {
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {
        return this.vanilla.func_177458_a(creatureType, pos);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator
    public BlockPos getClosestStructure(String name, BlockPos pos, boolean findUnexplored) {
        return this.vanilla.func_180513_a(this.world, name, pos, findUnexplored);
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/worldgen/generator/vanilla/VanillaCompatibilityGenerator$CubePrimerWrapper.class */
    private static class CubePrimerWrapper extends CubePrimer {
        private final ChunkPrimer chunkPrimer;
        private final int cubeYBase;

        public CubePrimerWrapper(ChunkPrimer chunkPrimer, int cubeY) {
            super(null);
            this.chunkPrimer = chunkPrimer;
            this.cubeYBase = Coords.cubeToMinBlock(cubeY);
        }

        @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.CubePrimer
        public IBlockState getBlockState(int x, int y, int z) {
            return this.chunkPrimer.func_177856_a(x, y | this.cubeYBase, z);
        }

        @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.CubePrimer
        public void setBlockState(int x, int y, int z, @Nonnull IBlockState state) {
            this.chunkPrimer.func_177855_a(x, y | this.cubeYBase, z, state);
        }
    }
}
