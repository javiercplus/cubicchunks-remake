package com.flowpowered.noise.module.source;

import com.flowpowered.noise.Utils;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/source/Spheres.class */
public class Spheres extends Module {
    public static final double DEFAULT_SPHERES_FREQUENCY = 1.0d;
    private double frequency;

    public Spheres() {
        super(0);
        this.frequency = 1.0d;
    }

    public double getFrequency() {
        return this.frequency;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 0;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        double x1 = x * this.frequency;
        double y1 = y * this.frequency;
        double z1 = z * this.frequency;
        double distFromCenter = Math.sqrt((x1 * x1) + (y1 * y1) + (z1 * z1));
        double distFromSmallerSphere = distFromCenter - ((double) Utils.floor(distFromCenter));
        double distFromLargerSphere = 1.0d - distFromSmallerSphere;
        double nearestDist = Math.min(distFromSmallerSphere, distFromLargerSphere);
        return 1.0d - (nearestDist * 2.0d);
    }
}
