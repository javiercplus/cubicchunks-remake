package io.github.opencubicchunks.cubicchunks.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;

/**
 * Mixin duck interface for {@code RenderRegionCache} to build a {@link RenderSectionRegion}
 * from full 32-bit section coordinates without 20-bit {@code SectionPos.asLong} truncation.
 */
public interface CubicRenderRegionCacheAccess {
    RenderSectionRegion cubicchunks$createRegion(ClientLevel level, int sectionX, int sectionY, int sectionZ);
}
