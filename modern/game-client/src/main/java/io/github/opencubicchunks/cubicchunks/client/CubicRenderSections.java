package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.SectionPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Parallel store of {@link SectionRenderDispatcher.RenderSection}s for section Y
 * outside the vanilla rotating storage range.
 *
 * <p>This is the data/lifecycle half of Layer 10b. Wiring these sections into
 * meshing also needs a {@code SectionCopy}/{@code RenderSectionRegion} that reads
 * from {@code CubicClientCubes} and a light adapter, which the vanilla pipeline
 * does not provide for out-of-range Y (see README).</p>
 */
public final class CubicRenderSections {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");
    private static final Long2ObjectOpenHashMap<SectionRenderDispatcher.RenderSection> SECTIONS =
            new Long2ObjectOpenHashMap<>();
    private static final LongOpenHashSet DIRTY = new LongOpenHashSet();
    private static int nextIndex;

    private CubicRenderSections() {
    }

    public static SectionRenderDispatcher.RenderSection getOrCreate(SectionRenderDispatcher dispatcher,
                                                                   int sectionX, int sectionY, int sectionZ) {
        long node = SectionPos.asLong(sectionX, sectionY, sectionZ);
        SectionRenderDispatcher.RenderSection existing = SECTIONS.get(node);
        if (existing != null) {
            return existing;
        }
        SectionRenderDispatcher.RenderSection created =
                dispatcher.new RenderSection(nextIndex++, node);
        SECTIONS.put(node, created);
        return created;
    }

    public static void markDirty(SectionRenderDispatcher dispatcher, int sectionX, int sectionY, int sectionZ,
                                 boolean propagateNeighbors) {
        getOrCreate(dispatcher, sectionX, sectionY, sectionZ);
        DIRTY.add(SectionPos.asLong(sectionX, sectionY, sectionZ));
        if (propagateNeighbors) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        long neighbor = SectionPos.asLong(sectionX + dx, sectionY + dy, sectionZ + dz);
                        if (SECTIONS.containsKey(neighbor)) {
                            DIRTY.add(neighbor);
                        }
                    }
                }
            }
        }
    }

    public static void unloadCube(CloPos cloPos) {
        int baseX = cloPos.getX() * LevelCube.SECTIONS_PER_AXIS;
        int baseY = cloPos.getY() * LevelCube.SECTIONS_PER_AXIS;
        int baseZ = cloPos.getZ() * LevelCube.SECTIONS_PER_AXIS;
        for (int sx = baseX; sx < baseX + LevelCube.SECTIONS_PER_AXIS; sx++) {
            for (int sy = baseY; sy < baseY + LevelCube.SECTIONS_PER_AXIS; sy++) {
                for (int sz = baseZ; sz < baseZ + LevelCube.SECTIONS_PER_AXIS; sz++) {
                    long node = SectionPos.asLong(sx, sy, sz);
                    DIRTY.remove(node);
                    SectionRenderDispatcher.RenderSection section = SECTIONS.remove(node);
                    if (section != null) {
                        section.reset();
                    }
                }
            }
        }
    }

    public static void clearAll() {
        for (SectionRenderDispatcher.RenderSection section : SECTIONS.values()) {
            section.reset();
        }
        SECTIONS.clear();
        DIRTY.clear();
        nextIndex = 0;
        LOGGER.info("CubicChunks cleared out-of-range render sections");
    }

    public static boolean contains(long sectionNode) {
        return SECTIONS.containsKey(sectionNode);
    }

    public static SectionRenderDispatcher.RenderSection get(long sectionNode) {
        return SECTIONS.get(sectionNode);
    }

    public static int size() {
        return SECTIONS.size();
    }

    public static LongSet dirtySections() {
        return DIRTY;
    }
}
