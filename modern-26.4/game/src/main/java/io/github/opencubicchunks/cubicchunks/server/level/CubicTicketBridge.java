package io.github.opencubicchunks.cubicchunks.server.level;

import java.util.Objects;

import net.minecraft.server.level.Ticket;
import net.minecraft.server.level.TicketType;

/**
 * Bridge between the loader-neutral {@link CubicTicketType} model and
 * Minecraft 26.3's non-generic {@code TicketType(TicketType(long, int))} and
 * {@code Ticket(TicketType, int)} records.
 */
public final class CubicTicketBridge {
    private CubicTicketBridge() {
    }

    public static TicketType toVanilla(CubicTicketType type) {
        if (type.equals(CubicTicketType.PLAYER_LOADING)) {
            return TicketType.PLAYER_LOADING;
        }
        if (type.equals(CubicTicketType.PLAYER_SIMULATION)) {
            return TicketType.PLAYER_SIMULATION;
        }
        if (type.equals(CubicTicketType.FORCED)) {
            return TicketType.FORCED;
        }
        if (type.equals(CubicTicketType.UNKNOWN)) {
            return TicketType.UNKNOWN;
        }
        // Covers PLAYER (combined), LIGHT and custom timeout/flags types.
        return new TicketType(type.timeout(), type.flags());
    }

    public static Ticket toVanilla(CubicTicket ticket) {
        Objects.requireNonNull(ticket, "ticket");
        return new Ticket(toVanilla(ticket.type()), ticket.level());
    }

    public static CubicTicketType fromVanilla(TicketType type) {
        if (type.equals(TicketType.PLAYER_LOADING)) {
            return CubicTicketType.PLAYER_LOADING;
        }
        if (type.equals(TicketType.PLAYER_SIMULATION)) {
            return CubicTicketType.PLAYER_SIMULATION;
        }
        if (type.equals(TicketType.FORCED)) {
            return CubicTicketType.FORCED;
        }
        if (type.equals(TicketType.UNKNOWN)) {
            return CubicTicketType.UNKNOWN;
        }
        return new CubicTicketType("vanilla:" + type.flags() + "@" + type.timeout(), type.timeout(), type.flags());
    }
}
