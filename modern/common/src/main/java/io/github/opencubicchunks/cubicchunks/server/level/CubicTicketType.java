package io.github.opencubicchunks.cubicchunks.server.level;

/**
 * Loader-neutral description of a cubic ticket type, modelled after the
 * Minecraft 26.3 {@code TicketType} record:
 *
 * <pre>public final class TicketType extends Record {
 *     public TicketType(long timeout, int flags);
 * }</pre>
 *
 * <p>26.3 removed the generic key and the name from {@code TicketType}; tickets
 * are now {@code Ticket(TicketType, int level)} values stored per chunk in
 * {@code TicketStorage}. The loader bridge therefore maps this description to
 * {@code new TicketType(timeout, flags)} (or to a built-in constant) instead of
 * using the old {@code TicketTypeAccess @Invoker} constructor.</p>
 *
 * <p>{@code id} is only for diagnostics/logging; it is not part of Minecraft's
 * ticket identity.</p>
 */
public record CubicTicketType(String id, long timeout, int flags) {
    public static final long NO_TIMEOUT = 0L;

    public static final int FLAG_PERSIST = 1;
    public static final int FLAG_LOADING = 2;
    public static final int FLAG_SIMULATION = 4;
    public static final int FLAG_KEEP_DIMENSION_ACTIVE = 8;
    public static final int FLAG_CAN_EXPIRE_IF_UNLOADED = 16;

    public static final CubicTicketType PLAYER = new CubicTicketType(
            "player", NO_TIMEOUT, FLAG_PERSIST | FLAG_LOADING | FLAG_SIMULATION);
    public static final CubicTicketType PLAYER_LOADING = new CubicTicketType(
            "player_loading", NO_TIMEOUT, FLAG_PERSIST | FLAG_LOADING);
    public static final CubicTicketType PLAYER_SIMULATION = new CubicTicketType(
            "player_simulation", NO_TIMEOUT, FLAG_PERSIST | FLAG_SIMULATION);
    public static final CubicTicketType FORCED = new CubicTicketType(
            "forced", NO_TIMEOUT, FLAG_PERSIST | FLAG_LOADING | FLAG_SIMULATION | FLAG_KEEP_DIMENSION_ACTIVE);
    public static final CubicTicketType LIGHT = new CubicTicketType(
            "light", NO_TIMEOUT, FLAG_LOADING);
    public static final CubicTicketType UNKNOWN = new CubicTicketType(
            "unknown", 1L, 0);

    public boolean persist() {
        return (this.flags & FLAG_PERSIST) != 0;
    }

    public boolean doesLoad() {
        return (this.flags & FLAG_LOADING) != 0;
    }

    public boolean doesSimulate() {
        return (this.flags & FLAG_SIMULATION) != 0;
    }

    public boolean shouldKeepDimensionActive() {
        return (this.flags & FLAG_KEEP_DIMENSION_ACTIVE) != 0;
    }

    public boolean canExpireIfUnloaded() {
        return (this.flags & FLAG_CAN_EXPIRE_IF_UNLOADED) != 0;
    }
}
