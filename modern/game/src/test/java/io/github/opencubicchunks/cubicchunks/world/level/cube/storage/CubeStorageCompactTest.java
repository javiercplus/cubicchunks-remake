package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Compact paletted serialization (size + dirty) and deep underground ore variety. */
class CubeStorageCompactTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void denseDeepCubeIsCompactAndTracksDirty() {
        CloPos pos = CloPos.cube(0, -500 >> 5, 0);
        LevelCube cube = new LevelCube(pos, factory);
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        for (int y = 0; y < LevelCube.SIZE; y++) {
            for (int x = 0; x < LevelCube.SIZE; x++) {
                for (int z = 0; z < LevelCube.SIZE; z++) {
                    cube.setBlockState(x, y, z, deepslate);
                }
            }
        }
        cube.setBlockState(1, 2, 3, Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState());
        assertTrue(cube.isDirty(), "a new cube starts dirty");

        CompoundTag tag = CubeSerializableData.copyOf(cube).write(null);
        byte[] data = tag.getByteArray("Data").orElseThrow();
        assertTrue(data.length < 50_000, "compact cube should be < 50KB, was " + data.length);

        // A clean cube must not be considered for re-serialization; editing it dirties it again.
        cube.setDirty(false);
        assertFalse(cube.isDirty());
        cube.setBlockState(0, 0, 0, Blocks.STONE.defaultBlockState());
        assertTrue(cube.isDirty(), "modifying a cube must mark it dirty");

        // Blocks round-trip through the global block-state registry (biomes omitted here).
        LevelCube loaded = CubeSerializableData.parse(tag, factory, null);
        assertNotNull(loaded);
        assertEquals(Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState(), loaded.getBlockState(1, 2, 3));
        assertFalse(loaded.isDirty(), "a freshly parsed cube must not be dirty");
    }

    @Test
    void deepUndergroundHasOreAndGeologyVariety() {
        Set<Block> types = new HashSet<>();
        long seed = 0x5EEDL;
        for (int wy = -520; wy <= -480; wy++) {
            for (int wx = 0; wx < 96; wx++) {
                for (int wz = 0; wz < 96; wz++) {
                    BlockState state = CubeMap.pickUnderground(wy, wx, wz, seed);
                    if (state != null) {
                        types.add(state.getBlock());
                    }
                }
            }
        }
        assertTrue(types.contains(Blocks.DEEPSLATE_DIAMOND_ORE), "expected diamond ore, got " + types);
        assertTrue(types.contains(Blocks.DEEPSLATE_REDSTONE_ORE), "expected redstone ore, got " + types);
        assertTrue(types.contains(Blocks.DEEPSLATE_IRON_ORE), "expected iron ore, got " + types);
        assertTrue(types.contains(Blocks.DEEPSLATE_COAL_ORE) || types.contains(Blocks.DEEPSLATE_COPPER_ORE),
                "expected coal/copper ore, got " + types);
        assertTrue(types.contains(Blocks.TUFF) || types.contains(Blocks.GRAVEL) || types.contains(Blocks.BLACKSTONE),
                "expected geology pockets, got " + types);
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
