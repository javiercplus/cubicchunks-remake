package io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge;

import io.github.opencubicchunks.cubicchunks.api.world.CubeDataEvent;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/async/forge/AsyncCubeIOProvider.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
class AsyncCubeIOProvider extends AsyncIOProvider<Cube> {

    @Nonnull
    private final QueuedCube cubeInfo;

    @Nonnull
    private final ICubeIO loader;

    @Nonnull
    private final CompletableFuture<Chunk> futureColumn = new CompletableFuture<>();

    @Nullable
    private ICubeIO.PartialData<ICube> cubeData;

    @Nullable
    private Exception exception;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !AsyncCubeIOProvider.class.desiredAssertionStatus();
    }

    AsyncCubeIOProvider(QueuedCube cube, ICubeIO loader) {
        this.cubeInfo = cube;
        this.loader = loader;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            try {
                try {
                    Chunk column = this.futureColumn.get();
                    if (column.func_76621_g()) {
                        this.cubeData = new ICubeIO.PartialData<>(null, null);
                    } else {
                        this.cubeData = this.loader.loadCubeAsyncPart(column, this.cubeInfo.y);
                    }
                    synchronized (this) {
                        this.finished = true;
                        notifyAll();
                    }
                } catch (InterruptedException e) {
                    throw new Error(e);
                } catch (ExecutionException e2) {
                    throw new RuntimeException(e2);
                }
            } catch (Exception e3) {
                if (CubicChunksConfig.ignoreCorruptedChunks) {
                    this.cubeData = new ICubeIO.PartialData<>(null, null);
                }
                this.exception = e3;
                CubicChunks.LOGGER.error("Could not load cube in {} @ ({}, {}, {})", this.cubeInfo.world, Integer.valueOf(this.cubeInfo.x), Integer.valueOf(this.cubeInfo.y), Integer.valueOf(this.cubeInfo.z), e3);
                synchronized (this) {
                    this.finished = true;
                    notifyAll();
                }
            }
        } catch (Throwable th) {
            synchronized (this) {
                this.finished = true;
                notifyAll();
                throw th;
            }
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge.AsyncIOProvider
    public void runSynchronousPart() {
        if (this.cubeData == null) {
            throw new RuntimeException("Corrupted cube at " + this.cubeInfo.x + ", " + this.cubeInfo.y + ", " + this.cubeInfo.z, this.exception);
        }
        if (this.cubeData.getObject() != null) {
            this.loader.loadCubeSyncPart(this.cubeData);
            ICube cube = this.cubeData.getObject();
            if (!$assertionsDisabled && cube == null) {
                throw new AssertionError();
            }
            MinecraftForge.EVENT_BUS.post(new CubeDataEvent.Load(cube, this.cubeData.getNbt()));
        }
        runCallbacks();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge.AsyncIOProvider
    @Nullable
    public Cube get() {
        if (this.cubeData == null) {
            return null;
        }
        return (Cube) this.cubeData.getObject();
    }

    public void setColumn(@Nullable Chunk chunk) {
        if (this.futureColumn.isDone()) {
            return;
        }
        this.futureColumn.complete(chunk);
    }
}
