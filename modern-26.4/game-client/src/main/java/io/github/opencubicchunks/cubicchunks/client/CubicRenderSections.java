package io.github.opencubicchunks.cubicchunks.client;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.opencubicchunks.cubicchunks.server.level.CubicRenderMath;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.SectionUpdateTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.SectionPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Parallel render-section store and dirty tracker for section Y outside the
 * vanilla rotating storage range.
 */
public final class CubicRenderSections {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");
    private static final Map<Long, SectionRenderDispatcher.RenderSection> SECTIONS = new ConcurrentHashMap<>();
    private static final Map<Long, SectionUpdateTracker.SectionDirtyState> DIRTY = new ConcurrentHashMap<>();
    private static final Constructor<SectionUpdateTracker.SectionDirtyState> DIRTY_CTOR;
    private static final AtomicInteger NEXT_INDEX = new AtomicInteger();

    static {
        Constructor<SectionUpdateTracker.SectionDirtyState> ctor = null;
        try {
            ctor = SectionUpdateTracker.SectionDirtyState.class
                    .getDeclaredConstructor(boolean.class, boolean.class, long.class);
            ctor.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            LOGGER.error("CubicChunks could not access SectionDirtyState", e);
        }
        DIRTY_CTOR = ctor;
    }

    private CubicRenderSections() {
    }

    public static SectionRenderDispatcher dispatcher() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft == null || minecraft.levelRenderer == null
                ? null : minecraft.levelRenderer.sectionRenderDispatcher();
    }

    public static void invalidateOcclusion() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.levelRenderer != null
                && minecraft.levelRenderer.sectionOcclusionGraph() != null) {
            minecraft.levelRenderer.sectionOcclusionGraph().invalidate();
        }
    }

    public static SectionRenderDispatcher.RenderSection getOrCreate(int sectionX, int sectionY, int sectionZ) {
        long node = SectionPos.asLong(sectionX, sectionY, sectionZ);
        SectionRenderDispatcher.RenderSection existing = SECTIONS.get(node);
        if (existing != null) {
            return existing;
        }
        SectionRenderDispatcher dispatcher = dispatcher();
        if (dispatcher == null) {
            return null;
        }
        int capacity = 600;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.levelRenderer != null && minecraft.levelRenderer.viewArea() != null) {
            capacity = Math.max(1, minecraft.levelRenderer.viewArea().sectionCount());
        }
        int index = Math.floorMod(NEXT_INDEX.getAndIncrement(), capacity);
        SectionRenderDispatcher.RenderSection created = dispatcher.new RenderSection(index, node);
        SectionRenderDispatcher.RenderSection previous = SECTIONS.putIfAbsent(node, created);
        if (previous != null) {
            created.reset();
            return previous;
        }
        return created;
    }

    public static void markDirty(int sectionX, int sectionY, int sectionZ, boolean propagateNeighbors) {
        long node = SectionPos.asLong(sectionX, sectionY, sectionZ);
        getOrCreate(sectionX, sectionY, sectionZ);
        setDirty(node);
        if (propagateNeighbors) {
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft == null ? null : minecraft.level;
            int minSectionY = level == null ? 0 : level.getMinSectionY();
            int maxSectionY = level == null ? 0 : level.getMaxSectionY() + 1;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx != 0 || dy != 0 || dz != 0) {
                            int ny = sectionY + dy;
                            if (level == null || CubicRenderMath.isOutsideVanillaSections(ny, minSectionY, maxSectionY)) {
                                long neighbor = SectionPos.asLong(sectionX + dx, ny, sectionZ + dz);
                                setDirty(neighbor);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void setDirty(long node) {
        SectionUpdateTracker.SectionDirtyState state = DIRTY.get(node);
        if (state == null && DIRTY_CTOR != null) {
            try {
                SectionUpdateTracker.SectionDirtyState created = DIRTY_CTOR.newInstance(true, false, node);
                SectionUpdateTracker.SectionDirtyState previous = DIRTY.putIfAbsent(node, created);
                state = previous != null ? previous : created;
            } catch (ReflectiveOperationException e) {
                LOGGER.error("CubicChunks could not create SectionDirtyState for {}", node, e);
                return;
            }
        }
        if (state != null) {
            state.setSectionNode(node);
            state.setDirty(true);
        }
    }

    public static SectionUpdateTracker.SectionDirtyState getDirtyState(long node) {
        return DIRTY.get(node);
    }

    private static int forcedRebuilds;

    /**
     * Rebuilds the affected out-of-range section(s) immediately (synchronously, on the
     * client thread) and flushes staged vertex/index buffers to the GPU instead of waiting
     * for the next visibility/occlusion pass. This makes a broken/placed block outside
     * {@code [-64, 320)} update its mesh on the same frame even though the section is not
     * part of the vanilla rotating storage.
     */
    public static void forceRebuild(ClientLevel level, int blockX, int blockY, int blockZ) {
        if (level == null) {
            return;
        }
        SectionRenderDispatcher dispatcher = dispatcher();
        if (dispatcher == null) {
            return;
        }
        int minSectionY = level.getMinSectionY();
        int maxSectionY = level.getMaxSectionY() + 1;
        int[][] coords = CubicRenderMath.affectedSectionCoords(blockX, blockY, blockZ);
        RenderRegionCache cache = null;
        boolean compiled = false;
        Minecraft minecraft = Minecraft.getInstance();
        ObjectArrayList<SectionRenderDispatcher.RenderSection> visible =
                (minecraft != null && minecraft.levelRenderer != null)
                        ? minecraft.levelRenderer.visibleSections() : null;
        for (int[] coord : coords) {
            if (!CubicRenderMath.isOutsideVanillaSections(coord[1], minSectionY, maxSectionY)) {
                continue;
            }
            SectionRenderDispatcher.RenderSection section = getOrCreate(coord[0], coord[1], coord[2]);
            if (section == null) {
                continue;
            }
            if (cache == null) {
                // Fresh cache per update so a change is never meshed from a stale copy.
                cache = new RenderRegionCache();
            }
            long node = SectionPos.asLong(coord[0], coord[1], coord[2]);
            try {
                RenderSectionRegion region = cache.createRegion(level, node);
                section.compileSync(region);
                SectionUpdateTracker.SectionDirtyState dirtyState = DIRTY.get(node);
                if (dirtyState != null) {
                    dirtyState.setNotDirty();
                }
                if (visible != null && !visible.contains(section)) {
                    visible.add(section);
                }
                forcedRebuilds++;
                compiled = true;
            } catch (RuntimeException e) {
                LOGGER.debug("CubicChunks could not force-rebuild section {}", node, e);
            }
        }
        if (compiled && RenderSystem.isOnRenderThread()) {
            dispatcher.lock();
            try {
                dispatcher.uploadTerrainBuffersToGpu();
            } finally {
                dispatcher.unlock();
            }
            invalidateOcclusion();
        }
    }

    public static int forcedRebuildCount() {
        return forcedRebuilds;
    }

    public static boolean hasAllNeighbors(long node) {
        return DIRTY.containsKey(node);
    }

    public static SectionRenderDispatcher.RenderSection get(long node) {
        return SECTIONS.get(node);
    }

    public static boolean contains(long node) {
        return SECTIONS.containsKey(node);
    }

    public static void appendVisible(Frustum frustum, List<SectionRenderDispatcher.RenderSection> visible,
                                     SectionPos camera, int horizontalDistance, int verticalDistance) {
        if (SECTIONS.isEmpty() || camera == null || !io.github.opencubicchunks.cubicchunks.util.CubicRuntime.isCubicEnabled()) {
            return;
        }
        for (SectionRenderDispatcher.RenderSection section : SECTIONS.values()) {
            long node = section.getSectionNode();
            if (!CubicRenderMath.withinRenderDistance(camera.x(), camera.y(), camera.z(),
                    SectionPos.x(node), SectionPos.y(node), SectionPos.z(node), horizontalDistance, verticalDistance)) {
                continue;
            }
            if (!visible.contains(section) && frustum.isVisible(section.getBoundingBox())) {
                visible.add(section);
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
        NEXT_INDEX.set(0);
        LOGGER.info("CubicChunks cleared out-of-range render sections");
    }

    public static int size() {
        return SECTIONS.size();
    }

    public static int dirtyCount() {
        return DIRTY.size();
    }

    public static int compiledCount() {
        int compiled = 0;
        for (SectionRenderDispatcher.RenderSection section : SECTIONS.values()) {
            if (section.getSectionMesh() != CompiledSectionMesh.UNCOMPILED) {
                compiled++;
            }
        }
        return compiled;
    }
}
