package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/Range.class */
public class Range extends Module {
    public static final double DEFAULT_CURRENT_LOWER_BOUND = -1.0d;
    public static final double DEFAULT_CURRENT_UPPER_BOUND = 1.0d;
    public static final double DEFAULT_NEW_LOWER_BOUND = 0.0d;
    public static final double DEFAULT_NEW_UPPER_BOUND = 1.0d;
    private double currentLowerBound;
    private double currentUpperBound;
    private double newLowerBound;
    private double newUpperBound;
    private double scale;
    private double bias;

    public Range() {
        super(1);
        this.currentLowerBound = -1.0d;
        this.currentUpperBound = 1.0d;
        this.newLowerBound = 0.0d;
        this.newUpperBound = 1.0d;
    }

    public double getCurrentLowerBound() {
        return this.currentLowerBound;
    }

    public double getCurrentUpperBound() {
        return this.currentUpperBound;
    }

    public double getNewLowerBound() {
        return this.newLowerBound;
    }

    public double getNewUpperBound() {
        return this.newUpperBound;
    }

    private void recalculateScaleBias() {
        this.scale = (getNewUpperBound() - getNewLowerBound()) / (getCurrentUpperBound() - getCurrentLowerBound());
        this.bias = getNewLowerBound() - (getCurrentLowerBound() * this.scale);
    }

    public void setBounds(double currentLower, double currentUpper, double newLower, double newUpper) {
        if (currentLower == currentUpper) {
            throw new IllegalArgumentException("currentLower must not equal currentUpper. Both are " + currentUpper);
        }
        if (newLower == newUpper) {
            throw new IllegalArgumentException("newLowerBound must not equal newUpperBound. Both are " + newUpper);
        }
        this.currentLowerBound = currentLower;
        this.currentUpperBound = currentUpper;
        this.newLowerBound = newLower;
        this.newUpperBound = newUpper;
        recalculateScaleBias();
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 1;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        if (this.sourceModule == null) {
            throw new NoModuleException();
        }
        if (this.sourceModule[0] == null) {
            throw new NoModuleException();
        }
        double oldVal = this.sourceModule[0].getValue(x, y, z);
        return (oldVal * this.scale) + this.bias;
    }
}
