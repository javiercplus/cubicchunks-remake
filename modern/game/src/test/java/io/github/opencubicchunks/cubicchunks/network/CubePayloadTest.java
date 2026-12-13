package io.github.opencubicchunks.cubicchunks.network;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeStatus;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CubePayloadTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void denseCubeFitsInPalettedBinaryUnder50Kb() {
        LevelCube cube = new LevelCube(CloPos.cube(0, 2, 0), factory);
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        for (int y = 0; y < LevelCube.SIZE; y++) {
            BlockState state = y >= LevelCube.MAX_LOCAL ? grass : y >= LevelCube.MAX_LOCAL - 4 ? dirt : stone;
            for (int z = 0; z < LevelCube.SIZE; z++) {
                for (int x = 0; x < LevelCube.SIZE; x++) {
                    cube.setBlockState(x, y, z, state);
                }
            }
        }
        cube.setStatus(CubeStatus.FEATURES);
        DataLayer blockLight = new DataLayer();
        blockLight.set(1, 2, 3, 15);
        cube.setBlockLightByIndex(0, blockLight);
        DataLayer skyLight = new DataLayer();
        skyLight.set(4, 5, 6, 12);
        cube.setSkyLightByIndex(0, skyLight);

        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        CubePayload.STREAM_CODEC.encode(buffer, CubePayload.of(cube));
        int bytes = buffer.readableBytes();
        assertTrue(bytes < 50_000, "binary cube payload should be < 50 KB but was " + bytes);
        assertTrue(bytes > 0, "payload must not be empty");
        // Full decode round-trip (blocks/biomes/light/status) is validated in the
        // runtime smoke, where a RegistryAccess-backed factory is available; the
        // hand-built unit-test factory cannot round-trip biome palettes.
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
