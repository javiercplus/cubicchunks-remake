package io.github.opencubicchunks.cubicchunks.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.server.level.CubicRenderMath;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CubicClientCubesTest {
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
        factory = createFactory();
    }

    @AfterEach
    void clear() {
        CubicClientCubes.clear();
        CubicClientCubes.setListener(null);
    }

    @Test
    void blockUpdatesAtDeepYDriveImmediateSectionRebuild() {
        // Y=-1148 -> cube Y -36 (origin -1152), section Y -72, local y 4.
        int y = -1148;
        CloPos pos = CloPos.cube(16 >> 5, y >> 5, 16 >> 5);
        LevelCube cube = new LevelCube(pos, factory);
        CubicClientCubes.accept(new CubePayload(cube));

        List<int[]> updated = new ArrayList<>();
        CubicClientCubes.setListener(new CubicClientCubes.Listener() {
            @Override public void cubeReceived(LevelCube received) {
            }

            @Override public void cubeDropped(long cloPos) {
            }

            @Override public void blockUpdated(int x, int by, int z) {
                updated.add(new int[] {x, by, z});
            }
        });

        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        assertTrue(CubicClientCubes.setBlockLocal(16, y, 16, gold),
                "local prediction must apply to a loaded cube");
        assertEquals(1, updated.size());
        assertEquals(16, updated.get(0)[0]);
        assertEquals(y, updated.get(0)[1]);
        assertEquals(16, updated.get(0)[2]);

        assertEquals(gold, cube.getBlockState(16, y & 31, 16));

        CubicClientCubes.applyBlockUpdate(new CubeBlockUpdatePayload(new BlockPos(16, y, 16),
                Blocks.AIR.defaultBlockState()));
        assertEquals(2, updated.size(), "server confirmation must also notify the renderer");
        assertEquals(Blocks.AIR, cube.getBlockState(16, y & 31, 16).getBlock());

        // The renderer must recompile this section plus the x=16/z=16 face neighbours.
        int[][] sections = CubicRenderMath.affectedSectionCoords(16, y, 16);
        assertEquals(4, sections.length);
        java.util.Set<String> got = new java.util.HashSet<>();
        for (int[] s : sections) {
            got.add(s[0] + "," + s[1] + "," + s[2]);
        }
        assertTrue(got.contains("1,-72,1"), "block's own section");
        assertTrue(got.contains("0,-72,1"), "x- neighbour");
        assertTrue(got.contains("1,-72,0"), "z- neighbour");
        assertTrue(got.contains("0,-72,0"), "corner neighbour");
    }

    @Test
    void acceptsDropsAndAppliesBlockDeltas() {
        CloPos pos = CloPos.cube(0, 500 >> 5, 0);
        LevelCube cube = new LevelCube(pos, factory);
        CubicClientCubes.accept(new CubePayload(cube));
        assertEquals(1, CubicClientCubes.size());
        assertEquals(cube, CubicClientCubes.get(pos.asLong()));

        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        CubicClientCubes.applyBlockUpdate(new CubeBlockUpdatePayload(new BlockPos(0, 500, 0), gold));
        assertEquals(gold, CubicClientCubes.get(pos.asLong()).getBlockState(0, 500 & 31, 0));

        CubicClientCubes.drop(new DropCubePayload(pos.asLong()));
        assertNull(CubicClientCubes.get(pos.asLong()));
        assertEquals(0, CubicClientCubes.size());
    }

    @Test
    void outOfRangeBlockBreakUpdatesCubePredictionAndCodecWithoutFullResend() {
        for (int testY : new int[] {-1148, -3000}) {
            BlockPos targetPos = new BlockPos(16, testY, 16);
            CubeBlockUpdatePayload sent = new CubeBlockUpdatePayload(targetPos, Blocks.AIR.defaultBlockState());
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
            CubeBlockUpdatePayload.STREAM_CODEC.encode(buffer, sent);
            CubeBlockUpdatePayload decoded = CubeBlockUpdatePayload.STREAM_CODEC.decode(buffer);
            assertEquals(targetPos, decoded.pos(), "codec must preserve arbitrary Y=" + testY);
            assertEquals(Blocks.AIR.defaultBlockState(), decoded.state());
        }

        int y = -1148;
        BlockPos breakPos = new BlockPos(16, y, 16);
        CloPos cubePos = CloPos.cube(breakPos.getX() >> 5, breakPos.getY() >> 5, breakPos.getZ() >> 5);
        LevelCube cube = new LevelCube(cubePos, factory);
        cube.setBlockState(16, y & 31, 16, Blocks.DEEPSLATE.defaultBlockState());
        CubicClientCubes.accept(new CubePayload(cube));

        List<int[]> renderUpdates = new ArrayList<>();
        List<BlockPos> serverVerifiedUpdates = new ArrayList<>();
        List<BlockState> serverVerifiedStates = new ArrayList<>();
        CubicClientCubes.setListener(new CubicClientCubes.Listener() {
            @Override public void cubeReceived(LevelCube received) {
            }

            @Override public void cubeDropped(long cloPos) {
            }

            @Override public void blockUpdated(int x, int by, int z) {
                renderUpdates.add(new int[] {x, by, z});
            }

            @Override public void serverBlockUpdated(BlockPos pos, BlockState state) {
                serverVerifiedUpdates.add(pos.immutable());
                serverVerifiedStates.add(state);
            }
        });

        BlockState air = Blocks.AIR.defaultBlockState();
        assertTrue(CubicClientCubes.setBlockLocal(16, y, 16, air));
        assertEquals(air, cube.getBlockState(16, y & 31, 16));
        assertEquals(1, renderUpdates.size());
        assertEquals(0, serverVerifiedUpdates.size());

        // Server delta confirms the already-predicted AIR state; both prediction verification
        // and section rebuild hooks must fire without requiring a full CubePayload resend.
        CubicClientCubes.applyBlockUpdate(new CubeBlockUpdatePayload(breakPos, air));
        assertEquals(air, cube.getBlockState(16, y & 31, 16));
        assertEquals(1, serverVerifiedUpdates.size());
        assertEquals(breakPos, serverVerifiedUpdates.get(0));
        assertEquals(air, serverVerifiedStates.get(0));
        assertEquals(2, renderUpdates.size());
        assertEquals(16, renderUpdates.get(1)[0]);
        assertEquals(y, renderUpdates.get(1)[1]);
        assertEquals(16, renderUpdates.get(1)[2]);
        assertTrue(CubicRenderMath.isOutsideVanillaSections(CubicRenderMath.sectionOf(y), -4, 20));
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
