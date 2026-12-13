package io.github.opencubicchunks.cubicchunks.server.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.Ticket;
import net.minecraft.server.level.TicketType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CubicTicketBridgeTest {
    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
    }

    @Test
    void mapsVanillaEquivalents() {
        assertEquals(TicketType.FORCED, CubicTicketBridge.toVanilla(CubicTicketType.FORCED));
        assertEquals(TicketType.PLAYER_LOADING, CubicTicketBridge.toVanilla(CubicTicketType.PLAYER_LOADING));
        assertEquals(TicketType.PLAYER_SIMULATION, CubicTicketBridge.toVanilla(CubicTicketType.PLAYER_SIMULATION));
        assertEquals(TicketType.UNKNOWN, CubicTicketBridge.toVanilla(CubicTicketType.UNKNOWN));
    }

    @Test
    void customTypeUsesTimeoutAndFlags() {
        CubicTicketType custom = new CubicTicketType("custom", 40L,
                CubicTicketType.FLAG_LOADING | CubicTicketType.FLAG_CAN_EXPIRE_IF_UNLOADED);
        TicketType vanilla = CubicTicketBridge.toVanilla(custom);
        assertEquals(40L, vanilla.timeout());
        assertEquals(CubicTicketType.FLAG_LOADING | CubicTicketType.FLAG_CAN_EXPIRE_IF_UNLOADED, vanilla.flags());
        assertEquals(CubicTicketType.PLAYER_LOADING, CubicTicketBridge.fromVanilla(TicketType.PLAYER_LOADING));
    }

    @Test
    void convertsTicket() {
        CubicTicket cubicTicket = new CubicTicket(CubicTicketType.FORCED, 31);
        Ticket ticket = CubicTicketBridge.toVanilla(cubicTicket);
        assertInstanceOf(Ticket.class, ticket);
        assertEquals(TicketType.FORCED, ticket.getType());
        assertEquals(31, ticket.getTicketLevel());
    }
}
