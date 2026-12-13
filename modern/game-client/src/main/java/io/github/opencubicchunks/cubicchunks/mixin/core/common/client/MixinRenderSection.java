package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.client.CubicRenderSectionAccess;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Preserves full 32-bit section coordinates on {@link SectionRenderDispatcher.RenderSection}
 * when {@code sectionY} lies outside vanilla's 20-bit {@link SectionPos#asLong} range.
 */
@Mixin(SectionRenderDispatcher.RenderSection.class)
public abstract class MixinRenderSection implements CubicRenderSectionAccess {
    @Shadow @Final private BlockPos.MutableBlockPos renderOrigin;
    @Shadow private AABB bb;

    @Unique private boolean cc_hasFullCoords;
    @Unique private int cc_secX;
    @Unique private int cc_secY;
    @Unique private int cc_secZ;

    @Override
    public void cubicchunks$setSectionCoords(int sectionX, int sectionY, int sectionZ) {
        this.cc_hasFullCoords = true;
        this.cc_secX = sectionX;
        this.cc_secY = sectionY;
        this.cc_secZ = sectionZ;
        int bx = SectionPos.sectionToBlockCoord(sectionX);
        int by = SectionPos.sectionToBlockCoord(sectionY);
        int bz = SectionPos.sectionToBlockCoord(sectionZ);
        this.renderOrigin.set(bx, by, bz);
        this.bb = new AABB(bx, by, bz, bx + 16, by + 16, bz + 16);
    }

    @Override
    public boolean cubicchunks$hasFullCoords() {
        return this.cc_hasFullCoords;
    }

    @Override
    public int cubicchunks$sectionX() {
        return this.cc_secX;
    }

    @Override
    public int cubicchunks$sectionY() {
        return this.cc_secY;
    }

    @Override
    public int cubicchunks$sectionZ() {
        return this.cc_secZ;
    }

    @Override
    public SectionPos cubicchunks$sectionPos() {
        return SectionPos.of(this.cc_secX, this.cc_secY, this.cc_secZ);
    }
}
