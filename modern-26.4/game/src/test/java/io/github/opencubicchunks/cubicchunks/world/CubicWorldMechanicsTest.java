package io.github.opencubicchunks.cubicchunks.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.Iterator;
import java.util.List;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.network.CubeBlockEventPayload;
import io.github.opencubicchunks.cubicchunks.network.CubePayload;
import io.github.opencubicchunks.cubicchunks.network.CubicClientCubes;
import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import io.github.opencubicchunks.cubicchunks.world.level.cube.storage.CubeSerializableData;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Verifies Overworld-only cubic isolation, void horizon threshold, double blocks, portals,
 * redstone states, and BlockEntity round-trips at {@code Y = -303} and {@code Y = -20,000,000}.
 */
class CubicWorldMechanicsTest {
    private static RegistryAccess registryAccess;
    private static PalettedContainerFactory factory;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        registryAccess = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        factory = createFactory();
    }

    @Test
    void cubicModeIsIsolatedToOverworldOnly() {
        boolean previous = CubicRuntime.isCubicEnabled();
        try {
            CubicRuntime.setCubicEnabled(true);
            assertTrue(CubicLevels.isCubicDimension(Level.OVERWORLD));
            assertFalse(CubicLevels.isCubicDimension(Level.NETHER));
            assertFalse(CubicLevels.isCubicDimension(Level.END));

            // Vanilla Nether/End bounds [0, 256) remain intact when cubic is false for those dimensions.
            assertFalse(CubicRuntime.isOutsideBuildHeight(0, 0, 256, false));
            assertFalse(CubicRuntime.isOutsideBuildHeight(255, 0, 256, false));
            assertTrue(CubicRuntime.isOutsideBuildHeight(-1, 0, 256, false));
            assertTrue(CubicRuntime.isOutsideBuildHeight(256, 0, 256, false));
        } finally {
            CubicRuntime.setCubicEnabled(previous);
        }
    }

    @Test
    void voidHorizonMovesToCubicMinYOnlyInCubicOverworld() {
        assertEquals(CubicRuntime.CUBIC_MIN_Y, CubicRuntime.voidHorizonY(true, -64));
        assertEquals(-64, CubicRuntime.voidHorizonY(false, -64));
        assertEquals(0, CubicRuntime.voidHorizonY(false, 0));
    }

    @Test
    void doorsPortalsRedstoneAndBlockEntitiesRoundTripAtExtremeDepths() {
        int shift = CubicConstants.SIZE_BITS;
        for (int baseY : new int[]{-114, -302, -20_000_000}) {
            // Outside vanilla 24-section ChunkHolder [-64, 320), but valid in cubic Overworld
            assertTrue(CubicRuntime.isOutsideBuildHeight(baseY, -64, 320, false));
            assertFalse(CubicRuntime.isOutsideBuildHeight(baseY, -64, 320, true));

            CloPos cloPos = CloPos.cube(0, baseY >> shift, 0);
            LevelCube cube = new LevelCube(cloPos, factory);

            // 1. Door (LOWER + UPPER)
            BlockPos doorLower = new BlockPos(1, baseY, 1);
            BlockPos doorUpper = doorLower.above();
            BlockState openLower = Blocks.OAK_DOOR.defaultBlockState()
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                    .setValue(DoorBlock.OPEN, true);
            BlockState openUpper = Blocks.OAK_DOOR.defaultBlockState()
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
                    .setValue(DoorBlock.OPEN, true);
            setInCube(cube, doorLower, openLower);
            setInCube(cube, doorUpper, openUpper);
            assertEquals(openLower, getInCube(cube, doorLower));
            assertEquals(openUpper, getInCube(cube, doorUpper));

            // 2. Portals (End Portal + TheEndPortalBlockEntity, Nether Portal)
            BlockPos endPortalPos = new BlockPos(3, baseY, 3);
            setInCube(cube, endPortalPos, Blocks.END_PORTAL.defaultBlockState());
            cube.setBlockEntity(new TheEndPortalBlockEntity(endPortalPos, Blocks.END_PORTAL.defaultBlockState()));

            BlockPos netherPortalPos = new BlockPos(4, baseY, 3);
            setInCube(cube, netherPortalPos, Blocks.NETHER_PORTAL.defaultBlockState());

            // 3. Redstone (Lever + Redstone Wire power=15)
            BlockPos leverPos = new BlockPos(5, baseY, 5);
            BlockPos wirePos = new BlockPos(6, baseY, 5);
            setInCube(cube, leverPos, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.POWERED, true));
            setInCube(cube, wirePos, Blocks.REDSTONE_WIRE.defaultBlockState().setValue(BlockStateProperties.POWER, 15));
            assertEquals(15, getInCube(cube, wirePos).getValue(BlockStateProperties.POWER));

            // 4. Chest (with loot table), Shulker Box, Enchanting Table, Spawner
            BlockPos chestPos = new BlockPos(7, baseY, 7);
            setInCube(cube, chestPos, Blocks.CHEST.defaultBlockState());
            ChestBlockEntity chest = new ChestBlockEntity(chestPos, Blocks.CHEST.defaultBlockState());
            chest.setLootTable(BuiltInLootTables.STRONGHOLD_CORRIDOR);
            cube.setBlockEntity(chest);

            BlockPos shulkerPos = new BlockPos(8, baseY, 7);
            setInCube(cube, shulkerPos, Blocks.SHULKER_BOX.defaultBlockState());
            cube.setBlockEntity(new ShulkerBoxBlockEntity(shulkerPos, Blocks.SHULKER_BOX.defaultBlockState()));

            BlockPos enchantPos = new BlockPos(9, baseY, 7);
            setInCube(cube, enchantPos, Blocks.ENCHANTING_TABLE.defaultBlockState());
            cube.setBlockEntity(new EnchantingTableBlockEntity(enchantPos, Blocks.ENCHANTING_TABLE.defaultBlockState()));

            BlockPos spawnerPos = new BlockPos(10, baseY, 7);
            setInCube(cube, spawnerPos, Blocks.SPAWNER.defaultBlockState());
            SpawnerBlockEntity spawner = new SpawnerBlockEntity(spawnerPos, Blocks.SPAWNER.defaultBlockState());
            spawner.setEntityId(EntityTypes.SILVERFISH, RandomSource.create(42L));
            cube.setBlockEntity(spawner);

            // Encode through CubePayload and round-trip blocks + BlockEntities via CubeSerializableData
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
            CubePayload.STREAM_CODEC.encode(buf, new CubePayload(cube));
            assertTrue(buf.readableBytes() > 0);
            LevelCube decoded = CubeSerializableData.parse(
                    CubeSerializableData.copyOf(cube).write(registryAccess), factory, registryAccess);

            assertEquals(openLower, getInCube(decoded, doorLower));
            assertEquals(openUpper, getInCube(decoded, doorUpper));
            assertEquals(Blocks.NETHER_PORTAL.defaultBlockState(), getInCube(decoded, netherPortalPos));
            assertEquals(15, getInCube(decoded, wirePos).getValue(BlockStateProperties.POWER));
            assertInstanceOf(TheEndPortalBlockEntity.class, decoded.getBlockEntity(endPortalPos));
            assertInstanceOf(ChestBlockEntity.class, decoded.getBlockEntity(chestPos));
            assertInstanceOf(ShulkerBoxBlockEntity.class, decoded.getBlockEntity(shulkerPos));
            assertInstanceOf(EnchantingTableBlockEntity.class, decoded.getBlockEntity(enchantPos));
            assertInstanceOf(SpawnerBlockEntity.class, decoded.getBlockEntity(spawnerPos));

            // Removing one door half from cube clears it cleanly
            setInCube(decoded, doorLower, Blocks.AIR.defaultBlockState());
            assertEquals(Blocks.AIR.defaultBlockState(), getInCube(decoded, doorLower));
            BlockEntity removed = decoded.getBlockEntity(chestPos);
            assertNotNull(removed);
            decoded.removeBlockEntity(chestPos);
            assertNull(decoded.getBlockEntity(chestPos));
        }
    }

    @Test
    void overwritingChestWithDeepslateOrSoulLanternRemovesOrphanBlockEntityAndClientSyncIsSafe() {
        int shift = CubicConstants.SIZE_BITS;
        for (int y : new int[]{-20_000_000, -1_000_000}) {
            CloPos cloPos = CloPos.cube(0, y >> shift, 0);
            LevelCube cube = new LevelCube(cloPos, factory);

            BlockPos chestPos1 = new BlockPos(2, y, 2);
            setInCube(cube, chestPos1, Blocks.CHEST.defaultBlockState());
            cube.setBlockEntity(new ChestBlockEntity(chestPos1, Blocks.CHEST.defaultBlockState()));
            assertNotNull(cube.getBlockEntity(chestPos1));

            setInCube(cube, chestPos1, Blocks.DEEPSLATE.defaultBlockState());
            assertNull(cube.getBlockEntity(chestPos1), "Deepslate overwrite must remove orphan ChestBlockEntity");

            BlockPos chestPos2 = new BlockPos(4, y, 4);
            setInCube(cube, chestPos2, Blocks.CHEST.defaultBlockState());
            cube.setBlockEntity(new ChestBlockEntity(chestPos2, Blocks.CHEST.defaultBlockState()));
            setInCube(cube, chestPos2, Blocks.SOUL_LANTERN.defaultBlockState());
            assertNull(cube.getBlockEntity(chestPos2), "Soul lantern overwrite must remove orphan ChestBlockEntity");

            LevelCube decoded = CubeSerializableData.parse(
                    CubeSerializableData.copyOf(cube).write(registryAccess), factory, registryAccess);
            assertNull(decoded.getBlockEntity(chestPos1));
            assertNull(decoded.getBlockEntity(chestPos2));

            // Client cube cache setBlockLocal must never throw when cube is absent or present
            CubicClientCubes.clear();
            assertFalse(CubicClientCubes.setBlockLocal(2, y, 2, Blocks.STONE.defaultBlockState()));
            CubicClientCubes.accept(new CubePayload(cube));
            assertTrue(CubicClientCubes.setBlockLocal(2, y, 2, Blocks.STONE.defaultBlockState()));
            assertEquals(Blocks.STONE.defaultBlockState(), getInCube(cube, chestPos1));
            CubicClientCubes.clear();
        }
    }

    @Test
    void torchBreaksWhenSupportBelowIsRemovedAndChestAnimatesViaBlockEventPayload() {
        int shift = CubicConstants.SIZE_BITS;
        RandomSource random = RandomSource.create(123L);
        for (int y : new int[]{-302, -20_000_000}) {
            CloPos cloPos = CloPos.cube(0, y >> shift, 0);
            LevelCube cube = new LevelCube(cloPos, factory);

            // 1. Torch support drop: stone at y, torch at y+1; break stone -> updateShape yields AIR
            BlockPos stonePos = new BlockPos(3, y, 3);
            BlockPos torchPos = stonePos.above();
            setInCube(cube, stonePos, Blocks.STONE.defaultBlockState());
            setInCube(cube, torchPos, Blocks.TORCH.defaultBlockState());
            setInCube(cube, stonePos, Blocks.AIR.defaultBlockState());

            LevelReader reader = levelReaderForCube(cube);
            BlockState updatedTorch = getInCube(cube, torchPos).updateShape(
                    reader, null, torchPos, Direction.DOWN, stonePos, Blocks.AIR.defaultBlockState(), random);
            assertTrue(updatedTorch.isAir(), "Torch must break when support below is removed at Y=" + y);

            // 2. Chest lid animation via CubeBlockEventPayload + lidAnimateTick
            BlockPos chestPos = new BlockPos(6, y, 6);
            BlockState chestState = Blocks.CHEST.defaultBlockState();
            setInCube(cube, chestPos, chestState);
            ChestBlockEntity chest = new ChestBlockEntity(chestPos, chestState);
            cube.setBlockEntity(chest);

            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
            CubeBlockEventPayload.STREAM_CODEC.encode(buf, CubeBlockEventPayload.of(chestPos, Blocks.CHEST, 1, 1));
            CubeBlockEventPayload decoded = CubeBlockEventPayload.STREAM_CODEC.decode(buf);
            assertEquals(chestPos, decoded.pos());
            assertEquals(Blocks.CHEST, decoded.block());
            assertEquals(1, decoded.b0());
            assertEquals(1, decoded.b1());

            assertTrue(chest.triggerEvent(decoded.b0(), decoded.b1()));
            ChestBlockEntity.lidAnimateTick(null, chestPos, chestState, chest);
            assertTrue(chest.getOpenNess(1.0F) > 0.0F, "Chest lid must open after blockEvent + tick at Y=" + y);
        }
    }

    private static void setInCube(LevelCube cube, BlockPos pos, BlockState state) {
        cube.setBlockState(pos.getX() & (LevelCube.SIZE - 1),
                pos.getY() & (LevelCube.SIZE - 1),
                pos.getZ() & (LevelCube.SIZE - 1),
                state);
    }

    private static BlockState getInCube(LevelCube cube, BlockPos pos) {
        return cube.getBlockState(pos.getX() & (LevelCube.SIZE - 1),
                pos.getY() & (LevelCube.SIZE - 1),
                pos.getZ() & (LevelCube.SIZE - 1));
    }

    private static LevelReader levelReaderForCube(LevelCube cube) {
        return (LevelReader) Proxy.newProxyInstance(
                LevelReader.class.getClassLoader(),
                new Class<?>[]{LevelReader.class},
                (proxy, method, args) -> {
                    if ("getBlockState".equals(method.getName()) && args != null && args.length == 1
                            && args[0] instanceof BlockPos p) {
                        return getInCube(cube, p);
                    }
                    return null;
                });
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
