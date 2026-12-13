package io.github.opencubicchunks.cubicchunks.api.worldgen.structure.feature;

import javax.annotation.Nonnull;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.WorldSavedData;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/structure/feature/CubicFeatureData.class */
public class CubicFeatureData extends WorldSavedData {
    private NBTTagCompound tagCompound;

    public CubicFeatureData(String name) {
        super(name);
        this.tagCompound = new NBTTagCompound();
    }

    public void func_76184_a(NBTTagCompound nbt) {
        this.tagCompound = nbt.func_74775_l("Features");
    }

    @Nonnull
    public NBTTagCompound func_189551_b(NBTTagCompound compound) {
        compound.func_74782_a("Features", this.tagCompound);
        return compound;
    }

    public void writeInstance(NBTTagCompound tag, int cubeX, int cubeY, int cubeZ) {
        this.tagCompound.func_74782_a(formatChunkCoords(cubeX, cubeY, cubeZ), tag);
    }

    public static String formatChunkCoords(int chunkX, int chunkY, int chunkZ) {
        return "[" + chunkX + "," + chunkY + "," + chunkZ + "]";
    }

    public NBTTagCompound getTagCompound() {
        return this.tagCompound;
    }
}
