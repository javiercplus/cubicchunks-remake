package io.github.opencubicchunks.cubicchunks.core.server;

import com.google.common.base.Predicate;
import com.google.common.collect.AbstractIterator;
import com.google.common.collect.ImmutableSetMultimap;
import gnu.trove.map.TIntObjectMap;
import gnu.trove.map.hash.TIntObjectHashMap;
import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.util.XYZMap;
import io.github.opencubicchunks.cubicchunks.api.util.XZMap;
import io.github.opencubicchunks.cubicchunks.api.world.CubeWatchEvent;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.network.PacketCubes;
import io.github.opencubicchunks.cubicchunks.core.network.PacketDispatcher;
import io.github.opencubicchunks.cubicchunks.core.util.WatchersSortingList2D;
import io.github.opencubicchunks.cubicchunks.core.util.WatchersSortingList3D;
import io.github.opencubicchunks.cubicchunks.core.visibility.CubeSelector;
import io.github.opencubicchunks.cubicchunks.core.visibility.CuboidalCubeSelector;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerChunkMap;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/PlayerCubeMap.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class PlayerCubeMap extends PlayerChunkMap {
    private static final Predicate<EntityPlayerMP> NOT_SPECTATOR;
    private final CubeSelector cubeSelector;
    private final TIntObjectMap<PlayerWrapper> players;
    final XYZMap<CubeWatcher> cubeWatchers;
    final XZMap<ColumnWatcher> columnWatchers;
    private final Set<CubeWatcher> cubeWatchersToUpdate;
    private final Set<ColumnWatcher> columnWatchersToUpdate;
    private final WatchersSortingList3D<CubeWatcher> watchersToAddPlayersTo;
    private final WatchersSortingList3D<CubeWatcher> cubesToSendToClients;
    private final WatchersSortingList3D<CubeWatcher> cubesToGenerate;
    private final WatchersSortingList2D<ColumnWatcher> columnsToSendToClients;
    private final WatchersSortingList2D<ColumnWatcher> columnsToGenerate;
    private final WatchersSortingList3D<CubeWatcher> tickableCubeTracker;
    private int horizontalViewDistance;
    private int verticalViewDistance;
    private long previousWorldTime;
    private final CubeProviderServer cubeCache;
    private final Object2ObjectOpenHashMap<EntityPlayerMP, ObjectOpenHashSet<Cube>> cubesToSend;
    private Set<EntityPlayerMP> pendingPlayerAddToCubeMap;
    private final TickableChunkContainer tickableChunksCubesToReturn;
    private final ChunkGc chunkGc;
    final VanillaNetworkHandler vanillaNetworkHandler;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !PlayerCubeMap.class.desiredAssertionStatus();
        NOT_SPECTATOR = player -> {
            return (player == null || player.func_175149_v()) ? false : true;
        };
    }

    public PlayerCubeMap(WorldServer worldServer) {
        super(worldServer);
        this.cubeSelector = new CuboidalCubeSelector();
        this.players = new TIntObjectHashMap();
        this.cubeWatchers = new XYZMap<>(0.7f, 15625);
        this.columnWatchers = new XZMap<>(0.7f, 625);
        this.cubeWatchersToUpdate = new HashSet();
        this.columnWatchersToUpdate = new HashSet();
        this.watchersToAddPlayersTo = new WatchersSortingList3D<>(0, () -> {
            return (List) this.players.valueCollection().stream().map(p -> {
                return p.playerEntity;
            }).collect(Collectors.toList());
        });
        this.cubesToSendToClients = new WatchersSortingList3D<>(1, () -> {
            return (List) this.players.valueCollection().stream().map(p -> {
                return p.playerEntity;
            }).collect(Collectors.toList());
        });
        this.cubesToGenerate = new WatchersSortingList3D<>(2, () -> {
            return (List) this.players.valueCollection().stream().map(p -> {
                return p.playerEntity;
            }).collect(Collectors.toList());
        });
        this.columnsToSendToClients = new WatchersSortingList2D<>(3, () -> {
            return (List) this.players.valueCollection().stream().map(p -> {
                return p.playerEntity;
            }).collect(Collectors.toList());
        });
        this.columnsToGenerate = new WatchersSortingList2D<>(4, () -> {
            return (List) this.players.valueCollection().stream().map(p -> {
                return p.playerEntity;
            }).collect(Collectors.toList());
        });
        this.tickableCubeTracker = new WatchersSortingList3D<>(5, () -> {
            return (List) this.players.valueCollection().stream().map(p -> {
                return p.playerEntity;
            }).filter(NOT_SPECTATOR).collect(Collectors.toList());
        });
        this.previousWorldTime = 0L;
        this.cubesToSend = new Object2ObjectOpenHashMap<>(2);
        this.pendingPlayerAddToCubeMap = new HashSet();
        this.tickableChunksCubesToReturn = new TickableChunkContainer();
        this.cubeCache = ((ICubicWorldInternal.Server) worldServer).getCubeCache();
        setPlayerViewDistance(worldServer.func_73046_m().func_184103_al().func_72395_o(), worldServer.func_73046_m().func_184103_al().getVerticalViewDistance());
        this.chunkGc = new ChunkGc(((ICubicWorldInternal.Server) worldServer).getCubeCache());
        this.vanillaNetworkHandler = ((ICubicWorldInternal.Server) worldServer).getVanillaNetworkHandler();
    }

    /* JADX INFO: renamed from: io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap$1 */
    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/PlayerCubeMap$1.class */
    class AnonymousClass1 extends AbstractIterator<Chunk> {
        final /* synthetic */ Iterator val$chunkIt;

        AnonymousClass1() {
            it = it;
        }

        /* JADX INFO: renamed from: computeNext */
        public Chunk m64computeNext() {
            while (it.hasNext()) {
                Chunk chunk = (IColumn) it.next();
                if (chunk.shouldTick()) {
                    return chunk;
                }
            }
            return (Chunk) endOfData();
        }
    }

    @Deprecated
    public Iterator<Chunk> func_187300_b() {
        Iterator<Chunk> chunkIt = this.cubeCache.func_189548_a().iterator();
        return new AbstractIterator<Chunk>() { // from class: io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap.1
            final /* synthetic */ Iterator val$chunkIt;

            AnonymousClass1() {
                it = chunkIt;
            }

            /* JADX INFO: renamed from: computeNext */
            public Chunk m64computeNext() {
                while (it.hasNext()) {
                    Chunk chunk = (IColumn) it.next();
                    if (chunk.shouldTick()) {
                        return chunk;
                    }
                }
                return (Chunk) endOfData();
            }
        };
    }

    public TickableChunkContainer getTickableChunks() {
        TickableChunkContainer tickableChunksCubes = this.tickableChunksCubesToReturn;
        tickableChunksCubes.clear();
        addTickableColumns(tickableChunksCubes);
        addTickableCubes(tickableChunksCubes);
        addForcedColumns(tickableChunksCubes);
        addForcedCubes(tickableChunksCubes);
        return tickableChunksCubes;
    }

    private void addForcedColumns(TickableChunkContainer tickableChunksCubes) {
        for (IColumn columns : func_72688_a().getForcedColumns()) {
            tickableChunksCubes.addColumn((Chunk) columns);
        }
    }

    private void addForcedCubes(TickableChunkContainer tickableChunksCubes) {
        tickableChunksCubes.forcedCubes = func_72688_a().getForcedCubes();
    }

    private void addTickableCubes(TickableChunkContainer tickableChunksCubes) {
        Iterable<CubeWatcher> iterable = () -> {
            return this.tickableCubeTracker.iteratorUpToDistance(9);
        };
        for (CubeWatcher watcher : iterable) {
            ICube cube = watcher.getCube();
            if (cube != null && watcher.hasPlayerMatchingInRange(NOT_SPECTATOR, 128)) {
                tickableChunksCubes.addCube(cube);
            }
        }
    }

    private void addTickableColumns(TickableChunkContainer tickableChunksCubes) {
        for (ColumnWatcher watcher : this.columnWatchers) {
            Chunk chunk = watcher.func_187266_f();
            if (chunk != null && watcher.func_187271_a(128.0d, NOT_SPECTATOR)) {
                tickableChunksCubes.addColumn(chunk);
            }
        }
    }

    public void func_72693_b() {
        func_72688_a().field_72984_F.func_76320_a("playerCubeMapTick");
        boolean spectatorsGenerateChunks = func_72688_a().func_82736_K().func_82766_b("spectatorsGenerateChunks");
        Predicate<EntityPlayerMP> canGenerateChunkPredicate = player -> {
            return player != null && (spectatorsGenerateChunks || !player.func_175149_v());
        };
        long currentTime = func_72688_a().func_82737_E();
        func_72688_a().field_72984_F.func_76320_a("addPendingPlayers");
        if (!this.pendingPlayerAddToCubeMap.isEmpty()) {
            Set<EntityPlayerMP> players = this.pendingPlayerAddToCubeMap;
            this.pendingPlayerAddToCubeMap = new HashSet();
            Iterator<EntityPlayerMP> it = players.iterator();
            while (it.hasNext()) {
                func_72683_a(it.next());
            }
        }
        func_72688_a().field_72984_F.func_76318_c("tickEntries");
        if (currentTime - this.previousWorldTime > 8000) {
            this.previousWorldTime = currentTime;
            for (CubeWatcher playerInstance : this.cubeWatchers) {
                playerInstance.update();
                playerInstance.updateInhabitedTime();
            }
        }
        if (!this.cubeWatchersToUpdate.isEmpty()) {
            this.cubeWatchersToUpdate.forEach((v0) -> {
                v0.update();
            });
            this.cubeWatchersToUpdate.clear();
        }
        if (!this.columnWatchersToUpdate.isEmpty()) {
            this.columnWatchersToUpdate.forEach((v0) -> {
                v0.func_187280_d();
            });
            this.columnWatchersToUpdate.clear();
        }
        func_72688_a().field_72984_F.func_76318_c("sortTickableTracker");
        this.tickableCubeTracker.tick();
        func_72688_a().field_72984_F.func_76318_c("sortToGenerate");
        this.cubesToGenerate.tick();
        this.columnsToGenerate.tick();
        func_72688_a().field_72984_F.func_76318_c("sortToSend");
        this.cubesToSendToClients.tick();
        this.columnsToSendToClients.tick();
        this.watchersToAddPlayersTo.tick();
        func_72688_a().field_72984_F.func_76318_c("generate");
        if (!this.columnsToGenerate.isEmpty()) {
            func_72688_a().field_72984_F.func_76320_a("columns");
            Iterator<T> it2 = this.columnsToGenerate.iterator();
            while (it2.hasNext()) {
                ColumnWatcher entry = (ColumnWatcher) it2.next();
                boolean success = entry.func_187266_f() != null;
                if (!success) {
                    boolean canGenerate = entry.func_187269_a(canGenerateChunkPredicate);
                    func_72688_a().field_72984_F.func_76320_a("generate");
                    success = entry.func_187268_a(canGenerate);
                    func_72688_a().field_72984_F.func_76319_b();
                }
                if (success) {
                    it2.remove();
                    if (entry.func_187272_b()) {
                        this.columnsToSendToClients.remove(entry);
                    }
                }
            }
            func_72688_a().field_72984_F.func_76319_b();
        }
        if (!this.cubesToGenerate.isEmpty()) {
            func_72688_a().field_72984_F.func_76320_a("cubes");
            long stopTime = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(CubicChunksConfig.maxCubeGenerationTimeMillis);
            int chunksToGenerate = CubicChunksConfig.maxGeneratedCubesPerTick;
            Iterator<T> it3 = this.cubesToGenerate.iterator();
            while (it3.hasNext() && chunksToGenerate >= 0 && System.nanoTime() < stopTime) {
                CubeWatcher watcher = (CubeWatcher) it3.next();
                if (!watcher.isWaitingForColumn()) {
                    boolean success2 = !watcher.isWaitingForCube();
                    if (!success2) {
                        boolean canGenerate2 = watcher.hasPlayerMatching(canGenerateChunkPredicate);
                        func_72688_a().field_72984_F.func_76320_a("generate");
                        success2 = watcher.providePlayerCube(canGenerate2);
                        func_72688_a().field_72984_F.func_76319_b();
                    }
                    if (success2) {
                        CubeWatcher.SendToPlayersResult state = watcher.sendToPlayers();
                        if (state == CubeWatcher.SendToPlayersResult.WAITING || state == CubeWatcher.SendToPlayersResult.CUBE_SENT || state == CubeWatcher.SendToPlayersResult.ALREADY_DONE) {
                            it3.remove();
                            this.cubesToSendToClients.remove(watcher);
                        }
                        if (!success2) {
                            chunksToGenerate--;
                        }
                    }
                }
            }
            func_72688_a().field_72984_F.func_76319_b();
        }
        func_72688_a().field_72984_F.func_76318_c("send");
        if (!this.columnsToSendToClients.isEmpty()) {
            func_72688_a().field_72984_F.func_76320_a("columns");
            Iterator<T> it4 = this.columnsToSendToClients.iterator();
            while (it4.hasNext()) {
                ColumnWatcher playerInstance2 = (ColumnWatcher) it4.next();
                if (playerInstance2.func_187272_b()) {
                    it4.remove();
                } else if (!this.columnsToGenerate.contains(playerInstance2)) {
                    this.columnsToGenerate.add(playerInstance2);
                }
            }
            this.columnsToSendToClients.removeIf((v0) -> {
                return v0.func_187272_b();
            });
            func_72688_a().field_72984_F.func_76319_b();
        }
        if (!this.cubesToSendToClients.isEmpty()) {
            func_72688_a().field_72984_F.func_76320_a("cubes");
            int toSend = CubicChunksConfig.cubesToSendPerTick;
            Iterator<T> it5 = this.cubesToSendToClients.iterator();
            while (it5.hasNext() && toSend > 0) {
                CubeWatcher.SendToPlayersResult state2 = ((CubeWatcher) it5.next()).sendToPlayers();
                if (state2 == CubeWatcher.SendToPlayersResult.ALREADY_DONE || state2 == CubeWatcher.SendToPlayersResult.CUBE_SENT) {
                    it5.remove();
                    toSend--;
                }
            }
            func_72688_a().field_72984_F.func_76319_b();
        }
        if (!this.watchersToAddPlayersTo.isEmpty()) {
            int toSend2 = CubicChunksConfig.cubesToSendPerTick;
            Iterator<T> it6 = this.watchersToAddPlayersTo.iterator();
            while (toSend2 > 0 && it6.hasNext()) {
                CubeWatcher watcher2 = (CubeWatcher) it6.next();
                watcher2.addScheduledPlayers();
                CubeWatcher.SendToPlayersResult state3 = watcher2.sendToPlayers();
                if (state3 == CubeWatcher.SendToPlayersResult.WAITING && !this.cubesToGenerate.contains(watcher2)) {
                    this.cubesToGenerate.add(watcher2);
                }
                if (state3 != CubeWatcher.SendToPlayersResult.ALREADY_DONE) {
                    toSend2--;
                }
                it6.remove();
            }
        }
        func_72688_a().field_72984_F.func_76318_c("unload");
        if (this.players.isEmpty()) {
            WorldProvider worldprovider = func_72688_a().field_73011_w;
            if (!worldprovider.func_76567_e()) {
                func_72688_a().func_72863_F().func_73240_a();
            }
        }
        func_72688_a().field_72984_F.func_76318_c("sendCubes");
        if (!this.cubesToSend.isEmpty()) {
            ObjectIterator it7 = this.cubesToSend.keySet().iterator();
            while (it7.hasNext()) {
                EntityPlayerMP player2 = (EntityPlayerMP) it7.next();
                Collection<Cube> cubes = (Collection) this.cubesToSend.get(player2);
                if (!this.players.containsKey(player2.func_145782_y())) {
                    CubicChunks.LOGGER.info("Skipping sending " + cubes.size() + " chunks to player " + player2.func_70005_c_() + " that is no longer in this world!");
                } else {
                    func_72688_a().getLightingManager().onSendCubes(cubes);
                    if (this.vanillaNetworkHandler.hasCubicChunks(player2)) {
                        ArrayList<Cube> list = new ArrayList<>(1024);
                        Iterator<Cube> it8 = cubes.iterator();
                        while (it8.hasNext()) {
                            list.add(it8.next());
                            if (list.size() >= 1024) {
                                PacketCubes packet = new PacketCubes(list);
                                PacketDispatcher.sendTo(packet, player2);
                                list.clear();
                            }
                        }
                        if (!list.isEmpty()) {
                            PacketCubes packet2 = new PacketCubes(list);
                            PacketDispatcher.sendTo(packet2, player2);
                        }
                    } else {
                        this.vanillaNetworkHandler.sendCubeLoadPackets(cubes, player2);
                    }
                    for (Cube cube : cubes) {
                        func_72688_a().func_73039_n().sendLeashedEntitiesInCube(player2, cube);
                        CubeWatcher watcher3 = getCubeWatcher(cube.getCoords());
                        if (!$assertionsDisabled && watcher3 == null) {
                            throw new AssertionError();
                        }
                        MinecraftForge.EVENT_BUS.post(new CubeWatchEvent(cube, cube.getCoords(), watcher3, player2));
                    }
                }
            }
            this.cubesToSend.clear();
        }
        func_72688_a().field_72984_F.func_76319_b();
        func_72688_a().field_72984_F.func_76319_b();
    }

    public boolean func_152621_a(int cubeX, int cubeZ) {
        return this.columnWatchers.get(cubeX, cubeZ) != null;
    }

    public PlayerChunkMapEntry func_187301_b(int cubeX, int cubeZ) {
        return this.columnWatchers.get(cubeX, cubeZ);
    }

    private CubeWatcher getOrCreateCubeWatcher(@Nonnull CubePos cubePos) {
        CubeWatcher cubeWatcher = (CubeWatcher) this.cubeWatchers.get(cubePos.getX(), cubePos.getY(), cubePos.getZ());
        if (cubeWatcher == null) {
            cubeWatcher = new CubeWatcher(this, cubePos);
            this.cubeWatchers.put(cubeWatcher);
            this.tickableCubeTracker.add(cubeWatcher);
            if (cubeWatcher.isWaitingForColumn() || cubeWatcher.isWaitingForCube()) {
                this.cubesToGenerate.add(cubeWatcher);
            }
            this.cubesToSendToClients.add(cubeWatcher);
        }
        return cubeWatcher;
    }

    private ColumnWatcher getOrCreateColumnWatcher(ChunkPos chunkPos) {
        ColumnWatcher columnWatcher = (ColumnWatcher) this.columnWatchers.get(chunkPos.field_77276_a, chunkPos.field_77275_b);
        if (columnWatcher == null) {
            columnWatcher = new ColumnWatcher(this, chunkPos);
            this.columnWatchers.put(columnWatcher);
            if (columnWatcher.func_187266_f() == null) {
                this.columnsToGenerate.add(columnWatcher);
            }
            if (!columnWatcher.func_187272_b()) {
                this.columnsToSendToClients.add(columnWatcher);
            }
        }
        return columnWatcher;
    }

    public void func_180244_a(BlockPos pos) {
        CubeWatcher cubeWatcher = getCubeWatcher(CubePos.fromBlockCoords(pos));
        if (cubeWatcher != null) {
            int localX = Coords.blockToLocal(pos.func_177958_n());
            int localY = Coords.blockToLocal(pos.func_177956_o());
            int localZ = Coords.blockToLocal(pos.func_177952_p());
            cubeWatcher.blockChanged(localX, localY, localZ);
        }
    }

    public void heightUpdated(int blockX, int blockZ) {
        ColumnWatcher columnWatcher = (ColumnWatcher) this.columnWatchers.get(Coords.blockToCube(blockX), Coords.blockToCube(blockZ));
        if (columnWatcher != null) {
            int localX = Coords.blockToLocal(blockX);
            int localZ = Coords.blockToLocal(blockZ);
            columnWatcher.heightChanged(localX, localZ);
        }
    }

    public void func_72683_a(EntityPlayerMP player) {
        if (player.field_70170_p != func_72688_a()) {
            CubicChunks.bigWarning("Player world not the same ad PlayerCubeMap world! Adding anyway. This is very likely to cause issues! Player world dimension ID: %d, PlayerCubeMap dimension ID: %d", Integer.valueOf(player.field_70170_p.field_73011_w.getDimension()), Integer.valueOf(func_72688_a().field_73011_w.getDimension()));
        } else if (!player.field_70170_p.field_73010_i.contains(player)) {
            CubicChunks.LOGGER.debug("PlayerCubeMap (dimension {}): Adding player to pending to add list", Integer.valueOf(func_72688_a().field_73011_w.getDimension()));
            this.pendingPlayerAddToCubeMap.add(player);
            return;
        }
        PlayerWrapper playerWrapper = new PlayerWrapper(player);
        playerWrapper.updateManagedPos();
        if (!this.vanillaNetworkHandler.hasCubicChunks(player)) {
            this.vanillaNetworkHandler.updatePlayerPosition(this, player, playerWrapper.getManagedCubePos());
        }
        CubePos playerCubePos = CubePos.fromEntity(player);
        this.cubeSelector.forAllVisibleFrom(playerCubePos, this.horizontalViewDistance, this.verticalViewDistance, currentPos -> {
            ColumnWatcher chunkWatcher = getOrCreateColumnWatcher(currentPos.chunkPos());
            if (!chunkWatcher.func_187275_d(player)) {
                chunkWatcher.func_187276_a(player);
            }
            CubeWatcher cubeWatcher = getOrCreateCubeWatcher(currentPos);
            scheduleAddPlayerToWatcher(cubeWatcher, player);
        });
        this.players.put(player.func_145782_y(), playerWrapper);
    }

    public void func_72695_c(EntityPlayerMP player) {
        PlayerWrapper playerWrapper = (PlayerWrapper) this.players.get(player.func_145782_y());
        if (playerWrapper == null) {
            return;
        }
        CubePos playerCubePos = CubePos.fromEntityCoords(player.field_71131_d, playerWrapper.managedPosY, player.field_71132_e);
        ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet(((this.horizontalViewDistance * 2) + 1) * ((this.horizontalViewDistance * 2) + 1) * 6);
        this.cubeSelector.forAllVisibleFrom(playerCubePos, this.horizontalViewDistance, this.verticalViewDistance, cubePos -> {
            CubeWatcher watcher = getCubeWatcher(cubePos);
            if (watcher != null) {
                removePlayerFromCubeWatcher(watcher, player);
            }
            ColumnWatcher columnWatcher = getColumnWatcher(cubePos.chunkPos());
            if (columnWatcher == null) {
                return;
            }
            objectOpenHashSet.add(columnWatcher);
        });
        objectOpenHashSet.stream().filter(watcher -> {
            return watcher.func_187275_d(player);
        }).forEach(watcher2 -> {
            watcher2.func_187277_b(player);
        });
        this.players.remove(player.func_145782_y());
        this.vanillaNetworkHandler.removePlayer(player);
    }

    public void func_72685_d(EntityPlayerMP player) {
        PlayerWrapper playerWrapper = (PlayerWrapper) this.players.get(player.func_145782_y());
        if (playerWrapper == null || !playerWrapper.cubePosChanged()) {
            return;
        }
        updatePlayer(playerWrapper, playerWrapper.getManagedCubePos(), CubePos.fromEntity(player));
        playerWrapper.updateManagedPos();
        if (!this.vanillaNetworkHandler.hasCubicChunks(player)) {
            this.vanillaNetworkHandler.updatePlayerPosition(this, player, playerWrapper.getManagedCubePos());
        }
        this.chunkGc.tick();
    }

    private void updatePlayer(PlayerWrapper entry, CubePos oldPos, CubePos newPos) {
        func_72688_a().field_72984_F.func_76320_a("updateMovedPlayer");
        Set<CubePos> cubesToRemove = new HashSet<>();
        Set<CubePos> cubesToLoad = new HashSet<>();
        Set<ChunkPos> columnsToRemove = new HashSet<>();
        Set<ChunkPos> columnsToLoad = new HashSet<>();
        func_72688_a().field_72984_F.func_76320_a("findChanges");
        this.cubeSelector.findChanged(oldPos, newPos, this.horizontalViewDistance, this.verticalViewDistance, cubesToRemove, cubesToLoad, columnsToRemove, columnsToLoad);
        func_72688_a().field_72984_F.func_76318_c("createColumns");
        columnsToLoad.forEach(pos -> {
            ColumnWatcher columnWatcher = getOrCreateColumnWatcher(pos);
            if (!$assertionsDisabled && !columnWatcher.func_187264_a().equals(pos)) {
                throw new AssertionError();
            }
            columnWatcher.func_187276_a(entry.playerEntity);
        });
        func_72688_a().field_72984_F.func_76318_c("createCubes");
        cubesToLoad.forEach(pos2 -> {
            CubeWatcher cubeWatcher = getOrCreateCubeWatcher(pos2);
            if (!$assertionsDisabled && !cubeWatcher.getCubePos().equals(pos2)) {
                throw new AssertionError();
            }
            scheduleAddPlayerToWatcher(cubeWatcher, entry.playerEntity);
        });
        func_72688_a().field_72984_F.func_76318_c("removeCubes");
        cubesToRemove.forEach(pos3 -> {
            CubeWatcher cubeWatcher = getCubeWatcher(pos3);
            if (cubeWatcher != null) {
                if (!$assertionsDisabled && !cubeWatcher.getCubePos().equals(pos3)) {
                    throw new AssertionError();
                }
                removePlayerFromCubeWatcher(cubeWatcher, entry.playerEntity);
            }
        });
        func_72688_a().field_72984_F.func_76318_c("removeColumns");
        columnsToRemove.forEach(pos4 -> {
            ColumnWatcher columnWatcher = getColumnWatcher(pos4);
            if (columnWatcher != null) {
                if (!$assertionsDisabled && !columnWatcher.func_187264_a().equals(pos4)) {
                    throw new AssertionError();
                }
                columnWatcher.func_187277_b(entry.playerEntity);
            }
        });
        func_72688_a().field_72984_F.func_76319_b();
        func_72688_a().field_72984_F.func_76319_b();
    }

    private void removePlayerFromCubeWatcher(CubeWatcher cubeWatcher, EntityPlayerMP playerEntity) {
        cubeWatcher.removePlayer(playerEntity);
    }

    private void scheduleAddPlayerToWatcher(CubeWatcher cubeWatcher, EntityPlayerMP playerEntity) {
        this.watchersToAddPlayersTo.add(cubeWatcher);
        cubeWatcher.scheduleAddPlayer(playerEntity);
    }

    public boolean func_72694_a(EntityPlayerMP player, int cubeX, int cubeZ) {
        ColumnWatcher columnWatcher = getColumnWatcher(new ChunkPos(cubeX, cubeZ));
        return columnWatcher != null && columnWatcher.func_187275_d(player) && columnWatcher.func_187274_e();
    }

    public boolean isPlayerWatchingCube(EntityPlayerMP player, int cubeX, int cubeY, int cubeZ) {
        CubeWatcher watcher = getCubeWatcher(new CubePos(cubeX, cubeY, cubeZ));
        return watcher != null && watcher.containsPlayer(player) && watcher.isSentToPlayers();
    }

    @Deprecated
    public final void func_152622_a(int newHorizontalViewDistance) {
        setPlayerViewDistance(newHorizontalViewDistance, this.verticalViewDistance);
    }

    public final void setPlayerViewDistance(int newHorizontalViewDistance, int newVerticalViewDistance) {
        if (this.players == null) {
            return;
        }
        int newHorizontalViewDistance2 = MathHelper.func_76125_a(newHorizontalViewDistance, 3, CubicChunks.hasOptifine() ? 64 : 32);
        int newVerticalViewDistance2 = MathHelper.func_76125_a(newVerticalViewDistance, 3, CubicChunks.hasOptifine() ? 64 : 32);
        if (newHorizontalViewDistance2 == this.horizontalViewDistance && newVerticalViewDistance2 == this.verticalViewDistance) {
            return;
        }
        int oldHorizontalViewDistance = this.horizontalViewDistance;
        int oldVerticalViewDistance = this.verticalViewDistance;
        if ((newHorizontalViewDistance2 < oldHorizontalViewDistance && newVerticalViewDistance2 > oldVerticalViewDistance) || (newHorizontalViewDistance2 > oldHorizontalViewDistance && newVerticalViewDistance2 < oldVerticalViewDistance)) {
            setPlayerViewDistance(newHorizontalViewDistance2, oldVerticalViewDistance);
            setPlayerViewDistance(newHorizontalViewDistance2, newVerticalViewDistance2);
            return;
        }
        for (PlayerWrapper playerWrapper : this.players.valueCollection()) {
            EntityPlayerMP player = playerWrapper.playerEntity;
            CubePos playerPos = playerWrapper.getManagedCubePos();
            if (newHorizontalViewDistance2 > oldHorizontalViewDistance || newVerticalViewDistance2 > oldVerticalViewDistance) {
                this.cubeSelector.forAllVisibleFrom(playerPos, newHorizontalViewDistance2, newVerticalViewDistance2, pos -> {
                    ColumnWatcher columnWatcher = getOrCreateColumnWatcher(pos.chunkPos());
                    if (!columnWatcher.func_187275_d(player)) {
                        columnWatcher.func_187276_a(player);
                    }
                    CubeWatcher cubeWatcher = getOrCreateCubeWatcher(pos);
                    if (!cubeWatcher.containsPlayer(player)) {
                        scheduleAddPlayerToWatcher(cubeWatcher, player);
                    }
                });
            } else {
                Set<CubePos> cubesToUnload = new HashSet<>();
                Set<ChunkPos> columnsToUnload = new HashSet<>();
                this.cubeSelector.findAllUnloadedOnViewDistanceDecrease(playerPos, oldHorizontalViewDistance, newHorizontalViewDistance2, oldVerticalViewDistance, newVerticalViewDistance2, cubesToUnload, columnsToUnload);
                cubesToUnload.forEach(pos2 -> {
                    CubeWatcher cubeWatcher = getCubeWatcher(pos2);
                    if (cubeWatcher != null) {
                        removePlayerFromCubeWatcher(cubeWatcher, player);
                    } else {
                        CubicChunks.LOGGER.warn("cubeWatcher null on render distance change");
                    }
                });
                columnsToUnload.forEach(pos3 -> {
                    ColumnWatcher columnWatcher = getColumnWatcher(pos3);
                    if (columnWatcher != null && columnWatcher.func_187275_d(player)) {
                        columnWatcher.func_187277_b(player);
                    } else {
                        CubicChunks.LOGGER.warn("cubeWatcher null or doesn't contain player on render distance change");
                    }
                });
            }
        }
        this.horizontalViewDistance = newHorizontalViewDistance2;
        this.verticalViewDistance = newVerticalViewDistance2;
    }

    public void func_187304_a(PlayerChunkMapEntry entry) {
        throw new UnsupportedOperationException();
    }

    public void func_187305_b(PlayerChunkMapEntry entry) {
        throw new UnsupportedOperationException();
    }

    void addToUpdateEntry(CubeWatcher cubeWatcher) {
        this.cubeWatchersToUpdate.add(cubeWatcher);
    }

    void addToUpdateEntry(ColumnWatcher columnWatcher) {
        this.columnWatchersToUpdate.add(columnWatcher);
    }

    void removeEntry(CubeWatcher cubeWatcher) {
        this.watchersToAddPlayersTo.remove(cubeWatcher);
        cubeWatcher.invalidate();
        CubePos cubePos = cubeWatcher.getCubePos();
        cubeWatcher.updateInhabitedTime();
        this.tickableCubeTracker.remove(cubeWatcher);
        CubeWatcher removed = (CubeWatcher) this.cubeWatchers.remove(cubePos.getX(), cubePos.getY(), cubePos.getZ());
        if (!$assertionsDisabled && removed != cubeWatcher) {
            throw new AssertionError("Removed unexpected cube watcher");
        }
        this.cubeWatchersToUpdate.remove(cubeWatcher);
        this.cubesToGenerate.remove(cubeWatcher);
        this.cubesToSendToClients.remove(cubeWatcher);
        if (cubeWatcher.getCube() != null) {
            cubeWatcher.getCube().getTickets().remove(cubeWatcher);
        }
    }

    public void removeEntry(ColumnWatcher entry) {
        ChunkPos pos = entry.func_187264_a();
        entry.func_187279_c();
        this.columnWatchers.remove(pos.field_77276_a, pos.field_77275_b);
        this.columnsToGenerate.remove(entry);
        this.columnsToSendToClients.remove(entry);
        this.columnWatchersToUpdate.remove(entry);
    }

    public void scheduleSendCubeToPlayer(Cube cube, EntityPlayerMP player) {
        ObjectOpenHashSet<Cube> cubes = (ObjectOpenHashSet) this.cubesToSend.computeIfAbsent(player, k -> {
            return new ObjectOpenHashSet(1024);
        });
        cubes.add(cube);
    }

    public void removeSchedulesSendCubeToPlayer(Cube cube, EntityPlayerMP player) {
        this.cubesToSend.remove(player, cube);
    }

    @Nullable
    public CubeWatcher getCubeWatcher(CubePos pos) {
        return (CubeWatcher) this.cubeWatchers.get(pos.getX(), pos.getY(), pos.getZ());
    }

    @Nullable
    public ColumnWatcher getColumnWatcher(ChunkPos pos) {
        return (ColumnWatcher) this.columnWatchers.get(pos.field_77276_a, pos.field_77275_b);
    }

    public boolean contains(CubePos coords) {
        return this.cubeWatchers.get(coords.getX(), coords.getY(), coords.getZ()) != null;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/PlayerCubeMap$PlayerWrapper.class */
    private static final class PlayerWrapper {
        final EntityPlayerMP playerEntity;
        private double managedPosY;

        PlayerWrapper(EntityPlayerMP player) {
            this.playerEntity = player;
        }

        void updateManagedPos() {
            this.playerEntity.field_71131_d = this.playerEntity.field_70165_t;
            this.managedPosY = this.playerEntity.field_70163_u;
            this.playerEntity.field_71132_e = this.playerEntity.field_70161_v;
        }

        int getManagedCubePosX() {
            return Coords.blockToCube(this.playerEntity.field_71131_d);
        }

        int getManagedCubePosY() {
            return Coords.blockToCube(this.managedPosY);
        }

        int getManagedCubePosZ() {
            return Coords.blockToCube(this.playerEntity.field_71132_e);
        }

        CubePos getManagedCubePos() {
            return new CubePos(getManagedCubePosX(), getManagedCubePosY(), getManagedCubePosZ());
        }

        boolean cubePosChanged() {
            return (Coords.blockToCube(this.playerEntity.field_70165_t) == getManagedCubePosX() && Coords.blockToCube(this.playerEntity.field_70163_u) == getManagedCubePosY() && Coords.blockToCube(this.playerEntity.field_70161_v) == getManagedCubePosZ()) ? false : true;
        }
    }

    public Iterator<CubeWatcher> getRandomWrappedCubeWatcherIterator(int seed) {
        return this.cubeWatchers.randomWrappedIterator(seed);
    }

    public Iterator<Cube> getCubeIterator() {
        WorldServer world = func_72688_a();
        Iterator<T> it = this.tickableCubeTracker.iterator();
        ImmutableSetMultimap<ChunkPos, ForgeChunkManager.Ticket> persistentChunksFor = ForgeChunkManager.getPersistentChunksFor(world);
        world.field_72984_F.func_76320_a("forcedChunkLoading");
        Iterator<Cube> persistentCubesIterator = ((ArrayList) persistentChunksFor.keys().stream().filter((v0) -> {
            return Objects.nonNull(v0);
        }).map(input -> {
            return world.func_72964_e(input.field_77276_a, input.field_77275_b).getLoadedCubes();
        }).collect(ArrayList::new, (v0, v1) -> {
            v0.addAll(v1);
        }, (v0, v1) -> {
            v0.addAll(v1);
        })).iterator();
        world.field_72984_F.func_76319_b();
        return new AbstractIterator<Cube>() { // from class: io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap.2
            Iterator<Cube> persistentCubes;
            final /* synthetic */ Iterator val$persistentCubesIterator;
            final /* synthetic */ Iterator val$iterator;

            AnonymousClass2() {
                it = persistentCubesIterator;
                it = it;
                this.persistentCubes = it;
            }

            boolean shouldSkip(@Nullable Cube cube) {
                if (cube == null || cube.isEmpty() || !cube.isFullyPopulated()) {
                    return true;
                }
                return false;
            }

            /* JADX INFO: renamed from: computeNext */
            public Cube m65computeNext() {
                while (this.persistentCubes != null && this.persistentCubes.hasNext()) {
                    Cube cube = this.persistentCubes.next();
                    if (!this.persistentCubes.hasNext()) {
                        this.persistentCubes = null;
                    }
                    if (!shouldSkip(cube)) {
                        return cube;
                    }
                }
                while (it.hasNext()) {
                    CubeWatcher watcher = (CubeWatcher) it.next();
                    Cube cube2 = watcher.getCube();
                    if (!shouldSkip(cube2) && watcher.hasPlayerMatchingInRange(PlayerCubeMap.NOT_SPECTATOR, 128)) {
                        return cube2;
                    }
                }
                return (Cube) endOfData();
            }
        };
    }

    /* JADX INFO: renamed from: io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap$2 */
    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/PlayerCubeMap$2.class */
    class AnonymousClass2 extends AbstractIterator<Cube> {
        Iterator<Cube> persistentCubes;
        final /* synthetic */ Iterator val$persistentCubesIterator;
        final /* synthetic */ Iterator val$iterator;

        AnonymousClass2() {
            it = persistentCubesIterator;
            it = it;
            this.persistentCubes = it;
        }

        boolean shouldSkip(@Nullable Cube cube) {
            if (cube == null || cube.isEmpty() || !cube.isFullyPopulated()) {
                return true;
            }
            return false;
        }

        /* JADX INFO: renamed from: computeNext */
        public Cube m65computeNext() {
            while (this.persistentCubes != null && this.persistentCubes.hasNext()) {
                Cube cube = this.persistentCubes.next();
                if (!this.persistentCubes.hasNext()) {
                    this.persistentCubes = null;
                }
                if (!shouldSkip(cube)) {
                    return cube;
                }
            }
            while (it.hasNext()) {
                CubeWatcher watcher = (CubeWatcher) it.next();
                Cube cube2 = watcher.getCube();
                if (!shouldSkip(cube2) && watcher.hasPlayerMatchingInRange(PlayerCubeMap.NOT_SPECTATOR, 128)) {
                    return cube2;
                }
            }
            return (Cube) endOfData();
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/PlayerCubeMap$TickableChunkContainer.class */
    public static class TickableChunkContainer {
        private XYZMap<ICube> forcedCubes;
        private final ObjectArrayList<ICube> cubes = ObjectArrayList.wrap(new ICube[65536]);
        private final Set<Chunk> columns = Collections.newSetFromMap(new IdentityHashMap());

        public void clear() {
            this.cubes.clear();
            this.columns.clear();
        }

        public void addCube(ICube cube) {
            this.cubes.add(cube);
        }

        public void addColumn(Chunk column) {
            this.columns.add(column);
        }

        public Iterable<ICube> forcedCubes() {
            return this.forcedCubes;
        }

        public ICube[] playerTickableCubes() {
            return (ICube[]) this.cubes.elements();
        }

        public Iterable<Chunk> columns() {
            return this.columns;
        }
    }
}
