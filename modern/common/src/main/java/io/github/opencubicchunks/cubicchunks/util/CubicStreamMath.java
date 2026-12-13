package io.github.opencubicchunks.cubicchunks.util;

/**
 * Pure ordering score for streaming/generation queues. Lower is higher priority: cubes
 * that are closer to the player and roughly in front of their view are streamed first,
 * so the world fills in from the player outward instead of in a rigid rectangular burst.
 */
public final class CubicStreamMath {
    private CubicStreamMath() {
    }

    /**
     * @param dx,dy,dz offset from the player to the cube centre (world blocks)
     * @param lookX,lookY,lookZ the player's normalized look vector
     * @return priority score (lower = more urgent)
     */
    public static double score(double dx, double dy, double dz,
                               double lookX, double lookY, double lookZ) {
        double distSq = dx * dx + dy * dy + dz * dz;
        double len = Math.sqrt(distSq);
        if (len < 1.0E-6D) {
            return -1.0E9D; // the cube the player is standing in comes first
        }
        double dot = (dx * lookX + dy * lookY + dz * lookZ) / len;
        return distSq * (1.5D - 0.5D * dot);
    }
}
