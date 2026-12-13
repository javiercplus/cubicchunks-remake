package io.github.opencubicchunks.cubicchunks.api.world;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.core.worldgen.generator.GlobalGeneratorConfig;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/ICubicWorld.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubicWorld extends IMinMaxHeight {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/ICubicWorld$SurfaceType.class */
    public enum SurfaceType {
        SOLID,
        BLOCKING_MOVEMENT,
        OPAQUE
    }

    boolean isCubicWorld();

    ICubeProvider getCubeCache();

    boolean testForCubes(CubePos cubePos, CubePos cubePos2, Predicate<? super ICube> predicate);

    int getActualHeight();

    ICube getCubeFromCubeCoords(int i, int i2, int i3);

    ICube getCubeFromBlockCoords(BlockPos blockPos);

    int getEffectiveHeight(int i, int i2);

    boolean isBlockColumnLoaded(BlockPos blockPos);

    boolean isBlockColumnLoaded(BlockPos blockPos, boolean z);

    int getMinGenerationHeight();

    int getMaxGenerationHeight();

    default BlockPos getSurfaceForCube(CubePos cubePos, int xOffset, int zOffset, int forcedAdditionalCubes, SurfaceType type) {
        return getSurfaceForCube(cubePos, xOffset, zOffset, forcedAdditionalCubes, (pos, state) -> {
            return canBeTopBlock(pos, state, type);
        });
    }

    @Nullable
    default BlockPos getSurfaceForCube(CubePos pos, int xOffset, int zOffset, int forcedAdditionalCubes, BiPredicate<BlockPos, IBlockState> canBeTopBlock) {
        int maxFreeY = pos.getMaxBlockY() + 8;
        int minFreeY = pos.getMinBlockY() + 8;
        int startY = pos.above().getMaxBlockY() + (forcedAdditionalCubes * 16);
        BlockPos start = new BlockPos(pos.getMinBlockX() + xOffset, startY, pos.getMinBlockZ() + zOffset);
        return findTopBlock(start, minFreeY, maxFreeY, canBeTopBlock);
    }

    @Nullable
    default BlockPos findTopBlock(BlockPos start, int minTopY, int maxTopY, SurfaceType type) {
        return findTopBlock(start, minTopY, maxTopY, (pos, state) -> {
            return canBeTopBlock(pos, state, type);
        });
    }

    @Nullable
    default BlockPos findTopBlock(BlockPos start, int minTopY, int maxTopY, BiPredicate<BlockPos, IBlockState> canBeTopBlock) {
        BlockPos pos = start;
        IBlockState startState = ((World) this).func_180495_p(start);
        if (canBeTopBlock.test(start, startState)) {
            return null;
        }
        ICube cube = getCubeFromBlockCoords(pos.func_177977_b());
        while (pos.func_177956_o() >= minTopY) {
            BlockPos next = pos.func_177977_b();
            if (Coords.blockToCube(next.func_177956_o()) != cube.getY()) {
                cube = getCubeFromBlockCoords(next);
            }
            if (!cube.isEmpty()) {
                IBlockState state = cube.getBlockState(next);
                if (canBeTopBlock.test(next, state)) {
                    break;
                }
            }
            pos = next;
        }
        if (pos.func_177956_o() < minTopY || pos.func_177956_o() > maxTopY) {
            return null;
        }
        return pos;
    }

    /* JADX INFO: renamed from: io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld$1, reason: invalid class name */
    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/ICubicWorld$1.class */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$io$github$opencubicchunks$cubicchunks$api$world$ICubicWorld$SurfaceType = new int[SurfaceType.values().length];

        static {
            try {
                $SwitchMap$io$github$opencubicchunks$cubicchunks$api$world$ICubicWorld$SurfaceType[SurfaceType.SOLID.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$io$github$opencubicchunks$cubicchunks$api$world$ICubicWorld$SurfaceType[SurfaceType.OPAQUE.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$io$github$opencubicchunks$cubicchunks$api$world$ICubicWorld$SurfaceType[SurfaceType.BLOCKING_MOVEMENT.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
        }
    }

    default boolean canBeTopBlock(BlockPos pos, IBlockState state, SurfaceType type) {
        switch (AnonymousClass1.$SwitchMap$io$github$opencubicchunks$cubicchunks$api$world$ICubicWorld$SurfaceType[type.ordinal()]) {
            case 1:
                return (!state.func_185904_a().func_76230_c() || state.func_177230_c().isLeaves(state, (World) this, pos) || state.func_177230_c().isFoliage((World) this, pos)) ? false : true;
            case 2:
                return state.getLightOpacity((World) this, pos) != 0;
            case GlobalGeneratorConfig.Y_SECTIONS /* 3 */:
                return state.func_185904_a().func_76230_c() || state.func_185904_a().func_76224_d();
            default:
                throw new IllegalArgumentException(type.toString());
        }
    }

    default boolean testForCubes(BlockPos centerPos, int blockRadius, Predicate<ICube> test) {
        return testForCubes(centerPos.func_177958_n() - blockRadius, centerPos.func_177956_o() - blockRadius, centerPos.func_177952_p() - blockRadius, centerPos.func_177958_n() + blockRadius, centerPos.func_177956_o() + blockRadius, centerPos.func_177952_p() + blockRadius, test);
    }

    default boolean testForCubes(int minBlockX, int minBlockY, int minBlockZ, int maxBlockX, int maxBlockY, int maxBlockZ, Predicate<ICube> test) {
        return testForCubes(CubePos.fromBlockCoords(minBlockX, minBlockY, minBlockZ), CubePos.fromBlockCoords(maxBlockX, maxBlockY, maxBlockZ), test);
    }

    default ICube getCubeFromCubeCoords(CubePos pos) {
        return getCubeFromCubeCoords(pos.getX(), pos.getY(), pos.getZ());
    }
}
