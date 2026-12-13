package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/Exponent.class */
public class Exponent extends Module {
    public static final double DEFAULT_EXPONENT = 1.0d;
    private double exponent;

    public Exponent() {
        super(1);
        this.exponent = 1.0d;
    }

    public double getExponent() {
        return this.exponent;
    }

    public void setExponent(double exponent) {
        this.exponent = exponent;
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
        double value = this.sourceModule[0].getValue(x, y, z);
        return Math.pow(value, this.exponent);
    }
}
