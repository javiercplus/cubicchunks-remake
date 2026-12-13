package com.flowpowered.noise.module.source;

import com.flowpowered.noise.Noise;
import com.flowpowered.noise.NoiseQuality;
import com.flowpowered.noise.Utils;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/source/RidgedMulti.class */
public class RidgedMulti extends Module {
    public static final double DEFAULT_RIDGED_FREQUENCY = 1.0d;
    public static final double DEFAULT_RIDGED_LACUNARITY = 2.0d;
    public static final int DEFAULT_RIDGED_OCTAVE_COUNT = 6;
    public static final NoiseQuality DEFAULT_RIDGED_QUALITY = NoiseQuality.STANDARD;
    public static final int DEFAULT_RIDGED_SEED = 0;
    public static final int RIDGED_MAX_OCTAVE = 30;
    private double frequency;
    private double lacunarity;
    private NoiseQuality noiseQuality;
    private int octaveCount;
    private double[] spectralWeights;
    private int seed;

    public RidgedMulti() {
        super(0);
        this.frequency = 1.0d;
        this.lacunarity = 2.0d;
        this.noiseQuality = DEFAULT_RIDGED_QUALITY;
        this.octaveCount = 6;
        this.seed = 0;
        calcSpectralWeights();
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

    public NoiseQuality getNoiseQuality() {
        return this.noiseQuality;
    }

    public void setNoiseQuality(NoiseQuality noiseQuality) {
        this.noiseQuality = noiseQuality;
    }

    public int getOctaveCount() {
        return this.octaveCount;
    }

    public void setOctaveCount(int octaveCount) {
        this.octaveCount = Math.min(octaveCount, 30);
    }

    public int getSeed() {
        return this.seed;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    private void calcSpectralWeights() {
        double frequency = 1.0d;
        this.spectralWeights = new double[30];
        for (int i = 0; i < 30; i++) {
            this.spectralWeights[i] = Math.pow(frequency, -1.0d);
            frequency *= this.lacunarity;
        }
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
        double value = 0.0d;
        double weight = 1.0d;
        for (int curOctave = 0; curOctave < this.octaveCount; curOctave++) {
            double nx = Utils.makeInt32Range(x1);
            double ny = Utils.makeInt32Range(y1);
            double nz = Utils.makeInt32Range(z1);
            int seed = (this.seed + curOctave) & Integer.MAX_VALUE;
            double signal = 1.0d - Math.abs((Noise.gradientCoherentNoise3D(nx, ny, nz, seed, this.noiseQuality) * 2.0d) - 1.0d);
            double signal2 = signal * signal * weight;
            weight = signal2 * 2.0d;
            if (weight > 1.0d) {
                weight = 1.0d;
            }
            if (weight < 0.0d) {
                weight = 0.0d;
            }
            value += signal2 * this.spectralWeights[curOctave];
            x1 *= this.lacunarity;
            y1 *= this.lacunarity;
            z1 *= this.lacunarity;
        }
        return value / 1.6d;
    }
}
