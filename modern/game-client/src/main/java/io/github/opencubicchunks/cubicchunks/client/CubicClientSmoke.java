package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client-side smoke: logs meshing state and saves final screenshots at Y=500 / Y=-200. */
public final class CubicClientSmoke {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");
    private static int ticks;
    private static int highArmTick = -1;
    private static int lowArmTick = -1;
    private static int stopTick = -1;
    private static boolean highCaptured;
    private static boolean lowCaptured;
    private static boolean reported;
    private static final boolean VOID_TEST = System.getenv("CUBICCHUNKS_VOID_TEST") != null;
    private static boolean voidSeen;

    private CubicClientSmoke() {
    }

    public static void onClientTick() {
        if (System.getenv("CUBICCHUNKS_SMOKE_TEST") == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (VOID_TEST) {
            // Focused void test: log once deep + alive, then stop when the server halts.
            if (minecraft.level == null) {
                minecraft.stop();
                return;
            }
            LocalPlayer player = minecraft.player;
            if (player != null && !voidSeen && player.getY() < -150.0D) {
                voidSeen = true;
                LOGGER.info("CUBICCHUNKS_CLIENT_VOID y={} alive={} health={}",
                        player.getY(), player.isAlive(), player.getHealth());
            }
            return;
        }
        if (reported) {
            return;
        }
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null) {
            return;
        }
        ticks++;

        CloPos highCube = CloPos.cube(0, 500 >> CubicConstants.SIZE_BITS, 0);
        CloPos lowCube = CloPos.cube(0, (-200) >> CubicConstants.SIZE_BITS, 0);
        boolean highPresent = CubicClientCubes.get(highCube.asLong()) != null;
        boolean lowPresent = CubicClientCubes.get(lowCube.asLong()) != null;
        int compiled = CubicRenderSections.compiledCount();

        if (!highCaptured) {
            if (highArmTick < 0 && highPresent && compiled > 0 && player.getY() > 400.0D) {
                player.setXRot(45.0F);
                highArmTick = ticks;
            } else if (highArmTick >= 0 && ticks >= highArmTick + 2) {
                LOGGER.info("CUBICCHUNKS_CLIENT_HIGH y={} block={} highCubePresent={} compiledSections={}",
                        player.getY(), level.getBlockState(new BlockPos(0, 500, 0)), highPresent, compiled);
                grab(minecraft, "cubicchunks-y500.png");
                highCaptured = true;
            }
        }

        if (!lowCaptured) {
            if (lowArmTick < 0 && lowPresent && compiled > 0 && player.getY() < -100.0D) {
                player.setXRot(45.0F);
                lowArmTick = ticks;
            } else if (lowArmTick >= 0 && ticks >= lowArmTick + 2) {
                LOGGER.info("CUBICCHUNKS_CLIENT_LOW y={} block={} lowCubePresent={} compiledSections={}",
                        player.getY(), level.getBlockState(new BlockPos(0, -200, 0)), lowPresent, compiled);
                grab(minecraft, "cubicchunks-ym200.png");
                lowCaptured = true;
            }
        }

        if (highCaptured && lowCaptured && stopTick < 0) {
            stopTick = ticks + 20;
        }
        int fallback = 12000;
        if ((stopTick >= 0 && ticks >= stopTick) || ticks >= fallback) {
            report(level, highCube, lowCube);
            reported = true;
            minecraft.stop();
        }
    }

    private static void grab(Minecraft minecraft, String name) {
        Screenshot.grab(minecraft.gameDirectory, name, minecraft.gameRenderer.mainRenderTarget(), 1,
                message -> LOGGER.info("CUBICCHUNKS_CLIENT screenshot {}: {}", name, message.getString()));
    }

    private static void report(ClientLevel level, CloPos highCube, CloPos lowCube) {
        LOGGER.info("CUBICCHUNKS_CLIENT cubes={} highCubePresent={} lowCubePresent={} dirtyRequests={} renderSections={} dirtySections={} compiledSections={} highCaptured={} lowCaptured={}",
                CubicClientCubes.size(), CubicClientCubes.get(highCube.asLong()) != null,
                CubicClientCubes.get(lowCube.asLong()) != null, CubicClientHooks.dirtyRequests(),
                CubicRenderSections.size(), CubicRenderSections.dirtyCount(), CubicRenderSections.compiledCount(),
                highCaptured, lowCaptured);
        LOGGER.info("CUBICCHUNKS_CLIENT getBlockState(0,500,0)={} getBlockState(0,-200,0)={}",
                level.getBlockState(new BlockPos(0, 500, 0)), level.getBlockState(new BlockPos(0, -200, 0)));
    }
}
