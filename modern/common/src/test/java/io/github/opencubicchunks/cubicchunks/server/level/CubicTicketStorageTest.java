package io.github.opencubicchunks.cubicchunks.server.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.junit.jupiter.api.Test;

class CubicTicketStorageTest {
    private static final CloPos POS = CloPos.cube(10, 2, -5);

    @Test
    void minimumLevelWins() {
        CubicTicketStorage storage = new CubicTicketStorage();
        storage.addTicket(CubicTicketType.PLAYER_LOADING, POS, 33);
        storage.addTicket(CubicTicketType.FORCED, POS, 31);
        assertEquals(31, storage.getLoadingLevel(POS));
        storage.addTicket(CubicTicketType.PLAYER_LOADING, POS, 20);
        assertEquals(20, storage.getLoadingLevel(POS));
    }

    @Test
    void loadingAndSimulationAreSeparated() {
        CubicTicketStorage storage = new CubicTicketStorage();
        storage.addTicket(CubicTicketType.LIGHT, POS, 33);              // loading only
        storage.addTicket(CubicTicketType.PLAYER_SIMULATION, POS, 30);  // simulation only

        assertEquals(33, storage.getLoadingLevel(POS));
        assertEquals(30, storage.getSimulationLevel(POS));
        assertEquals(30, storage.getLevel(POS));
    }

    @Test
    void timeoutExpiresTicket() {
        CubicTicketStorage storage = new CubicTicketStorage();
        CubicTicketType timed = new CubicTicketType("timed-test", 2L, CubicTicketType.FLAG_LOADING);
        storage.addTicket(timed, POS, 10);

        LongSet firstTick = storage.tick();
        assertTrue(firstTick.contains(POS.asLong()));
        assertEquals(10, storage.getLoadingLevel(POS));

        LongSet secondTick = storage.tick();
        assertTrue(secondTick.contains(POS.asLong()));
        assertEquals(Integer.MAX_VALUE, storage.getLoadingLevel(POS));
        assertFalse(storage.hasTickets());
    }

    @Test
    void forcedTicketKeepsDimensionActive() {
        CubicTicketStorage storage = new CubicTicketStorage();
        storage.addTicket(CubicTicketType.LIGHT, POS, 33);
        assertFalse(storage.shouldKeepDimensionActive());
        storage.addTicket(CubicTicketType.FORCED, POS, 31);
        assertTrue(storage.shouldKeepDimensionActive());
    }

    @Test
    void sourceLevelsAreStoredPerPosition() {
        CloPos a = CloPos.cube(0, 0, 0);
        CloPos b = CloPos.cube(1, 0, 0);
        CloPos c = CloPos.cube(2, 0, 0);
        CubicTicketStorage storage = new CubicTicketStorage();
        storage.addTicket(CubicTicketType.PLAYER_LOADING, a, 10);
        storage.addTicket(CubicTicketType.PLAYER_LOADING, b, 20);

        assertEquals(10, storage.getLoadingLevel(a));
        assertEquals(20, storage.getLoadingLevel(b));
        assertEquals(Integer.MAX_VALUE, storage.getLoadingLevel(c));

        storage.removeTicket(CubicTicketType.PLAYER_LOADING, a, 10);
        assertEquals(Integer.MAX_VALUE, storage.getLoadingLevel(a));
        assertEquals(20, storage.getLoadingLevel(b));
    }

    @Test
    void removeTicketRemovesOnlyMatchingLevel() {
        CubicTicketStorage storage = new CubicTicketStorage();
        storage.addTicket(CubicTicketType.PLAYER_LOADING, POS, 33);
        storage.addTicket(CubicTicketType.PLAYER_LOADING, POS, 20);
        storage.removeTicket(CubicTicketType.PLAYER_LOADING, POS, 33);
        assertEquals(20, storage.getLoadingLevel(POS));
        storage.removeTicket(CubicTicketType.PLAYER_LOADING, POS, 20);
        assertEquals(Integer.MAX_VALUE, storage.getLoadingLevel(POS));
    }
}
