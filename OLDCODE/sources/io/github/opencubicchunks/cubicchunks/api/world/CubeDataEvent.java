package io.github.opencubicchunks.cubicchunks.api.world;

import net.minecraft.nbt.NBTTagCompound;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/CubeDataEvent.class */
public class CubeDataEvent extends CubeEvent {
    private final NBTTagCompound data;

    public CubeDataEvent(ICube cube, NBTTagCompound data) {
        super(cube);
        this.data = data;
    }

    public NBTTagCompound getData() {
        return this.data;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/CubeDataEvent$Load.class */
    public static class Load extends CubeDataEvent {
        public Load(ICube cube, NBTTagCompound data) {
            super(cube, data);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/CubeDataEvent$Save.class */
    public static class Save extends CubeDataEvent {
        public Save(ICube cube, NBTTagCompound data) {
            super(cube, data);
        }
    }
}
