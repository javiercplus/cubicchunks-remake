package io.github.opencubicchunks.cubicchunks.util;

/**
 * Pure 3D spawn/despawn rules for cubic mobs. The spawner only creates mobs in a
 * spherical shell around the player and discards them once they leave a larger
 * sphere, so infinite vertical caves cannot accumulate entities.
 */
public final class CubicSpawnMath {
    /** Inner radius of the natural spawn shell (blocks, Euclidean 3D). */
    public static final int SPAWN_MIN = 24;
    /** Outer radius of the natural spawn shell (blocks, Euclidean 3D). */
    public static final int SPAWN_MAX = 64;
    /** Radius beyond which non-persistent cubic mobs are discarded. */
    public static final int DESPAWN_RADIUS = 80;
    /** Maximum hostile mobs kept alive within {@link #DESPAWN_RADIUS} of one player. */
    public static final int MAX_MOBS_PER_PLAYER = 35;

    private CubicSpawnMath() {
    }

    public static double distanceSq(double dx, double dy, double dz) {
        return dx * dx + dy * dy + dz * dz;
    }

    /** True when a 3D offset lies inside the natural spawn shell {@code [24, 64]}. */
    public static boolean withinSpawnShell(double dx, double dy, double dz) {
        double d = distanceSq(dx, dy, dz);
        return d >= (double) SPAWN_MIN * SPAWN_MIN && d <= (double) SPAWN_MAX * SPAWN_MAX;
    }

    /** True when a 3D offset is far enough away that a cubic mob should be discarded. */
    public static boolean shouldDespawn(double dx, double dy, double dz) {
        return distanceSq(dx, dy, dz) > (double) DESPAWN_RADIUS * DESPAWN_RADIUS;
    }

    /** Whether another mob may spawn for a player that already has {@code count} nearby mobs. */
    public static boolean belowMobCap(int count) {
        return count < MAX_MOBS_PER_PLAYER;
    }
}
