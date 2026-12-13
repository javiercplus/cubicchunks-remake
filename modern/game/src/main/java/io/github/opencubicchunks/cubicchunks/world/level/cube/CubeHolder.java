package io.github.opencubicchunks.cubicchunks.world.level.cube;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;

/** 3D analogue of {@code ChunkHolder}, keyed by {@link CloPos#asLong()}. */
public class CubeHolder {
    private final long cloPos;
    private int ticketLevel;
    private int oldTicketLevel;
    private CompletableFuture<CubeAccess> fullFuture;
    private LevelCube cube;

    public CubeHolder(long cloPos, int ticketLevel) {
        this.cloPos = cloPos;
        this.ticketLevel = ticketLevel;
        this.oldTicketLevel = ticketLevel;
    }

    public long getCloPos() {
        return this.cloPos;
    }

    public CloPos pos() {
        return CloPos.fromLong(this.cloPos);
    }

    public int getTicketLevel() {
        return this.ticketLevel;
    }

    public int getOldTicketLevel() {
        return this.oldTicketLevel;
    }

    public void setTicketLevel(int ticketLevel) {
        this.oldTicketLevel = this.ticketLevel;
        this.ticketLevel = ticketLevel;
    }

    public CompletableFuture<CubeAccess> getOrScheduleFuture(CubeStatus status, CubeMap map) {
        if (this.cube != null) {
            return CompletableFuture.completedFuture(this.cube);
        }
        if (this.fullFuture == null) {
            try {
                this.cube = map.getOrGenerateCube(this.pos());
                this.fullFuture = CompletableFuture.completedFuture(this.cube);
            } catch (Throwable t) {
                this.fullFuture = CompletableFuture.failedFuture(t);
            }
        }
        return this.fullFuture;
    }

    public void updateFutures(CubeMap map, Executor executor) {
        if (this.ticketLevel > map.maxLevel()) {
            if (this.fullFuture != null && !this.fullFuture.isDone()) {
                this.fullFuture.complete(null);
            }
            this.fullFuture = null;
            this.cube = null;
        }
    }

    public LevelCube getCube() {
        return this.cube;
    }
}
