package io.github.opencubicchunks.cubicchunks.server.level;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;

/**
 * Cubic ticking-tracker contract.
 *
 * <p>Minecraft 26.3 removed {@code TickingTracker}; loading and simulation are
 * now handled by {@code LoadingChunkTracker} and {@code SimulationChunkTracker},
 * both backed by the 2D-keyed {@code TicketStorage}. Cubic tickets need a 3D
 * {@link CloPos} key, so the implementation of this interface in the next
 * phase must extend/replace those trackers (or maintain a parallel 3D ticket
 * store) rather than calling a vanilla {@code TickingTracker}.</p>
 */
public interface CubicTickingTracker {
    void addTicket(CubicTicketType type, CloPos pos, int level);

    void removeTicket(CubicTicketType type, CloPos pos, int level);

    int getLevel(CloPos pos);
}
