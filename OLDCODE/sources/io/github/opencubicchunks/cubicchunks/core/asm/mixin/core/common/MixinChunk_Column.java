package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.IHeightMap;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.world.IColumnInternal;
import io.github.opencubicchunks.cubicchunks.core.world.StagingHeightMap;
import io.github.opencubicchunks.cubicchunks.core.world.column.CubeMap;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.Collection;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinChunk_Column.class */
@MethodsReturnNonnullByDefault
@Mixin(value = {Chunk.class}, priority = 2000)
@ParametersAreNonnullByDefault
@Implements({@Interface(iface = IColumn.class, prefix = "chunk$"), @Interface(iface = IColumnInternal.class, prefix = "chunk_internal$")})
public abstract class MixinChunk_Column {
    private CubeMap cubeMap;
    private IHeightMap opacityIndex;
    private Cube cachedCube;
    private StagingHeightMap stagingHeightMap;
    private boolean isColumn;

    @Shadow
    @Final
    public int field_76647_h;

    @Shadow
    @Final
    public int field_76635_g;

    @Shadow
    @Final
    private World field_76637_e;

    @Shadow
    public boolean field_189550_d;

    @Shadow
    @Final
    private int[] field_76634_f;

    public ICube chunk$getLoadedCube(int cubeY) {
        if (this.cachedCube != null && this.cachedCube.getY() == cubeY) {
            return this.cachedCube;
        }
        return getCubicWorld().getCubeCache().getLoadedCube(this.field_76635_g, cubeY, this.field_76647_h);
    }

    public ICube chunk$getCube(int cubeY) {
        if (this.cachedCube != null && this.cachedCube.getY() == cubeY) {
            return this.cachedCube;
        }
        return getCubicWorld().getCubeCache().getCube(this.field_76635_g, cubeY, this.field_76647_h);
    }

    public void chunk$addCube(ICube cube) {
        this.cubeMap.put((Cube) cube);
    }

    public ICube chunk$removeCube(int cubeY) {
        if (this.cachedCube != null && this.cachedCube.getY() == cubeY) {
            cubicChunks$invalidateCachedCube();
        }
        return this.cubeMap.remove(cubeY);
    }

    public void chunk_internal$removeFromStagingHeightmap(ICube cube) {
        this.stagingHeightMap.removeStagedCube(cube);
    }

    public void chunk_internal$addToStagingHeightmap(ICube cube) {
        this.stagingHeightMap.addStagedCube(cube);
    }

    public int chunk_internal$getTopYWithStaging(int localX, int localZ) {
        if (!this.isColumn) {
            return this.field_76634_f[(localZ << 4) | localX] - 1;
        }
        return Math.max(this.opacityIndex.getTopBlockY(localX, localZ), this.stagingHeightMap.getTopBlockY(localX, localZ));
    }

    @Unique
    private void cubicChunks$invalidateCachedCube() {
        this.cachedCube = null;
    }

    public boolean chunk$hasLoadedCubes() {
        return !this.cubeMap.isEmpty();
    }

    @Unique
    public <T extends World & ICubicWorldInternal> T getCubicWorld() {
        return (T) this.field_76637_e;
    }

    public boolean chunk$shouldTick() {
        for (Cube cube : this.cubeMap) {
            if (cube.getTickets().shouldTick()) {
                return true;
            }
        }
        return false;
    }

    public IHeightMap chunk$getOpacityIndex() {
        return this.opacityIndex;
    }

    public Collection<? extends ICube> chunk$getLoadedCubes() {
        return this.cubeMap.all();
    }

    public Iterable<? extends ICube> chunk$getLoadedCubes(int startY, int endY) {
        return this.cubeMap.cubes(startY, endY);
    }

    public void chunk$preCacheCube(ICube cube) {
        this.cachedCube = (Cube) cube;
    }

    @Intrinsic
    public int chunk$getX() {
        return this.field_76635_g;
    }

    @Intrinsic
    public int chunk$getZ() {
        return this.field_76647_h;
    }

    public int chunk$getHeightValue(int localX, int blockY, int localZ) {
        return chunk_internal$getTopYWithStaging(localX, localZ) + 1;
    }

    @Overwrite
    public int func_76611_b(int localX, int localZ) {
        return chunk_internal$getTopYWithStaging(localX, localZ) + 1;
    }

    @Intrinsic
    public int chunk$getHeightValue(int localX, int localZ) {
        return chunk_internal$getTopYWithStaging(localX, localZ) + 1;
    }
}
