package io.github.opencubicchunks.cubicchunks.world.level.cube;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * {@link TickingBlockEntity} adapter for {@link BlockEntity} instances stored inside a
 * {@link LevelCube} outside vanilla's {@code [minY, maxY)} column sections.
 */
public final class CubeTickingBlockEntity<T extends BlockEntity> implements TickingBlockEntity {
    private final Level level;
    private final LevelCube cube;
    private final T blockEntity;
    private final BlockEntityTicker<T> ticker;

    private CubeTickingBlockEntity(Level level, LevelCube cube, T blockEntity, BlockEntityTicker<T> ticker) {
        this.level = level;
        this.cube = cube;
        this.blockEntity = blockEntity;
        this.ticker = ticker;
    }

    @SuppressWarnings("unchecked")
    public static <T extends BlockEntity> void register(Level level, LevelCube cube, T blockEntity) {
        if (level == null || cube == null || blockEntity == null) {
            return;
        }
        BlockState state = blockEntity.getBlockState();
        BlockEntityTicker<T> ticker = (BlockEntityTicker<T>) state.getTicker(level, (BlockEntityType<T>) blockEntity.getType());
        if (ticker != null) {
            level.addBlockEntityTicker(new CubeTickingBlockEntity<>(level, cube, blockEntity, ticker));
        }
    }

    @Override
    public void tick() {
        if (this.blockEntity.isRemoved() || !this.blockEntity.hasLevel()) {
            return;
        }
        BlockPos pos = this.blockEntity.getBlockPos();
        if (this.cube.getBlockEntity(pos) != this.blockEntity) {
            return;
        }
        BlockState state = this.blockEntity.getBlockState();
        if (this.blockEntity.isValidBlockState(state)) {
            this.ticker.tick(this.level, pos, state, this.blockEntity);
        }
    }

    @Override
    public boolean isRemoved() {
        return this.blockEntity.isRemoved() || this.cube.getBlockEntity(this.blockEntity.getBlockPos()) != this.blockEntity;
    }

    @Override
    public BlockPos getPos() {
        return this.blockEntity.getBlockPos();
    }

    @Override
    public String getType() {
        return this.blockEntity.typeHolder().getRegisteredName();
    }
}
