package io.github.opencubicchunks.cubicchunks.api.worldgen.populator.event;

import io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraftforge.fml.common.eventhandler.Event;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/event/CubeGeneratorEvent.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CubeGeneratorEvent extends Event {
    private final ICubeGenerator gen;

    public CubeGeneratorEvent(ICubeGenerator gen) {
        this.gen = gen;
    }

    public ICubeGenerator getGenerator() {
        return this.gen;
    }
}
