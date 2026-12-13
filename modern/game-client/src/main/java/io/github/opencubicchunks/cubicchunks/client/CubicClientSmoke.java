package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Headless-ish client logger used by the runClient <-> runServer integration test. */
public final class CubicClientSmoke {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");
    private static int ticks;
    private static boolean reported;

    private CubicClientSmoke() {
    }

    public static void onClientTick() {
        if (System.getenv("CUBICCHUNKS_SMOKE_TEST") == null || reported) {
            return;
        }
        ticks++;
        int reportTicks = 350;
        String configured = System.getenv("CUBICCHUNKS_CLIENT_REPORT_TICKS");
        if (configured != null) {
            try {
                reportTicks = Integer.parseInt(configured);
            } catch (NumberFormatException ignored) {
                reportTicks = 350;
            }
        }
        if (ticks < reportTicks) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        reported = true;
        int shift = io.github.opencubicchunks.cc_core.api.CubicConstants.SIZE_BITS;
        CloPos highCube = CloPos.cube(0, 500 >> shift, 0);
        CloPos lowCube = CloPos.cube(0, (-200) >> shift, 0);
        LOGGER.info("CUBICCHUNKS_CLIENT cubes={} highCubePresent={} lowCubePresent={} dirtyRequests={} renderSections={} dirtySections={} compiledSections={}",
                CubicClientCubes.size(), CubicClientCubes.get(highCube.asLong()) != null,
                CubicClientCubes.get(lowCube.asLong()) != null, CubicClientHooks.dirtyRequests(),
                CubicRenderSections.size(), CubicRenderSections.dirtyCount(), CubicRenderSections.compiledCount());
        LOGGER.info("CUBICCHUNKS_CLIENT getBlockState(0,500,0)={} getBlockState(0,-200,0)={}",
                level.getBlockState(new BlockPos(0, 500, 0)), level.getBlockState(new BlockPos(0, -200, 0)));
        Minecraft.getInstance().stop();
    }
}
