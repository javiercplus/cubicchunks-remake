package io.github.opencubicchunks.cc_core.minecraft;

/** Loader-agnostic stand-in for {@code net.minecraft.world.level.LevelHeightAccessor}. */
public interface MCLevelHeightAccessor {
    int getMinBuildHeight();

    int getMaxBuildHeight();

    default int getMinY() {
        return getMinBuildHeight();
    }

    default int getMaxY() {
        return getMaxBuildHeight();
    }
}
