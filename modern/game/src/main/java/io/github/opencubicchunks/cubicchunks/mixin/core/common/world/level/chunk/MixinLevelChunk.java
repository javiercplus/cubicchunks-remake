package io.github.opencubicchunks.cubicchunks.mixin.core.common.world.level.chunk;

import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelChunkTicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Opens the vanilla 2D bedrock floor in cubic mode so a survival player can dig from the
 * surface down past {@code Y = -64} into the infinite 3D caves.
 *
 * <p>Hook: the {@link LevelChunk} constructors, which run both for freshly generated chunks
 * (from a {@link ProtoChunk}) and for chunks loaded from disk. The bedrock in the lowest few
 * layers of an overworld-like chunk is rewritten to deepslate by writing the sections
 * directly (no neighbor/lighting side effects, and safe on the generation worker thread).
 * Idempotent: only actual bedrock is rewritten, so re-loading an already-fixed chunk is a
 * cheap no-op.</p>
 */
@Mixin(LevelChunk.class)
public abstract class MixinLevelChunk {

    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/ChunkPos;"
            + "Lnet/minecraft/world/level/chunk/UpgradeData;Lnet/minecraft/world/ticks/LevelChunkTicks;"
            + "Lnet/minecraft/world/ticks/LevelChunkTicks;J[Lnet/minecraft/world/level/chunk/LevelChunkSection;"
            + "Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;"
            + "Lnet/minecraft/world/level/levelgen/blending/BlendingData;)V", at = @At("TAIL"))
    private void cc_openBottomFromData(Level level, ChunkPos pos, UpgradeData upgradeData,
                                       LevelChunkTicks<Block> blockTicks, LevelChunkTicks<Fluid> fluidTicks,
                                       long gameTime, LevelChunkSection[] sections,
                                       LevelChunk.PostLoadProcessor postLoad, BlendingData blendingData,
                                       CallbackInfo ci) {
        cc$openBottom(level);
    }

    @Inject(method = "<init>(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ProtoChunk;"
            + "Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;)V", at = @At("TAIL"))
    private void cc_openBottomFromProto(ServerLevel level, ProtoChunk proto, LevelChunk.PostLoadProcessor postLoad,
                                        CallbackInfo ci) {
        cc$openBottom(level);
    }

    @Unique
    private void cc$openBottom(Level level) {
        if (!CubicLevels.isCubicLevel(level)) {
            return;
        }
        int minY = level.getMinY();
        if (minY > -60) {
            // Not an overworld-like dimension (e.g. nether with a higher floor): leave intact.
            return;
        }
        LevelChunk self = (LevelChunk) (Object) this;
        LevelChunkSection[] sections = self.getSections();
        for (int y = minY; y <= minY + 4; y++) {
            if (!CubicRuntime.opensBottomBedrock(true, y, minY)) {
                continue;
            }
            int index = level.getSectionIndex(y);
            if (index < 0 || index >= sections.length) {
                continue;
            }
            LevelChunkSection section = sections[index];
            if (section == null || section.hasOnlyAir()) {
                continue;
            }
            int localY = y & 15;
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    if (section.getBlockState(x, localY, z).is(Blocks.BEDROCK)) {
                        section.setBlockState(x, localY, z, Blocks.DEEPSLATE.defaultBlockState(), false);
                    }
                }
            }
        }
    }
}
