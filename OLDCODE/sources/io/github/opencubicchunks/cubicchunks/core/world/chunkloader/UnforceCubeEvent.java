package io.github.opencubicchunks.cubicchunks.core.world.chunkloader;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.fml.common.eventhandler.Event;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/chunkloader/UnforceCubeEvent.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class UnforceCubeEvent extends Event {
    public UnforceCubeEvent(ForgeChunkManager.Ticket ticket, CubePos pos) {
    }
}
