package io.github.opencubicchunks.cubicchunks.server.level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

/**
 * Parallel 3D ticket store keyed by {@link CloPos#asLong()}.
 *
 * <p>Vanilla 26.3 {@code TicketStorage} is keyed by 2D {@code ChunkPos} longs.
 * This store is intentionally separate so it can be consulted by cubic
 * trackers/mixins without touching the vanilla 2D ticket storage.</p>
 */
public class CubicTicketStorage implements CubicTickingTracker {
    private final Long2ObjectOpenHashMap<List<CubicTicket>> tickets = new Long2ObjectOpenHashMap<>();
    private final List<CubicTicketListener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(CubicTicketListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(CubicTicketListener listener) {
        this.listeners.remove(listener);
    }

    @Override
    public void addTicket(CubicTicketType type, CloPos pos, int level) {
        long key = pos.asLong();
        int oldLoading = this.getTicketLevelAt(key, false);
        int oldSimulation = this.getTicketLevelAt(key, true);
        List<CubicTicket> list = this.tickets.computeIfAbsent(key, k -> new ArrayList<>(2));
        boolean refreshed = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).matches(type, level)) {
                // Vanilla keeps one ticket per (type, level); refresh its timeout.
                list.set(i, new CubicTicket(type, level));
                refreshed = true;
                break;
            }
        }
        if (!refreshed) {
            list.add(new CubicTicket(type, level));
        }
        this.notifyIfChanged(key, oldLoading, oldSimulation);
    }

    public void addTicket(CloPos pos, CubicTicket ticket) {
        long key = pos.asLong();
        int oldLoading = this.getTicketLevelAt(key, false);
        int oldSimulation = this.getTicketLevelAt(key, true);
        List<CubicTicket> list = this.tickets.computeIfAbsent(key, k -> new ArrayList<>(2));
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).matches(ticket.type(), ticket.level())) {
                list.set(i, ticket);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(ticket);
        }
        this.notifyIfChanged(key, oldLoading, oldSimulation);
    }

    @Override
    public void removeTicket(CubicTicketType type, CloPos pos, int level) {
        long key = pos.asLong();
        List<CubicTicket> list = this.tickets.get(key);
        if (list == null) {
            return;
        }
        int oldLoading = this.getTicketLevelAt(key, false);
        int oldSimulation = this.getTicketLevelAt(key, true);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).matches(type, level)) {
                list.remove(i);
                break;
            }
        }
        if (list.isEmpty()) {
            this.tickets.remove(key);
        }
        this.notifyIfChanged(key, oldLoading, oldSimulation);
    }

    @Override
    public int getLevel(CloPos pos) {
        return Math.min(this.getLoadingLevel(pos), this.getSimulationLevel(pos));
    }

    public int getLoadingLevel(CloPos pos) {
        return this.getTicketLevelAt(pos.asLong(), false);
    }

    public int getSimulationLevel(CloPos pos) {
        return this.getTicketLevelAt(pos.asLong(), true);
    }

    /**
     * @param simulation {@code true} filters tickets with {@code FLAG_SIMULATION},
     *                   {@code false} filters tickets with {@code FLAG_LOADING}
     * @return the minimum level among matching tickets, or {@link Integer#MAX_VALUE}
     */
    public int getTicketLevelAt(long packedPos, boolean simulation) {
        List<CubicTicket> list = this.tickets.get(packedPos);
        if (list == null) {
            return Integer.MAX_VALUE;
        }
        int min = Integer.MAX_VALUE;
        for (CubicTicket ticket : list) {
            boolean matches = simulation ? ticket.type().doesSimulate() : ticket.type().doesLoad();
            if (matches && ticket.level() < min) {
                min = ticket.level();
            }
        }
        return min;
    }

    public List<CubicTicket> getTickets(CloPos pos) {
        List<CubicTicket> list = this.tickets.get(pos.asLong());
        return list == null ? List.of() : Collections.unmodifiableList(list);
    }

    public boolean hasTickets() {
        return !this.tickets.isEmpty();
    }

    public boolean shouldKeepDimensionActive() {
        for (List<CubicTicket> list : this.tickets.values()) {
            for (CubicTicket ticket : list) {
                if (ticket.type().shouldKeepDimensionActive()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Advances timeouts by one tick and removes expired tickets.
     *
     * @return positions whose ticket set changed and therefore need tracker updates
     */
    public LongSet tick() {
        LongSet changed = new LongOpenHashSet();
        var iterator = this.tickets.long2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            long key = entry.getLongKey();
            List<CubicTicket> list = entry.getValue();
            int oldLoading = this.getTicketLevelAt(key, false);
            int oldSimulation = this.getTicketLevelAt(key, true);
            boolean changedHere = false;
            for (int i = list.size() - 1; i >= 0; i--) {
                CubicTicket ticket = list.get(i);
                if (!ticket.hasTimeout()) {
                    continue;
                }
                CubicTicket ticked = ticket.tick();
                changedHere = true;
                if (ticked.isExpired()) {
                    list.remove(i);
                } else {
                    list.set(i, ticked);
                }
            }
            if (list.isEmpty()) {
                iterator.remove();
            }
            if (changedHere) {
                changed.add(key);
                this.notifyIfChanged(key, oldLoading, oldSimulation);
            }
        }
        return changed;
    }

    private void notifyIfChanged(long key, int oldLoading, int oldSimulation) {
        int newLoading = this.getTicketLevelAt(key, false);
        int newSimulation = this.getTicketLevelAt(key, true);
        if (oldLoading == newLoading && oldSimulation == newSimulation) {
            return;
        }
        for (CubicTicketListener listener : this.listeners) {
            listener.onTicketLevelChanged(key, newLoading, newSimulation);
        }
    }

    public int positionCount() {
        return this.tickets.size();
    }
}
