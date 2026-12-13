package io.github.opencubicchunks.cubicchunks.world.level.cube;

/** Cube generation status aligned with Minecraft 26.3 {@code ChunkStatus}. */
public enum CubeStatus {
    EMPTY,
    STRUCTURE_STARTS,
    STRUCTURE_REFERENCES,
    BIOMES,
    TERRAIN,
    FEATURES,
    INITIALIZE_LIGHT,
    LIGHT,
    SPAWN,
    FULL;

    public boolean isOrAfter(CubeStatus other) {
        return this.ordinal() >= other.ordinal();
    }
}
