package com.flowpowered.noise.module.source;

import com.flowpowered.noise.Noise;
import com.flowpowered.noise.Utils;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/source/Voronoi.class */
public class Voronoi extends Module {
    private static final double SQRT_3 = 1.7320508075688772d;
    public static final double DEFAULT_VORONOI_DISPLACEMENT = 1.0d;
    public static final double DEFAULT_VORONOI_FREQUENCY = 1.0d;
    public static final int DEFAULT_VORONOI_SEED = 0;
    private double displacement;
    private boolean enableDistance;
    private double frequency;
    private int seed;

    public Voronoi() {
        super(0);
        this.displacement = 1.0d;
        this.enableDistance = false;
        this.frequency = 1.0d;
        this.seed = 0;
    }

    public double getDisplacement() {
        return this.displacement;
    }

    public void setDisplacement(double displacement) {
        this.displacement = displacement;
    }

    public boolean isEnableDistance() {
        return this.enableDistance;
    }

    public void setEnableDistance(boolean enableDistance) {
        this.enableDistance = enableDistance;
    }

    public double getFrequency() {
        return this.frequency;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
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
        double value;
        double x1 = x * this.frequency;
        double y1 = y * this.frequency;
        double z1 = z * this.frequency;
        int xInt = x1 > 0.0d ? (int) x1 : ((int) x1) - 1;
        int yInt = y1 > 0.0d ? (int) y1 : ((int) y1) - 1;
        int zInt = z1 > 0.0d ? (int) z1 : ((int) z1) - 1;
        double minDist = 2.147483647E9d;
        double xCandidate = 0.0d;
        double yCandidate = 0.0d;
        double zCandidate = 0.0d;
        for (int zCur = zInt - 2; zCur <= zInt + 2; zCur++) {
            for (int yCur = yInt - 2; yCur <= yInt + 2; yCur++) {
                for (int xCur = xInt - 2; xCur <= xInt + 2; xCur++) {
                    double xPos = ((double) xCur) + Noise.valueNoise3D(xCur, yCur, zCur, this.seed);
                    double yPos = ((double) yCur) + Noise.valueNoise3D(xCur, yCur, zCur, this.seed + 1);
                    double zPos = ((double) zCur) + Noise.valueNoise3D(xCur, yCur, zCur, this.seed + 2);
                    double xDist = xPos - x1;
                    double yDist = yPos - y1;
                    double zDist = zPos - z1;
                    double dist = (xDist * xDist) + (yDist * yDist) + (zDist * zDist);
                    if (dist < minDist) {
                        minDist = dist;
                        xCandidate = xPos;
                        yCandidate = yPos;
                        zCandidate = zPos;
                    }
                }
            }
        }
        if (this.enableDistance) {
            double xDist2 = xCandidate - x1;
            double yDist2 = yCandidate - y1;
            double zDist2 = zCandidate - z1;
            value = Math.sqrt(((xDist2 * xDist2) + (yDist2 * yDist2)) + (zDist2 * zDist2)) / SQRT_3;
        } else {
            value = 0.0d;
        }
        return value + (this.displacement * Noise.valueNoise3D(Utils.floor(xCandidate), Utils.floor(yCandidate), Utils.floor(zCandidate), this.seed));
    }
}
