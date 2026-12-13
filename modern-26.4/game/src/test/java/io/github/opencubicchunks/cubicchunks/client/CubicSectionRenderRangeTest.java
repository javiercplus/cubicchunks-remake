package io.github.opencubicchunks.cubicchunks.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicLight;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.SectionPos;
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

/**
 * Verifies section indexing, origin coordinates, and light sampling at extreme heights/depths
 * beyond vanilla's 20-bit {@code SectionPos.asLong} limit ({@code ±8,388,608} blocks).
 */
class CubicSectionRenderRangeTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        factory = createFactory();
    }

    @Test
    void sectionPosOfPreservesFull32BitYBeyondTwentyBitLimit() {
        int deepBlockY = -20_000_000;
        int highBlockY = 15_000_000;
        int deepSectionY = SectionPos.blockToSectionCoord(deepBlockY);
        int highSectionY = SectionPos.blockToSectionCoord(highBlockY);

        assertFalse(CubicRuntime.fitsVanillaSectionPosPacking(deepSectionY));
        assertFalse(CubicRuntime.fitsVanillaSectionPosPacking(highSectionY));
        assertTrue(CubicRuntime.fitsVanillaSectionPosPacking(-524_288));
        assertTrue(CubicRuntime.fitsVanillaSectionPosPacking(524_287));

        // Vanilla SectionPos.asLong truncates Y to 20 bits and corrupts both coordinates.
        assertNotEquals(deepSectionY, SectionPos.y(SectionPos.asLong(0, deepSectionY, 0)));
        assertNotEquals(highSectionY, SectionPos.y(SectionPos.asLong(0, highSectionY, 0)));

        // Direct 32-bit SectionPos.of(x, y, z) preserves exact sectionY and block origin.
        SectionPos deepSec = SectionPos.of(3, deepSectionY, -7);
        SectionPos highSec = SectionPos.of(-5, highSectionY, 11);
        assertEquals(deepSectionY, deepSec.y());
        assertEquals(deepBlockY, deepSec.minBlockY());
        assertEquals(highSectionY, highSec.y());
        assertEquals(highBlockY, highSec.minBlockY());
    }

    @Test
    void cubeAndLightLookupWorkAtMinusTwentyMillionAndPlusFifteenMillion() {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState glowstone = Blocks.GLOWSTONE.defaultBlockState();
        for (int blockY : new int[]{-20_000_000, 15_000_000}) {
            int shift = CubicConstants.SIZE_BITS;
            CloPos cloPos = CloPos.cube(0, blockY >> shift, 0);
            LevelCube cube = new LevelCube(cloPos, factory);
            int localY = blockY & (LevelCube.SIZE - 1);
            cube.setBlockState(2, localY, 4, glowstone);
            CubicLight.CubeSource source = key -> key == cloPos.asLong() ? cube : null;
            CubicLight.onBlockChanged(cube, 2, localY, 4, air, glowstone, source);

            assertEquals(glowstone, cube.getBlockState(2, localY, 4));
            int blockLight = CubicLight.sample(LightLayer.BLOCK, blockY, -64, 320, cube, 2, localY, 4);
            assertEquals(15, blockLight, "glowstone light must sample at Y=" + blockY);
        }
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
        return new PalettedContainerFactory(blockStrategy, air, blockCodec, biome, biomeStrategy, null, biomeStrategy, null);
    }
}
