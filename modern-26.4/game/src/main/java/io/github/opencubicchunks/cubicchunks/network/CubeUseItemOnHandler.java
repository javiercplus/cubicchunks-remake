package io.github.opencubicchunks.cubicchunks.network;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicChunkMapHolder;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Server-side handler for {@link CubeUseItemOnPayload}, mirroring
 * {@link ServerGamePacketListenerImpl#handleUseItemOn} without 12-bit {@link BlockPos} Y truncation.
 */
public final class CubeUseItemOnHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-network");
    private static final double MAX_HIT_OFFSET_FROM_CENTER = 1.0000001D;

    private CubeUseItemOnHandler() {
    }

    public static void handle(ServerPlayer player, CubeUseItemOnPayload payload) {
        if (player == null || player.connection == null) {
            return;
        }
        ServerGamePacketListenerImpl connection = player.connection;
        if (!connection.hasClientLoaded()) {
            return;
        }
        connection.ackBlockChangesUpTo(payload.sequence());

        ServerLevel level = player.level();
        InteractionHand hand = payload.hand();
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isItemEnabled(level.enabledFeatures())) {
            return;
        }

        BlockHitResult hitResult = payload.toBlockHitResult();
        Vec3 location = hitResult.getLocation();
        BlockPos pos = hitResult.getBlockPos();
        if (!player.isWithinBlockInteractionRange(pos, 1.0D)) {
            return;
        }

        Vec3 delta = location.subtract(Vec3.atCenterOf(pos));
        if (Math.abs(delta.x()) >= MAX_HIT_OFFSET_FROM_CENTER
                || Math.abs(delta.y()) >= MAX_HIT_OFFSET_FROM_CENTER
                || Math.abs(delta.z()) >= MAX_HIT_OFFSET_FROM_CENTER) {
            LOGGER.warn("Rejecting CubeUseItemOnPayload from {}: Location {} too far away from hit block {}.",
                    player.getGameProfile().name(), location, pos);
            return;
        }

        player.resetLastActionTime();
        boolean cubic = CubicLevels.isCubicLevel(level);
        int maxY = cubic ? CubicRuntime.CUBIC_MAX_Y : level.getMaxY();
        int minY = cubic ? CubicRuntime.CUBIC_MIN_Y : level.getMinY();
        if (pos.getY() > maxY) {
            player.sendBuildLimitMessage(true, maxY);
            return;
        }
        if (pos.getY() < minY) {
            player.sendBuildLimitMessage(false, minY);
            return;
        }

        SwingAnimation swingAnimation = stack.getInteractAnimation();
        if (level.getServer().isUnderSpawnProtection(level, pos, player)) {
            player.sendSpawnProtectionMessage(pos);
        } else if (level.mayInteract(player, pos)) {
            InteractionResult result = player.gameMode.useItemOn(player, level, stack, hand, hitResult);
            if (result.consumesAction()) {
                CriteriaTriggers.ANY_BLOCK_USE.trigger(player, hitResult.getBlockPos(), stack);
            }
            if (result instanceof InteractionResult.Success success && success.shouldSwing()) {
                player.swingAndResetAttackStrength(
                        hand,
                        swingAnimation,
                        success.swingSource() != InteractionResult.SwingSource.PREDICTED);
            }
        }

        if (cubic) {
            CubeMap cubeMap = ((CubicChunkMapHolder) ((ServerChunkCache) level.getChunkSource()).chunkMap)
                    .cubicchunks$getCubeMap();
            if (cubeMap != null) {
                cubeMap.flushBlockUpdates();
            }
        }
    }
}
