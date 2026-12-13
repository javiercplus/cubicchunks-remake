package com.flowpowered.noise.module;

import com.flowpowered.noise.exception.NoModuleException;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/Module.class */
public abstract class Module {
    protected Module[] sourceModule;

    public abstract int getSourceModuleCount();

    public abstract double getValue(double d, double d2, double d3);

    public Module(int sourceModuleCount) {
        this.sourceModule = null;
        if (sourceModuleCount > 0) {
            this.sourceModule = new Module[sourceModuleCount];
            for (int i = 0; i < sourceModuleCount; i++) {
                this.sourceModule[i] = null;
            }
            return;
        }
        this.sourceModule = null;
    }

    public Module getSourceModule(int index) {
        if (index >= getSourceModuleCount() || index < 0 || this.sourceModule[index] == null) {
            throw new NoModuleException();
        }
        return this.sourceModule[index];
    }

    public void setSourceModule(int index, Module sourceModule) {
        if (this.sourceModule == null) {
            return;
        }
        if (index >= getSourceModuleCount() || index < 0) {
            throw new IllegalArgumentException("Index must be between 0 and GetSourceModuleCount()");
        }
        this.sourceModule[index] = sourceModule;
    }
}
