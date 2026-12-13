package com.flowpowered.noise.module.combiner;

import com.flowpowered.noise.Utils;
import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/combiner/Blend.class */
public class Blend extends Module {
    public Blend() {
        super(3);
    }

    public Module getControlModule() {
        if (this.sourceModule[2] == null) {
            throw new NoModuleException();
        }
        return this.sourceModule[2];
    }

    public void setControlModule(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Control Module cannot be null");
        }
        this.sourceModule[2] = module;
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
        double v0 = this.sourceModule[0].getValue(x, y, z);
        double v1 = this.sourceModule[1].getValue(x, y, z);
        double alpha = this.sourceModule[2].getValue(x, y, z);
        return Utils.linearInterp(v0, v1, alpha);
    }
}
