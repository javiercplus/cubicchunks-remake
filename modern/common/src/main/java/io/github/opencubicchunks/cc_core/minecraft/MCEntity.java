package io.github.opencubicchunks.cc_core.minecraft;

/** Loader-agnostic stand-in for {@code net.minecraft.world.entity.Entity}. */
public abstract class MCEntity {
    public abstract double getX();

    public abstract double getY();

    public abstract double getZ();
}
