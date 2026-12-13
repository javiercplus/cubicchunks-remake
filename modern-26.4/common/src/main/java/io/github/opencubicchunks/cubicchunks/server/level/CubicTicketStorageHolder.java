package io.github.opencubicchunks.cubicchunks.server.level;

/** Duck-typing accessor attached to vanilla {@code TicketStorage} by a mixin. */
public interface CubicTicketStorageHolder {
    CubicTicketStorage cubicchunks$getTicketStorage();
}
