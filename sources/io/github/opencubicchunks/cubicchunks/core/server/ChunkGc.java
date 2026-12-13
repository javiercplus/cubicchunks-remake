package io.github.opencubicchunks.cubicchunks.core.server;

import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.Collection;
import java.util.Iterator;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.chunk.Chunk;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/ChunkGc.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ChunkGc {
    private final CubeProviderServer cubeCache;
    private int tick = 0;

    public ChunkGc(CubeProviderServer cubeCache) {
        this.cubeCache = cubeCache;
    }

    public void tick() {
        this.cubeCache.field_73251_h.field_72984_F.func_76320_a("chunkGc");
        this.tick++;
        if (this.tick > CubicChunksConfig.chunkGCInterval) {
            this.tick = 0;
            chunkGc();
        }
        if (CubicChunks.DEBUG_ENABLED) {
            verifyColumnConsistency();
        }
        this.cubeCache.field_73251_h.field_72984_F.func_76319_b();
    }

    private void verifyColumnConsistency() {
        Iterator<Cube> cubeIt = this.cubeCache.cubesIterator();
        while (cubeIt.hasNext()) {
            Cube cube = cubeIt.next();
            Chunk chunk = (IColumn) cube.getColumn();
            Chunk storedCol = this.cubeCache.getLoadedColumn(cube.getX(), cube.getZ());
            if (storedCol == null) {
                throw new RuntimeException("Cube with no stored column!");
            }
            if (storedCol != chunk) {
                throw new RuntimeException("CubeColumn and StoredColumn are different!");
            }
        }
        Iterator<Chunk> columnIt = this.cubeCache.columnsIterator();
        int size = 0;
        while (true) {
            int totalCubes = size;
            if (columnIt.hasNext()) {
                Collection<? extends ICube> loadedCubes = ((Chunk) columnIt.next()).getLoadedCubes();
                Iterator<? extends ICube> it = loadedCubes.iterator();
                while (it.hasNext()) {
                    Cube c = (Cube) it.next();
                    if (this.cubeCache.getLoadedCube(c.getCoords()) != c) {
                        throw new RuntimeException("Cube in column not the same as stored cube!");
                    }
                }
                size = totalCubes + loadedCubes.size();
            } else {
                if (totalCubes != this.cubeCache.getLoadedCubeCount()) {
                    throw new RuntimeException("Counted " + totalCubes + " cubes in columns, but there are total of " + this.cubeCache.getLoadedCubeCount() + " cubes!");
                }
                return;
            }
        }
    }

    public void chunkGc() {
        Iterator<Cube> cubeIt = this.cubeCache.cubesIterator();
        while (cubeIt.hasNext()) {
            if (this.cubeCache.tryUnloadCube(cubeIt.next())) {
                cubeIt.remove();
            }
        }
        Iterator<Chunk> columnIt = this.cubeCache.columnsIterator();
        while (columnIt.hasNext()) {
            if (this.cubeCache.tryUnloadColumn(columnIt.next())) {
                columnIt.remove();
            }
        }
    }
}
