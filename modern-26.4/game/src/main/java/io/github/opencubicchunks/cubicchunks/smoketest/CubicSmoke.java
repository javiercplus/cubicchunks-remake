package io.github.opencubicchunks.cubicchunks.smoketest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.github.opencubicchunks.cubicchunks.network.CubeBlockUpdatePayload;
import io.github.opencubicchunks.cubicchunks.network.CubePayload;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicChunkMapHolder;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared headless smoke test for Forge and Fabric. On the first run it writes
 * blocks far outside the vanilla build range through {@code ServerLevel.setBlock}
 * (which the cubic bridge routes into {@code CubeMap}), saves the world and drops
 * a marker. On the next run it reads the same coordinates back and reports
 * PASS/FAIL before halting.
 */
public final class CubicSmoke {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks");
    private static final int TICK_ACTION = 5;
    private static final int TICK_HALT = 10;
    private static final boolean CLIENT_SMOKE = System.getenv("CUBICCHUNKS_CLIENT_SMOKE") != null;
    private static final boolean VOID_TEST = System.getenv("CUBICCHUNKS_VOID_TEST") != null;
    private static final BlockPos HIGH_POS = new BlockPos(0, 500, 0);
    private static final BlockPos LOW_POS = new BlockPos(0, -200, 0);
    private static final BlockState HIGH_STATE = Blocks.GOLD_BLOCK.defaultBlockState();
    private static final BlockState LOW_STATE = Blocks.DIAMOND_BLOCK.defaultBlockState();

    private static MinecraftServer server;
    private static int ticks;
    private static boolean done;

    private CubicSmoke() {
    }

    public static void onServerStarted(MinecraftServer started) {
        server = started;
        LOGGER.info("CUBICCHUNKS_SMOKE server started; cubic={}; level={}",
                CubicRuntime.isCubicEnabled(), started.getWorldData().getLevelName());
        ServerLevel overworld = started.overworld();
        LOGGER.info("CUBICCHUNKS_BOUNDS cubic={} inWorld(500)={} inWorld(-200)={} cubicOutside(500)={} cubicOutside(-200)={}",
                CubicRuntime.isCubicEnabled(),
                overworld.isInWorldBounds(new BlockPos(0, 500, 0)),
                overworld.isInWorldBounds(new BlockPos(0, -200, 0)),
                CubicRuntime.isOutsideBuildHeight(500, overworld.getMinY(), overworld.getMaxY()),
                CubicRuntime.isOutsideBuildHeight(-200, overworld.getMinY(), overworld.getMaxY()));
        overworld.getChunk(0, 0);
        LOGGER.info("CUBICCHUNKS_BEDROCK y-64={} y-62={} y-60={}",
                overworld.getBlockState(new BlockPos(0, -64, 0)),
                overworld.getBlockState(new BlockPos(0, -62, 0)),
                overworld.getBlockState(new BlockPos(0, -60, 0)));
        try {
            Class.forName("net.minecraft.server.level.ServerPlayer");
            LOGGER.info("CUBICCHUNKS_SMOKE ServerPlayer loaded (cube tracking mixin applied)");
        } catch (Throwable t) {
            LOGGER.error("CUBICCHUNKS_SMOKE ServerPlayer mixin failed to apply", t);
        }
        try {
            Class.forName("net.minecraft.world.level.BlockCollisions");
            LOGGER.info("CUBICCHUNKS_SMOKE BlockCollisions loaded (cube collision mixin applied)");
        } catch (Throwable t) {
            LOGGER.error("CUBICCHUNKS_SMOKE BlockCollisions mixin failed to apply", t);
        }
    }

    public static void onTick(MinecraftServer ticking) {
        if (done) {
            return;
        }
        server = ticking;
        ticks++;
        if (CLIENT_SMOKE) {
            clientSmokeTick(ticking);
            return;
        }
        if (ticks == TICK_ACTION) {
            run(ticking);
        } else if (ticks >= TICK_HALT) {
            done = true;
            LOGGER.info("CUBICCHUNKS_SMOKE stopping after {} ticks", ticks);
            ticking.halt(false);
        }
    }

    private static int joinedAt = -1;

    private static void clientSmokeTick(MinecraftServer running) {
        ServerLevel level = running.overworld();
        if (joinedAt < 0) {
            if (!level.players().isEmpty()) {
                joinedAt = ticks;
                LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE player joined at tick {}", ticks);
            } else if (ticks > 12000) {
                LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE no player joined within timeout");
                done = true;
                running.halt(false);
            }
            return;
        }
        int elapsed = ticks - joinedAt;
        if (VOID_TEST) {
            // Focused void test: creative, teleport to 60,-200,60 (below the old -128 void
            // threshold), wait, then report alive/health. Must not die of fellOutOfWorld.
            if (elapsed == 40) {
                for (var player : level.players()) {
                    player.setGameMode(GameType.CREATIVE);
                    player.teleportTo(60.5D, -200.0D, 60.5D);
                    LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE teleported {} to (60,-200,60) creative",
                            player.getName().getString());
                }
            } else if (elapsed == 160) {
                logVoid("void -200 @60,60", level);
                done = true;
                running.halt(false);
            }
            return;
        }
        if (elapsed == 40) {
            for (var player : level.players()) {
                player.teleportTo(0.5D, 502.0D, 0.5D);
                LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE teleported {} to (0,502,0)", player.getName().getString());
            }
        } else if (elapsed == 1600) {
            for (var player : level.players()) {
                player.teleportTo(0.5D, -198.0D, 0.5D);
                LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE teleported {} to (0,-198,0)", player.getName().getString());
            }
        } else if (elapsed == 1800) {
            for (var player : level.players()) {
                player.setGameMode(GameType.CREATIVE);
                player.teleportTo(0.5D, -300.0D, 0.5D);
                LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE teleported {} to (0,-300,0) creative",
                        player.getName().getString());
            }
        } else if (elapsed == 2400) {
            logVoid("deep -300", level);
        } else if (elapsed == 2600) {
            for (var player : level.players()) {
                player.teleportTo(0.5D, -550.0D, 0.5D);
                LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE teleported {} to (0,-550,0)",
                        player.getName().getString());
            }
        } else if (elapsed == 3200) {
            logVoid("deep -550", level);
        } else if (elapsed == 6000) {
            LOGGER.info("CUBICCHUNKS_CLIENT_SMOKE server stopping; cubes high={} low={}",
                    level.getBlockState(HIGH_POS), level.getBlockState(LOW_POS));
            done = true;
            running.halt(false);
        }
    }

    private static void logVoid(String label, ServerLevel level) {
        for (var player : level.players()) {
            LOGGER.info("CUBICCHUNKS_VOID {} y={} alive={} health={} mode={}",
                    label, player.getY(), player.isAlive(), player.getHealth(), player.gameMode());
        }
    }

    private static void run(MinecraftServer running) {
        ServerLevel level = running.overworld();
        Path marker = running.getWorldPath(LevelResource.ROOT).resolve("cubicchunks-smoke.marker");
        try {
            logTerrain(level);
            logTracking(level);
            logNetworking(level);
            if (Files.exists(marker)) {
                BlockState high = level.getBlockState(HIGH_POS);
                BlockState low = level.getBlockState(LOW_POS);
                boolean pass = high == HIGH_STATE && low == LOW_STATE;
                LOGGER.info("CUBICCHUNKS_SMOKE verify high(0,500,0)={} low(0,-200,0)={} -> {}",
                        high, low, pass ? "PASS" : "FAIL");
                Files.delete(marker);
            } else {
                level.setBlock(HIGH_POS, HIGH_STATE, 3);
                level.setBlock(LOW_POS, LOW_STATE, 3);
                LOGGER.info("CUBICCHUNKS_SMOKE placed high(0,500,0)={} low(0,-200,0)={}",
                        level.getBlockState(HIGH_POS), level.getBlockState(LOW_POS));
                running.saveAllChunks(true, true, false);
                Files.writeString(marker, "1");
                LOGGER.info("CUBICCHUNKS_SMOKE saved world; rerun runServer to verify persistence");
            }
        } catch (IOException e) {
            LOGGER.error("CUBICCHUNKS_SMOKE failed", e);
        }
    }

    private static void logClip(ServerLevel level) {
        // Raycast (BlockGetter.clip -> Level.getBlockState -> CubeMap) at an out-of-range Y.
        BlockPos high = new BlockPos(1, 600, 1);
        BlockPos deep = new BlockPos(1, -1149, 1);
        level.setBlock(high, Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(deep, Blocks.STONE.defaultBlockState(), 3);
        // Carve a short air corridor so the deep ray has to travel ~3.5 blocks.
        for (int z = 2; z <= 5; z++) {
            level.setBlock(new BlockPos(1, -1149, z), Blocks.AIR.defaultBlockState(), 3);
        }
        ClipContext highCtx = new ClipContext(new Vec3(1.5D, 600.5D, 5.5D), new Vec3(1.5D, 600.5D, -2.5D),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty());
        ClipContext deepCtx = new ClipContext(new Vec3(1.5D, -1148.5D, 5.5D), new Vec3(1.5D, -1148.5D, -2.5D),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty());
        BlockHitResult highHit = level.clip(highCtx);
        BlockHitResult deepHit = level.clip(deepCtx);
        LOGGER.info("CUBICCHUNKS_CLIP y600 type={} pos={} dist={} | y-1149 type={} pos={} dist={}",
                highHit.getType(), highHit.getBlockPos(),
                highHit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? -1 : highHit.getLocation().distanceTo(highCtx.getFrom()),
                deepHit.getType(), deepHit.getBlockPos(),
                deepHit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? -1 : deepHit.getLocation().distanceTo(deepCtx.getFrom()));
        level.setBlock(high, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(deep, Blocks.AIR.defaultBlockState(), 3);
    }

    private static void logTerrain(ServerLevel level) {
        CubeMap map = ((CubicChunkMapHolder) ((ServerChunkCache) level.getChunkSource()).chunkMap)
                .cubicchunks$getCubeMap();
        BlockState highAir = map.getBlockState(new BlockPos(0, 500, 0));
        BlockState surf90 = map.getBlockState(new BlockPos(0, 90, 0));
        BlockState surf70 = map.getBlockState(new BlockPos(0, 70, 0));
        BlockState surf63 = map.getBlockState(new BlockPos(0, 63, 0));
        BlockState surf60 = map.getBlockState(new BlockPos(0, 60, 0));
        BlockState mid40 = map.getBlockState(new BlockPos(0, 40, 0));
        BlockState mid0 = map.getBlockState(new BlockPos(0, 0, 0));
        BlockState deep64 = map.getBlockState(new BlockPos(0, -64, 0));
        BlockState deep128 = map.getBlockState(new BlockPos(0, -128, 0));
        BlockState deep200 = map.getBlockState(new BlockPos(0, -200, 0));
        LOGGER.info("CUBICCHUNKS_SMOKE terrain column @(0,y,0) y500={} y90={} y70={} y63={} y60={} y40={} y0={} y-64={} y-128={} y-200={}",
                highAir, surf90, surf70, surf63, surf60, mid40, mid0, deep64, deep128, deep200);
        LOGGER.info("CUBICCHUNKS_SMOKE biome @(0,60,0)={} @(0,-128,0)={}",
                map.getBiome(new BlockPos(0, 60, 0)), map.getBiome(new BlockPos(0, -128, 0)));
        // Level-level overrides (MixinLevel) used by the entity renderer and spawn checks.
        int skyHigh = level.getBrightness(LightLayer.SKY, new BlockPos(0, 500, 0));
        int skyLow = level.getBrightness(LightLayer.SKY, new BlockPos(0, -128, 0));
        int blockHigh = level.getBrightness(LightLayer.BLOCK, new BlockPos(0, 500, 0));
        LOGGER.info("CUBICCHUNKS_LIGHT sky(0,500,0)={} sky(0,-128,0)={} block(0,500,0)={} levelBiome(0,-128,0)={}",
                skyHigh, skyLow, blockHigh, level.getBiome(new BlockPos(0, -128, 0)));
        // End-to-end emitter check: Level.setBlock -> CubeMap -> CubicLight -> Level.getBrightness.
        BlockPos torchPos = new BlockPos(0, 501, 0);
        BlockState torchBefore = level.getBlockState(torchPos);
        level.setBlock(torchPos, Blocks.TORCH.defaultBlockState(), 3);
        int torchNeighbor = level.getBrightness(LightLayer.BLOCK, new BlockPos(1, 501, 0));
        level.setBlock(torchPos, torchBefore, 3);
        LOGGER.info("CUBICCHUNKS_LIGHT torch@(0,501,0) neighborBlockLight(1,501,0)={}", torchNeighbor);
        logClip(level);
        BlockState last = null;
        int changes = 0;
        for (int y = 120; y >= -64 && changes < 10; y--) {
            BlockState state = map.getBlockState(new BlockPos(0, y, 0));
            if (last == null || state.getBlock() != last.getBlock()) {
                LOGGER.info("CUBICCHUNKS_SMOKE layer y={} {}", y, state);
                changes++;
            }
            last = state;
        }
    }

    private static void logTracking(ServerLevel level) {
        CubeMap map = ((CubicChunkMapHolder) ((ServerChunkCache) level.getChunkSource()).chunkMap)
                .cubicchunks$getCubeMap();
        CloPos start = map.cloPosForBlock(new BlockPos(0, 80, 0));
        CloPos step = map.cloPosForBlock(new BlockPos(0, 96, 0));
        CloPos high = map.cloPosForBlock(new BlockPos(0, 600, 0));
        CloPos deep = map.cloPosForBlock(new BlockPos(0, -300, 0));
        int[] stepDelta = map.simulateTracking(start, step);
        int[] highDelta = map.simulateTracking(step, high);
        int[] deepDelta = map.simulateTracking(high, deep);
        LOGGER.info("CUBICCHUNKS_SMOKE tracking centers startY={} stepY={} highY={} deepY={}",
                start.getY(), step.getY(), high.getY(), deep.getY());
        LOGGER.info("CUBICCHUNKS_SMOKE tracking step(+32) added={} removed={} far(600) added={} removed={} far(-300) added={} removed={}",
                stepDelta[0], stepDelta[1], highDelta[0], highDelta[1], deepDelta[0], deepDelta[1]);
        LOGGER.info("CUBICCHUNKS_SMOKE tracking totals sent={} dropped={} observersAtStart={} y600={} y-300={}",
                map.trackedCubesSent(), map.trackedCubesDropped(), map.getPlayers(start).size(),
                map.getBlockState(new BlockPos(0, 600, 0)), map.getBlockState(new BlockPos(0, -300, 0)));
    }

    private static void logNetworking(ServerLevel level) {
        CubeMap map = ((CubicChunkMapHolder) ((ServerChunkCache) level.getChunkSource()).chunkMap)
                .cubicchunks$getCubeMap();
        LevelCube cube = map.getOrCreateCubeForBlock(new BlockPos(0, 70, 0));
        CubePayload payload = CubePayload.of(cube);
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
        CubePayload.STREAM_CODEC.encode(buffer, payload);
        int bytes = buffer.readableBytes();
        CubePayload decoded = CubePayload.STREAM_CODEC.decode(buffer);
        CubicClientCubes.accept(decoded);
        LevelCube decodedCube = decoded.cube();
        BlockPos probe = new BlockPos(0, 70, 0);
        BlockState before = decodedCube.getBlockState(0, 70 & 31, 0);

        CubeBlockUpdatePayload delta = new CubeBlockUpdatePayload(probe, Blocks.GOLD_BLOCK.defaultBlockState());
        RegistryFriendlyByteBuf deltaBuffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
        CubeBlockUpdatePayload.STREAM_CODEC.encode(deltaBuffer, delta);
        int deltaBytes = deltaBuffer.readableBytes();
        CubeBlockUpdatePayload deltaDecoded = CubeBlockUpdatePayload.STREAM_CODEC.decode(deltaBuffer);
        CubicClientCubes.applyBlockUpdate(deltaDecoded);
        BlockState after = CubicClientCubes.get(decodedCube.getCloPos().asLong()).getBlockState(0, 70 & 31, 0);
        LOGGER.info("CUBICCHUNKS_SMOKE network cube bytes={} pos={} status={} biome={} clientCubes={} delta bytes={} {}->{}",
                bytes, CloPos.fromLong(decodedCube.getCloPos().asLong()), decodedCube.getStatus(),
                decodedCube.getNoiseBiome(0, 0, 0), CubicClientCubes.size(), deltaBytes, before, after);
    }
}
