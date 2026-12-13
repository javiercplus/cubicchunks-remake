package io.github.opencubicchunks.cubicchunks.server.level;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import org.junit.jupiter.api.Test;

class CubicTicketStorageListenerTest {
    private static final CloPos POS = CloPos.cube(1, 2, 3);

    @Test
    void listenerFiresOnAddAndRemove() {
        CubicTicketStorage storage = new CubicTicketStorage();
        List<int[]> events = new ArrayList<>();
        storage.addListener((pos, loading, simulation) -> events.add(new int[] { loading, simulation }));

        storage.addTicket(CubicTicketType.LIGHT, POS, 33);
        assertEquals(1, events.size());
        assertArrayEquals(new int[] { 33, Integer.MAX_VALUE }, events.get(0));

        storage.addTicket(CubicTicketType.LIGHT, POS, 20);
        assertEquals(2, events.size());
        assertArrayEquals(new int[] { 20, Integer.MAX_VALUE }, events.get(1));

        storage.removeTicket(CubicTicketType.LIGHT, POS, 20);
        assertEquals(3, events.size());
        assertArrayEquals(new int[] { 33, Integer.MAX_VALUE }, events.get(2));

        storage.removeTicket(CubicTicketType.LIGHT, POS, 33);
        assertEquals(4, events.size());
        assertArrayEquals(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE }, events.get(3));
    }

    @Test
    void refreshWithoutLevelChangeDoesNotFire() {
        CubicTicketStorage storage = new CubicTicketStorage();
        List<int[]> events = new ArrayList<>();
        storage.addListener((pos, loading, simulation) -> events.add(new int[] { loading, simulation }));
        storage.addTicket(CubicTicketType.LIGHT, POS, 33);
        storage.addTicket(CubicTicketType.LIGHT, POS, 33);
        assertEquals(1, events.size());
    }

    @Test
    void expiryFiresListener() {
        CubicTicketStorage storage = new CubicTicketStorage();
        List<int[]> events = new ArrayList<>();
        storage.addListener((pos, loading, simulation) -> events.add(new int[] { loading, simulation }));
        CubicTicketType timed = new CubicTicketType("timed-listener", 1L, CubicTicketType.FLAG_LOADING);
        storage.addTicket(timed, POS, 10);
        assertEquals(1, events.size());
        storage.tick();
        assertEquals(2, events.size());
        assertArrayEquals(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE }, events.get(1));
    }
}
