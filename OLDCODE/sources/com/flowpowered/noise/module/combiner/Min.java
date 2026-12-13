package com.flowpowered.noise.module.combiner;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/combiner/Min.class */
public class Min extends Module {
    public Min() {
        super(2);
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 2;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        if (this.sourceModule[0] == null) {
            throw new NoModuleException();
        }
        if (this.sourceModule[1] == null) {
            throw new NoModuleException();
        }
        double v0 = this.sourceModule[0].getValue(x, y, z);
        double v1 = this.sourceModule[1].getValue(x, y, z);
        return Math.min(v0, v1);
    }
}
