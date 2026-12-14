package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.server.level.CubicRenderMath;
import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeTickingBlockEntity;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Installs the client render-refresh listener for streamed cubes. */
public final class CubicClientHooks implements CubicClientCubes.Listener {
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks-client");
    private static final CubicClientHooks INSTANCE = new CubicClientHooks();
    /**
     * Sodium replaces the vanilla render pipeline. Our parallel {@code CubicRenderSections}
     * store is only meaningful for the vanilla {@code SectionRenderDispatcher}; using it
     * alongside Sodium is pointless and risks touching Sodium's section arrays. When Sodium
     * is present we still mark chunks dirty (so Sodium re-meshes in-range data) but skip our
     * vanilla store. Full out-of-range meshing under Sodium needs a dedicated integration.
     */
    private static final boolean SODIUM = detectSodium();
    private static int dirtyRequests;
    private static ClientLevel lastLevel;

    private CubicClientHooks() {
    }

    private static boolean detectSodium() {
        try {
            Class.forName("net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean sodiumPresent() {
        return SODIUM;
    }

    public static void install() {
        CubicClientCubes.setListener(INSTANCE);
        if (SODIUM) {
            LOGGER.warn("CubicChunks: Sodium detected. Sodium does not mesh sections outside "
                    + "[-64, 320), so cubic terrain beyond that range will be invisible. "
                    + "Remove Sodium (and Sodium-based mods like Iris) to use the vanilla renderer, "
                    + "which CubicChunks renders beyond the usual height range.");
        } else {
            LOGGER.info("CubicChunks client hooks installed (vanilla renderer; out-of-range cube meshing enabled)");
        }
    }

    public static int dirtyRequests() {
        return dirtyRequests;
    }

    private static ClientLevel currentLevel() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return null;
        }
        ClientLevel level = minecraft.level;
        if (level != lastLevel) {
            if (!SODIUM) {
                CubicRenderSections.clearAll();
            }
            lastLevel = level;
        }
        return level;
    }

    @Override
    public void cubeReceived(LevelCube cube) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        if (Thread.currentThread() != minecraft.getRunningThread()) {
            minecraft.execute(() -> this.cubeReceived(cube));
            return;
        }
        ClientLevel level = currentLevel();
        if (!CubicLevels.isCubicLevel(level)) {
            return;
        }
        for (BlockEntity be : cube.getBlockEntities().values()) {
            be.setLevel(level);
            be.clearRemoved();
            CubeTickingBlockEntity.register(level, cube, be);
        }
        CloPos pos = cube.getCloPos();
        int sectionX = pos.getX() * LevelCube.SECTIONS_PER_AXIS;
        int sectionY = pos.getY() * LevelCube.SECTIONS_PER_AXIS;
        int sectionZ = pos.getZ() * LevelCube.SECTIONS_PER_AXIS;
        boolean outOfRange = CubicRenderMath.isOutsideVanillaSections(sectionY,
                level.getMinSectionY(), level.getMaxSectionY() + 1);
        boolean hasBlockEntities = !cube.getBlockEntities().isEmpty();
        boolean anyMarked = false;
        for (int lx = 0; lx < LevelCube.SECTIONS_PER_AXIS; lx++) {
            int sx = sectionX + lx;
            for (int ly = 0; ly < LevelCube.SECTIONS_PER_AXIS; ly++) {
                int sy = sectionY + ly;
                boolean outside = CubicRenderMath.isOutsideVanillaSections(sy,
                        level.getMinSectionY(), level.getMaxSectionY() + 1);
                for (int lz = 0; lz < LevelCube.SECTIONS_PER_AXIS; lz++) {
                    int sz = sectionZ + lz;
                    markDirty(level, sx, sy, sz);
                    if (!SODIUM && outside && (hasBlockEntities || !cube.getSection(lx, ly, lz).hasOnlyAir())) {
                        CubicRenderSections.markDirty(sx, sy, sz, false);
                        anyMarked = true;
                    }
                }
            }
        }
        if (!SODIUM && anyMarked) {
            CubicRenderSections.invalidateOcclusion();
        }
        LOGGER.debug("CubicChunks client received cube {} (sections y={}, outOfRange={})",
                pos, sectionY, outOfRange);
    }

    @Override
    public void cubeDropped(long cloPos) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        if (Thread.currentThread() != minecraft.getRunningThread()) {
            minecraft.execute(() -> this.cubeDropped(cloPos));
            return;
        }
        ClientLevel level = currentLevel();
        CloPos pos = CloPos.fromLong(cloPos);
        if (!SODIUM) {
            CubicRenderSections.unloadCube(pos);
        }
        if (level == null) {
            return;
        }
        LOGGER.debug("CubicChunks client dropped cube {} (sections y={})",
                pos, pos.getY() * LevelCube.SECTIONS_PER_AXIS);
    }

    @Override
    public void serverBlockUpdated(BlockPos pos, BlockState state) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        if (Thread.currentThread() != minecraft.getRunningThread()) {
            minecraft.execute(() -> this.serverBlockUpdated(pos, state));
            return;
        }
        ClientLevel level = currentLevel();
        if (level != null) {
            level.setServerVerifiedBlockState(pos, state, 19);
            if (CubicLevels.isCubicLevel(level)
                    && (pos.getY() < level.getMinY() || pos.getY() >= level.getMaxY())) {
                int shift = CubicConstants.SIZE_BITS;
                LevelCube cube = CubicClientCubes.get(
                        CloPos.cube(pos.getX() >> shift, pos.getY() >> shift, pos.getZ() >> shift).asLong());
                if (cube != null && state.hasBlockEntity()) {
                    BlockEntity existing = cube.getBlockEntity(pos);
                    if (existing != null && !existing.isValidBlockState(state)) {
                        cube.removeBlockEntity(pos);
                        existing = null;
                    }
                    if (existing == null && state.getBlock() instanceof EntityBlock entityBlock) {
                        BlockEntity created = entityBlock.newBlockEntity(pos, state);
                        if (created != null) {
                            level.setBlockEntity(created);
                        }
                    } else if (existing != null) {
                        existing.setBlockState(state);
                        existing.setLevel(level);
                        existing.clearRemoved();
                        CubeTickingBlockEntity.register(level, cube, existing);
                    }
                }
            }
        }
    }

    @Override
    public void blockEvent(BlockPos pos, Block block, int b0, int b1) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        if (Thread.currentThread() != minecraft.getRunningThread()) {
            minecraft.execute(() -> this.blockEvent(pos, block, b0, b1));
            return;
        }
        ClientLevel level = currentLevel();
        if (level != null) {
            level.blockEvent(pos, block, b0, b1);
        }
    }

    @Override
    public void blockUpdated(int x, int y, int z) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        if (Thread.currentThread() != minecraft.getRunningThread()) {
            minecraft.execute(() -> this.blockUpdated(x, y, z));
            return;
        }
        ClientLevel level = currentLevel();
        if (!CubicLevels.isCubicLevel(level)) {
            return;
        }
        int sx = SectionPos.blockToSectionCoord(x);
        int sy = SectionPos.blockToSectionCoord(y);
        int sz = SectionPos.blockToSectionCoord(z);
        markDirty(level, sx, sy, sz);
        if (!SODIUM && CubicRenderMath.isOutsideVanillaSections(sy,
                level.getMinSectionY(), level.getMaxSectionY() + 1)) {
            boolean edge = CubicRenderMath.touchesSectionEdge(CubicRenderMath.localOf(x),
                    CubicRenderMath.localOf(y), CubicRenderMath.localOf(z));
            CubicRenderSections.markDirty(sx, sy, sz, edge);
            // Compile the affected section(s) now, instead of waiting for the next
            // visibility/occlusion pass (which only re-triggers when the player moves).
            // compileSync must run on the client/render thread.
            CubicRenderSections.forceRebuild(level, x, y, z);
        }
    }

    @Override
    public void blockDestruction(int breakerId, BlockPos pos, int progress) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        if (Thread.currentThread() != minecraft.getRunningThread()) {
            minecraft.execute(() -> this.blockDestruction(breakerId, pos, progress));
            return;
        }
        ClientLevel level = currentLevel();
        if (level != null) {
            // Feed the full-precision position straight into the vanilla destroying-blocks map;
            // LevelExtractor renders the crack overlay from it without a height filter.
            level.destroyBlockProgress(breakerId, pos, progress);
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
