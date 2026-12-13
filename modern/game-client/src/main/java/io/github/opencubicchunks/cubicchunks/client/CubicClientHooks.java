package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Installs the client render-refresh listener for streamed cubes. */
public final class CubicClientHooks implements CubicClientCubes.Listener {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");
    private static final CubicClientHooks INSTANCE = new CubicClientHooks();
    private static int dirtyRequests;

    private CubicClientHooks() {
    }

    public static void install() {
        CubicClientCubes.setListener(INSTANCE);
        LOGGER.info("CubicChunks client hooks installed");
    }

    public static int dirtyRequests() {
        return dirtyRequests;
    }

    @Override
    public void cubeReceived(LevelCube cube) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        CloPos pos = cube.getCloPos();
        int sectionX = pos.getX() * LevelCube.SECTIONS_PER_AXIS;
        int sectionY = pos.getY() * LevelCube.SECTIONS_PER_AXIS;
        int sectionZ = pos.getZ() * LevelCube.SECTIONS_PER_AXIS;
        for (int sx = sectionX; sx < sectionX + LevelCube.SECTIONS_PER_AXIS; sx++) {
            for (int sy = sectionY; sy < sectionY + LevelCube.SECTIONS_PER_AXIS; sy++) {
                for (int sz = sectionZ; sz < sectionZ + LevelCube.SECTIONS_PER_AXIS; sz++) {
                    markDirty(level, sx, sy, sz);
                }
            }
        }
        LOGGER.info("CubicChunks client received cube {} (sections y={})", pos, sectionY);
    }

    @Override
    public void cubeDropped(long cloPos) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        CloPos pos = CloPos.fromLong(cloPos);
        int sectionY = pos.getY() * LevelCube.SECTIONS_PER_AXIS;
        LOGGER.info("CubicChunks client dropped cube {} (sections y={})", pos, sectionY);
    }

    @Override
    public void blockUpdated(int x, int y, int z) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        markDirty(level, SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(y),
                SectionPos.blockToSectionCoord(z));
    }

    private static void markDirty(ClientLevel level, int sx, int sy, int sz) {
        dirtyRequests++;
        // Out-of-range sections are not present in the vanilla RotatingSectionStorage
        // (getValue returns null), so this is a safe no-op rather than a crash.
        try {
            level.setSectionDirtyWithNeighbors(sx, sy, sz);
        } catch (RuntimeException e) {
            LOGGER.debug("Skipping dirty section {}, {}, {}", sx, sy, sz, e);
        }
    }
}
