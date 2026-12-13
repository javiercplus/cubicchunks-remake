package io.github.opencubicchunks.cubicchunks.core.util.ticket;

import com.google.common.collect.Lists;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/ticket/TicketList.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class TicketList {
    private final Cube cube;
    private int tickRefs = 0;

    @Nonnull
    private List<ITicket> tickets = Lists.newArrayListWithCapacity(1);
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !TicketList.class.desiredAssertionStatus();
    }

    public TicketList(@Nullable Cube cube) {
        this.cube = cube;
    }

    public void remove(ITicket ticket) {
        if (this.cube != null && this.tickets.remove(ticket) && ticket.shouldTick()) {
            this.tickRefs--;
            if (!$assertionsDisabled && this.tickRefs < 0) {
                throw new AssertionError();
            }
            if (this.tickRefs == 0) {
                this.cube.getWorld().removeForcedCube(this.cube);
            }
        }
    }

    public void add(ITicket ticket) {
        if (this.cube == null || this.tickets.contains(ticket)) {
            return;
        }
        this.tickets.add(ticket);
        this.tickRefs += ticket.shouldTick() ? 1 : 0;
        if (ticket.shouldTick()) {
            if (!$assertionsDisabled && this.tickRefs <= 0) {
                throw new AssertionError();
            }
            if (this.tickRefs == 1) {
                this.cube.getWorld().addForcedCube(this.cube);
            }
        }
    }

    public boolean contains(ITicket ticket) {
        return this.tickets.contains(ticket);
    }

    public boolean shouldTick() {
        return this.tickRefs > 0;
    }

    public boolean canUnload() {
        return this.tickets.isEmpty();
    }

    public boolean anyMatch(Predicate<ITicket> predicate) {
        return this.tickets.stream().anyMatch(predicate);
    }
}
