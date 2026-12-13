package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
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
import org.junit.jupiter.api.io.TempDir;

class CubeWriteQueueTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @Test
    void queueIsNonBlockingAndFlushPersistsEverything(@TempDir Path dir) throws Exception {
        CubeRegionStorage storage = new CubeRegionStorage(dir);
        // Executor whose tasks block on a latch: proves queue() never waits for disk I/O.
        CountDownLatch gate = new CountDownLatch(1);
        Executor gated = task -> {
            Thread thread = new Thread(() -> {
                try {
                    gate.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                task.run();
            });
            thread.setDaemon(true);
            thread.start();
        };
        CubeWriteQueue queue = new CubeWriteQueue(storage, gated);

        HolderLookup.Provider provider = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        CloPos highPos = CloPos.cube(0, 16, 0);
        CloPos lowPos = CloPos.cube(1, -8, 0);
        LevelCube high = new LevelCube(highPos, factory);
        high.setBlockState(1, 1, 1, Blocks.GOLD_BLOCK.defaultBlockState());
        LevelCube low = new LevelCube(lowPos, factory);
        low.setBlockState(2, 2, 2, Blocks.DIAMOND_BLOCK.defaultBlockState());

        queue.queue(high, provider);
        queue.queue(low, provider);

        // Non-blocking: nothing is on disk yet because the I/O gate is still closed.
        assertFalse(Files.exists(storage.path(highPos)), "write must not block the caller");
        assertFalse(Files.exists(storage.path(lowPos)), "write must not block the caller");

        gate.countDown();
        queue.flush();

        assertTrue(Files.exists(storage.path(highPos)), "flush must persist every cube");
        assertTrue(Files.exists(storage.path(lowPos)), "flush must persist every cube");

        LevelCube loaded = storage.load(highPos, factory, provider);
        assertNotNull(loaded);
        assertEquals(Blocks.GOLD_BLOCK.defaultBlockState(), loaded.getBlockState(1, 1, 1));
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
