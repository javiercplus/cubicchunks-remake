package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import java.util.HashMap;
import java.util.Map;

import io.github.opencubicchunks.cubicchunks.client.CubicRenderRegionCacheAccess;
import io.github.opencubicchunks.cubicchunks.client.CubicRenderSections;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCopy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Avoids 20-bit {@code SectionPos.asLong} key collisions in {@link RenderRegionCache} when
 * caching {@link SectionCopy} entries beyond {@code ±8,388,608} blocks, and builds regions
 * from full 32-bit section coordinates.
 */
@Mixin(RenderRegionCache.class)
public abstract class MixinRenderRegionCache implements CubicRenderRegionCacheAccess {
    @Unique
    private final Map<CubicRenderSections.SectionKey, SectionCopy> cc_outOfRangeCache = new HashMap<>();

    @Shadow
    private SectionCopy getSectionDataCopy(Level level, int sectionX, int sectionY, int sectionZ) {
        throw new AssertionError();
    }

    @Inject(method = "getSectionDataCopy", at = @At("HEAD"), cancellable = true)
    private void cc_getSectionDataCopy(Level level, int sectionX, int sectionY, int sectionZ,
                                       CallbackInfoReturnable<SectionCopy> cir) {
        if (!CubicRuntime.fitsVanillaSectionPosPacking(sectionY)) {
            SectionCopy copy = this.cc_outOfRangeCache.computeIfAbsent(
                    new CubicRenderSections.SectionKey(sectionX, sectionY, sectionZ),
                    key -> {
                        LevelChunk chunk = level.getChunk(key.x(), key.z());
                        return new SectionCopy(chunk, chunk.getSectionIndexFromSectionY(key.y()));
                    });
            cir.setReturnValue(copy);
        }
    }

    @Override
    public RenderSectionRegion cubicchunks$createRegion(ClientLevel level, int sectionX, int sectionY, int sectionZ) {
        int minX = sectionX - 1;
        int minY = sectionY - 1;
        int minZ = sectionZ - 1;
        int maxX = sectionX + 1;
        int maxY = sectionY + 1;
        int maxZ = sectionZ + 1;
        SectionCopy[] copies = new SectionCopy[27];
        for (int z = minZ; z <= maxZ; z++) {
            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    int idx = RenderSectionRegion.index(minX, minY, minZ, x, y, z);
                    copies[idx] = this.getSectionDataCopy(level, x, y, z);
                }
            }
        }
        return new RenderSectionRegion(level, minX, minY, minZ, copies);
    }
}
