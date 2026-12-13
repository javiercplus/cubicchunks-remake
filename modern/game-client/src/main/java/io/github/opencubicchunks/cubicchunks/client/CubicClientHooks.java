package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.server.level.CubicRenderMath;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.SectionPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Installs the client render-refresh listener for streamed cubes. */
public final class CubicClientHooks implements CubicClientCubes.Listener {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");
    private static final CubicClientHooks INSTANCE = new CubicClientHooks();
    private static int dirtyRequests;
    private static ClientLevel lastLevel;

    private CubicClientHooks() {
    }

    public static void install() {
        CubicClientCubes.setListener(INSTANCE);
        LOGGER.info("CubicChunks client hooks installed");
    }

    public static int dirtyRequests() {
        return dirtyRequests;
    }

    private static ClientLevel currentLevel() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != lastLevel) {
            CubicRenderSections.clearAll();
            lastLevel = level;
        }
        return level;
    }

    private static SectionRenderDispatcher dispatcher() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.levelRenderer == null ? null : minecraft.levelRenderer.sectionRenderDispatcher();
    }

    @Override
    public void cubeReceived(LevelCube cube) {
        ClientLevel level = currentLevel();
        if (level == null) {
            return;
        }
        CloPos pos = cube.getCloPos();
        int sectionX = pos.getX() * LevelCube.SECTIONS_PER_AXIS;
        int sectionY = pos.getY() * LevelCube.SECTIONS_PER_AXIS;
        int sectionZ = pos.getZ() * LevelCube.SECTIONS_PER_AXIS;
        SectionRenderDispatcher dispatcher = dispatcher();
        boolean outOfRange = CubicRenderMath.isOutsideVanillaSections(sectionY,
                level.getMinSectionY(), level.getMaxSectionY() + 1);
        for (int sx = sectionX; sx < sectionX + LevelCube.SECTIONS_PER_AXIS; sx++) {
            for (int sy = sectionY; sy < sectionY + LevelCube.SECTIONS_PER_AXIS; sy++) {
                for (int sz = sectionZ; sz < sectionZ + LevelCube.SECTIONS_PER_AXIS; sz++) {
                    markDirty(level, sx, sy, sz);
                    if (dispatcher != null && CubicRenderMath.isOutsideVanillaSections(sy,
                            level.getMinSectionY(), level.getMaxSectionY() + 1)) {
                        CubicRenderSections.markDirty(dispatcher, sx, sy, sz, false);
                    }
                }
            }
        }
        LOGGER.info("CubicChunks client received cube {} (sections y={}, outOfRange={})",
                pos, sectionY, outOfRange);
    }

    @Override
    public void cubeDropped(long cloPos) {
        ClientLevel level = currentLevel();
        CloPos pos = CloPos.fromLong(cloPos);
        CubicRenderSections.unloadCube(pos);
        if (level == null) {
            return;
        }
        LOGGER.info("CubicChunks client dropped cube {} (sections y={})",
                pos, pos.getY() * LevelCube.SECTIONS_PER_AXIS);
    }

    @Override
    public void blockUpdated(int x, int y, int z) {
        ClientLevel level = currentLevel();
        if (level == null) {
            return;
        }
        int sx = SectionPos.blockToSectionCoord(x);
        int sy = SectionPos.blockToSectionCoord(y);
        int sz = SectionPos.blockToSectionCoord(z);
        markDirty(level, sx, sy, sz);
        SectionRenderDispatcher dispatcher = dispatcher();
        if (dispatcher != null && CubicRenderMath.isOutsideVanillaSections(sy,
                level.getMinSectionY(), level.getMaxSectionY() + 1)) {
            boolean edge = CubicRenderMath.touchesSectionEdge(CubicRenderMath.localOf(x),
                    CubicRenderMath.localOf(y), CubicRenderMath.localOf(z));
            CubicRenderSections.markDirty(dispatcher, sx, sy, sz, edge);
        }
    }

    private static void markDirty(ClientLevel level, int sx, int sy, int sz) {
        dirtyRequests++;
        // Out-of-range sections are not in the vanilla RotatingSectionStorage
        // (getValue returns null); keep this a safe no-op rather than a crash.
        try {
            level.setSectionDirtyWithNeighbors(sx, sy, sz);
        } catch (RuntimeException e) {
            LOGGER.debug("Skipping dirty section {}, {}, {}", sx, sy, sz, e);
        }
    }
}
