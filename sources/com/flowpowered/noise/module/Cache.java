package com.flowpowered.noise.module;

import com.flowpowered.noise.exception.NoModuleException;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/Cache.class */
public class Cache extends Module {
    private double cachedValue;
    private boolean isCached;
    private double xCache;
    private double yCache;
    private double zCache;

    public Cache() {
        super(1);
        this.isCached = false;
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 1;
    }

    @Override // com.flowpowered.noise.module.Module
    public void setSourceModule(int index, Module sourceModule) {
        super.setSourceModule(index, sourceModule);
        this.isCached = false;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        if (this.sourceModule[0] == null) {
            throw new NoModuleException();
        }
        if (!this.isCached || x != this.xCache || y != this.yCache || z != this.zCache) {
            this.cachedValue = this.sourceModule[0].getValue(x, y, z);
            this.xCache = x;
            this.yCache = y;
            this.zCache = z;
        }
        this.isCached = true;
        return this.cachedValue;
    }
}
