package com.flowpowered.noise.module.combiner;

import com.flowpowered.noise.Utils;
import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/combiner/Select.class */
public class Select extends Module {
    public static final double DEFAULT_SELECT_EDGE_FALLOFF = 0.0d;
    public static final double DEFAULT_SELECT_LOWER_BOUND = -1.0d;
    public static final double DEFAULT_SELECT_UPPER_BOUND = 1.0d;
    private double edgeFalloff;
    private double lowerBound;
    private double upperBound;

    public Select() {
        super(3);
        this.edgeFalloff = 0.0d;
        this.lowerBound = -1.0d;
        this.upperBound = 1.0d;
    }

    public Module getControlModule() {
        if (this.sourceModule == null || this.sourceModule[2] == null) {
            throw new NoModuleException();
        }
        return this.sourceModule[2];
    }

    public void setControlModule(Module m) {
        if (m == null) {
            throw new IllegalArgumentException("the module cannot be null");
        }
        this.sourceModule[2] = m;
    }

    public double getEdgeFalloff() {
        return this.edgeFalloff;
    }

    public void setEdgeFalloff(double edgeFalloff) {
        double boundSize = this.upperBound - this.lowerBound;
        this.edgeFalloff = edgeFalloff > boundSize / 2.0d ? boundSize / 2.0d : edgeFalloff;
    }

    public double getLowerBound() {
        return this.lowerBound;
    }

    public double getUpperBound() {
        return this.upperBound;
    }

    public void setBounds(double upper, double lower) {
        if (lower > upper) {
            throw new IllegalArgumentException("lower must be less than upper");
        }
        this.lowerBound = lower;
        this.upperBound = upper;
        setEdgeFalloff(this.edgeFalloff);
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 3;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        if (this.sourceModule[0] == null) {
            throw new NoModuleException();
        }
        if (this.sourceModule[1] == null) {
            throw new NoModuleException();
        }
        if (this.sourceModule[2] == null) {
            throw new NoModuleException();
        }
        double controlValue = this.sourceModule[2].getValue(x, y, z);
        if (this.edgeFalloff <= 0.0d) {
            if (controlValue < this.lowerBound || controlValue > this.upperBound) {
                return this.sourceModule[0].getValue(x, y, z);
            }
            return this.sourceModule[1].getValue(x, y, z);
        }
        if (controlValue < this.lowerBound - this.edgeFalloff) {
            return this.sourceModule[0].getValue(x, y, z);
        }
        if (controlValue < this.lowerBound + this.edgeFalloff) {
            double lowerCurve = this.lowerBound - this.edgeFalloff;
            double upperCurve = this.lowerBound + this.edgeFalloff;
            double alpha = Utils.sCurve3((controlValue - lowerCurve) / (upperCurve - lowerCurve));
            return Utils.linearInterp(this.sourceModule[0].getValue(x, y, z), this.sourceModule[1].getValue(x, y, z), alpha);
        }
        if (controlValue < this.upperBound - this.edgeFalloff) {
            return this.sourceModule[1].getValue(x, y, z);
        }
        if (controlValue < this.upperBound + this.edgeFalloff) {
            double lowerCurve2 = this.upperBound - this.edgeFalloff;
            double upperCurve2 = this.upperBound + this.edgeFalloff;
            double alpha2 = Utils.sCurve3((controlValue - lowerCurve2) / (upperCurve2 - lowerCurve2));
            return Utils.linearInterp(this.sourceModule[1].getValue(x, y, z), this.sourceModule[0].getValue(x, y, z), alpha2);
        }
        return this.sourceModule[0].getValue(x, y, z);
    }
}
