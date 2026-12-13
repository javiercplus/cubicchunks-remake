package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/Invert.class */
public class Invert extends Module {
    public static final double DEFAULT_MIDDLE = 0.0d;
    private double middle;

    public Invert() {
        super(1);
        this.middle = 0.0d;
    }

    public double getMiddle() {
        return this.middle;
    }

    public void setMiddle(double middle) {
        this.middle = middle;
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 1;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        if (this.sourceModule[0] == null) {
            throw new NoModuleException();
        }
        return this.middle - this.sourceModule[0].getValue(x, y, z);
    }
}
