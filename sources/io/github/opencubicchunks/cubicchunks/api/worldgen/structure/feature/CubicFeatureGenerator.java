package io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.util.XYZMap;
import io.github.opencubicchunks.cubicchunks.api.worldgen.CubePrimer;
import java.util.Iterator;
import java.util.Random;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ReportedException;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/structure/feature/CubicFeatureGenerator.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class CubicFeatureGenerator implements ICubicFeatureGenerator {
    protected final int spacingBitCount;
    protected final int spacingBitCountY;
    private CubicFeatureData structureData;
    protected XYZMap<ICubicFeatureStart> structureMap = new XYZMap<>(0.5f, 1024);

    protected abstract boolean canSpawnStructureAtCoords(World world, Random random, int i, int i2, int i3);

    protected abstract StructureStart getStructureStart(World world, Random random, int i, int i2, int i3);

    protected CubicFeatureGenerator(int spacingBitCount, int spacingBitCountY) {
        this.spacingBitCount = spacingBitCount;
        this.spacingBitCountY = spacingBitCountY;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature.ICubicFeatureGenerator, io.github.opencubicchunks.cubicchunks.api.worldgen.structure.ICubicStructureGenerator
    public void generate(World world, @Nullable CubePrimer cube, CubePos cubePos) {
        generate(world, cube, cubePos, this::generateFeature, 8, 8, this.spacingBitCount, this.spacingBitCountY);
    }

    /* JADX INFO: Thrown type has an unknown type hierarchy: net.minecraft.util.ReportedException */
    protected synchronized void generateFeature(World world, Random rand, @Nullable CubePrimer cube, int structureX, int structureY, int structureZ, CubePos generatedCubePos) throws ReportedException {
        initializeStructureData(world);
        if (!this.structureMap.contains(structureX, structureY, structureZ)) {
            rand.nextInt();
            try {
                if (canSpawnStructureAtCoords(world, rand, structureX, structureY, structureZ)) {
                    ICubicFeatureStart structureStart = getStructureStart(world, rand, structureX, structureY, structureZ);
                    this.structureMap.put(structureStart);
                    if (structureStart.func_75069_d()) {
                        setStructureStart(structureX, structureY, structureZ, structureStart);
                    }
                }
            } catch (Throwable throwable) {
                CrashReport report = CrashReport.func_85055_a(throwable, "Exception preparing structure feature");
                CrashReportCategory category = report.func_85058_a("Feature being prepared");
                category.func_189529_a("Is feature chunk", () -> {
                    return canSpawnStructureAtCoords(world, rand, structureX, structureY, structureZ) ? "True" : "False";
                });
                category.func_71507_a("Chunk location", String.format("%d,%d,%d", Integer.valueOf(structureX), Integer.valueOf(structureY), Integer.valueOf(structureZ)));
                category.func_189529_a("Structure type", () -> {
                    return getClass().getCanonicalName();
                });
                throw new ReportedException(report);
            }
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature.ICubicFeatureGenerator
    public synchronized boolean generateStructure(World world, Random rand, CubePos cubePos) {
        initializeStructureData(world);
        int centerX = Coords.cubeToCenterBlock(cubePos.getX());
        int centerY = Coords.cubeToCenterBlock(cubePos.getY());
        int centerZ = Coords.cubeToCenterBlock(cubePos.getZ());
        boolean generated = false;
        for (ICubicFeatureStart cubicStructureStart : this.structureMap) {
            StructureStart structStart = (StructureStart) cubicStructureStart;
            if (structStart.func_75069_d() && structStart.func_175788_a(cubePos.chunkPos()) && structStart.func_75071_a().func_78884_a(new StructureBoundingBox(centerX, centerY, centerZ, (centerX + 16) - 1, (centerY + 16) - 1, (centerZ + 16) - 1))) {
                structStart.func_75068_a(world, rand, new StructureBoundingBox(centerX, centerY, centerZ, (centerX + 16) - 1, (centerY + 16) - 1, (centerZ + 16) - 1));
                structStart.func_175787_b(cubePos.chunkPos());
                generated = true;
                setStructureStart(structStart.func_143019_e(), cubicStructureStart.getChunkPosY(), structStart.func_143018_f(), structStart);
            }
        }
        return generated;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature.ICubicFeatureGenerator
    public boolean isInsideStructure(World world, BlockPos pos) {
        initializeStructureData(world);
        return getStructureAt(pos) != null;
    }

    @Nullable
    protected StructureStart getStructureAt(BlockPos pos) {
        Iterator<T> it = this.structureMap.iterator();
        while (it.hasNext()) {
            StructureStart start = (ICubicFeatureStart) it.next();
            if (start.func_75069_d() && start.func_75071_a().func_175898_b(pos)) {
                for (StructureComponent component : start.func_186161_c()) {
                    if (component.func_74874_b().func_175898_b(pos)) {
                        return start;
                    }
                }
            }
        }
        return null;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature.ICubicFeatureGenerator
    public boolean isPositionInStructure(World world, BlockPos pos) {
        initializeStructureData(world);
        Iterator<T> it = this.structureMap.iterator();
        while (it.hasNext()) {
            StructureStart start = (ICubicFeatureStart) it.next();
            if (start.func_75069_d() && start.func_75071_a().func_175898_b(pos)) {
                return true;
            }
        }
        return false;
    }

    protected void initializeStructureData(World world) {
        ICubicFeatureStart iCubicFeatureStartFunc_143035_a;
        if (this.structureData != null) {
            return;
        }
        this.structureData = (CubicFeatureData) world.getPerWorldStorage().func_75742_a(CubicFeatureData.class, getStructureName());
        if (this.structureData == null) {
            this.structureData = new CubicFeatureData(getStructureName());
            world.getPerWorldStorage().func_75745_a(getStructureName(), this.structureData);
            return;
        }
        NBTTagCompound nbttagcompound = this.structureData.getTagCompound();
        for (String s : nbttagcompound.func_150296_c()) {
            NBTTagCompound nBTTagCompoundFunc_74781_a = nbttagcompound.func_74781_a(s);
            if (nBTTagCompoundFunc_74781_a.func_74732_a() == 10) {
                NBTTagCompound tag = nBTTagCompoundFunc_74781_a;
                if (tag.func_74764_b("ChunkX") && tag.func_74764_b("ChunkY") && tag.func_74764_b("ChunkZ") && (iCubicFeatureStartFunc_143035_a = MapGenStructureIO.func_143035_a(tag, world)) != null) {
                    this.structureMap.put(iCubicFeatureStartFunc_143035_a);
                }
            }
        }
    }

    private void setStructureStart(int chunkX, int chunkY, int chunkZ, StructureStart start) {
        this.structureData.writeInstance(start.func_143021_a(chunkX, chunkZ), chunkX, chunkY, chunkZ);
        this.structureData.func_76185_a();
    }
}
