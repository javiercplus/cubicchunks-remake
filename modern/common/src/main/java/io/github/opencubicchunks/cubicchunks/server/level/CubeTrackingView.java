package io.github.opencubicchunks.cubicchunks.server.level;

import java.util.function.Consumer;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;

/**
 * 3D analogue of vanilla {@code ChunkTrackingView} (which is 2D over
 * {@code ChunkPos}). A view is a cube of {@link CloPos} centred on the player's
 * current cube, with independent horizontal and vertical radii.
 */
public final class CubeTrackingView {
    public static final CubeTrackingView EMPTY = new CubeTrackingView(0, 0, 0, -1, -1);

    private final int centerX;
    private final int centerY;
    private final int centerZ;
    private final int horizontalDistance;
    private final int verticalDistance;

    private CubeTrackingView(int centerX, int centerY, int centerZ, int horizontalDistance, int verticalDistance) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.centerZ = centerZ;
        this.horizontalDistance = horizontalDistance;
        this.verticalDistance = verticalDistance;
    }

    public static CubeTrackingView of(CloPos center, int viewDistance) {
        return of(center.getX(), center.isCube() ? center.getY() : 0, center.getZ(), viewDistance, viewDistance);
    }

    public static CubeTrackingView of(int centerX, int centerY, int centerZ, int horizontalDistance) {
        return of(centerX, centerY, centerZ, horizontalDistance, horizontalDistance);
    }

    public static CubeTrackingView of(int centerX, int centerY, int centerZ, int horizontalDistance, int verticalDistance) {
        if (horizontalDistance < 0 || verticalDistance < 0) {
            return EMPTY;
        }
        return new CubeTrackingView(centerX, centerY, centerZ, horizontalDistance, verticalDistance);
    }

    public int centerX() {
        return this.centerX;
    }

    public int centerY() {
        return this.centerY;
    }

    public int centerZ() {
        return this.centerZ;
    }

    public int horizontalDistance() {
        return this.horizontalDistance;
    }

    public int verticalDistance() {
        return this.verticalDistance;
    }

    public CloPos center() {
        return CloPos.cube(this.centerX, this.centerY, this.centerZ);
    }

    public boolean isEmpty() {
        return this.horizontalDistance < 0 || this.verticalDistance < 0;
    }

    public boolean contains(int x, int y, int z) {
        return !this.isEmpty()
                && Math.abs(x - this.centerX) <= this.horizontalDistance
                && Math.abs(y - this.centerY) <= this.verticalDistance
                && Math.abs(z - this.centerZ) <= this.horizontalDistance;
    }

    public boolean contains(CloPos pos) {
        return pos.isCube() && this.contains(pos.getX(), pos.getY(), pos.getZ());
    }

    public void forEach(Consumer<CloPos> action) {
        if (this.isEmpty()) {
            return;
        }
        for (int x = this.centerX - this.horizontalDistance; x <= this.centerX + this.horizontalDistance; x++) {
            for (int y = this.centerY - this.verticalDistance; y <= this.centerY + this.verticalDistance; y++) {
                for (int z = this.centerZ - this.horizontalDistance; z <= this.centerZ + this.horizontalDistance; z++) {
                    action.accept(CloPos.cube(x, y, z));
                }
            }
        }
    }

    public int volume() {
        if (this.isEmpty()) {
            return 0;
        }
        int side = 2 * this.horizontalDistance + 1;
        int height = 2 * this.verticalDistance + 1;
        return side * side * height;
    }

    /**
     * Emits only the cubes that enter ({@code added}) and leave ({@code removed})
     * when moving from {@code oldView} to {@code newView}. Iterating the smaller
     * of the two volumes plus the overlap avoids emitting unchanged cubes.
     */
    public static void difference(CubeTrackingView oldView, CubeTrackingView newView,
                                  Consumer<CloPos> added, Consumer<CloPos> removed) {
        if (oldView == null) {
            oldView = EMPTY;
        }
        if (newView == null) {
            newView = EMPTY;
        }
        CubeTrackingView a = oldView;
        CubeTrackingView b = newView;
        a.forEach(pos -> {
            if (!b.contains(pos)) {
                removed.accept(pos);
            }
        });
        b.forEach(pos -> {
            if (!a.contains(pos)) {
                added.accept(pos);
            }
        });
    }
}
