package com.flowpowered.noise.module.source;

import com.flowpowered.noise.Noise;
import com.flowpowered.noise.NoiseQuality;
import com.flowpowered.noise.Utils;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/source/Billow.class */
public class Billow extends Module {
    public static final double DEFAULT_BILLOW_FREQUENCY = 1.0d;
    public static final double DEFAULT_BILLOW_LACUNARITY = 2.0d;
    public static final int DEFAULT_BILLOW_OCTAVE_COUNT = 6;
    public static final double DEFAULT_BILLOW_PERSISTENCE = 0.5d;
    public static final NoiseQuality DEFAULT_BILLOW_QUALITY = NoiseQuality.STANDARD;
    public static final int DEFAULT_BILLOW_SEED = 0;
    public static final int BILLOW_MAX_OCTAVE = 30;
    private double frequency;
    private double lacunarity;
    private NoiseQuality quality;
    private double persistence;
    private int seed;
    private int octaveCount;

    public Billow() {
        super(0);
        this.frequency = 1.0d;
        this.lacunarity = 2.0d;
        this.quality = DEFAULT_BILLOW_QUALITY;
        this.persistence = 0.5d;
        this.seed = 0;
        this.octaveCount = 6;
    }

    public int getOctaveCount() {
        return this.octaveCount;
    }

    public void setOctaveCount(int octaveCount) {
        if (octaveCount < 1 || octaveCount > 30) {
            throw new IllegalArgumentException("octaveCount must be between 1 and BILLOW_MAX_OCTAVE: 30");
        }
        this.octaveCount = octaveCount;
    }

    public double getFrequency() {
        return this.frequency;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    public double getLacunarity() {
        return this.lacunarity;
    }

    public void setLacunarity(double lacunarity) {
        this.lacunarity = lacunarity;
    }

    public NoiseQuality getQuality() {
        return this.quality;
    }

    public void setQuality(NoiseQuality quality) {
        this.quality = quality;
    }

    public double getPersistence() {
        return this.persistence;
    }

    public void setPersistence(double persistence) {
        this.persistence = persistence;
    }

    public int getSeed() {
        return this.seed;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 0;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        double value = 0.0d;
        double curPersistence = 1.0d;
        double x1 = x * this.frequency;
        double y1 = y * this.frequency;
        double z1 = z * this.frequency;
        for (int curOctave = 0; curOctave < this.octaveCount; curOctave++) {
            double nx = Utils.makeInt32Range(x1);
            double ny = Utils.makeInt32Range(y1);
            double nz = Utils.makeInt32Range(z1);
            int seed = this.seed + curOctave;
            double signal = (Noise.gradientCoherentNoise3D(nx, ny, nz, seed, this.quality) * 2.0d) - 1.0d;
            value += Math.abs(signal) * curPersistence;
            x1 *= this.lacunarity;
            y1 *= this.lacunarity;
            z1 *= this.lacunarity;
            curPersistence *= this.persistence;
        }
        return value + 0.25d;
    }
}
