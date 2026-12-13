package io.github.opencubicchunks.cubicchunks.api.world;

import net.minecraftforge.event.world.WorldEvent;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/CubeEvent.class */
public class CubeEvent extends WorldEvent {
    private final ICube chunk;

    public CubeEvent(ICube cube) {
        super(cube.getWorld());
        this.chunk = cube;
    }

    public ICube getCube() {
        return this.chunk;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/CubeEvent$Load.class */
    public static class Load extends CubeEvent {
        public Load(ICube cube) {
            super(cube);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/CubeEvent$Unload.class */
    public static class Unload extends CubeEvent {
        public Unload(ICube cube) {
            super(cube);
        }
    }
}
