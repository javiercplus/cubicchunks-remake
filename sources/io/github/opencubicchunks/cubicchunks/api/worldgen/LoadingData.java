package io.github.opencubicchunks.cubicchunks.api.worldgen;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.nbt.NBTTagCompound;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/LoadingData.class */
public class LoadingData<POS> {
    private final POS pos;

    @Nullable
    private NBTTagCompound nbt;

    public LoadingData(POS pos, @Nullable NBTTagCompound nbt) {
        this.pos = pos;
        this.nbt = nbt;
    }

    public POS getPos() {
        return this.pos;
    }

    @Nullable
    public NBTTagCompound getNbt() {
        return this.nbt;
    }

    public void setNbt(NBTTagCompound tag) {
        this.nbt = tag;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        LoadingData<?> that = (LoadingData) o;
        return this.pos.equals(that.pos);
    }

    public int hashCode() {
        return Objects.hash(this.pos);
    }

    public String toString() {
        return "LoadingData(" + this.pos + ')';
    }
}
