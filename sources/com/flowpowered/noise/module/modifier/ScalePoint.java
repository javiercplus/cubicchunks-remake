package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/ScalePoint.class */
public class ScalePoint extends Module {
    public static final double DEFAULT_SCALE_POINT_X = 1.0d;
    public static final double DEFAULT_SCALE_POINT_Y = 1.0d;
    public static final double DEFAULT_SCALE_POINT_Z = 1.0d;
    private double xScale;
    private double yScale;
    private double zScale;

    public ScalePoint() {
        super(1);
        this.xScale = 1.0d;
        this.yScale = 1.0d;
        this.zScale = 1.0d;
    }

    public double getXScale() {
        return this.xScale;
    }

    public void setXScale(double xScale) {
        this.xScale = xScale;
    }

    public double getYScale() {
        return this.yScale;
    }

    public void setYScale(double yScale) {
        this.yScale = yScale;
    }

    public double getZScale() {
        return this.zScale;
    }

    public void setZScale(double zScale) {
        this.zScale = zScale;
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
        return this.sourceModule[0].getValue(x * this.xScale, y * this.yScale, z * this.zScale);
    }
}
