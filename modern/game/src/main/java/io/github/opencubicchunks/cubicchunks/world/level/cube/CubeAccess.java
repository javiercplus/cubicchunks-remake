package io.github.opencubicchunks.cubicchunks.world.level.cube;

import java.util.Map;

import io.github.opencubicchunks.cc_core.world.heightmap.HeightmapSource;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;

/**
 * 3D analogue of {@code ChunkAccess}, deliberately independent from the vanilla
 * 2D column contract. Block coordinates are cube-local
 * {@code 0..CubicConstants.DIAMETER_IN_BLOCKS-1}.
 */
public interface CubeAccess extends HeightmapSource {
    CloPos getCloPos();

    LevelChunkSection[] getSections();

    LevelChunkSection getSection(int sectionX, int sectionY, int sectionZ);

    default LevelChunkSection getSection() {
        return getSections()[0];
    }

    BlockState getBlockState(int localX, int localY, int localZ);

    BlockState setBlockState(int localX, int localY, int localZ, BlockState state);

    FluidState getFluidState(int localX, int localY, int localZ);

    Holder<Biome> getNoiseBiome(int localX, int localY, int localZ);

    boolean isEmpty();

    Map<BlockPos, BlockEntity> getBlockEntities();

    BlockEntity getBlockEntity(BlockPos worldPos);

    void setBlockEntity(BlockEntity blockEntity);

    void removeBlockEntity(BlockPos worldPos);

    default BlockPos toWorldPos(int localX, int localY, int localZ) {
        CloPos pos = getCloPos();
        int size = io.github.opencubicchunks.cc_core.api.CubicConstants.DIAMETER_IN_BLOCKS;
        return new BlockPos(pos.getX() * size + localX, pos.getY() * size + localY, pos.getZ() * size + localZ);
    }
}
