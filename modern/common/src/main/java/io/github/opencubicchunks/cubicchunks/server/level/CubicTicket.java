package io.github.opencubicchunks.cubicchunks.server.level;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;

/**
 * Loader-neutral ticket for the 3D ticket store. Mirrors the 26.3
 * {@code Ticket(TicketType, int level)} shape while keeping our own
 * timeout/flags model.
 */
public record CubicTicket(CubicTicketType type, int level, long ticksLeft) {
    public CubicTicket(CubicTicketType type, int level) {
        this(type, level, type.timeout());
    }

    public CubicTicket withLevel(int newLevel) {
        return new CubicTicket(this.type, newLevel, this.ticksLeft);
    }

    public CubicTicket tick() {
        if (this.ticksLeft <= 0L) {
            return this;
        }
        return new CubicTicket(this.type, this.level, this.ticksLeft - 1L);
    }

    public boolean hasTimeout() {
        return this.ticksLeft > 0L;
    }

    public boolean isExpired() {
        return this.type.timeout() > 0L && this.ticksLeft <= 0L;
    }

    public boolean matches(CubicTicketType ticketType, int ticketLevel) {
        return this.type.equals(ticketType) && this.level == ticketLevel;
    }
}
