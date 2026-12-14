package io.github.opencubicchunks.cubicchunks.world.level.cube;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.network.CubicNetworking;
import io.github.opencubicchunks.cubicchunks.server.level.CubeTrackingView;
import io.github.opencubicchunks.cubicchunks.server.level.CubicPlayerTracker;
import io.github.opencubicchunks.cubicchunks.server.level.CubicTicketStorage;
import io.github.opencubicchunks.cubicchunks.server.level.CubicTicketType;
import io.github.opencubicchunks.cubicchunks.util.CubicLevels;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.util.CubicSpawnMath;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.storage.CubeRegionStorage;
import io.github.opencubicchunks.cubicchunks.world.level.cube.storage.CubeWriteQueue;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.material.FluidState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Minimal 3D cube lifecycle attached through {@code MixinChunkMap}. It is kept
 * separate from the vanilla 2D ChunkMap so vanilla columns can still generate
 * while cubic support is brought up incrementally.
 */
public class CubeMap {
    public static final int MAX_LEVEL = 34;
    private static final Logger LOGGER = LoggerFactory.getLogger("cubicchunks");

    private final ServerLevel level;
    private final PalettedContainerFactory factory;
    private final Long2ObjectLinkedOpenHashMap<CubeHolder> updatingCubeMap = new Long2ObjectLinkedOpenHashMap<>();
    private final Long2ObjectLinkedOpenHashMap<CubeHolder> visibleCubeMap = new Long2ObjectLinkedOpenHashMap<>();
    private final Long2ObjectLinkedOpenHashMap<CubeHolder> pendingCubeUnloads = new Long2ObjectLinkedOpenHashMap<>();
    private final Map<Long, LevelCube> loadedCubes = new ConcurrentHashMap<>();
    /** Cubes a player is watching that are neither in memory nor on disk yet. */
    private final LongOpenHashSet pendingGeneration = new LongOpenHashSet();
    /** Cubes currently being generated off-thread, keyed by {@code CloPos.asLong()}. */
    private final Map<Long, CompletableFuture<LevelCube>> inFlight = new ConcurrentHashMap<>();
    private final ExecutorService generatorPool;
    private final CubeRegionStorage storage;
    private final CubeWriteQueue writeQueue;
    private final CubicColumnCache columnCache = new CubicColumnCache();
    private final CubicTicketStorage playerTickets = new CubicTicketStorage();
    private final int playerTrackingDistance;
    private int trackedCubesSent;
    private int trackedCubesDropped;
    private boolean spawnCubesGenerated;

    public CubeMap(ServerLevel level, Path storageDir) {
        this.level = level;
        this.factory = PalettedContainerFactory.create(level.registryAccess());
        this.storage = new CubeRegionStorage(storageDir);
        this.writeQueue = new CubeWriteQueue(this.storage);
        this.playerTrackingDistance = serverConfigCubeDistance();
        int threads = Math.max(2, Runtime.getRuntime().availableProcessors() / 2);
        this.generatorPool = Executors.newFixedThreadPool(threads, runnable -> {
            Thread thread = new Thread(runnable, "cubichunks-gen");
            thread.setDaemon(true);
            return thread;
        });
    }

    private static int serverConfigCubeDistance() {
        String value = System.getProperty("cubicchunks.cubeViewDistance");
        if (value == null) {
            value = System.getenv("CUBICCHUNKS_CUBE_VIEW_DISTANCE");
        }
        if (value != null) {
            try {
                return Math.max(1, Integer.parseInt(value));
            } catch (NumberFormatException ignored) {
                // fall through to default
            }
        }
        return 2;
    }

    /** Cubes generated per server tick, oriented to the nearest player. */
    private static int generationBudget() {
        String value = System.getProperty("cubicchunks.genBudget");
        if (value == null) {
            value = System.getenv("CUBICCHUNKS_GEN_BUDGET");
        }
        if (value != null) {
            try {
                return Math.max(1, Integer.parseInt(value));
            } catch (NumberFormatException ignored) {
                // fall through to default
            }
        }
        return 4;
    }

    public int maxLevel() {
        return MAX_LEVEL;
    }

    public CubeHolder getOrCreateHolder(long cloPos) {
        CubeHolder holder = this.updatingCubeMap.get(cloPos);
        return holder != null ? holder : new CubeHolder(cloPos, MAX_LEVEL);
    }

    public void updateCubeScheduling(long cloPos, int newLevel, CubeHolder holder, int oldLevel) {
        if (newLevel <= MAX_LEVEL) {
            if (holder == null) {
                holder = new CubeHolder(cloPos, newLevel);
            } else {
                holder.setTicketLevel(newLevel);
            }
            this.updatingCubeMap.put(cloPos, holder);
            this.visibleCubeMap.put(cloPos, holder);
        } else if (holder != null) {
            holder.setTicketLevel(newLevel);
            this.pendingCubeUnloads.put(cloPos, holder);
            this.updatingCubeMap.remove(cloPos);
            this.visibleCubeMap.remove(cloPos);
        }
    }

    public void tick() {
        if (!this.spawnCubesGenerated) {
            this.generateSpawnCubes();
            this.spawnCubesGenerated = true;
        }
        this.processGenerationQueue();
        this.drainStreamQueues();
        this.tickRandomBlocks();
        this.unloadDistantCubes();
        if (this.level.getGameTime() % 20L == 0L) {
            this.despawnDistantMobs();
            this.tickNaturalSpawn();
        }
        var iterator = this.pendingCubeUnloads.long2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            CubeHolder holder = entry.getValue();
            if (holder.getTicketLevel() > MAX_LEVEL) {
                holder.updateFutures(this, Runnable::run);
                iterator.remove();
            }
        }
        this.flushBlockUpdates();
    }

    /**
     * Generates watched-but-missing cubes off the server thread, then installs and stream
     * them on the server thread when ready. Prioritised by 3D distance to the nearest
     * player so the ground underfoot / ceiling overhead appears first. This never blocks the
     * server tick with biome/height generation (the previous synchronous version tripped the
     * watchdog inside {@code getBaseColumn}).
     */
    private void processGenerationQueue() {
        this.drainCompletedGeneration();
        if (this.pendingGeneration.isEmpty()) {
            return;
        }
        List<ServerPlayer> players = this.level.players();
        if (players.isEmpty()) {
            this.pendingGeneration.clear();
            return;
        }
        LongArrayList candidates = new LongArrayList();
        var iterator = this.pendingGeneration.iterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            if (!this.inFlight.containsKey(key) && this.hasObserver(CloPos.fromLong(key), players)) {
                candidates.add(key);
            } else {
                iterator.remove();
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        candidates.sort(Comparator.comparingDouble(key -> this.streamingPriority(players, CloPos.fromLong(key))));
        int capacity = Math.max(1, MAX_IN_FLIGHT - this.inFlight.size());
        int limit = Math.min(capacity, candidates.size());
        for (int i = 0; i < limit; i++) {
            long key = candidates.getLong(i);
            CloPos pos = CloPos.fromLong(key);
            this.pendingGeneration.remove(key);
            CompletableFuture<LevelCube> future = CompletableFuture.supplyAsync(
                    () -> this.generateCube(pos, CubeStatus.FULL), this.generatorPool);
            this.inFlight.put(key, future);
        }
    }

    private static final long MAX_INSTALL_NANOS_PER_TICK = 10_000_000L;
    private static final int MAX_AUTOSAVE_PER_TICK = 16;

    /** Installs finished background cubes and streams them to every observing player. */
    private void drainCompletedGeneration() {
        if (this.inFlight.isEmpty()) {
            return;
        }
        long deadlineNs = System.nanoTime() + MAX_INSTALL_NANOS_PER_TICK;
        int installed = 0;
        Iterator<Map.Entry<Long, CompletableFuture<LevelCube>>> it = this.inFlight.entrySet().iterator();
        while (it.hasNext()) {
            if (installed > 0 && System.nanoTime() >= deadlineNs) {
                break;
            }
            Map.Entry<Long, CompletableFuture<LevelCube>> entry = it.next();
            CompletableFuture<LevelCube> future = entry.getValue();
            if (!future.isDone()) {
                continue;
            }
            it.remove();
            long key = entry.getKey();
            CloPos pos = CloPos.fromLong(key);
            LevelCube cube;
            try {
                cube = future.join();
            } catch (RuntimeException e) {
                LOGGER.error("Cube generation failed for {}", pos, e);
                continue;
            }
            if (cube == null) {
                continue;
            }
            if (this.loadedCubes.putIfAbsent(key, cube) == null) {
                this.bindLoadedCubeBlockEntities(cube);
            }
            for (ServerPlayer player : this.getPlayers(pos)) {
                this.enqueueSend(player, pos);
            }
            installed++;
            LOGGER.debug("CUBICCHUNKS_GEN installed cube {} for {} observer(s)", pos,
                    this.getPlayers(pos).size());
        }
    }

    private static final int MAX_IN_FLIGHT = 4;
    /** Hard cap on cubes streamed to a single player per server tick. */
    private static final int MAX_CUBES_SENT_PER_TICK = 6;
    /** Vertical cube radius during normal movement (±2 cubes = ±64 blocks). */
    private static final int NORMAL_VERTICAL_DISTANCE = 2;
    /** Expanded vertical radius while falling/flying fast (±4 cubes). */
    private static final int FAST_VERTICAL_DISTANCE = 4;
    private static final double FAST_VERTICAL_THRESHOLD = 0.35D;
    /** Per-player cubes waiting to be streamed, drained at a fixed per-tick budget. */
    private final Map<UUID, LongOpenHashSet> streamQueue = new ConcurrentHashMap<>();
    /** Per-player subscribed cubes (with load/unload hysteresis). */
    private final Map<UUID, LongOpenHashSet> subscribedCubes = new ConcurrentHashMap<>();
    /** Block deltas produced this tick, flushed once per position at tick end. */
    private final Map<BlockPos, BlockState> pendingBlockUpdates = new java.util.LinkedHashMap<>();

    private boolean hasObserver(CloPos pos, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            if (this.isSubscribed(player, pos)) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code player} is currently subscribed to {@code pos} (with hysteresis). */
    public boolean isSubscribed(ServerPlayer player, CloPos pos) {
        if (player == null) {
            return false;
        }
        LongOpenHashSet subscribed = this.subscribedCubes.get(player.getUUID());
        return subscribed != null && subscribed.contains(pos.asLong());
    }

    /**
     * Priority for streaming/generation: lower is better. Favours cubes that are close
     * to a player and roughly in front of their view, so the world fills in from the
     * player outward instead of in a rigid rectangular burst.
     */
    private double streamingPriority(List<ServerPlayer> players, CloPos pos) {
        double best = Double.MAX_VALUE;
        for (ServerPlayer player : players) {
            best = Math.min(best, this.streamingPriority(player, pos));
        }
        return best;
    }

    private double streamingPriority(ServerPlayer player, CloPos pos) {
        double cx = pos.getX() * (double) LevelCube.SIZE + LevelCube.SIZE * 0.5D;
        double cy = pos.getY() * (double) LevelCube.SIZE + LevelCube.SIZE * 0.5D;
        double cz = pos.getZ() * (double) LevelCube.SIZE + LevelCube.SIZE * 0.5D;
        var look = player.getLookAngle();
        return io.github.opencubicchunks.cubicchunks.util.CubicStreamMath.score(
                cx - player.getX(), cy - player.getY(), cz - player.getZ(),
                look.x, look.y, look.z);
    }

    private void enqueueSend(ServerPlayer player, CloPos pos) {
        if (player == null) {
            return;
        }
        this.streamQueue.computeIfAbsent(player.getUUID(), key -> new LongOpenHashSet()).add(pos.asLong());
    }

    /**
     * Streams a bounded number of queued cubes to each player per tick, ordered by
     * distance + look direction. This replaces the old rectangular dump of up to 125
     * cubes in a single tick.
     */
    private void drainStreamQueues() {
        if (this.streamQueue.isEmpty()) {
            return;
        }
        List<ServerPlayer> players = this.level.players();
        if (players.isEmpty()) {
            this.streamQueue.clear();
            return;
        }
        for (ServerPlayer player : players) {
            LongOpenHashSet queue = this.streamQueue.get(player.getUUID());
            if (queue == null || queue.isEmpty()) {
                continue;
            }
            CubeTrackingView view = ((CubicPlayerTracker) player).cubicchunks$getCubeTrackingView();
            List<CloPos> batch = new ArrayList<>(queue.size());
            for (long key : queue) {
                batch.add(CloPos.fromLong(key));
            }
            batch.sort(Comparator.comparingDouble(pos -> this.streamingPriority(player, pos)));
            int sent = 0;
            for (CloPos pos : batch) {
                if (sent >= MAX_CUBES_SENT_PER_TICK) {
                    break;
                }
                long key = pos.asLong();
                if (view == null || !this.isSubscribed(player, pos)) {
                    queue.remove(key); // player moved away before it was sent
                    continue;
                }
                LevelCube cube = this.loadedCubes.get(key);
                if (cube == null) {
                    queue.remove(key);
                    this.pendingGeneration.add(key);
                    continue;
                }
                CubicNetworking.sendCube(player, cube);
                this.trackedCubesSent++;
                queue.remove(key);
                sent++;
            }
        }
    }

    public boolean hasLoadedCube(CloPos pos) {
        return this.loadedCubes.containsKey(pos.asLong());
    }

    public LevelCube peekLoadedCube(CloPos pos) {
        return this.loadedCubes.get(pos.asLong());
    }

    public int pendingGenerationCount() {
        return this.pendingGeneration.size();
    }

    public void saveAll(boolean flush) {
        int queued = 0;
        int limit = flush ? Integer.MAX_VALUE : MAX_AUTOSAVE_PER_TICK;
        for (LevelCube cube : this.loadedCubes.values()) {
            if (queued >= limit) {
                break;
            }
            if (!cube.isDirty()) {
                continue;
            }
            try {
                this.writeQueue.queue(cube, this.level.registryAccess());
                cube.setDirty(false);
                queued++;
            } catch (RuntimeException e) {
                LOGGER.error("Failed to serialize cube {}", cube.getCloPos(), e);
            }
        }
        if (flush) {
            this.writeQueue.flush();
        }
        if (queued > 0 || flush) {
            LOGGER.info("CUBICCHUNKS_SAVE queued {} dirty cube writes (flush={}, pending={})",
                    queued, flush, this.writeQueue.pendingCount());
        }
    }

    /**
     * Frees cubes nobody is watching to keep server memory bounded. Dirty cubes are queued
     * for persistence first. Capped per tick so unloading never causes a hitch.
     */
    private void unloadDistantCubes() {
        if (this.level.players().isEmpty() || this.loadedCubes.size() <= 128) {
            return;
        }
        int unloaded = 0;
        var iterator = this.loadedCubes.entrySet().iterator();
        while (iterator.hasNext() && unloaded < 24) {
            Map.Entry<Long, LevelCube> entry = iterator.next();
            long key = entry.getKey();
            if (this.inFlight.containsKey(key)) {
                continue;
            }
            CloPos pos = CloPos.fromLong(key);
            if (!this.getPlayers(pos).isEmpty()) {
                continue;
            }
            LevelCube cube = entry.getValue();
            if (cube.isDirty()) {
                try {
                    this.writeQueue.queue(cube, this.level.registryAccess());
                    cube.setDirty(false);
                } catch (RuntimeException e) {
                    LOGGER.error("Failed to serialize cube {} on unload", pos, e);
                }
            }
            iterator.remove();
            unloaded++;
        }
    }

    public void tickRandomBlocks() {
        if (this.loadedCubes.isEmpty()) {
            return;
        }
        RandomSource random = RandomSource.create(this.level.getSeed() ^ this.level.getGameTime());
        int minY = this.level.getMinY();
        int maxY = this.level.getMaxY();
        for (LevelCube cube : this.loadedCubes.values()) {
            int baseY = cube.getCloPos().getY() * LevelCube.SIZE;
            // Vanilla ServerLevel.tickChunk already random-ticks every section inside
            // [minY, maxY). Ticking those cubes here as well doubles the random-tick rate
            // on the surface (e.g. leaves decay and drop saplings/sticks on their own), so
            // skip any cube that lies entirely within the vanilla range.
            if (baseY >= minY && baseY + LevelCube.SIZE <= maxY) {
                continue;
            }
            if (this.playerTickets.getSimulationLevel(cube.getCloPos()) <= 31) {
                this.randomTickCube(cube, random);
            }
        }
    }

    public void randomTickCube(LevelCube cube, RandomSource random) {
        forEachRandomTickPosition(cube, random, 3, (pos, state) -> {
            if (!state.isAir() && state.isRandomlyTicking()) {
                state.randomTick(this.level, pos, random);
            }
        });
    }

    /** Testable 3D random-tick selector: emits world positions for arbitrary cube Y. */
    public static void forEachRandomTickPosition(LevelCube cube, RandomSource random, int perSection,
                                                 BiConsumer<BlockPos, BlockState> consumer) {
        CloPos pos = cube.getCloPos();
        int baseX = pos.getX() * LevelCube.SIZE;
        int baseY = pos.getY() * LevelCube.SIZE;
        int baseZ = pos.getZ() * LevelCube.SIZE;
        int sections = LevelCube.SECTIONS_PER_AXIS;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int sy = 0; sy < sections; sy++) {
            for (int sz = 0; sz < sections; sz++) {
                for (int sx = 0; sx < sections; sx++) {
                    for (int i = 0; i < perSection; i++) {
                        int lx = random.nextInt(16);
                        int ly = random.nextInt(16);
                        int lz = random.nextInt(16);
                        int cx = sx * 16 + lx;
                        int cy = sy * 16 + ly;
                        int cz = sz * 16 + lz;
                        mutable.set(baseX + cx, baseY + cy, baseZ + cz);
                        consumer.accept(mutable, cube.getBlockState(cx, cy, cz));
                    }
                }
            }
        }
    }

    public LevelCube getOrGenerateCube(CloPos pos) {
        long key = pos.asLong();
        LevelCube cube = this.loadedCubes.get(key);
        if (cube != null) {
            return cube;
        }
        try {
            cube = this.storage.load(pos, this.factory, this.level.registryAccess());
        } catch (IOException e) {
            LOGGER.error("Failed to load cube {}", pos, e);
        }
        if (cube == null) {
            cube = this.generateCube(pos, CubeStatus.FULL);
        }
        this.loadedCubes.put(key, cube);
        this.bindLoadedCubeBlockEntities(cube);
        return cube;
    }

    public LevelCube getOrLoadCube(CloPos pos) {
        long key = pos.asLong();
        LevelCube cube = this.loadedCubes.get(key);
        if (cube != null) {
            return cube;
        }
        try {
            cube = this.storage.load(pos, this.factory, this.level.registryAccess());
        } catch (IOException e) {
            LOGGER.error("Failed to load cube {}", pos, e);
        }
        if (cube != null) {
            this.loadedCubes.put(key, cube);
            this.bindLoadedCubeBlockEntities(cube);
        }
        return cube;
    }

    public LevelCube generateCube(CloPos pos, CubeStatus requestedStatus) {
        LevelCube cube = new LevelCube(pos, this.factory);
        ServerChunkCache chunkCache = (ServerChunkCache) this.level.getChunkSource();
        ChunkGenerator generator = chunkCache.getGenerator();
        RandomState randomState = chunkCache.randomState();
        NoiseBiomeResolver biomeResolver = generator.getBiomeSource()
                .createResolver(randomState.createClimateSampler(SamplerContext.EMPTY_UNCACHED));
        int minY = this.level.getMinY();
        int maxY = this.level.getMaxY();
        BlockState defaultBlock = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        int originX = pos.getX() * LevelCube.SIZE;
        int originY = pos.getY() * LevelCube.SIZE;
        int originZ = pos.getZ() * LevelCube.SIZE;

        // Biomes: one climate sample per 4x4x4 biome cell of each section.
        for (int bx = 0; bx < LevelCube.SIZE; bx += 4) {
            for (int by = 0; by < LevelCube.SIZE; by += 4) {
                for (int bz = 0; bz < LevelCube.SIZE; bz += 4) {
                    int quartX = (originX + bx) >> 2;
                    int quartY = (originY + by) >> 2;
                    int quartZ = (originZ + bz) >> 2;
                    cube.setNoiseBiome(bx, by, bz, biomeResolver.getNoiseBiome(quartX, quartY, quartZ));
                }
            }
        }

        // Terrain: reuse the vanilla column generator inside the build range and
        // extend deterministically below/above it (deepslate/stone below, air above).
        // Surface strata (grass/dirt/sand) are derived from the topmost solid block
        // of each column so the result looks natural even beyond the vanilla range.
        int seaLevel = generator.getSeaLevel();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState sand = Blocks.SAND.defaultBlockState();
        boolean fullyAbove = originY >= maxY;
        boolean fullyBelow = originY + LevelCube.SIZE <= minY;
        if (!fullyAbove) {
            CubicColumnCache.ColumnData cachedColumn = null;
            if (!fullyBelow) {
                cachedColumn = this.columnCache.get(pos.getX(), pos.getZ());
                if (cachedColumn == null) {
                    int colCount = LevelCube.SIZE * LevelCube.SIZE;
                    NoiseColumn[] cols = new NoiseColumn[colCount];
                    int[] surfaces = new int[colCount];
                    for (int cx = 0; cx < LevelCube.SIZE; cx++) {
                        for (int cz = 0; cz < LevelCube.SIZE; cz++) {
                            int idx = cx * LevelCube.SIZE + cz;
                            NoiseColumn column = generator.getBaseColumn(originX + cx, originZ + cz, this.level, randomState);
                            cols[idx] = column;
                            surfaces[idx] = findSurface(column, minY, maxY);
                        }
                    }
                    cachedColumn = new CubicColumnCache.ColumnData(cols, surfaces);
                    this.columnCache.put(pos.getX(), pos.getZ(), cachedColumn);
                }
            }
            for (int x = 0; x < LevelCube.SIZE; x++) {
                for (int z = 0; z < LevelCube.SIZE; z++) {
                    NoiseColumn column = null;
                    int surfaceY = Integer.MIN_VALUE;
                    if (cachedColumn != null) {
                        int idx = x * LevelCube.SIZE + z;
                        column = cachedColumn.columns()[idx];
                        surfaceY = cachedColumn.surfaceY()[idx];
                    }
                    boolean underwater = surfaceY < seaLevel - 1;
                    for (int y = 0; y < LevelCube.SIZE; y++) {
                        int worldY = originY + y;
                        BlockState state;
                        if (worldY >= maxY) {
                            continue;
                        } else if (worldY < minY) {
                            // Infinite sub-surface: deterministic 3D noise carves caves so the
                            // underground stays interesting well below the vanilla floor.
                            double cave = valueNoise3((originX + x) * 0.11D, worldY * 0.11D,
                                    (originZ + z) * 0.11D, this.level.getSeed());
                            state = cave > 0.70D ? Blocks.AIR.defaultBlockState()
                                    : (worldY < 0 ? deepslate : defaultBlock);
                        } else {
                            state = column.getBlock(worldY);
                            if (state == null) {
                                // MC 26.4 encodes the default solid block as a null entry
                                // (NoiseColumn.SOLID == null); resolve it to a real state.
                                state = worldY < 0 ? deepslate : defaultBlock;
                            }
                        }
                        if (!state.isAir() && state.getFluidState().isEmpty()) {
                            int depth = surfaceY - worldY;
                            if (depth == 0) {
                                state = underwater ? sand : grass;
                            } else if (depth > 0 && depth <= 3) {
                                state = underwater ? sand : dirt;
                            } else if (worldY < 0) {
                                state = deepslate;
                            }
                        }
                        if (!state.isAir()) {
                            cube.setBlockState(x, y, z, state);
                        }
                    }
                }
            }
        }
        if (CubicChunksConfig.get().enable3DVegetation()) {
            decorateCube(cube, RandomSource.create(cubeSeed(this.level.getSeed(), pos)));
        }
        CubicChunksConfig config = CubicChunksConfig.get();
        decorateUnderground(cube, this.level.getSeed(), minY, config.undergroundOreDensity());
        CubicUndergroundBiomes.decorate(cube, this.level.getSeed(), config.generateUndergroundBiomes(),
                this.undergroundBiomeHolders());
        CubicUndergroundStructures.generate(cube, this.level.getSeed(),
                config.generateUndergroundStructures(), config.undergroundStructureFrequency());
        cube.setStatus(CubeStatus.FULL);
        return cube;
    }

    /** Resolves the four underground biome holders; missing ones stay {@code null} (skipped). */
    private Holder<Biome>[] undergroundBiomeHolders() {
        net.minecraft.core.Registry<Biome> registry = this.level.registryAccess().lookupOrThrow(Registries.BIOME);
        @SuppressWarnings("unchecked")
        Holder<Biome>[] holders = new Holder[CubicUndergroundBiomes.Type.values().length];
        holders[CubicUndergroundBiomes.Type.DEEP_DARK.ordinal()] = registry.get(Biomes.DEEP_DARK).orElse(null);
        holders[CubicUndergroundBiomes.Type.DRIPSTONE_CAVES.ordinal()] = registry.get(Biomes.DRIPSTONE_CAVES).orElse(null);
        holders[CubicUndergroundBiomes.Type.LUSH_CAVES.ordinal()] = registry.get(Biomes.LUSH_CAVES).orElse(null);
        holders[CubicUndergroundBiomes.Type.SULFUR_CAVES.ordinal()] = registry.get(Biomes.SULFUR_CAVES).orElse(null);
        holders[CubicUndergroundBiomes.Type.CLASSIC_CAVES.ordinal()] = registry.get(Biomes.PLAINS).orElse(null);
        return holders;
    }

    /** Replaces some solid deep/underground blocks with 3D geological pockets and ore veins. */
    private static void decorateUnderground(LevelCube cube, long seed, int minY, double oreDensity) {
        int size = LevelCube.SIZE;
        CloPos cpos = cube.getCloPos();
        int originX = cpos.getX() * size;
        int originY = cpos.getY() * size;
        int originZ = cpos.getZ() * size;
        for (int y = 0; y < size; y++) {
            int worldY = originY + y;
            if (worldY >= minY) {
                // Only decorate below the vanilla build range; the band [minY, maxY) is
                // generated natively by Minecraft and must not be overwritten here.
                continue;
            }
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    BlockState base = cube.getBlockState(x, y, z);
                    if (!(base.is(Blocks.DEEPSLATE) || base.is(Blocks.STONE))) {
                        continue;
                    }
                    BlockState replaced = pickUnderground(worldY, originX + x, originZ + z, seed, oreDensity);
                    if (replaced != null) {
                        cube.setBlockState(x, y, z, replaced);
                    }
                }
            }
        }
    }

    /** Deterministic underground material for a solid block at the given world position. */
    public static BlockState pickUnderground(int worldY, int worldX, int worldZ, long seed) {
        return pickUnderground(worldY, worldX, worldZ, seed, 1.0D);
    }

    /**
     * As {@link #pickUnderground(int, int, int, long)} but scaling ore-vein attempts by
     * {@code oreDensity} (0 = none, 1 = default, up to 5). Only the veins are scaled; the
     * geological pockets are unaffected.
     */
    public static BlockState pickUnderground(int worldY, int worldX, int worldZ, long seed, double oreDensity) {
        boolean deep = worldY < 0;
        double pocket = valueNoise3(worldX * 0.045D, worldY * 0.045D, worldZ * 0.045D, seed ^ 0x1111L);
        if (pocket > 0.86D) {
            double pick = valueNoise3(worldX * 0.3D, worldY * 0.3D, worldZ * 0.3D, seed ^ 0x2222L);
            if (deep) {
                if (pick < 0.5D) {
                    return Blocks.TUFF.defaultBlockState();
                }
                if (pick < 0.75D) {
                    return Blocks.GRAVEL.defaultBlockState();
                }
                return Blocks.BLACKSTONE.defaultBlockState();
            }
            if (pick < 0.3D) {
                return Blocks.GRANITE.defaultBlockState();
            }
            if (pick < 0.55D) {
                return Blocks.DIORITE.defaultBlockState();
            }
            if (pick < 0.8D) {
                return Blocks.ANDESITE.defaultBlockState();
            }
            return Blocks.GRAVEL.defaultBlockState();
        }
        if (vein(worldX, worldY, worldZ, seed, 0xA1, 0.93D, oreDensity)) {
            return ore(deep, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE);
        }
        if (vein(worldX, worldY, worldZ, seed, 0xA2, 0.93D, oreDensity)) {
            return ore(deep, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE);
        }
        if (vein(worldX, worldY, worldZ, seed, 0xA3, 0.93D, oreDensity)) {
            return ore(deep, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE);
        }
        if (vein(worldX, worldY, worldZ, seed, 0xA4, 0.95D, oreDensity)) {
            return ore(deep, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE);
        }
        if (vein(worldX, worldY, worldZ, seed, 0xA5, 0.95D, oreDensity)) {
            return ore(deep, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE);
        }
        double precious = worldY < -32 ? 0.93D : 0.97D;
        if (vein(worldX, worldY, worldZ, seed, 0xA6, precious, oreDensity)) {
            return ore(deep, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
        }
        if (vein(worldX, worldY, worldZ, seed, 0xA7, precious, oreDensity)) {
            return ore(deep, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE);
        }
        if (vein(worldX, worldY, worldZ, seed, 0xA8, 0.99D, oreDensity)) {
            return ore(deep, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
        }
        return null;
    }

    private static boolean vein(int x, int y, int z, long seed, int salt, double threshold) {
        return valueNoise3(x * 0.18D, y * 0.18D, z * 0.18D, seed ^ salt) > threshold;
    }

    /**
     * Density-scaled vein test: runs {@code floor(density)} deterministic attempts plus one
     * fractional attempt (gated by a deterministic roll), so 0.0 disables veins, 1.0 is the
     * default and values up to 5.0 multiply vein frequency.
     */
    private static boolean vein(int x, int y, int z, long seed, int salt, double threshold, double density) {
        if (density <= 0.0D) {
            return false;
        }
        double clamped = Math.min(density, 5.0D);
        int full = (int) Math.floor(clamped);
        double fraction = clamped - full;
        for (int attempt = 0; attempt < full; attempt++) {
            if (veinOnce(x, y, z, seed, salt + attempt * 0x9E37, threshold)) {
                return true;
            }
        }
        if (fraction > 0.0D) {
            double roll = hash3(x, y, z, seed ^ (salt * 0x9E3779B1L) ^ 0xC0FFEEL);
            if (roll < fraction && veinOnce(x, y, z, seed, salt + full * 0x9E37, threshold)) {
                return true;
            }
        }
        return false;
    }

    private static boolean veinOnce(int x, int y, int z, long seed, int salt, double threshold) {
        return valueNoise3(x * 0.18D, y * 0.18D, z * 0.18D, seed ^ salt) > threshold;
    }

    private static BlockState ore(boolean deep, net.minecraft.world.level.block.Block normal,
                                  net.minecraft.world.level.block.Block deepslate) {
        return (deep ? deepslate : normal).defaultBlockState();
    }

    public static long cubeSeed(long worldSeed, CloPos pos) {
        long h = worldSeed;
        h ^= (long) pos.getX() * 341873128712L;
        h ^= (long) pos.getY() * 132897987541L;
        h ^= (long) pos.getZ() * 42317861L;
        return h;
    }

    /** Smooth deterministic 3D value noise in [0, 1); used to carve infinite caves. */
    public static double valueNoise3(double x, double y, double z, long seed) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        int z0 = (int) Math.floor(z);
        double fx = x - x0;
        double fy = y - y0;
        double fz = z - z0;
        double c000 = hash3(x0, y0, z0, seed);
        double c100 = hash3(x0 + 1, y0, z0, seed);
        double c010 = hash3(x0, y0 + 1, z0, seed);
        double c110 = hash3(x0 + 1, y0 + 1, z0, seed);
        double c001 = hash3(x0, y0, z0 + 1, seed);
        double c101 = hash3(x0 + 1, y0, z0 + 1, seed);
        double c011 = hash3(x0, y0 + 1, z0 + 1, seed);
        double c111 = hash3(x0 + 1, y0 + 1, z0 + 1, seed);
        double sx = smooth(fx);
        double sy = smooth(fy);
        double sz = smooth(fz);
        double x00 = lerp(c000, c100, sx);
        double x10 = lerp(c010, c110, sx);
        double x01 = lerp(c001, c101, sx);
        double x11 = lerp(c011, c111, sx);
        double y0v = lerp(x00, x10, sy);
        double y1v = lerp(x01, x11, sy);
        return lerp(y0v, y1v, sz);
    }

    private static double hash3(int x, int y, int z, long seed) {
        long h = seed ^ 0x9E3779B97F4A7C15L;
        h = h * 0xBF58476D1CE4E5B9L + (x & 0xFFFFFFFFL);
        h = h * 0x94D049BB133111EBL + (y & 0xFFFFFFFFL);
        h = h * 0xBF58476D1CE4E5B9L + (z & 0xFFFFFFFFL);
        h ^= h >>> 30;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 27;
        h *= 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (h >>> 11) * (1.0 / (double) (1L << 53));
    }

    private static double smooth(double t) {
        return t * t * (3.0D - 2.0D * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** Deterministic 3D vegetation pass; never writes outside the cube (no neighbor loads). */
    public static void decorateCube(LevelCube cube, RandomSource random) {
        int max = LevelCube.SIZE - 1;
        for (int x = 0; x < LevelCube.SIZE; x++) {
            for (int z = 0; z < LevelCube.SIZE; z++) {
                int top = -1;
                BlockState topState = null;
                for (int y = max; y >= 0; y--) {
                    BlockState state = cube.getBlockState(x, y, z);
                    if (!state.isAir()) {
                        top = y;
                        topState = state;
                        break;
                    }
                }
                if (top < 0 || top + 1 > max || !cube.getBlockState(x, top + 1, z).isAir()) {
                    continue;
                }
                if (topState.is(Blocks.GRASS_BLOCK)) {
                    double roll = random.nextDouble();
                    if (roll < 0.20D) {
                        cube.setBlockState(x, top + 1, z, Blocks.SHORT_GRASS.defaultBlockState());
                    } else if (roll < 0.24D) {
                        cube.setBlockState(x, top + 1, z,
                                (random.nextBoolean() ? Blocks.DANDELION : Blocks.POPPY).defaultBlockState());
                    } else if (roll < 0.255D) {
                        placeSmallTree(cube, x, top + 1, z, random);
                    }
                } else if (top < 8 && (topState.is(Blocks.DIRT) || topState.is(Blocks.STONE))
                        && random.nextDouble() < 0.02D) {
                    cube.setBlockState(x, top + 1, z, Blocks.BROWN_MUSHROOM.defaultBlockState());
                }
            }
        }
    }

    private static void placeSmallTree(LevelCube cube, int x, int baseY, int z, RandomSource random) {
        int height = 3 + random.nextInt(2);
        int max = LevelCube.SIZE - 1;
        if (baseY + height > max) {
            return;
        }
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState();
        for (int y = baseY; y < baseY + height; y++) {
            cube.setBlockState(x, y, z, log);
        }
        int crownY = baseY + height;
        for (int dy = 0; dy <= 1 && crownY + dy <= max; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    int px = x + dx;
                    int pz = z + dz;
                    if (px < 0 || px > max || pz < 0 || pz > max) {
                        continue;
                    }
                    if (cube.getBlockState(px, crownY + dy, pz).isAir()) {
                        cube.setBlockState(px, crownY + dy, pz, leaves);
                    }
                }
            }
        }
    }

    private static int findSurface(NoiseColumn column, int minY, int maxY) {
        for (int y = maxY - 1; y >= minY; y--) {
            BlockState state = column.getBlock(y);
            // A null entry denotes the default solid block in MC 26.4 (NoiseColumn.SOLID).
            if (state == null || (!state.isAir() && state.getFluidState().isEmpty())) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private void generateSpawnCubes() {
        CloPos center = CloPos.cube(0, 2, 0); // block Y 64 with 32³ cubes
        int generated = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                CloPos pos = CloPos.cube(center.getX() + dx, center.getY(), center.getZ() + dz);
                CubeHolder holder = this.getOrCreateHolder(pos.asLong());
                this.updateCubeScheduling(pos.asLong(), 0, holder, MAX_LEVEL);
                this.getOrGenerateCube(pos);
                holder.getOrScheduleFuture(CubeStatus.FULL, this);
                generated++;
            }
        }
        LOGGER.info("CUBICCHUNKS_SMOKE generated {} spawn cubes around {} in level {}",
                generated, center, this.level.dimension().identifier());
    }

    /**
     * Lightweight 3D natural spawn pass for cubic terrain (outside the vanilla range).
     * Mobs only appear in the spherical shell {@code [24, 64]} around a player, inside a
     * cube that is already loaded, on a solid floor with no block light, and only while
     * that player is under the per-player mob cap within 80 blocks. Together with
     * {@link #despawnDistantMobs()} this keeps infinite vertical caves from filling up
     * with entities.
     */
    private void tickNaturalSpawn() {
        if (!CubicLevels.isCubicLevel(this.level)) {
            return;
        }
        List<ServerPlayer> players = this.level.players();
        if (players.isEmpty() || this.loadedCubes.isEmpty()) {
            return;
        }
        ServerChunkCache chunkCache = (ServerChunkCache) this.level.getChunkSource();
        ChunkGenerator generator = chunkCache.getGenerator();
        StructureManager structures = this.level.structureManager();
        RandomSource random = this.level.getRandom();
        int minY = this.level.getMinY();
        int maxY = this.level.getMaxY();
        List<Entity> allEntities = new ArrayList<>();
        for (Entity entity : this.level.getAllEntities()) {
            allEntities.add(entity);
        }
        for (ServerPlayer player : players) {
            if (!CubicSpawnMath.belowMobCap(this.countMobsWithin(player, allEntities))) {
                continue;
            }
            for (int attempt = 0; attempt < SPAWN_ATTEMPTS_PER_PASS; attempt++) {
                double dx = random.nextDouble() * 2.0D - 1.0D;
                double dy = random.nextDouble() * 2.0D - 1.0D;
                double dz = random.nextDouble() * 2.0D - 1.0D;
                double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (length < 1.0E-4D) {
                    continue;
                }
                double radius = CubicSpawnMath.SPAWN_MIN
                        + random.nextDouble() * (CubicSpawnMath.SPAWN_MAX - CubicSpawnMath.SPAWN_MIN);
                double ox = dx / length * radius;
                double oy = dy / length * radius;
                double oz = dz / length * radius;
                if (!CubicSpawnMath.withinSpawnShell(ox, oy, oz)) {
                    continue;
                }
                int x = Mth.floor(player.getX() + ox);
                int y = Mth.floor(player.getY() + oy);
                int z = Mth.floor(player.getZ() + oz);
                if (y >= minY && y < maxY) {
                    continue; // in-range spawning stays with vanilla
                }
                BlockPos pos = new BlockPos(x, y, z);
                LevelCube cube = this.loadedCubes.get(this.cloPosForBlock(pos).asLong());
                if (cube == null) {
                    continue;
                }
                BlockPos below = pos.below();
                if (!this.loadedCubes.containsKey(this.cloPosForBlock(below).asLong())) {
                    continue; // avoid forcing a synchronous cube load just to read the floor
                }
                if (!this.level.getBlockState(pos).isAir()
                        || !this.level.getBlockState(below).isSolidRender()) {
                    continue;
                }
                int blockLight = cube.getBlockLightAt(x & (LevelCube.SIZE - 1), y & (LevelCube.SIZE - 1),
                        z & (LevelCube.SIZE - 1));
                if (blockLight > 7) {
                    continue; // lit caves don't spawn monsters
                }
                try {
                    WeightedList<MobSpawnSettings.SpawnerData> mobs =
                            generator.getMobsAt(this.level, structures, MobCategory.MONSTER, pos);
                    Optional<MobSpawnSettings.SpawnerData> pick = mobs.getRandom(random);
                    if (pick.isEmpty()) {
                        continue;
                    }
                    EntityType<?> type = pick.get().type();
                    if (type.spawn(this.level, pos, EntitySpawnReason.NATURAL) != null) {
                        break; // at most one mob per player per pass
                    }
                } catch (RuntimeException e) {
                    // Never let a single spawn sample crash the server tick.
                    LOGGER.debug("Skipping cubic spawn at {}", pos, e);
                }
            }
        }
    }

    private static final int SPAWN_ATTEMPTS_PER_PASS = 8;

    private int countMobsWithin(ServerPlayer player, List<Entity> allEntities) {
        double radiusSq = (double) CubicSpawnMath.DESPAWN_RADIUS * CubicSpawnMath.DESPAWN_RADIUS;
        int count = 0;
        for (Entity entity : allEntities) {
            if (!(entity instanceof Mob)) {
                continue;
            }
            double dx = entity.getX() - player.getX();
            double dy = entity.getY() - player.getY();
            double dz = entity.getZ() - player.getZ();
            if (dx * dx + dy * dy + dz * dz <= radiusSq) {
                count++;
            }
        }
        return count;
    }

    /**
     * Despawns non-persistent mobs that live outside the vanilla range and are farther than 80
     * blocks (3D) from every player, or whose cube is no longer loaded. Prevents infinite
     * vertical caves from accumulating entities and spiking CPU/RAM.
     */
    private void despawnDistantMobs() {
        int minY = this.level.getMinY();
        int maxY = this.level.getMaxY();
        List<ServerPlayer> players = this.level.players();
        for (Entity entity : this.level.getAllEntities()) {
            if (!(entity instanceof Mob mob)) {
                continue;
            }
            if (mob.getY() >= minY && mob.getY() < maxY) {
                continue; // inside the vanilla range: normal despawn rules apply
            }
            if (mob.hasCustomName() || mob.isPersistenceRequired() || mob.isPassenger()) {
                continue;
            }
            boolean keep = false;
            CloPos clo = this.cloPosForBlock(mob.blockPosition());
            if (this.loadedCubes.containsKey(clo.asLong())) {
                for (ServerPlayer player : players) {
                    double dx = player.getX() - mob.getX();
                    double dy = player.getY() - mob.getY();
                    double dz = player.getZ() - mob.getZ();
                    if (dx * dx + dy * dy + dz * dz <= 80.0D * 80.0D) {
                        keep = true;
                        break;
                    }
                }
            }
            if (!keep) {
                mob.discard();
            }
        }
    }

    public int loadedCubeCount() {
        return this.visibleCubeMap.size();
    }

    public LevelCube getOrCreateCubeForBlock(BlockPos pos) {
        int shift = io.github.opencubicchunks.cc_core.api.CubicConstants.SIZE_BITS;
        return this.getOrGenerateCube(CloPos.cube(pos.getX() >> shift, pos.getY() >> shift, pos.getZ() >> shift));
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        LevelCube cube = this.getOrCreateCubeForBlock(pos);
        return cube.getBlockEntity(pos);
    }

    public void setBlockEntity(BlockEntity blockEntity) {
        LevelCube cube = this.getOrCreateCubeForBlock(blockEntity.getBlockPos());
        blockEntity.setLevel(this.level);
        blockEntity.clearRemoved();
        cube.setBlockEntity(blockEntity);
        CubeTickingBlockEntity.register(this.level, cube, blockEntity);
    }

    private void bindLoadedCubeBlockEntities(LevelCube cube) {
        for (BlockEntity be : cube.getBlockEntities().values()) {
            be.setLevel(this.level);
            be.clearRemoved();
            CubeTickingBlockEntity.register(this.level, cube, be);
        }
    }

    public void removeBlockEntity(BlockPos pos) {
        LevelCube cube = this.getOrCreateCubeForBlock(pos);
        cube.removeBlockEntity(pos);
    }

    public BlockState getBlockState(BlockPos pos) {
        LevelCube cube = this.getOrCreateCubeForBlock(pos);
        return cube.getBlockState(local(pos.getX()), local(pos.getY()), local(pos.getZ()));
    }

    public PalettedContainerFactory getFactory() {
        return this.factory;
    }

    public Holder<Biome> getBiome(BlockPos pos) {
        LevelCube cube = this.getOrCreateCubeForBlock(pos);
        return cube.getBiomeAt(local(pos.getX()), local(pos.getY()), local(pos.getZ()));
    }

    public CloPos cloPosForBlock(BlockPos pos) {
        int shift = CubicConstants.SIZE_BITS;
        return CloPos.cube(pos.getX() >> shift, pos.getY() >> shift, pos.getZ() >> shift);
    }

    public void updatePlayerPosition(ServerPlayer player) {
        CloPos center = this.cloPosForBlock(player.blockPosition());
        int horizontal = this.playerTrackingDistance;
        int vertical = Math.abs(player.getDeltaMovement().y) > FAST_VERTICAL_THRESHOLD
                ? FAST_VERTICAL_DISTANCE : NORMAL_VERTICAL_DISTANCE;
        CubeTrackingView oldView = ((CubicPlayerTracker) player).cubicchunks$getCubeTrackingView();
        CubeTrackingView newView = CubeTrackingView.of(center.getX(), center.getY(), center.getZ(),
                horizontal, vertical);
        if (oldView != null && oldView.centerX() == center.getX() && oldView.centerY() == center.getY()
                && oldView.centerZ() == center.getZ()
                && oldView.horizontalDistance() == horizontal
                && oldView.verticalDistance() == vertical) {
            return;
        }
        // Load at (H, V); only unload once a cube leaves (H+1, V+1). This hysteresis keeps
        // border cubes subscribed while walking back and forth across a 32-block edge.
        CubeTrackingView unloadView = CubeTrackingView.of(center.getX(), center.getY(), center.getZ(),
                horizontal + 1, vertical + 1);
        LongOpenHashSet subscribed = this.subscribedCubes.computeIfAbsent(player.getUUID(),
                uuid -> new LongOpenHashSet());
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.hysteresisDelta(newView, unloadView, subscribed, added::add, removed::add);
        this.applyTrackingDelta(player, added, removed);
        this.rescueFloorIfNeeded(player);
        ((CubicPlayerTracker) player).cubicchunks$setCubeTrackingView(newView);
    }

    /**
     * Correctly-guarded floor safety net. It checks both the player's current cube (if
     * outside {@code [minY, maxY)}) and the cube directly below the player, and only does
     * anything (at DEBUG level) when either is neither subscribed nor loaded; a cube that is
     * already sent at e.g. {@code Y=-1149} never triggers a forced resend.
     */
    public void rescueFloorIfNeeded(ServerPlayer player) {
        if (player == null) {
            return;
        }
        BlockPos playerPos = player.blockPosition();
        int minY = this.level.getMinY();
        int maxY = this.level.getMaxY();
        if (playerPos.getY() < minY || playerPos.getY() >= maxY) {
            this.rescueCubeIfNeeded(player, this.cloPosForBlock(playerPos));
        }
        BlockPos belowPos = playerPos.below();
        if (belowPos.getY() < minY || belowPos.getY() >= maxY) {
            this.rescueCubeIfNeeded(player, this.cloPosForBlock(belowPos));
        }
    }

    private void rescueCubeIfNeeded(ServerPlayer player, CloPos cubePos) {
        long key = cubePos.asLong();
        boolean subscribed = this.isSubscribed(player, cubePos);
        boolean loaded = this.loadedCubes.containsKey(key);
        if (!shouldRescueFloor(subscribed, loaded)) {
            return;
        }
        LOGGER.debug("CubicChunks: floor cube {} below {} not streamed yet; queuing rescue",
                cubePos, player.getName().getString());
        if (!subscribed) {
            this.subscribedCubes.computeIfAbsent(player.getUUID(), uuid -> new LongOpenHashSet()).add(key);
        }
        if (loaded) {
            this.enqueueSend(player, cubePos);
        } else {
            this.pendingGeneration.add(key);
        }
    }

    /** Pure decision used by {@link #rescueFloorIfNeeded}; false when the floor is tracked. */
    public static boolean shouldRescueFloor(boolean belowSubscribed, boolean belowLoaded) {
        return !(belowSubscribed && belowLoaded);
    }

    public void applyTrackingDelta(ServerPlayer player, List<CloPos> added, List<CloPos> removed) {
        for (CloPos pos : added) {
            this.playerTickets.addTicket(CubicTicketType.PLAYER, pos, 31);
            CubeHolder holder = this.getOrCreateHolder(pos.asLong());
            this.updateCubeScheduling(pos.asLong(), 31, holder, MAX_LEVEL);
            if (this.getOrLoadCube(pos) != null) {
                if (player == null) {
                    // Smoke/test path: count immediately with no real connection.
                    this.sendCubeToPlayer(null, pos);
                } else {
                    this.enqueueSend(player, pos);
                }
            } else {
                // Not in memory or on disk: hand off to the tick-oriented generation queue so
                // we never block the packet handler / server thread with noise generation.
                this.pendingGeneration.add(pos.asLong());
            }
        }
        for (CloPos pos : removed) {
            this.playerTickets.removeTicket(CubicTicketType.PLAYER, pos, 31);
            CubeHolder holder = this.updatingCubeMap.get(pos.asLong());
            this.updateCubeScheduling(pos.asLong(), MAX_LEVEL + 1, holder, 31);
            if (player != null) {
                LongOpenHashSet queue = this.streamQueue.get(player.getUUID());
                if (queue != null) {
                    queue.remove(pos.asLong());
                }
            }
            this.dropCubeFromPlayer(player, pos);
        }
    }

    public void sendCubeToPlayer(ServerPlayer player, CloPos pos) {
        this.trackedCubesSent++;
        if (player != null) {
            LevelCube cube = this.loadedCubes.get(pos.asLong());
            if (cube != null) {
                CubicNetworking.sendCube(player, cube);
            }
        }
    }

    public void dropCubeFromPlayer(ServerPlayer player, CloPos pos) {
        this.trackedCubesDropped++;
        if (player != null) {
            CubicNetworking.sendDrop(player, pos);
        }
    }

    public int trackedCubesSent() {
        return this.trackedCubesSent;
    }

    public int trackedCubesDropped() {
        return this.trackedCubesDropped;
    }

    public CubicTicketStorage playerTickets() {
        return this.playerTickets;
    }

    public List<ServerPlayer> getPlayers(CloPos pos) {
        List<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer player : this.level.players()) {
            if (this.isSubscribed(player, pos)) {
                players.add(player);
            }
        }
        return players;
    }

    public int[] simulateTracking(CloPos from, CloPos to) {
        CubeTrackingView oldView = CubeTrackingView.of(from, this.playerTrackingDistance);
        CubeTrackingView newView = CubeTrackingView.of(to, this.playerTrackingDistance);
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.difference(oldView, newView, added::add, removed::add);
        this.applyTrackingDelta(null, added, removed);
        LOGGER.info("CUBICCHUNKS_SMOKE tracking {} -> {}: added={} removed={} sentTotal={} droppedTotal={}",
                from, to, added.size(), removed.size(), this.trackedCubesSent, this.trackedCubesDropped);
        return new int[] {added.size(), removed.size()};
    }

    public FluidState getFluidState(BlockPos pos) {
        LevelCube cube = this.getOrCreateCubeForBlock(pos);
        return cube.getFluidState(local(pos.getX()), local(pos.getY()), local(pos.getZ()));
    }

    public boolean setBlock(BlockPos pos, BlockState state) {
        CloPos cloPos = this.cloPosForBlock(pos);
        LevelCube cube = this.getOrCreateCubeLightweight(cloPos);
        int lx = local(pos.getX());
        int ly = local(pos.getY());
        int lz = local(pos.getZ());
        BlockState oldState = cube.getBlockState(lx, ly, lz);
        cube.setBlockState(lx, ly, lz, state);
        if (oldState != state) {
            CubicLight.onBlockChanged(cube, lx, ly, lz, oldState, state, this::loadedCube);
            this.pendingBlockUpdates.put(pos.immutable(), state);
        }
        return true;
    }

    /** Queues a block update for an out-of-range position notified via {@code ServerLevel.sendBlockUpdated}. */
    public void blockChanged(BlockPos pos) {
        CloPos cloPos = this.cloPosForBlock(pos);
        LevelCube cube = this.loadedCubes.get(cloPos.asLong());
        if (cube == null) {
            return;
        }
        BlockState state = cube.getBlockState(local(pos.getX()), local(pos.getY()), local(pos.getZ()));
        this.pendingBlockUpdates.put(pos.immutable(), state);
    }

    /** Sends the coalesced block deltas (one packet per position + observer) at tick end. */
    public void flushBlockUpdates() {
        if (this.pendingBlockUpdates.isEmpty()) {
            return;
        }
        Map<BlockPos, BlockState> batch = new java.util.LinkedHashMap<>(this.pendingBlockUpdates);
        this.pendingBlockUpdates.clear();
        for (Map.Entry<BlockPos, BlockState> entry : batch.entrySet()) {
            this.broadcastBlockUpdate(entry.getKey(), entry.getValue());
        }
    }

    /** @return the loaded cube for a key, or {@code null} (never generates on the server thread). */
    private LevelCube loadedCube(long cloPosAsLong) {
        return this.loadedCubes.get(cloPosAsLong);
    }

    /**
     * Sends the new block state to every observing player and, as a safety net, to any
     * other player within 96 blocks (3D) so a breaking/placing player always receives the
     * confirmation even if their tracking view is momentarily stale.
     */
    private void broadcastBlockUpdate(BlockPos pos, BlockState state) {
        CloPos cloPos = this.cloPosForBlock(pos);
        List<ServerPlayer> observers = this.getPlayers(cloPos);
        boolean vanillaYRange = pos.getY() >= -2048 && pos.getY() < 2048;
        for (ServerPlayer player : observers) {
            this.sendBlockUpdateToPlayer(player, pos, state, vanillaYRange);
        }
        double radiusSq = 96.0D * 96.0D;
        for (ServerPlayer player : this.level.players()) {
            if (observers.contains(player)) {
                continue;
            }
            double dx = player.getX() - (pos.getX() + 0.5D);
            double dy = player.getY() - (pos.getY() + 0.5D);
            double dz = player.getZ() - (pos.getZ() + 0.5D);
            if (dx * dx + dy * dy + dz * dz <= radiusSq) {
                this.sendBlockUpdateToPlayer(player, pos, state, vanillaYRange);
            }
        }
    }

    private void sendBlockUpdateToPlayer(ServerPlayer player, BlockPos pos, BlockState state, boolean vanillaYRange) {
        CubicNetworking.sendBlockUpdate(player, pos, state);
        if (vanillaYRange && player.connection != null) {
            player.connection.send(new ClientboundBlockUpdatePacket(pos, state));
        }
    }

    /**
     * Returns the cube for a block write without running 3D noise on the server thread.
     * Loads from disk if present; otherwise installs a cheap base cube (deepslate below the
     * vanilla floor, air above) so the placed block is persisted and broadcast in ~0ms.
     * Any queued/in-flight generation for that cube is dropped so a worker cannot overwrite
     * the player's edit.
     */
    private LevelCube getOrCreateCubeLightweight(CloPos pos) {
        long key = pos.asLong();
        LevelCube cube = this.loadedCubes.get(key);
        if (cube != null) {
            return cube;
        }
        cube = this.getOrLoadCube(pos);
        if (cube != null) {
            return cube;
        }
        this.pendingGeneration.remove(key);
        this.inFlight.remove(key);
        cube = this.createLightweightCube(pos);
        this.loadedCubes.put(key, cube);
        this.bindLoadedCubeBlockEntities(cube);
        return cube;
    }

    private LevelCube createLightweightCube(CloPos pos) {
        LevelCube cube = new LevelCube(pos, this.factory);
        int minY = this.level.getMinY();
        int originY = pos.getY() * LevelCube.SIZE;
        BlockState fill = Blocks.DEEPSLATE.defaultBlockState();
        int size = LevelCube.SIZE;
        for (int sy = 0; sy < size; sy++) {
            int worldY = originY + sy;
            if (worldY >= minY) {
                continue; // in-range is served by the vanilla column; above the range is air
            }
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    cube.getSection(x >> 4, sy >> 4, z >> 4)
                            .setBlockState(x & 15, sy & 15, z & 15, fill);
                }
            }
        }
        cube.setStatus(CubeStatus.FULL);
        return cube;
    }

    private static int local(int coord) {
        return coord & (LevelCube.SIZE - 1);
    }
}
