package com.flowpowered.noise.module.source;

import com.flowpowered.noise.Utils;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/source/Checkerboard.class */
public class Checkerboard extends Module {
    public Checkerboard() {
        super(0);
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 0;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        int ix = Utils.floor(Utils.makeInt32Range(x));
        int iy = Utils.floor(Utils.makeInt32Range(y));
        int iz = Utils.floor(Utils.makeInt32Range(z));
        return (((ix & 1) ^ (iy & 1)) ^ (iz & 1)) != 0 ? 0.0d : 1.0d;
    }
}
