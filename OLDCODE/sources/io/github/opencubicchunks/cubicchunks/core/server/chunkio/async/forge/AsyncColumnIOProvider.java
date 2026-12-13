package io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge;

import io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.ICubeIO;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ChunkDataEvent;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/async/forge/AsyncColumnIOProvider.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
class AsyncColumnIOProvider extends AsyncIOProvider<Chunk> {

    @Nonnull
    private final ICubeIO loader;

    @Nullable
    private ICubeIO.PartialData<Chunk> columnData;

    @Nullable
    private Exception exception;

    @Nonnull
    private final QueuedColumn colInfo;
    private ICubeGenerator generator;
    private final Consumer<Chunk> setProviderLoadingColumn;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !AsyncColumnIOProvider.class.desiredAssertionStatus();
    }

    AsyncColumnIOProvider(QueuedColumn colInfo, ICubeIO loader, ICubeGenerator generator, Consumer<Chunk> setProviderLoadingColumn) {
        this.loader = loader;
        this.colInfo = colInfo;
        this.generator = generator;
        this.setProviderLoadingColumn = setProviderLoadingColumn;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            try {
                this.columnData = this.loader.loadColumnAsyncPart(this.colInfo.world, this.colInfo.x, this.colInfo.z);
                synchronized (this) {
                    this.finished = true;
                    notifyAll();
                }
            } catch (Exception e) {
                if (CubicChunksConfig.ignoreCorruptedChunks) {
                    this.columnData = new ICubeIO.PartialData<>(null, null);
                }
                this.exception = e;
                CubicChunks.LOGGER.error("Could not load column in {} @ ({}, {})", this.colInfo.world, Integer.valueOf(this.colInfo.x), Integer.valueOf(this.colInfo.z), e);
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
    void runSynchronousPart() {
        if (this.columnData == null) {
            throw new RuntimeException("Corrupted column at " + this.colInfo.x + ", " + this.colInfo.z, this.exception);
        }
        if (this.columnData.getObject() != null) {
            this.loader.loadColumnSyncPart(this.columnData);
            Chunk column = this.columnData.getObject();
            if (!$assertionsDisabled && column == null) {
                throw new AssertionError();
            }
            try {
                this.setProviderLoadingColumn.accept(column);
                MinecraftForge.EVENT_BUS.post(new ChunkDataEvent.Load(column, this.columnData.getNbt()));
                this.setProviderLoadingColumn.accept(null);
                column.func_177432_b(this.colInfo.world.func_82737_E());
                this.generator.recreateStructures(column);
            } catch (Throwable th) {
                this.setProviderLoadingColumn.accept(null);
                throw th;
            }
        }
        runCallbacks();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge.AsyncIOProvider
    @Nullable
    public Chunk get() {
        if (this.columnData == null) {
            return null;
        }
        return this.columnData.getObject();
    }
}
