package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/ScaleBias.class */
public class ScaleBias extends Module {
    public static final double DEFAULT_BIAS = 0.0d;
    public static final double DEFAULT_SCALE = 1.0d;
    private double bias;
    private double scale;

    public ScaleBias() {
        super(1);
        this.bias = 0.0d;
        this.scale = 1.0d;
    }

    public double getBias() {
        return this.bias;
    }

    public void setBias(double bias) {
        this.bias = bias;
    }

    public double getScale() {
        return this.scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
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
        return (this.sourceModule[0].getValue(x, y, z) * this.scale) + this.bias;
    }
}
