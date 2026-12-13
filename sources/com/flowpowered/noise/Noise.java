package com.flowpowered.noise;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/Noise.class */
public final class Noise {
    private static final int X_NOISE_GEN = 1619;
    private static final int Y_NOISE_GEN = 31337;
    private static final int Z_NOISE_GEN = 6971;
    private static final int SEED_NOISE_GEN = 1013;
    private static final int SHIFT_NOISE_GEN = 8;

    private Noise() {
    }

    public static double gradientCoherentNoise3D(double x, double y, double z, int seed, NoiseQuality quality) {
        double xs;
        double ys;
        double zs;
        int x0 = x > 0.0d ? (int) x : ((int) x) - 1;
        int x1 = x0 + 1;
        int y0 = y > 0.0d ? (int) y : ((int) y) - 1;
        int y1 = y0 + 1;
        int z0 = z > 0.0d ? (int) z : ((int) z) - 1;
        int z1 = z0 + 1;
        if (quality == NoiseQuality.FAST) {
            xs = x - ((double) x0);
            ys = y - ((double) y0);
            zs = z - ((double) z0);
        } else if (quality == NoiseQuality.STANDARD) {
            xs = Utils.sCurve3(x - ((double) x0));
            ys = Utils.sCurve3(y - ((double) y0));
            zs = Utils.sCurve3(z - ((double) z0));
        } else {
            xs = Utils.sCurve5(x - ((double) x0));
            ys = Utils.sCurve5(y - ((double) y0));
            zs = Utils.sCurve5(z - ((double) z0));
        }
        double n0 = gradientNoise3D(x, y, z, x0, y0, z0, seed);
        double n1 = gradientNoise3D(x, y, z, x1, y0, z0, seed);
        double ix0 = Utils.linearInterp(n0, n1, xs);
        double n2 = gradientNoise3D(x, y, z, x0, y1, z0, seed);
        double n3 = gradientNoise3D(x, y, z, x1, y1, z0, seed);
        double ix1 = Utils.linearInterp(n2, n3, xs);
        double iy0 = Utils.linearInterp(ix0, ix1, ys);
        double n4 = gradientNoise3D(x, y, z, x0, y0, z1, seed);
        double n5 = gradientNoise3D(x, y, z, x1, y0, z1, seed);
        double ix2 = Utils.linearInterp(n4, n5, xs);
        double n6 = gradientNoise3D(x, y, z, x0, y1, z1, seed);
        double n7 = gradientNoise3D(x, y, z, x1, y1, z1, seed);
        double ix3 = Utils.linearInterp(n6, n7, xs);
        double iy1 = Utils.linearInterp(ix2, ix3, ys);
        return Utils.linearInterp(iy0, iy1, zs);
    }

    public static double gradientNoise3D(double fx, double fy, double fz, int ix, int iy, int iz, int seed) {
        int vectorIndex = (X_NOISE_GEN * ix) + (Y_NOISE_GEN * iy) + (Z_NOISE_GEN * iz) + (SEED_NOISE_GEN * seed);
        int vectorIndex2 = (vectorIndex ^ (vectorIndex >> 8)) & 255;
        double xvGradient = Utils.RANDOM_VECTORS[vectorIndex2 << 2];
        double yvGradient = Utils.RANDOM_VECTORS[(vectorIndex2 << 2) + 1];
        double zvGradient = Utils.RANDOM_VECTORS[(vectorIndex2 << 2) + 2];
        double xvPoint = fx - ((double) ix);
        double yvPoint = fy - ((double) iy);
        double zvPoint = fz - ((double) iz);
        return (xvGradient * xvPoint) + (yvGradient * yvPoint) + (zvGradient * zvPoint) + 0.5d;
    }

    public static int intValueNoise3D(int x, int y, int z, int seed) {
        int n = ((X_NOISE_GEN * x) + (Y_NOISE_GEN * y) + (Z_NOISE_GEN * z) + (SEED_NOISE_GEN * seed)) & Integer.MAX_VALUE;
        int n2 = (n >> 13) ^ n;
        return ((n2 * ((n2 * n2 * 60493) + 19990303)) + 1376312589) & Integer.MAX_VALUE;
    }

    public static double valueCoherentNoise3D(double x, double y, double z, int seed, NoiseQuality quality) {
        double xs;
        double ys;
        double zs;
        int x0 = x > 0.0d ? (int) x : ((int) x) - 1;
        int x1 = x0 + 1;
        int y0 = y > 0.0d ? (int) y : ((int) y) - 1;
        int y1 = y0 + 1;
        int z0 = z > 0.0d ? (int) z : ((int) z) - 1;
        int z1 = z0 + 1;
        if (quality == NoiseQuality.FAST) {
            xs = x - ((double) x0);
            ys = y - ((double) y0);
            zs = z - ((double) z0);
        } else if (quality == NoiseQuality.STANDARD) {
            xs = Utils.sCurve3(x - ((double) x0));
            ys = Utils.sCurve3(y - ((double) y0));
            zs = Utils.sCurve3(z - ((double) z0));
        } else {
            xs = Utils.sCurve5(x - ((double) x0));
            ys = Utils.sCurve5(y - ((double) y0));
            zs = Utils.sCurve5(z - ((double) z0));
        }
        double n0 = valueNoise3D(x0, y0, z0, seed);
        double n1 = valueNoise3D(x1, y0, z0, seed);
        double ix0 = Utils.linearInterp(n0, n1, xs);
        double n2 = valueNoise3D(x0, y1, z0, seed);
        double n3 = valueNoise3D(x1, y1, z0, seed);
        double ix1 = Utils.linearInterp(n2, n3, xs);
        double iy0 = Utils.linearInterp(ix0, ix1, ys);
        double n4 = valueNoise3D(x0, y0, z1, seed);
        double n5 = valueNoise3D(x1, y0, z1, seed);
        double ix2 = Utils.linearInterp(n4, n5, xs);
        double n6 = valueNoise3D(x0, y1, z1, seed);
        double n7 = valueNoise3D(x1, y1, z1, seed);
        double ix3 = Utils.linearInterp(n6, n7, xs);
        double iy1 = Utils.linearInterp(ix2, ix3, ys);
        return Utils.linearInterp(iy0, iy1, zs);
    }

    public static double valueNoise3D(int x, int y, int z, int seed) {
        return ((double) intValueNoise3D(x, y, z, seed)) / 2.147483647E9d;
    }
}
