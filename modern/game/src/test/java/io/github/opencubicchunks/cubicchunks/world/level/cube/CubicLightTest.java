package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CubicLightTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void torchLightPropagatesInsideCube() {
        LevelCube cube = new LevelCube(CloPos.cube(0, -500 >> 5, 0), factory);
        CubicLight.CubeSource source = key -> key == cube.getCloPos().asLong() ? cube : null;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState torch = Blocks.TORCH.defaultBlockState();

        CubicLight.onBlockChanged(cube, 5, 12, 5, air, torch, source);

        int emit = torch.getLightEmission();
        assertEquals(emit, cube.getBlockLightAt(5, 12, 5)); // source cell
        assertEquals(emit - 1, cube.getBlockLightAt(6, 12, 5)); // one step
        assertEquals(emit - 2, cube.getBlockLightAt(7, 12, 5)); // two steps
        assertEquals(emit - 2, cube.getBlockLightAt(6, 13, 5)); // around a corner

        CubicLight.onBlockChanged(cube, 5, 12, 5, torch, air, source);
        assertEquals(0, cube.getBlockLightAt(5, 12, 5));
        assertEquals(0, cube.getBlockLightAt(6, 12, 5));
        assertEquals(0, cube.getBlockLightAt(7, 12, 5));
    }

    @Test
    void sampleReturnsDarkUndergroundAndLightNearTorch() {
        int minY = -64;
        int maxY = 320;
        int worldY = -1148;
        LevelCube cube = new LevelCube(CloPos.cube(0, worldY >> 5, 0), factory); // cube Y -36, origin -1152
        int ly = worldY & (LevelCube.SIZE - 1); // local y 4
        CubicLight.CubeSource source = key -> key == cube.getCloPos().asLong() ? cube : null;

        // Underground, no torch: true darkness for both terrain meshing and entities/hand.
        assertEquals(0, cube.getSkyLightAt(5, ly, 5));
        assertEquals(0, CubicLight.sample(LightLayer.SKY, worldY, minY, maxY, cube, 5, ly, 5));
        assertEquals(0, CubicLight.sample(LightLayer.BLOCK, worldY, minY, maxY, cube, 5, ly, 5));

        // A torch must light the block and its neighbour, but sky stays dark underground.
        CubicLight.onBlockChanged(cube, 5, ly, 5, Blocks.AIR.defaultBlockState(),
                Blocks.TORCH.defaultBlockState(), source);
        assertTrue(CubicLight.sample(LightLayer.BLOCK, worldY, minY, maxY, cube, 5, ly, 5) > 0);
        assertTrue(CubicLight.sample(LightLayer.BLOCK, worldY, minY, maxY, cube, 6, ly, 5) > 0);
        assertEquals(0, CubicLight.sample(LightLayer.SKY, worldY, minY, maxY, cube, 6, ly, 5));

        // Above the ceiling the sky is fully lit even with no cube loaded.
        assertEquals(15, CubicLight.sample(LightLayer.SKY, 500, minY, maxY, null, 0, 0, 0));
        assertEquals(15, CubicLight.sample(LightLayer.SKY, 500, minY, maxY, cube, 5, 12, 5));
        // Below the floor with no cube: dark.
        assertEquals(0, CubicLight.sample(LightLayer.SKY, -1148, minY, maxY, null, 0, 0, 0));
    }

    @Test
    void removalRefillsFromSecondSource() {
        LevelCube cube = new LevelCube(CloPos.cube(0, -500 >> 5, 0), factory);
        CubicLight.CubeSource source = key -> key == cube.getCloPos().asLong() ? cube : null;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState torch = Blocks.TORCH.defaultBlockState();
        int emit = torch.getLightEmission();

        CubicLight.onBlockChanged(cube, 5, 12, 5, air, torch, source);
        CubicLight.onBlockChanged(cube, 8, 12, 5, air, torch, source);
        // (6,12,5) is lit by the first torch (emit-1).
        assertEquals(emit - 1, cube.getBlockLightAt(6, 12, 5));

        // Removing one torch must not leave a dark hole: the second torch re-lights it.
        CubicLight.onBlockChanged(cube, 5, 12, 5, torch, air, source);
        assertEquals(emit - 3, cube.getBlockLightAt(5, 12, 5)); // three blocks from the second torch
        assertEquals(emit - 2, cube.getBlockLightAt(6, 12, 5)); // two blocks from the second torch
    }

    @Test
    void lightPropagatesAcrossLoadedCubes() {
        LevelCube lower = new LevelCube(CloPos.cube(0, -500 >> 5, 0), factory); // world Y -512..-481
        LevelCube upper = new LevelCube(CloPos.cube(0, (-500 >> 5) + 1, 0), factory); // world Y -480..-449
        CubicLight.CubeSource source = key -> {
            if (key == lower.getCloPos().asLong()) {
                return lower;
            }
            return key == upper.getCloPos().asLong() ? upper : null;
        };

        // Torch on the very top layer of the lower cube (world Y -481).
        CubicLight.onBlockChanged(lower, 5, LevelCube.SIZE - 1, 5, Blocks.AIR.defaultBlockState(),
                Blocks.TORCH.defaultBlockState(), source);

        int emit = Blocks.TORCH.defaultBlockState().getLightEmission();
        assertEquals(emit, lower.getBlockLightAt(5, LevelCube.SIZE - 1, 5));
        assertEquals(emit - 1, upper.getBlockLightAt(5, 0, 5), "light should spill into the cube above");
    }

    @Test
    void biomeIsStoredAndReadableOutsideRange() {
        LevelCube cube = new LevelCube(CloPos.cube(0, -500 >> 5, 0), factory);
        Holder<Biome> biome = cube.getBiomeAt(5, 12, 5);
        assertNotNull(biome, "out-of-range cube must expose a biome holder");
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
