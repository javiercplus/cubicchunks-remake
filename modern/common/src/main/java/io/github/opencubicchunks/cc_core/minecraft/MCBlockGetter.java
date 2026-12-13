package io.github.opencubicchunks.cc_core.minecraft;

/** Loader-agnostic stand-in for {@code net.minecraft.world.level.BlockGetter}. */
public interface MCBlockGetter extends MCLevelHeightAccessor {
    MCBlockState getBlockState(MCBlockPos blockPos);
}
