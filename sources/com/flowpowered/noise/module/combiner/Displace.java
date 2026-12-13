package com.flowpowered.noise.module.combiner;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/combiner/Displace.class */
public class Displace extends Module {
    public Displace() {
        super(4);
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 4;
    }

    public Module getXDisplaceModule() {
        if (this.sourceModule == null || this.sourceModule[1] == null) {
            throw new NoModuleException();
        }
        return this.sourceModule[1];
    }

    public Module getYDisplaceModule() {
        if (this.sourceModule == null || this.sourceModule[2] == null) {
            throw new NoModuleException();
        }
        return this.sourceModule[2];
    }

    public Module getZDisplaceModule() {
        if (this.sourceModule == null || this.sourceModule[3] == null) {
            throw new NoModuleException();
        }
        return this.sourceModule[3];
    }

    public void setXDisplaceModule(Module x) {
        if (x == null) {
            throw new IllegalArgumentException("x cannot be null");
        }
        this.sourceModule[1] = x;
    }

    public void setYDisplaceModule(Module y) {
        if (y == null) {
            throw new IllegalArgumentException("y cannot be null");
        }
        this.sourceModule[2] = y;
    }

    public void setZDisplaceModule(Module z) {
        if (z == null) {
            throw new IllegalArgumentException("z cannot be null");
        }
        this.sourceModule[3] = z;
    }

    public void setDisplaceModules(Module x, Module y, Module z) {
        setXDisplaceModule(x);
        setYDisplaceModule(y);
        setZDisplaceModule(z);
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
        if (this.sourceModule[3] == null) {
            throw new NoModuleException();
        }
        double xDisplace = x + this.sourceModule[1].getValue(x, y, z);
        double yDisplace = y + this.sourceModule[2].getValue(x, y, z);
        double zDisplace = z + this.sourceModule[3].getValue(x, y, z);
        return this.sourceModule[0].getValue(xDisplace, yDisplace, zDisplace);
    }
}
