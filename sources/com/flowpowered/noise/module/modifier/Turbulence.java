package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;
import com.flowpowered.noise.module.source.Perlin;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/Turbulence.class */
public class Turbulence extends Module {
    public static final double DEFAULT_TURBULENCE_POWER = 1.0d;
    private double power;
    private final Perlin xDistortModule;
    private final Perlin yDistortModule;
    private final Perlin zDistortModule;

    public Turbulence() {
        super(1);
        this.power = 1.0d;
        this.xDistortModule = new Perlin();
        this.yDistortModule = new Perlin();
        this.zDistortModule = new Perlin();
    }

    public double getPower() {
        return this.power;
    }

    public void setPower(double power) {
        this.power = power;
    }

    public int getRoughnessCount() {
        return this.xDistortModule.getOctaveCount();
    }

    public double getFrequency() {
        return this.xDistortModule.getFrequency();
    }

    public int getSeed() {
        return this.xDistortModule.getSeed();
    }

    public void setSeed(int seed) {
        this.xDistortModule.setSeed(seed);
        this.yDistortModule.setSeed(seed + 1);
        this.zDistortModule.setSeed(seed + 2);
    }

    public void setFrequency(double frequency) {
        this.xDistortModule.setFrequency(frequency);
        this.yDistortModule.setFrequency(frequency);
        this.zDistortModule.setFrequency(frequency);
    }

    public void setRoughness(int roughness) {
        this.xDistortModule.setOctaveCount(roughness);
        this.yDistortModule.setOctaveCount(roughness);
        this.zDistortModule.setOctaveCount(roughness);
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
        double x0 = x + 0.189422607421875d;
        double y0 = y + 0.99371337890625d;
        double z0 = z + 0.4781646728515625d;
        double x1 = x + 0.4046478271484375d;
        double y1 = y + 0.276611328125d;
        double z1 = z + 0.9230499267578125d;
        double x2 = x + 0.82122802734375d;
        double y2 = y + 0.1710968017578125d;
        double z2 = z + 0.6842803955078125d;
        double xDistort = x + (this.xDistortModule.getValue(x0, y0, z0) * this.power);
        double yDistort = y + (this.yDistortModule.getValue(x1, y1, z1) * this.power);
        double zDistort = z + (this.zDistortModule.getValue(x2, y2, z2) * this.power);
        return this.sourceModule[0].getValue(xDistort, yDistort, zDistort);
    }
}
