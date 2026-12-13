package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/Clamp.class */
public class Clamp extends Module {
    public static final double DEFAULT_LOWER_BOUND = 0.0d;
    public static final double DEFAULT_UPPER_BOUND = 1.0d;
    private double lowerBound;
    private double upperBound;

    public Clamp() {
        super(1);
        this.lowerBound = 0.0d;
        this.upperBound = 1.0d;
    }

    public double getLowerBound() {
        return this.lowerBound;
    }

    public void setLowerBound(double lowerBound) {
        this.lowerBound = lowerBound;
    }

    public double getUpperBound() {
        return this.upperBound;
    }

    public void setUpperBound(double upperBound) {
        this.upperBound = upperBound;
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
        if (value < this.lowerBound) {
            return this.lowerBound;
        }
        if (value > this.upperBound) {
            return this.upperBound;
        }
        return value;
    }
}
