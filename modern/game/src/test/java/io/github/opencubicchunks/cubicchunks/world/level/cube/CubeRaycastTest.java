package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Drives the real {@code BlockGetter.clip} traversal (the code path behind
 * {@code Minecraft.pick}) against a cube-backed block getter, proving the crosshair hits
 * solid cube blocks ~4 blocks away outside the vanilla range instead of returning MISS.
 */
class CubeRaycastTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void clipHitsSolidCubeBlockFourBlocksAwayAtDeepY() {
        // Y=-1149 -> cube Y -36 (origin -1152), local y 3.
        CloPos cubePos = CloPos.cube(1 >> 5, -1149 >> 5, 1 >> 5);
        LevelCube cube = new LevelCube(cubePos, factory);
        cube.setBlockState(1, (-1149) & 31, 1, Blocks.STONE.defaultBlockState());

        BlockGetter getter = cubeBackedGetter(cube);
        // From ~5.5 blocks in front, looking toward -Z at the stone in (1,-1149,1).
        Vec3 from = new Vec3(1.5D, -1148.5D, 5.5D);
        Vec3 to = new Vec3(1.5D, -1148.5D, -2.5D);
        ClipContext ctx = new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE,
                CollisionContext.empty());

        BlockHitResult hit = getter.clip(ctx);

        assertEquals(HitResult.Type.BLOCK, hit.getType(), "raycast must hit the cube block, not MISS");
        assertEquals(new BlockPos(1, -1149, 1), hit.getBlockPos());
        double distance = hit.getLocation().distanceTo(from);
        assertTrue(distance > 3.0D && distance < 4.0D,
                "expected a ~3.5 block hit distance, got " + distance);
    }

    /** A minimal {@link BlockGetter} that serves the vanilla range as air and one cube otherwise. */
    private static BlockGetter cubeBackedGetter(LevelCube cube) {
        return new BlockGetter() {
            @Override
            public BlockEntity getBlockEntity(BlockPos pos) {
                return null;
            }

            @Override
            public BlockState getBlockState(BlockPos pos) {
                if ((pos.getX() >> 5) == cube.getCloPos().getX()
                        && (pos.getY() >> 5) == cube.getCloPos().getY()
                        && (pos.getZ() >> 5) == cube.getCloPos().getZ()) {
                    return cube.getBlockState(pos.getX() & 31, pos.getY() & 31, pos.getZ() & 31);
                }
                return Blocks.AIR.defaultBlockState();
            }

            @Override
            public FluidState getFluidState(BlockPos pos) {
                return getBlockState(pos).getFluidState();
            }

            @Override
            public int getHeight() {
                return 384;
            }

            @Override
            public int getMinY() {
                return -64;
            }
        };
    }

    private static PalettedContainerFactory createFactory() {
        Strategy<BlockState> blockStrategy = Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY);
        BlockState air = Blocks.AIR.defaultBlockState();
        var blockCodec = PalettedContainer.codecRW(BlockState.CODEC, blockStrategy, air);

        Holder<Biome> biome = Holder.direct(null);
        IdMap<Holder<Biome>> biomeIds = new IdMap<>() {
            @Override public int getId(Holder<Biome> value) {
                return 0;
            }

            @Override public Holder<Biome> byId(int id) {
                return biome;
            }

            @Override public int size() {
                return 1;
            }

            @Override public Iterator<Holder<Biome>> iterator() {
                return List.of(biome).iterator();
            }
        };
        Strategy<Holder<Biome>> biomeStrategy = Strategy.createForBiomes(biomeIds);
        return new PalettedContainerFactory(blockStrategy, air, blockCodec, biomeStrategy, biome, null);
    }
}
