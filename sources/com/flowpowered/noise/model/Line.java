package com.flowpowered.noise.model;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/model/Line.class */
public class Line {
    private Module module;
    private boolean attenuate = false;
    private double x0 = 0.0d;
    private double x1 = 1.0d;
    private double y0 = 0.0d;
    private double y1 = 1.0d;
    private double z0 = 0.0d;
    private double z1 = 1.0d;

    public Line(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("module cannot be null");
        }
        this.module = module;
    }

    public boolean attenuate() {
        return this.attenuate;
    }

    public void setAttenuate(boolean att) {
        this.attenuate = att;
    }

    public void setStartPoint(double x, double y, double z) {
        this.x0 = x;
        this.y0 = y;
        this.z0 = z;
    }

    public void setEndPoint(double x, double y, double z) {
        this.x1 = x;
        this.y1 = y;
        this.z1 = z;
    }

    public Module getModule() {
        return this.module;
    }

    public void setModule(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("module cannot be null");
        }
        this.module = module;
    }

    public double getValue(double p) {
        if (this.module == null) {
            throw new NoModuleException();
        }
        double x = ((this.x1 - this.x0) * p) + this.x0;
        double y = ((this.y1 - this.y0) * p) + this.y0;
        double z = ((this.z1 - this.z0) * p) + this.z0;
        double value = this.module.getValue(x, y, z);
        if (this.attenuate) {
            return p * (1.0d - p) * 4.0d * value;
        }
        return value;
    }
}
