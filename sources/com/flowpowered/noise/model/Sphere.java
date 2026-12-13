package com.flowpowered.noise.model;

import com.flowpowered.noise.Utils;
import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/model/Sphere.class */
public class Sphere {
    private Module module;

    public Sphere(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("module cannot be null");
        }
        this.module = module;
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

    public double getValue(double lat, double lon) {
        if (this.module == null) {
            throw new NoModuleException();
        }
        double[] vec = Utils.latLonToXYZ(lat, lon);
        return this.module.getValue(vec[0], vec[1], vec[2]);
    }
}
