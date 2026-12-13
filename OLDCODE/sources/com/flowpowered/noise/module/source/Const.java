package com.flowpowered.noise.module.source;

import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/source/Const.class */
public class Const extends Module {
    public static final double DEFAULT_VALUE = 0.0d;
    private double value;

    public Const() {
        super(0);
        this.value = 0.0d;
    }

    public double getValue() {
        return this.value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 0;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        return this.value;
    }
}
