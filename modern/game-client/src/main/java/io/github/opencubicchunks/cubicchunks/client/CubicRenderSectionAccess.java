package io.github.opencubicchunks.cubicchunks.client;

import net.minecraft.core.SectionPos;

/**
 * Mixin duck interface for {@code SectionRenderDispatcher.RenderSection} so sections
 * beyond vanilla's 20-bit {@code SectionPos.asLong} Y range ({@code [-524288, 524287]})
 * retain full 32-bit section coordinates, render origin, and bounding box.
 */
public interface CubicRenderSectionAccess {
    void cubicchunks$setSectionCoords(int sectionX, int sectionY, int sectionZ);

    boolean cubicchunks$hasFullCoords();

    int cubicchunks$sectionX();

    int cubicchunks$sectionY();

    int cubicchunks$sectionZ();

    SectionPos cubicchunks$sectionPos();
}
