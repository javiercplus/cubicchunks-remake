package io.github.opencubicchunks.cubicchunks.core.client;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.util.XYZMap;
import io.github.opencubicchunks.cubicchunks.api.world.CubeEvent;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client.IChunkProviderClient;
import io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal;
import io.github.opencubicchunks.cubicchunks.core.world.cube.BlankCube;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ChunkEvent;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/client/CubeProviderClient.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CubeProviderClient extends ChunkProviderClient implements ICubeProviderInternal {

    @Nonnull
    private ICubicWorldInternal.Client world;

    @Nonnull
    private Cube blankCube;

    @Nonnull
    private XYZMap<Cube> cubeMap;

    public CubeProviderClient(ICubicWorldInternal.Client world) {
        super((World) world);
        this.cubeMap = new XYZMap<>(0.7f, 8000);
        this.world = world;
        this.blankCube = new BlankCube(super.func_186025_d(Integer.MAX_VALUE, 0));
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    @Nullable
    public Chunk getLoadedColumn(int x, int z) {
        return func_186026_b(x, z);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    public Chunk provideColumn(int x, int z) {
        return func_186025_d(x, z);
    }

    public Chunk func_186025_d(int x, int z) {
        return super.func_186025_d(x, z);
    }

    @Nullable
    public Chunk func_186026_b(int x, int z) {
        return super.func_186026_b(x, z);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Chunk func_73158_c(int cubeX, int cubeZ) {
        Chunk column = new Chunk(this.world, cubeX, cubeZ);
        ((IChunkProviderClient) this).getLoadedChunks().put(ChunkPos.func_77272_a(cubeX, cubeZ), column);
        MinecraftForge.EVENT_BUS.post(new ChunkEvent.Load(column));
        column.func_177417_c(true);
        return column;
    }

    public boolean func_73156_b() {
        long i = System.currentTimeMillis();
        for (Cube cube : this.cubeMap) {
            cube.tickCubeCommon(() -> {
                return System.currentTimeMillis() - i > 5;
            });
        }
        if (System.currentTimeMillis() - i > 100) {
            CubicChunks.LOGGER.info("Warning: Clientside chunk ticking took {} ms", Long.valueOf(System.currentTimeMillis() - i));
            return false;
        }
        return false;
    }

    @Nullable
    public Cube loadCube(CubePos pos) {
        Cube cube = getLoadedCube(pos);
        if (cube != null) {
            return cube;
        }
        IColumn loadedColumn = getLoadedColumn(pos.getX(), pos.getZ());
        if (loadedColumn == null) {
            return null;
        }
        Cube cube2 = new Cube(loadedColumn, pos.getY());
        loadedColumn.addCube(cube2);
        this.cubeMap.put(cube2);
        this.world.getLightingManager().onCubeLoad(cube2);
        MinecraftForge.EVENT_BUS.post(new CubeEvent.Load(cube2));
        cube2.setCubeLoaded();
        return cube2;
    }

    public void unloadCube(CubePos pos) {
        Cube cube = getLoadedCube(pos);
        if (cube == null) {
            return;
        }
        cube.onUnload();
        this.cubeMap.remove(pos.getX(), pos.getY(), pos.getZ());
        cube.getColumn().removeCube(pos.getY());
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    public Cube getCube(int cubeX, int cubeY, int cubeZ) {
        Cube cube = getLoadedCube(cubeX, cubeY, cubeZ);
        if (cube == null) {
            return this.blankCube;
        }
        return cube;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    public Cube getCube(CubePos coords) {
        return getCube(coords.getX(), coords.getY(), coords.getZ());
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    @Nullable
    public Cube getLoadedCube(int cubeX, int cubeY, int cubeZ) {
        return (Cube) this.cubeMap.get(cubeX, cubeY, cubeZ);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubeProvider
    @Nullable
    public Cube getLoadedCube(CubePos coords) {
        return getLoadedCube(coords.getX(), coords.getY(), coords.getZ());
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Iterable<Chunk> getLoadedChunks() {
        return ((IChunkProviderClient) this).getLoadedChunks().values();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public String func_73148_d() {
        return "MultiplayerChunkCache: " + ((IChunkProviderClient) this).getLoadedChunks().values().stream().map(c -> {
            return Integer.valueOf(((IColumn) c).getLoadedCubes().size());
        }).reduce((v0, v1) -> {
            return Integer.sum(v0, v1);
        }).orElse(-1) + "/" + ((IChunkProviderClient) this).getLoadedChunks().size();
    }
}
