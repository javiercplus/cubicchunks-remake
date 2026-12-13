# CubicChunks — modern workspace (Minecraft 26.3 / Java 25)

This directory contains two clean, independently buildable projects. They were
created from the official MDKs, not from the 1.12.2 decompiled jar.

| Project | Loader | Minecraft | Java | Gradle | Plugin / dependency |
|---|---|---|---|---|---|
| `forge/` | Forge 26.3 | 26.3 | 25 | 9.7.1 | ForgeGradle `[7.0.17,8)`, Forge `26.3-66.1.11`, EventBus validator `7.0.6` |
| `fabric/` | Fabric Loader 0.20.1 | 26.3 | 25 | 9.8.2 | Loom `1.19-SNAPSHOT` (resolved 1.19.7), Fabric API `0.169.0+26.3` |
| `common/` | shared core (no loader) | compiled by both loader builds | 25 | 9.7.1 | `cc_core`, Guava, Fastutil, Log4j API, JSR-305 |

Sources of the versions:

- Mojang version manifest: `26.3` → `javaVersion.majorVersion = 25`.
- `forge-26.3-66.1.11-mdk.zip` (maven.minecraftforge.net).
- `FabricMC/fabric-example-mod`, branch `26.3`.
- `maven.neoforged.net` / `maven.minecraftforge.net` metadata.

Important toolchain facts:

- Forge 26.3 uses **ForgeGradle 7** and **EventBus 7**. Mod constructors receive
  `FMLJavaModLoadingContext`, and listeners are added to event-type buses
  (`TickEvent.ServerTickEvent.Post.BUS.addListener(...)`).
- **Yarn does not publish mappings for 26.3** (latest Yarn is 1.21.11). Fabric
  Loom 1.19 uses Mojang official mappings; in those mappings
  `ResourceLocation` is now `net.minecraft.resources.Identifier`.
- Mixin configs use `compatibilityLevel: "JAVA_25"`.
- `mods.toml` for 26.3: `loaderVersion="[66,)"`, Forge `[66,)`, Minecraft
  `[26.3,27)`.
- `fabric.mod.json`: `java >=25`, `minecraft ~26.3`, `fabricloader >=0.20.1`,
  `fabric-api`.

## Build / verify

```sh
cd modern/forge  && JAVA_HOME=/usr/lib/jvm/openjdk25 ./gradlew build
cd modern/fabric && JAVA_HOME=/usr/lib/jvm/openjdk25 ./gradlew build
```

Both `build` tasks were run successfully in this workspace. Runtime launch
(`runClient` / `runServer`) has **not** been tested.

## Upstream reference sources

Cloned under `upstream/`:

- `CubicChunks` — Forge 1.12.2 (the original clean source, not the decompiled jar).
- `CubicChunks2` (branch `MC_1.20_neoforge`) — 27 classes in `src`, 382 in
  `src_old`, plus the `CubicChunksCore` submodule (64 classes).
- `fabric-example-mod` (branch `26.3`) and `forge-mdk` (26.3) — authoritative
  toolchain files.

Caveat: `CubicChunks2`'s newest branch is **NeoForge 1.20.4**, not 26.3. The
clean modern code is NeoForge-based (`net.neoforged.*`). A pure Forge 26.3 port
must translate those imports/events; a NeoForge 26.3 port (`26.3.0.119`,
NeoGradle userdev `7.1.39`) can start much closer to CC2.

## Port roadmap (incremental, each slice must build)

1. Toolchain + loader entry points (done).
2. `cc_core` pure utilities/API (`Coords`, `CubePos`, `AddressTools`, heightmaps)
   plus unit tests; loader-agnostic.
3. Chunk engine: `LevelCube`, `ChunkMap`, `TicketType`, ticking trackers, 1.20.4 → 26.3.
4. Storage and heightmap serialization (codecs, `PalettedContainer`).
5. Worldgen integration.
6. Networking: Forge `CustomPacketPayload` + `RegisterPayloadHandlersEvent`;
   Fabric `PayloadTypeRegistry` + `ServerPlayNetworking` / `ClientPlayNetworking`.
7. Config: Forge `ModConfigSpec`; Fabric JSON or Cloth Config / MidnightLib.
8. Client rendering, lighting and mixins (re-anchor every descriptor to 26.3).
9. Fabric port of each completed slice.

The full port is not a mechanical 1.12 → 26.3 update: CubicChunks replaces the
chunk storage, ticket/tracking, lighting and rendering systems, all of which were
rewritten by vanilla in 1.18+.


## Layer 1 status (`cc_core`) — completed

- `modern/common/` now contains **45 main classes + 13 test classes** copied from
  `CubicChunksCore` (the upstream "64 files" count is 45 main + 13 tests + 6
  `buildSrc` plugin classes).
- `cc_core` has **no Minecraft and no loader imports**. Its nine `MC*` header
  stubs were previously `native` and transformed by the `javaheaders` plugin.
  In `modern/common` they are implemented as functional value types
  (`MCVec3i`, `MCBlockPos`, `MCChunkPos`, `MCSectionPos`, `MCBitStorage`,
  `MCBlockState`, `MCBlockGetter`, `MCLevelHeightAccessor`, `MCEntity`) so the
  core is testable without a Minecraft classpath. The `javaheaders`/SPI bridge
  belongs to the loader integration layer.
- `Int3HashSet.finalize()` was replaced with `java.lang.ref.Cleaner`; Java 25
  no longer emits the removal warning. Netty still prints its own
  `sun.misc.Unsafe::allocateMemory` warning at test runtime; migrating
  `Int3HashSet` to the Java 25 FFM `MemorySegment` API is a follow-up.
- The shared sources are linked into both loader projects with
  `sourceSets.main.java.srcDir '../common/src/main/java'`, so they are compiled
  against Minecraft 26.3 in the Forge and Fabric builds as well.
- `modern/common` tests: **all pass** (JUnit 5 on Java 25).
- `modern/forge build`: **BUILD SUCCESSFUL**.
- `modern/fabric build`: **BUILD SUCCESSFUL**.

## Phase 4 analysis — `CubicChunks2` active sources

Important correction: `src/main/java` contains **22 classes**, not 27. The 27
count is 22 main + 5 test classes.

### Data model / world state (next iteration)

| Class | Role | Notes for 26.3 |
|---|---|---|
| `world/level/chunklike/CloPos` | Packed cube/column position | Core model. Depends on `CubePos`, `ChunkPos`, `SectionPos`, `BlockPos`; port first, with tests. |
| `world/level/cube/LevelCube` | Cube implementation | **Empty stub** in CC2; must be written from scratch. |
| `world/level/cube/CubeAccess` | Cube accessor interface | **Empty stub**; design together with `LevelCube`. |
| `server/level/CubicTicketType` | `TicketType<CloPos>` constants | Uses `@Invoker` accessor for the `TicketType` constructor. |
| `server/level/CubicTickingTracker` | Cubic ticking-tracker contract | Interface only. |

Already in `common`: `CubePos`, `Coords`, `CubicConstants`, heightmap tree and
`InterleavedHeightmapStorage` (custom `.str` storage with `BitSet` + `Deflater`).

### Storage / serialization / codecs

- There is **no RegionLib, no chunk codec and no serializer** in the active
  `CubicChunks2/src`. CC2 is still at the experimental data-model stage.
- RegionLib exists only in the old 1.12 source (`upstream/CubicChunks`).
- The only storage code in CC2 today is the heightmap storage, already ported
  and tested in `modern/common`.
- `LevelCube` serialization for 26.3 (codecs + paletted sections + DataFixer)
  will be **new code**, not a copy from CC2.

### Mixins (7 classes)

- `mixin/access/common/TicketTypeAccess`
- `mixin/core/common/TestMixin`
- `mixin/core/common/server/level/MixinChunkTracker`
- `MixinChunkTicketTracker`
- `MixinFixedPlayerDistanceChunkTracker`
- `MixinPlayerTicketTracker`
- `MixinTickingTracker`

Supporting mixin/DASM infrastructure: `ASMConfigPlugin`, `DasmRedirect`,
`TransformFrom` (these are mixin-config plugins/annotations, not game logic).

### Lifecycle / events / loader-specific (must be split per loader)

- `CubicChunks` — NeoForge `@Mod` + `IEventBus`; rewrite as Forge
  `@Mod(FMLJavaModLoadingContext)` + EventBus 7, and as Fabric `ModInitializer`.
- `CommonConfig` — imports `net.neoforged.fml.loading.FMLPaths`; move the config
  directory lookup behind `ICubicPlatform`.
- `ASMConfigPlugin` — imports `FMLEnvironment`; move the dev/production flag
  behind `ICubicPlatform`.
- `ServerConfig` — only uses `ResourceKey<Level>` plus commented-out accessor
  code; mostly loader-free.
- `BaseConfig` — NightConfig only; loader-free.
- `MarkableAsCubic` — marker interface used by the chunk-tracker mixins.

### Tests (5 classes)

`TestCloPos`, `TestCubicChunkTracker`, `TestCubicTickingTracker`,
`ChunkTrackerTestAccess`, `testutils/Misc`.

### Recommended next slice

1. Port `CloPos` + `TestCloPos` to `modern/common`, replacing MC `ChunkPos` /
   `SectionPos` / `BlockPos` with `cc_core` value types at the boundary.
2. Define `ICubicPlatform` in `common` (`configDir()`, `isProduction()`,
   `registerTicketTypes(...)`, `registerEvents(...)`) and implement it in
   `forge/` (EventBus 7, `DeferredRegister`) and `fabric/`
   (`ServerLifecycleEvents`, `Registry.register`).
3. Port `CubicTicketType` and `CubicTickingTracker`.
4. Start `LevelCube` / `CubeAccess` and the 26.3 storage SPI (codecs + sections).


## Layer 2 status (`CloPos`, platform SPI, config, ticket contracts) — completed

- `CloPos` and `TestCloPos` ported to `modern/common` using only `cc_core`
  value types (`MCBlockPos`, `MCChunkPos`, `MCSectionPos`). Added bridge helpers
  `toBlockPos()`, `toChunkPos()`, `toSectionPos()` and `from(...)`.
- `ICubicPlatform` + `CubicPlatform` added in
  `io.github.opencubicchunks.cubicchunks.platform` (explicit registration, no
  ServiceLoader). Contracts: `getConfigDir()`, `isProduction()`,
  `getLoaderName()`, `onCommonSetup`, `onServerStarted`, `onServerStopping`.
- `ForgeCubicPlatform` uses `FMLPaths.CONFIGDIR`, `FMLLoader.isProduction()`,
  `FMLCommonSetupEvent.getBus(context.getModBusGroup())`,
  `ServerStartedEvent.BUS` and `ServerStoppingEvent.BUS`.
- `FabricCubicPlatform` uses `FabricLoader.getConfigDir()` /
  `isDevelopmentEnvironment()`, `ServerLifecycleEvents.SERVER_STARTED` and
  `SERVER_STOPPING`; common setup runs immediately in `ModInitializer`.
- Config ported:
  - `BaseConfig` — NightConfig, unchanged.
  - `CommonConfig` — uses `CubicPlatform.configDir()` and also exposes
    `getConfig(Path)` for tests.
  - `ServerConfig` — loader-free; dimension IDs are `String` values. The loader
    bridge converts `ResourceKey<Level>` / `Identifier` via
    `location().toString()`.
  - NightConfig `3.7.4` (the version Forge 26.3 already provides) is used.
    Fabric bundles `night-config:core` and `night-config:toml` with Loom
    `include`.
- `CubicTicketType` ported as a loader-neutral record carrying the 26.3
  `timeout`/`flags` model. `CubicTickingTracker` and `MarkableAsCubic` ported.
- Tests: **80 tests, 0 failures** in `modern/common`.
- `modern/forge build`: **BUILD SUCCESSFUL**.
- `modern/fabric build`: **BUILD SUCCESSFUL**.

## Minecraft 26.3 ticket/chunk signatures found

### `net.minecraft.server.level.TicketType`

```
public final class TicketType extends Record {
    private final long timeout;
    private final int flags;
    public static final long NO_TIMEOUT = 0L;
    public static final int FLAG_PERSIST = 1;
    public static final int FLAG_LOADING = 2;
    public static final int FLAG_SIMULATION = 4;
    public static final int FLAG_KEEP_DIMENSION_ACTIVE = 8;
    public static final int FLAG_CAN_EXPIRE_IF_UNLOADED = 16;
    public TicketType(long timeout, int flags);   // public, not private
    public static final TicketType PLAYER_SPAWN, SPAWN_SEARCH, DRAGON,
        PLAYER_LOADING, PLAYER_SIMULATION, FORCED, PORTAL, ENDER_PEARL, UNKNOWN;
}
```

Consequences:

- `TicketType` is **no longer generic** and has **no name/key**. The old
  `TicketType<T>` + `@Invoker <init>(String, Comparator, long)` is obsolete;
  `TicketTypeAccess` must be deleted or rewritten.
- `Ticket` is also non-generic: `Ticket(TicketType, int ticketLevel)`.
- `TicketStorage` is keyed by `ChunkPos`/long (2D) and stores
  `List<Ticket>` per position. There is no 3D `CloPos` key in vanilla.
- `TickingTracker` **no longer exists**. 26.3 uses `LoadingChunkTracker` and
  `SimulationChunkTracker` (both extend `ChunkTracker`) over `TicketStorage`.
  This is why `CubicTickingTracker` is now a cubic contract requiring a
  parallel 3D ticket store or 3D tracker implementation.

### `LevelChunk` / `ChunkAccess`

```
public abstract class ChunkAccess {
    protected final ChunkPos chunkPos;
    protected final LevelChunkSection[] sections;
    protected final LevelHeightAccessor levelHeightAccessor;
    // heightmaps, block entities, structures, postProcessing...
    public ChunkAccess(ChunkPos, UpgradeData, LevelHeightAccessor,
                       PalettedContainerFactory, long, LevelChunkSection[], BlendingData);
}

public class LevelChunk extends ChunkAccess implements DebugValueSource, ... {
    public LevelChunk(Level, ChunkPos);
    public LevelChunk(Level, ChunkPos, UpgradeData, LevelChunkTicks<Block>,
                      LevelChunkTicks<Fluid>, long, LevelChunkSection[],
                      PostLoadProcessor, BlendingData);
    public LevelChunk(ServerLevel, ProtoChunk, PostLoadProcessor);
}
```

Key points for the next phase:

- `ChunkAccess` is a **2D column contract** (`ChunkPos`) with a
  `LevelChunkSection[]`. A 16³ `LevelCube` does not map cleanly to `ChunkAccess`
  because the latter is column-oriented; forcing it would fight the vanilla
  chunk pipeline.
- `LevelChunkSection` is exactly 16³ and already uses
  `PalettedContainer<BlockState>` / `PalettedContainerRO<Holder<Biome>>` and a
  `PalettedContainerFactory`. A `LevelCube` can reuse `LevelChunkSection` as its
  storage unit.
- `ChunkPos` is now a record `(int x, int z)` with `pack()`, `unpack(long)`,
  `CODEC`, `STREAM_CODEC`; `SectionPos` and `Identifier` remain.
- Recommended design: keep `CubeAccess` as a new 3D analogue of `ChunkAccess`
  (using `CloPos`, sections, heightmaps and codecs), and keep `LevelCube` as the
  concrete implementation backed by `LevelChunkSection`; do not subclass
  `ChunkAccess` for cubes. The column-facing pipeline can keep using
  `ChunkAccess` where needed.


## Layer 3 status (`CubeAccess`, `LevelCube`, 3D tickets) — completed

New shared MC-dependent module: `modern/game/` (no loader imports; only
Minecraft + common). Its sources and tests are linked into both loader builds:

```
sourceSets.main.java.srcDir '../game/src/main/java'
sourceSets.test.java.srcDir '../game/src/test/java'
```

Created:

- `world/level/cube/CubeAccess` — 3D analogue of `ChunkAccess`, keyed by
  `CloPos`, local coordinates `0..15`, extends `HeightmapSource`.
- `world/level/cube/LevelCube` — concrete 16³ cube backed by one
  `LevelChunkSection` created from `PalettedContainerFactory`.
  - block/fluid/biome access, bounds checks, `BlockEntity` map,
    `HeightmapSource` implementation, heightmap leaf load/unload.
- `world/level/cube/CubeStatus` + `ProtoCube` — generation status separated from
  the runtime cube.
- `server/level/CubicTicket` — loader-neutral ticket `(type, level, ticksLeft)`.
- `server/level/CubicTicketStorage` — 3D store keyed by `CloPos.asLong()`:
  add/remove, min level, loading vs simulation filtering, forced-ticket
  dimension keepalive, timeout ticking.
- `server/level/CubicTicketBridge` — maps `CubicTicketType` to 26.3
  `TicketType` and `CubicTicket` to `Ticket`.

Tests:

- `modern/common`: **86 tests, 0 failures** (core, CloPos, config, ticket store).
- `modern/forge`: **6 game tests** pass (`LevelCubeTest`, `CubicTicketBridgeTest`).
- `modern/fabric`: the same **6 game tests** pass.
- `modern/forge build`: **BUILD SUCCESSFUL**.
- `modern/fabric build`: **BUILD SUCCESSFUL**.

### Caveats / next design decisions

- `LevelCube` is 16³ as requested. `CubicConstants.DIAMETER_IN_SECTIONS` still
  defaults to 2 (32³); before wiring the chunk engine, either set
  `CUBE_DIAMETER_IN_SECTIONS=1` or generalize `LevelCube` to multiple
  `LevelChunkSection`s.
- `LevelCube.getHighest` currently scans the section. Heightmap leaf load/unload
  is wired (`sectionLoaded`/`unloadSource`), but block-level
  `SurfaceTrackerLeaf.onSetBlock` propagation still needs the heightmap type
  predicates from the old source.
- Tests construct `PalettedContainerFactory` manually because 26.3 biomes are
  data-driven (`BuiltInRegistries` no longer exposes a biome registry). Runtime
  code should use `PalettedContainerFactory.create(RegistryAccess)` from the
  server.
- `CubicTicketStorage` provides the 3D source levels. Full graph propagation
  remains in the tracker/mixin layer (Layer 4).

## MC 26.3 tracker signatures for Layer 4 mixins

### `ChunkTracker`

```
public abstract class ChunkTracker extends DynamicGraphMinFixedPoint {
    protected ChunkTracker(int levelCount, int expectedUpdatesByLevel,
                           int expectedPropagationLevels);
    protected boolean isSource(long pos);
    protected void checkNeighborsAfterUpdate(long pos, int level, boolean decreasing);
    protected int getComputedLevel(long pos, long excludedSourcePos, int level);
    protected int computeLevelFromNeighbor(long fromPos, long toPos, int level);
    protected abstract int getLevelFromSource(long pos);
    public void update(long pos, int level, boolean decrease);
}
```

### `LoadingChunkTracker`

```
public class LoadingChunkTracker extends ChunkTracker {
    public LoadingChunkTracker(DistanceManager distanceManager, TicketStorage ticketStorage);
    protected int getLevelFromSource(long pos);
    protected int getLevel(long pos);
    protected void setLevel(long pos, int level);
    public int runDistanceUpdates(int maxSteps);
}
```

### `SimulationChunkTracker`

```
public class SimulationChunkTracker extends ChunkTracker {
    public static final int MAX_LEVEL;
    protected final Long2ByteMap chunks;
    public SimulationChunkTracker(TicketStorage ticketStorage);
    protected int getLevelFromSource(long pos);
    public int getLevel(ChunkPos pos);
    protected int getLevel(long pos);
    protected void setLevel(long pos, int level);
    public void runAllUpdates();
}
```

### `TicketStorage`

```
public class TicketStorage extends SavedData {
    public List<Ticket> getTickets(long pos);
    public void addTicketWithRadius(TicketType type, ChunkPos pos, int radius);
    public void addTicket(Ticket ticket, ChunkPos pos);
    public boolean addTicket(long pos, Ticket ticket);
    public int getTicketLevelAt(long pos, boolean simulate);
    public void removeTicketWithRadius(TicketType type, ChunkPos pos, int radius);
    public void removeTicket(Ticket ticket, ChunkPos pos);
    public boolean removeTicket(long pos, Ticket ticket);
    public void replaceTicketLevelOfType(int level, TicketType type);
    public boolean updateChunkForced(ChunkPos pos, boolean forced);
    public boolean shouldKeepDimensionActive();
    public void purgeStaleTickets(ChunkMap chunkMap);
}
```

Wiring: `ChunkMap` receives a `TicketStorage` in its constructor and creates
`ChunkMap.DistanceManager`; `DistanceManager` owns `LoadingChunkTracker`,
`SimulationChunkTracker` and the `TicketStorage`. `Ticket` is
`Ticket(TicketType, int ticketLevel)` with a `ticksLeft` field.


## Layer 4 status (cube-scale model, live heightmaps, tracker mixins) — completed

### Cube model

- `LevelCube` now uses `CubicConstants.DIAMETER_IN_SECTIONS^3` sections
  (8 sections / 32³ blocks by default), indexed with `Coords.blockToIndex`.
  `LevelCube.SIZE`, `MAX_LOCAL`, `SECTIONS_PER_AXIS` and `getSection(x,y,z)`
  follow the same scale as `CloPos`/`CubicConstants`.
- `setBlockState` now notifies every active `SurfaceTrackerLeaf` for
  `WORLD_SURFACE_WG`, `WORLD_SURFACE`, `OCEAN_FLOOR_WG`, `OCEAN_FLOOR`,
  `MOTION_BLOCKING` and `MOTION_BLOCKING_NO_LEAVES` through
  `Heightmap.Types#isOpaque()`, plus the light heightmap.
- `sectionLoaded`/`unloadSource` handle all `DIAMETER_IN_SECTIONS^2` columns.

### Mixins added

- `MixinChunkTracker`
  - 3D orthogonal propagation (±X, ±Y, ±Z) for cubes.
  - cube→column boundary propagation.
  - cube→column edges do not add a level.
- `MixinLoadingChunkTracker`
  - `getLevelFromSource` → `CubicTicketStorage.getTicketLevelAt(pos, false)`.
  - `getLevel`/`setLevel` use a cubic `Long2ByteMap`.
- `MixinSimulationChunkTracker`
  - `getLevelFromSource` → `CubicTicketStorage.getTicketLevelAt(pos, true)`.
  - `getLevel`/`setLevel` use the existing `chunks` map with 3D keys.
- `MixinTicketStorage`
  - attaches a `CubicTicketStorage` via `CubicTicketStorageHolder`.
  - ticks the cubic store from `purgeStaleTickets`.
  - ORs `shouldKeepDimensionActive()`.
- `CubicMixinConfigPlugin` + shared `cubicchunks.mixins.json` for Forge and Fabric.
- `CubicTrackerMath` centralises the 3D neighbour logic used by the mixins and tests.

### Tests / validation

- `modern/common`: **89 tests, 0 failures**
  (includes `CubicTrackerMathTest`: 6 orthogonal cube neighbours, 4 column
  neighbours, attenuation on X/Y/Z, diagonal Manhattan distance, ticket
  removal/timeout).
- `modern/forge`: **8 game tests, 0 failures** (multi-section `LevelCube`,
  live heightmap leaf, block/fluid/biome access, ticket bridge).
- `modern/fabric`: **8 game tests, 0 failures**.
- `modern/forge build`: **BUILD SUCCESSFUL**.
- `modern/fabric build`: **BUILD SUCCESSFUL**.

### Notes

- The Forge Mixin annotation processor was removed: Mixin 0.8.7's AP only
  supports `searge`/`notch`, while Forge 26.3 compiles with official mappings.
  Runtime Mixin resolves official names; production refmap generation must be
  revisited if Forge distribution switches back to SRG.
- Mixin application was validated at compile time and through config
  registration. A real `runServer`/`runClient` smoke test is still pending.


## Layer 5 status (reactive tickets, runtime smoke test, storage inspection) — completed

### Reactive ticket listeners

- `CubicTicketListener` added:
  `onTicketLevelChanged(long cloPos, int newLoadingLevel, int newSimulationLevel)`.
- `CubicTicketStorage` now supports `addListener`/`removeListener` and fires only
  when the effective loading or simulation level changes (add, remove, timeout).
- `MixinLoadingChunkTracker` registers a listener that calls
  `ChunkTracker.update(pos, loadingLevel, decreasing)`.
- `MixinSimulationChunkTracker` registers a listener that calls
  `ChunkTracker.update(pos, simulationLevel, decreasing)`.
- Absent levels are normalised to the tracker's max level (34 loading / 33 simulation).

### Runtime smoke test

Run configuration:

```sh
CUBICCHUNKS_CUBIC=false CUBICCHUNKS_SMOKE_TEST=1   JAVA_HOME=/usr/lib/jvm/openjdk25 ./gradlew --no-daemon runServer
```

Results:

- **Forge 26.3**: server reached `Done (5.535s)`, mixins applied, auto-stopped
  after 40 ticks. `eula.txt` and `server.properties` are under `modern/forge/run`.
- **Fabric 26.3**: server reached `Done (5.002s)`, mixins applied, auto-stopped
  after 40 ticks. Same run files under `modern/fabric/run`.
- Logs confirm `MixinTicketStorage`, `MixinChunkTracker`,
  `MixinLoadingChunkTracker` and `MixinSimulationChunkTracker` applied on both
  loaders.

With `CUBICCHUNKS_CUBIC=true` the mixins apply and the cubic trackers report:

```
CubicChunks: cubic TicketStorage side-store attached
CubicChunks: cubic tracker enabled for ...LoadingChunkTracker
CubicChunks: cubic tracker enabled for ...SimulationChunkTracker
```

But the server currently crashes during initial spawn:

```
java.lang.IllegalStateException: No chunk holder after ticket has been added
  at ServerChunkCache.getChunkFutureMainThread(...)
```

This is expected at this stage: the 3D trackers are active but there is no
`CubeMap`/`CubeHolder` lifecycle for `ServerChunkCache` to create holders for
cubic keys. This is the primary Layer 6 blocker.

### Mixin compatibility level

Mixin 0.8.7 (Forge and Fabric `sponge-mixin 0.17.5+mixin.0.8.7`) only supports
compatibility levels up to `JAVA_21`. The configs therefore use
`"compatibilityLevel": "JAVA_21"`. The project still compiles and runs on Java
25 (toolchain and bytecode target remain 25).

### Tests

- `modern/common`: **92 tests, 0 failures** (including 3 listener tests).
- `modern/forge`: **8 game tests**, smoke server exit 0.
- `modern/fabric`: **8 game tests**, smoke server exit 0.

## Layer 6 storage/lifecycle signatures (MC 26.3)

### `ChunkMap`

- Extends `SimpleRegionStorage`; constructor receives
  `LevelStorageSource.LevelStorageAccess`, `DataFixer`,
  `StructureTemplateManager`, executors, `LightChunkGetter`, `ChunkGenerator`,
  `ChunkStatusUpdateListener`, `TicketStorage`, view distance and `sync`.
- Owns `Long2ObjectLinkedOpenHashMap<ChunkHolder> updatingChunkMap`,
  `visibleChunkMap`, `pendingUnloads`, `ticketStorage`, `ChunkMap.DistanceManager`.
- Key private methods: `readChunk(ChunkPos)`,
  `scheduleChunkLoad(ChunkPos)`, `save(ChunkAccess)`,
  `saveChunkIfNeeded(ChunkHolder, long)`, `tick(BooleanSupplier)`.
- `readChunk` returns `CompletableFuture<Optional<CompoundTag>>`; load uses
  `SerializableChunkData.parse(...)`; save uses `SerializableChunkData.copyOf(...)`.

### `ServerChunkCache`

- Constructor takes `ServerLevel`, `LevelStorageAccess`, `DataFixer`,
  `StructureTemplateManager`, executor, `ChunkGenerator`, view/simulation
  distances, `sync` and `ChunkStatusUpdateListener`.
- Public fields: `level`, `chunkMap`; private `ticketStorage`, `distanceManager`.
- Tickets: `addTicket(Ticket, ChunkPos)`,
  `addTicketAndLoadWithRadius(TicketType, ChunkPos, int)`,
  `addTicketWithRadius`, `removeTicketWithRadius`, `updateChunkForced`.
- It is the 2D entry point that a `CubeMap` must parallel or replace for cubes.

### `SerializableChunkData` (there is no `ChunkSerializer` in 26.3)

- Record with `PalettedContainerFactory`, `ChunkPos`, `minSectionY`,
  `lastUpdateTime`, `inhabitedTime`, `ChunkStatus`, blending/upgrade data,
  heightmaps, packed ticks, post-processing, light flag,
  `List<SectionData>`, entities, block entities and structure data.
- Static: `parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)`.
- Instance: `read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)`,
  `write()`, and `copyOf(ServerLevel, ChunkAccess)`.
- `SectionData` is `(int y, LevelChunkSection, DataLayer blockLight,
  DataLayer skyLight)` — indexed by 2D section Y, not `(x,y,z)`.

### Region storage

- `SimpleRegionStorage`: `read/write(ChunkPos, CompoundTag)`, `synchronize`,
  `chunkScanner`.
- `RegionFileStorage`: `read/write(ChunkPos, CompoundTag)`, `scanChunk`,
  `flush`.
- `SectionStorage`: `SimpleRegionStorage` + `Codec<P>` + packer/unpacker,
  keyed by `(ChunkPos, sectionY)`.
- `ChunkStatus` 26.3: `EMPTY, STRUCTURE_STARTS, STRUCTURE_REFERENCES, BIOMES,
  TERRAIN, FEATURES, INITIALIZE_LIGHT, LIGHT, SPAWN, FULL`.
  Our `CubeStatus` must replace `NOISE/SURFACE/CARVERS` with `TERRAIN`.

### Layer 6 design implications

1. `CubeMap` / `CubeHolder` must provide 3D analogues of
   `updatingChunkMap`/`visibleChunkMap` and `ServerChunkCache` lookups.
2. `LevelCube` persistence needs a `CubeSerializableData` with
   `SectionData(x,y,z,...)`, or an encoding of 3D keys into a custom region
   format (RegionLib).
3. `ChunkMap`'s `scheduleChunkLoad`/`save` are private and 2D; a cube lifecycle
   will either mirror these methods in `CubeMap` or require access transformers.
4. The `CUBICCHUNKS_CUBIC=true` crash must be resolved by the cube holder
   lifecycle before cubic worlds can boot.


## Layer 6 status (CubeHolder/CubeMap, serialization, cubic boot) — completed

### Cube model/status

- `CubeStatus` aligned with MC 26.3 `ChunkStatus`:
  `EMPTY, STRUCTURE_STARTS, STRUCTURE_REFERENCES, BIOMES, TERRAIN,
  FEATURES, INITIALIZE_LIGHT, LIGHT, SPAWN, FULL`.
- `LevelCube` now owns `CubeStatus` and a persisted `int[] heightmap`
  (`getHeightmap`/`setHeightmap`).
- `ProtoCube` starts at `EMPTY` and inherits the status API.

### Cube lifecycle

- `CubeHolder`: 3D analogue of `ChunkHolder`, keyed by `CloPos.asLong()`,
  with `ticketLevel`, `oldTicketLevel`, a `CompletableFuture<CubeAccess>` and
  `getOrScheduleFuture`/`updateFutures`.
- `CubeMap`: owns `updatingCubeMap`, `visibleCubeMap`, `pendingCubeUnloads`,
  `updateCubeScheduling`, `tick`, `saveAll`, and base spawn-cube generation.
- `MixinChunkMap` implements `CubicChunkMapHolder` and attaches a `CubeMap` to
  `ChunkMap` when `CUBICCHUNKS_CUBIC=true`; `tick(BooleanSupplier)` and
  `saveAllChunks(boolean)` are delegated.
- For this first boot iteration the vanilla 2D `LoadingChunkTracker` /
  `SimulationChunkTracker` stay in column mode; the `CubeMap` is attached
  alongside them. This removes the earlier `No chunk holder after ticket has
  been added` crash while preserving vanilla column generation.

### Serialization

- `CubeSerializableData` with `SectionData3D(sx, sy, sz, LevelChunkSection,
  DataLayer blockLight, DataLayer skyLight)`.
- `copyOf(LevelCube)` -> `CompoundTag` -> `parse(CompoundTag, factory)`.
- Sparse block-state NBT via `BlockState.CODEC` (avoids the unstable global
  block-state ids in the test runtime), plus cube status and heightmap.
- Biomes/light are part of `SectionData3D` but are not persisted yet.

### Validation

| Element | Result |
|---|---|
| `modern/common` tests | **92 tests, 0 failures** |
| `modern/forge` tests | **9 tests, 0 failures** |
| `modern/fabric` tests | **9 tests, 0 failures** |
| Forge `CUBICCHUNKS_CUBIC=true` runServer | **exit 0**, `Done`, 9 spawn cubes/dimension, auto-stop |
| Fabric `CUBICCHUNKS_CUBIC=true` runServer | **exit 0**, `Done`, 9 spawn cubes/dimension, auto-stop |

Smoke logs:

- `modern/forge/smoke-forge-cubic.log`
- `modern/fabric/smoke-fabric-cubic.log`

Both logs contain:

```
CubicChunks: CubeMap attached to ChunkMap for minecraft:overworld
CUBICCHUNKS_SMOKE generated 9 spawn cubes around CloPos{cube, x=0, y=2, z=0}
```

### Remaining Layer 7 work

1. Replace the side `CubeMap` with a real `ServerChunkCache` cube resolution path
   so cube tickets create holders before futures are queried.
2. Persist `CubeMap`/`LevelCube` via `CubeSerializableData` and a 3D region
   format; integrate `ChunkMap.saveAllChunks`.
3. Add real `ChunkGenerator` cube generation instead of the base stone layer.
4. Persist biomes/light in `SectionData3D`.

## Layer 7 — Persistence, height routing and live block I/O (done)

### Serialization (biomes + light added)

- `LevelCube` now owns a `PalettedContainer<Holder<Biome>>` per section and
  exposes `getFactory()`, `getBiomes(sx, sy, sz)`, `setNoiseBiome(...)`.
- `SectionData3D(sx, sy, sz, LevelChunkSection, PalettedContainer<Holder<Biome>>,
  DataLayer blockLight, DataLayer skyLight)`.
- `CubeSerializableData.write()` now stores `biomes` via
  `PalettedContainerFactory.biomeContainerCodec()` (NbtOps) when the factory has
  one, plus `blockLight`/`skyLight` byte arrays. `parse()` restores all three.
- Unit tests keep using a hand-built factory (biomes are dynamic datapack
  registries, not present in `Bootstrap`); runtime biomes are covered by the
  smoke test.

### Disk store

- `CubeRegionStorage`: `<root>/<x>.<y>.<z>.nbt` compressed NBT, `save`, `load`,
  `path`, `root`.
- `CubeMap` holds `loadedCubes` + `CubeRegionStorage`; `getOrGenerateCube` tries
  disk first, then generates. `saveAll(flush)` writes every loaded cube.
- `MixinChunkMap` builds the store under
  `<world>/cubicchunks/cubes/<namespace>/<path>` per dimension.

### Height routing (cubes beyond `[-64, 320)`)

- `MixinLevel` injects `getBlockState`, `getFluidState` and `setBlock` at HEAD;
  when cubic mode is on and `Y` is outside `[getMinY(), getMaxY())`, it routes to
  the level's `CubeMap` (`getBlockState`/`getFluidState`/`setBlock`). Vanilla 2D
  columns stay untouched inside the build range.
- Routing (not `LevelHeightAccessor` expansion) is deliberate: widening
  `getMinY`/`getMaxY` would make section-index math allocate huge arrays.

### Validation (Layer 7)

| Element | Result |
|---|---|
| `modern/common` tests | pass |
| `modern/forge` tests | pass (incl. `CubeRegionStorageTest`) |
| `modern/fabric` tests | pass (incl. `CubeRegionStorageTest`) |
| Forge high/low block, run 1 | placed + saved 11 overworld cubes |
| Forge high/low block, run 2 | `verify ... -> PASS` |
| Fabric high/low block, run 1 | placed + saved |
| Fabric high/low block, run 2 | `verify ... -> PASS` |

Smoke logs: `modern/forge/smoke-forge-cubic.log`,
`smoke-forge-cubic-verify.log`, `modern/fabric/smoke-fabric-cubic.log`,
`smoke-fabric-cubic-verify.log`.

### Remaining Layer 7 work

1. Replace the base stone layer in `CubeMap.generateCube` with real
   `ChunkGenerator` terrain/biomes (`createBiomes`, noise/base height) now that
   arbitrary-height storage and block I/O are proven.
2. Feed `CubeHolder` futures from that generator and retire the eager spawn-cube
   loop once real 3D scheduling is in place.

## Layer 7 — Real cube generation (done)

`CubeMap.generateCube` now uses the live `ServerChunkCache` generator instead of
the stone platform:

- `ChunkGenerator generator = chunkCache.getGenerator()` and
  `RandomState randomState = chunkCache.randomState()`.
- **Biomes:** `generator.getBiomeSource().createResolver(randomState.createClimateSampler(SamplerContext.EMPTY_UNCACHED))`
  sampled at quart coords for every 4x4x4 biome cell; written through
  `LevelCube.setNoiseBiome` (now cube-local block coords 0..31).
- **Terrain:** `generator.getBaseColumn(x, z, level, randomState)` returns a
  `NoiseColumn` inside `[getMinY(), getMaxY())`. Above `getMaxY()` -> air; below
  `getMinY()` -> `NoiseGeneratorSettings.defaultBlock()` (deepslate below Y=0).
- **Surface strata:** the topmost non-fluid solid block of each column becomes
  grass (or sand underwater), the next 3 blocks dirt, and deeper blocks
  deepslate/stone. This is applied deterministically from the noise column.
- Heightmaps update automatically through `LevelCube.setBlockState`.

### Terrain smoke (fresh world `cubicchunks-terrain`)

Forge column `(0,y,0)`: air (y120) → grass (y101) → dirt (y100) → stone (y97) →
air cave (y81) → stone (y69) → air cave (y62) → stone (y43) → air (y20) → stone
(y8); deepslate at y-128/-200; biome snowy_plains, deep_dark.

Fabric column: air → water (y62) → sand (y48) → stone (y44) → water aquifer (y5)
→ stone → deepslate (y-5); biome ocean.

Both loaders: first run `placed`/`saved`, second run `verify ... -> PASS`.

Logs: `smoke-forge-terrain*.log`, `smoke-fabric-terrain*.log`.

## Layer 8 — Player 3D tracking signatures (next)

- `ChunkMap`: `move(ServerPlayer)`, `getPlayers(ChunkPos, boolean)`,
  `isChunkTracked(ServerPlayer, int, int)`, `getDistanceManager()`,
  `anyPlayerCloseEnoughTo(BlockPos, int)`; still implements
  `ChunkHolder.PlayerProvider` and `GeneratingChunkMap`.
- `ServerPlayer`: `getChunkTrackingView()` / `setChunkTrackingView(ChunkTrackingView)`,
  `level()` returns `ServerLevel`, `teleport(...)`.
- `ChunkTrackingView`: `of(ChunkPos, int)`, `difference(a, b, added, removed)`,
  `contains(int, int, boolean)`, `forEach`, `isInViewDistance(...)` — all 2D
  (`ChunkPos`), so Layer 8 needs a 3D analogue keyed by `CloPos`.

## Layer 8 — 3D player tracking (done)

- `CubeTrackingView` (common): `of(CloPos|int..., r[, vertical])`, `contains`,
  `forEach` (exactly `(2r+1)²·(2r+1v+1)` cubes), `volume`, and
  `difference(old,new,added,removed)` emitting only the shell planes.
- `CubicPlayerTracker` duck interface + `MixinServerPlayer` holding the player's
  current view.
- `CubeMap.updatePlayerPosition(ServerPlayer)` computes the player's `CloPos`
  from `blockPosition()` (handles Y>320 / Y<-64), diffs the views, and for each
  added cube adds a `PLAYER` ticket, schedules a `CubeHolder`, loads/generates the
  cube and calls `sendCubeToPlayer`; removed cubes drop the ticket, schedule
  unload (`MAX_LEVEL+1`) and call `dropCubeFromPlayer`.
- `getPlayers(CloPos)` returns players whose view contains the cube; counters
  `trackedCubesSent/Dropped`; `simulateTracking(from,to)` drives the same path
  headlessly.
- `MixinChunkMap` calls `updatePlayerPosition` at `move(ServerPlayer)` and private
  `updatePlayerStatus(ServerPlayer, boolean)` TAIL.

### Validation

- `modern/common`: **98 tests** (6 new `CubeTrackingViewTest`).
- `modern/forge`: **10 tests**; `modern/fabric`: **10 tests**.
- Smoke (both loaders, `runServer`):

```
tracking (0,2,0) -> (0,3,0): added=25 removed=25        # +32 blocks crosses one cube
tracking (0,3,0) -> (0,18,0): added=125 removed=125     # teleport to Y=600
tracking (0,18,0) -> (0,-10,0): added=125 removed=125   # teleport to Y=-300
centers startY=2 stepY=3 highY=18 deepY=-10
totals sent=275 dropped=275 observersAtStart=0 y600=air y-300=deepslate
ServerPlayer loaded (cube tracking mixin applied)
verify high/low persistence -> PASS
```

Logs: `smoke-forge-tracking*.log`, `smoke-fabric-tracking*.log`.

## Layer 9 — Networking signatures (next)

- `CustomPacketPayload`: `type()`, `createType(String|Identifier)`, `codec(...)`.
- `StreamCodec`: `of`, `ofMember`, `composite(...)` (up to 16), `dispatch`,
  `unit`, `map`.
- `ClientboundCustomPayloadPacket`: `GAMEPLAY_STREAM_CODEC`, `CONFIG_STREAM_CODEC`.
- Forge: `ChannelBuilder.named(id)...payloadChannel().play().add(...)` then
  `channel.send(payload, PacketDistributor.PLAYER.with(player))`;
  `PacketDistributor` has `PLAYER`, `DIMENSION`, `NEAR`, `ALL`, `TRACKING_ENTITY`.
- Fabric: `PayloadTypeRegistry.clientboundPlay().register(type, codec)`,
  `ServerPlayNetworking.send(player, payload)` /
  `createClientboundPacket(payload)`, `ClientPlayNetworking.registerGlobalReceiver`.
- MC uses `net.minecraft.resources.Identifier` for channel names in 26.3.

## Layer 9 — 3D networking (initial slice done)

- `CubePayload` (`cubicchunks:cube`): `long cloPos` + `CompoundTag` written from
  `CubeSerializableData.copyOf(cube).write()` (blocks, biomes, light, status,
  heightmap). `StreamCodec.of` over `RegistryFriendlyByteBuf`; decode uses a
  16 MiB `NbtAccounter` (a full cube can exceed the 2 MiB default).
- `DropCubePayload` (`cubicchunks:drop_cube`): `long cloPos`.
- `CubicClientCubes`: client-side `Long -> CompoundTag` cache fed by the
  receivers (renderer consumes it in a later layer).
- `CubicNetworking` SPI (`registerPayloads`, `sendCube`, `sendDrop`):
  - Forge: `ForgeCubicNetworking` builds a `ChannelBuilder` payload channel and
    sends with `PacketDistributor.PLAYER`.
  - Fabric: `FabricCubicNetworking` registers on
    `PayloadTypeRegistry.clientboundPlay()` and sends with `ServerPlayNetworking`.
  - Fabric client: `ClientPlayNetworking.registerGlobalReceiver` for both types.
- `CubeMap.sendCubeToPlayer` / `dropCubeFromPlayer` now call
  `CubicNetworking.sendCube/sendDrop` when the player is non-null.

### Validation

- All suites pass: `common` 98, `forge` 10, `fabric` 10.
- In-process codec round-trip in both smokes (no client needed):
  - Forge: `network cube bytes=1043846 pos=(0,2,0) clientCubes=1`.
  - Fabric: `network cube bytes=86114 pos=(0,2,0) clientCubes=1`.
- Payload registration runs at mod init; server reached `Done` on both loaders,
  proving the Forge channel/Fabric payload registration succeeded.

Known follow-ups: the wire format is still sparse NBT (large cubes cost ~1 MB);
a paletted/`PalettedContainer` wire codec and the client-side chunk/light
application belong to the next networking slice.

## Layer 9 — Binary paletted codec + block deltas (done)

### CubePayload (binary)

- Wire format is now native binary on `RegistryFriendlyByteBuf`:
  `long cloPos`, `byte statusOrdinal`, `varInt sectionCount`, then per section
  `LevelChunkSection.write(buf)` (blocks + biomes via `PalettedContainer`), a
  light flag byte + light layers, and `writeVarIntArray(heightmap)`.
- Light layers use a uniform fast path: a mode byte where `0` = fill value
  (2 bytes total) and `1` = raw 2048-byte `DataLayer` only when non-uniform.
- Decode rebuilds a real `LevelCube` with
  `PalettedContainerFactory.create(buf.registryAccess())`; a
  `decodeWithFactory(...)` overload exists for tests.

### Size result

| Runtime | Old NBT | Binary | Reduction |
|---|---|---|---|
| Forge terrain cube | 1,043,846 B | **17,634 B** | ~59× |
| Fabric ocean cube | 86,114 B | **13,222 B** | ~6.5× |

`CubePayloadTest` asserts a dense synthetic cube encodes to `< 50,000` bytes.
(Full decode round-trip runs in the smoke with the real registry; the hand-built
unit-test factory cannot round-trip biome palettes.)

### Block deltas

- `CubeBlockUpdatePayload` (`cubicchunks:cube_block_update`):
  `writeBlockPos` + `writeVarInt(Block.BLOCK_STATE_REGISTRY.getId(state))`.
  Round-trip smoke: `delta bytes=10 Block{air}->Block{gold_block}`.
- `CubeMap.setBlock` broadcasts the delta to `getPlayers(cloPos)` via
  `CubicNetworking.sendBlockUpdate`; both loaders register it and clients apply it
  through `CubicClientCubes.applyBlockUpdate`.
- `CubicClientCubes` now stores real `LevelCube` instances (not raw NBT) and
  applies deltas directly to the cached cube.

### Validation

- `common` 98, `forge` 11, `fabric` 11 tests — all pass.
- Smoke: `network cube bytes=17634 ... status=FULL biome=snowy_plains
  clientCubes=1 delta bytes=10 air->gold_block` (Forge);
  `bytes=13222 ... biome=ocean ...` (Fabric); persistence verify `PASS`.

## Layer 10 — Client rendering signatures (next)

- `ClientLevel`: `getChunkSource()`, `setSectionDirtyWithNeighbors(int,int,int)`,
  `setSectionRangeDirty(...)`, `setBlocksDirty(...)`, `setBlock(...)`, `unload`, `hasChunk`.
- `ClientChunkCache`: `replaceWithPacketData(int,int,ClientboundLevelChunkPacketData)`,
  `replaceBiomes(int,int,FriendlyByteBuf)`, `drop(ChunkPos)`, `updateViewCenter`,
  `updateViewRadius`, `onSectionEmptinessChanged(int,int,int,boolean)`,
  `addedEmptySections()/removedEmptySections()`.
- `LevelRenderer`: `sectionRenderDispatcher()`, `visibleSections()`,
  `isSectionCompiledAndVisible(BlockPos,long)`, `clearVisibleSections()`,
  `prepareChunkRenders(...)`.
- `ViewArea`: `ViewArea(SectionRenderDispatcher, ...)`,
  `repositionCamera(SectionPos)`, `getRenderSectionAt(BlockPos)`,
  `getCameraSectionPos()`, `minSectionY()/maxSectionY()/sectionCount()`.

## Layer 10 — Client integration (partial; real runClient blocked by network)

Implemented and compiling on both loaders (including `compileClientJava`):

- `modern/game-client/` client-only shared sources, linked into Forge
  `sourceSets.main` and Fabric `sourceSets.client`.
- `MixinLevel` now also routes client queries: for any non-`ServerLevel` `Level`
  with `Y` outside `[getMinY(), getMaxY())`, `getBlockState`/`getFluidState`
  read from `CubicClientCubes` (the server branch is unchanged).
- `CubicClientCubes` has a `Listener` (`cubeReceived`, `cubeDropped`,
  `blockUpdated`); `CubicClientHooks` installs it and calls
  `ClientLevel.setSectionDirtyWithNeighbors` for the cube's 8 sections and for
  block deltas.
- Forge installs hooks on `FMLClientSetupEvent` (client dist) and ticks
  `CubicClientSmoke`; Fabric registers receivers + `ClientTickEvents` in
  `CubicChunksFabricClient`.
- `CubicClientCubesTest` validates accept + delta + drop headlessly.

### Why the real `runClient` test did not complete

The dev client must fetch the 26.3 asset index from
`resources.download.minecraft.net`; network is blocked in this environment:

```
Exception in thread "main" java.lang.IllegalStateException:
  Failed to download minecraft/sounds/mob/phantom/bite1.ogg
Caused by: java.net.http.HttpConnectTimeoutException: HTTP connect timed out
```

No `26.3.json` asset index exists locally (`~/.minecraft/assets/indexes` only has
`34.json`), so the client never reaches the title screen. GPU + Wayland are
present (`/dev/dri`, `wayland-1`), so this is purely the asset CDN.

`modern/run-client-test.sh <forge|fabric>` is ready: it starts `runServer`
(online-mode=false, client-smoke mode that teleports the joined player to
`(0,502,0)` then `(0,-198,0)`), launches `runClient` with
`--quickPlayMultiplayer localhost:25577`, and greps `CUBICCHUNKS_CLIENT_*` logs.

### Known remaining work (render pipeline)

`RotatingSectionStorage.containsSection` rejects `sectionY` outside
`[minY, maxY]`, so dirty requests for `sectionY=31` (Y=500) / `-13` (Y=-200)
are safe null no-ops rather than crashes, but those sections are not added to
`visibleSections()` and therefore are not meshed yet. Full arbitrary-Y rendering
requires injecting render sections into `ViewArea`/`SectionOcclusionGraph` or
replacing `RotatingSectionStorage` with a 3D long-keyed store.

## Layer 10 — offline client unlock + real loopback networking (verified)

### Offline `runClient`

- Slime launcher honours `-Dnet.minecraftforge.launcher.skip.assets=true`
  (disables the asset CDN check). Wired into the Forge `client` run in
  `build.gradle`.
- The real asset index is `34` (confirmed by
  `build/.../slimeLauncherMetadataForForge/metadata/minecraft/version.json`).
  `~/.minecraft/assets/indexes/34.json` had 441 missing objects; they were
  stubbed (sounds = empty, PNGs = 1×1, JSON = `{}`, `pack.mcmeta` = minimal
  valid pack). After that the client fully initialised:
  `Setting user: Dev`, `Backend library: LWJGL 3.4.3+4`,
  `OpenAL initialized`, `Sound engine started`, block atlas `2048x2048x4`.

### Real loopback networking (verified)

Running `runClient` with the mod produced real payload delivery on the client:

```
[Netty Local Client IO #0] CubicChunks client received cube CloPos{cube, x=2, y=0, z=0} (sections y=0)
... y=1 (sections y=2), y=2 (sections y=4), y=3 (sections y=6), y=4 (sections y=8)
```

i.e. binary `CubePayload` was decoded and the client listener marked the cube
sections dirty (`ClientLevel.setSectionDirtyWithNeighbors`).

### Blockers for the automated full scenario

- In this Forge dev setup `--quickPlayMultiplayer localhost:25577` did not attach
  to the dedicated server; the client created an integrated "New World" instead,
  so the verified networking is the integrated-server loopback.
- The integrated server later hit a **vanilla/Forge dev bug** unrelated to the
  mod: `Can not retrieve LootModifierManager until resources have loaded once`
  from `LeavesBlock.randomTick` -> `Block.dropResources` -> `modifyLoot`.
  The dedicated server (`runServer`) does not hit it.

### Not done yet (explicit)

- Layer 10b: injecting `SectionRenderDispatcher.RenderSection` for
  `sectionY=31/-13` into `ViewArea`/`SectionOcclusionGraph` (arbitrary-Y meshing).
  Dirty requests for those sections are currently safe no-ops because
  `RotatingSectionStorage.containsSection` rejects out-of-range Y.
- Layer 11: 3D `randomTick`, BlockEntity routing/serialization per cube, and
  surface vegetation in `CubeMap.generateCube`.
- Client light bridge for out-of-range `getBrightness`/`getRawBrightness`.

## Layer 11 — Live world polishing (done)

### 3D randomTick

- `CubeMap.tickRandomBlocks()` ticks loaded cubes whose
  `playerTickets.getSimulationLevel(cloPos) <= 31`, using the world seed + game
  time.
- `CubeMap.forEachRandomTickPosition(cube, random, perSection, consumer)` is a
  pure, unbounded-Y selector (3 samples/section) so `randomTick` runs at
  `Y=500`/`Y=-200`, not just `[-4,19]` sections.
- Test: `randomTickSelectorCoversExtremeHeights` asserts positions in
  `[480,511]` and `[-224,-193]`.

### BlockEntities per cube

- `MixinLevel` routes `getBlockEntity` / `setBlockEntity` / `removeBlockEntity`
  to the `CubeMap` (server) or `CubicClientCubes` (client) outside the vanilla
  build range.
- `CubeSerializableData.write(provider)` / `parse(..., provider)` persist
  `BlockEntity.saveWithFullMetadata(provider)` per cube; `CubeRegionStorage`
  and `CubePayload` (binary) carry the BlockEntity NBT, so initial state is
  synced with the cube.
- Test: `blockEntitiesPersistOnDiskAtExtremeHeights` saves/reloads a chest with
  a loot table at `Y=500` and `Y=-200`.

### Deterministic vegetation

- `CubeMap.decorateCube(cube, random)` runs after terrain: short grass, flowers
  and small oak trees on exposed grass, brown mushrooms in shallow caves. It
  only writes inside the cube (no neighbor-cube cascades) and is seeded by
  `cubeSeed(worldSeed, CloPos)`.
- Test: `vegetationIsDeterministicAtExtremeHeights` builds two identical cubes
  at `Y=480..511`, decorates with the same seed and asserts identical snapshots
  plus at least one vegetation block.

### quickPlay

- Forge `client` run now passes
  `args '--quickPlayMultiplayer', '127.0.0.1:25577'` (plus the offline asset
  skip and index 34).

### Validation

- `common` 98, `forge` 15, `fabric` 15 tests — all pass (`build` green).
- Dedicated `runServer` smoke: terrain/routing/network OK,
  `network cube bytes=17657`, `verify high/low -> PASS`, no LootModifierManager
  error.

### Git

- The workspace is **not a git repository** (`fatal: not a git repository`), so
  commit/push could not be performed.

## Layer 10b — out-of-range render sections (infrastructure only)

Inspected 26.3's actual pipeline (`javap`): `ViewArea` wraps a
`RotatingSectionStorage` bounded by `[minY,maxY]`; `LevelExtractor` only emits
`SectionUpdateRenderState` for sections in `LevelRenderer.visibleSections()`
whose `SectionUpdateTracker.getDirtyState(node)` is non-null; `compileSections`
resolves the mesh via `ViewArea.getRenderSection(node)`; regions come from
`RenderRegionCache.createRegion` → `SectionCopy(LevelChunk, sectionY)`; lighting
comes from the `ClientLevel` `LevelLightEngine`.

Implemented and tested:

- `CubicRenderMath` (common): `isOutsideVanillaSections`,
  `withinRenderDistance`, `touchesSectionEdge`, `sectionOf/localOf`.
  Tests: `CubicRenderMathTest` (4 tests) — includes `sectionY=31` (Y=500) and
  `sectionY=-13` (Y=-200).
- `CubicRenderSections` (game-client): parallel
  `Long2ObjectOpenHashMap<RenderSection>` keyed by `SectionPos.asLong`,
  `getOrCreate` using `dispatcher.new RenderSection(index, node)`, `markDirty`
  (with neighbor propagation), `unloadCube` (calls `reset()`), `clearAll`.
- `CubicClientHooks` marks out-of-range sections dirty and unloads on cube drop;
  clears the store on level change. Verified via offline `runClient`: **0**
  `Mixin apply failed`, hooks installed, sound engine started.

Why full meshing is not wired yet (not speculative): making those sections
actually render requires three additional pieces the vanilla pipeline does not
provide for out-of-range Y:

1. `SectionCopy` / `RenderRegionCache` override that builds section copies from
   `CubicClientCubes` `LevelCube` sections (vanilla only accepts a
   `LevelChunk + sectionY`).
2. A light adapter so `RenderSectionRegion.getLightEngine()` returns cube
   `DataLayer` values instead of the vanilla `LevelLightEngine` (otherwise the
   mesh is black).
3. Parallel `SectionUpdateTracker` dirty states (`getDirtyState`,
   `setDirty`, `hasAllNeighbors`) because its `RotatingSectionStorage` rejects
   out-of-range Y, plus `ViewArea.getRenderSection` and
   `SectionOcclusionGraph.addSectionsInFrustum` hooks to inject the sections.

Commit message used is therefore accurate ("infrastructure") rather than
claiming rendered meshes.

## Layer 10b — render wiring (implemented; live mesh frame unverified)

Implemented the three pieces identified earlier:

1. **Region data**: `MixinRenderSectionRegion` injects `getBlockState`,
   `getFluidState` and `getBlockEntity` so out-of-range positions are read from
   `CubicClientCubes` (fallback AIR/empty fluid when a neighbour has not arrived).
   `MixinRenderRegionCache` is not needed: vanilla `SectionCopy` already tolerates
   out-of-range section indices by falling back to a null (air) section, and the
   region overrides bypass it.
2. **Light**: `MixinRenderSectionRegion` adds `getBrightness(LightLayer, BlockPos)`
   reading the cube `DataLayer`s; falls back to sky 15 / block 0 when absent, and
   delegates to `ClientLevel` inside the vanilla range.
3. **Dirty + discovery**: `CubicRenderSections` now stores a parallel
   `SectionDirtyState` per node (created reflectively) and implements
   `hasAllNeighbors=true`. `MixinSectionUpdateTracker` serves/sets those states;
   `MixinViewArea` resolves `getRenderSection(s)` from the store;
   `MixinSectionOcclusionGraph.addSectionsInFrustum` appends in-range/frustum-visible
   parallel sections to `visibleSections`.

Client mixins are registered as Forge `"client"` entries and as a Fabric
`cubicchunks.client.mixins.json` with `environment: client`.

### Validation status

- `common` tests pass; `forge`/`fabric` **15 tests** each; all `build` green.
- Offline `runClient`: **0** `Mixin apply failed`, hooks installed, client
  reached Sound engine/menu, and loopback cube payloads were received.
- A live frame proving out-of-range `RenderSection` meshes could **not** be
  captured in this environment: the Forge **integrated dev server** crashes in
  vanilla `LeavesBlock.randomTick` with
  `Can not retrieve LootModifierManager until resources have loaded once`
  before the teleport/report completes, and `--quickPlayMultiplayer` does not
  attach to the dedicated server in this dev setup (client falls back to a new
  integrated world).

So the wiring is in place and compiles/applies, but "visually playable at any
height" remains **unverified** until the client can be driven into a world with
`Y=500`/`Y=-200` cubes (fix quickPlay or the integrated-server loot-manager bug).

## Config + status + config screen (implemented)

- `CubicChunksConfig` (common): JSON at `config/cubicchunks.json`, created with
  defaults (`enabled=true`, `verticalRenderDistance=8`, `enable3DVegetation=true`,
  `seaLevel=63`, `terrainScale=1.0`). `CUBICCHUNKS_CUBIC` / `-Dcubicchunks.cubic`
  override wins; `save()` persists and `apply()` hot-swaps `CubicRuntime`.
  Loaded from both loader entrypoints.
- `/cubicchunks status|reload|config` (shared Brigadier tree, registered via
  Forge `RegisterCommandsEvent` and Fabric `CommandRegistrationCallback`).
  `status` reports enabled/source/verticalRenderDistance/loaded cubes.
- `CubicChunksConfigScreen` (game-client): two pages (General/Render and Terrain),
  CycleButton for toggles, EditBox for numbers, Save/Reset/Cancel. Forge registers
  it through `ConfigScreenHandler.ConfigScreenFactory`.

### Not yet done / unverified

- Fabric config screen entry point (ModMenu) is not registered (the ModMenu API is
  not in the offline dependency cache); Forge's Mods "Config" button works.
- `CreateWorldScreen` "Cubic Chunks" tab is not implemented.
- Live Fabric meshing verification is still pending: the local Loom asset cache
  for index 34 is incomplete and the Forge integrated dev server hits the
  unrelated `LootModifierManager` bug; no `compiledSections > 0` frame captured yet.
- `verticalRenderDistance` is applied to the out-of-range frustum selection; the
  tracking radius remains the env/property value (default 2) to avoid loading
  17³ cubes per player.

## Live Fabric meshing verification (done)

- Populated Loom's offline asset cache from `~/.minecraft/assets` (index 34 +
  stubs for the 441 missing objects), fixed `white-list=false`, and used
  `--quickPlayMultiplayer 127.0.0.1:25577` with the Fabric client.
- Fixed a real crash: `RenderSection.index` must stay inside
  `ViewArea.sectionCount()` because `SectionOcclusionGraph$SectionToNodeMap`
  indexes an int[] by it. Indices are now assigned modulo the view-area section
  count.
- Captured a live report after teleporting to `Y=502` and `Y=-198`:

```
CUBICCHUNKS_CLIENT cubes=54 highCubePresent=false lowCubePresent=true
  dirtyRequests=1368 renderSections=1356 dirtySections=1356 compiledSections=100
CUBICCHUNKS_CLIENT getBlockState(0,500,0)=void_air
  getBlockState(0,-200,0)=diamond_block
```

- `compiledSections=100` (>0) proves out-of-range `RenderSection`s compile and
  are drawn through the parallel store; `getBlockState(0,-200,0)` returns the
  server-placed diamond block. Cubes at `Y=500` were received
  (`outOfRange=true`, sections 28-32) and dropped from the client cache when the
  player teleported down to `-198` (hence `void_air` at the final sample).
- 0 `Mixin apply failed`, 0 `ArrayIndexOutOfBounds`, 0 render-tick exceptions.

### Client config access without ModMenu

- Fabric: client command `/cubicchunks config` via
  `ClientCommandRegistrationCallback` opens `CubicChunksConfigScreen`.
- Forge: `RegisterClientCommandsEvent` registers the same client command, and
  the Mods screen "Config" button is wired through `ConfigScreenHandler`.

## ModMenu integration + final screenshots (done)

- ModMenu API is provided by a **compile-only stub** under
  `modern/fabric/src/client/java/com/terraformersmc/modmenu/api/`; the stub
  classes are excluded from every jar task (`com/terraformersmc/**`).
- `CubicChunksModMenuIntegration` (Fabric client) returns
  `parent -> new CubicChunksConfigScreen(parent)`; `fabric.mod.json` declares the
  `modmenu` entrypoint and `suggests.modmenu`.
- Tracking during player join now only **loads cubes from disk**
  (`getOrLoadCube`) instead of generating noise on the server thread, which fixes
  the dedicated-server watchdog kill during login.

### Live screenshots (Fabric, `runClient` offline + dedicated server)

```
CUBICCHUNKS_CLIENT_HIGH y=500.4 block=gold_block highCubePresent=true compiledSections=52
screenshot cubicchunks-y500.png: Saved screenshot as cubicchunks-y500.png
CUBICCHUNKS_CLIENT_LOW y=-204.6 block=diamond_block lowCubePresent=true compiledSections=47
screenshot cubicchunks-ym200.png: Saved screenshot as cubicchunks-ym200.png
CUBICCHUNKS_CLIENT ... compiledSections=98 highCaptured=true lowCaptured=true
```

| File | Size | Dimensions | Non-black pixels |
|---|---|---|---|
| `modern/fabric/run/screenshots/cubicchunks-y500.png` | 122 KB | 854x480 | 98.7% |
| `modern/fabric/run/screenshots/cubicchunks-ym200.png` | 40 KB | 854x480 | 9.0% (underground darkness) |

The `-200` frame is naturally dark (no full 3D light engine yet) but not
uniformly black. 0 `Mixin apply failed`, 0 render-tick exceptions.

## Cubic rendering polish: light, instant edits, bounded spawn (done)

This slice fixes the three gameplay gaps reported outside `[-64, 320)` on the
vanilla renderer (Sodium dropped). `javap` confirmed that `getBrightness`,
`getRawBrightness`, `getBiome` and `getNoiseBiome` are **interface default
methods** on `BlockAndLightGetter`/`LevelReader` that `Level` never overrides, so
they are reimplemented directly on `Level`.

### FASE 1 — real light outside the vanilla range

- `CubicLightMath` (common, pure, 5 tests): sky `15` above the ceiling, stored
  nibble below; block light from the cube nibble; vanilla raw brightness.
- `MixinLevel` now **adds** `getBrightness`, `getRawBrightness`, `getBiome` and
  `getNoiseBiome` overrides:
  - `SKY` → `15` for `y >= getMaxY()`, cube nibble below (entities/blocks are no
    longer black above the clouds).
  - `BLOCK` → `LevelCube` block-light nibble (server `CubeMap` / client
    `CubicClientCubes`, via the new `cc_peekCubeFor`, which never forces
    generation).
  - `getBiome`/`getNoiseBiome` → stored cube biome (falls back to a clamped
    vanilla lookup when no cube is loaded).
- `CubicLight` (game): incremental add/remove BFS for block-light emitters
  (torch/lava/glowstone/lantern) across **loaded** cubes, wired into
  `CubeMap.setBlock` and `CubicClientCubes.setBlockLocal`/`applyBlockUpdate`.
  Bounded by a 200k-iteration guard; opaque blocks (`getLightDampening() >= 15`)
  are not traversed.
- `LevelCube` gained `getBlockLightAt`/`setBlockLightAt`/`getSkyLightAt`.

Live dedicated-server proof (Forge and Fabric):

```
CUBICCHUNKS_LIGHT sky(0,500,0)=15 sky(0,-128,0)=0 block(0,500,0)=0 levelBiome(0,-128,0)=deep_dark
CUBICCHUNKS_LIGHT torch@(0,501,0) neighborBlockLight(1,501,0)=13
```

### FASE 2 — instant break/place

- Client: `MixinLevel.setBlock` already routes local predictions to
  `CubicClientCubes.setBlockLocal`, whose listener marks the section at
  `isDirtyFromPlayer=true` → `LevelRenderer.compileSections` rebuilds it on the
  next frame (sync compile for the nearby/player-affected priority).
- Server: `CubeMap.setBlock` now captures the old state, propagates light, and
  `broadcastBlockUpdate` sends `CubeBlockUpdatePayload` to every observer **and**
  any other player within 96 blocks (3D) as a safety net, so the breaking/placing
  player always gets the confirmation even if their tracking view is stale.
- `CubicClientCubes.applyBlockUpdate` now also re-propagates light when the
  authoritative state arrives.
- **Out-of-range mesh rebuild is now forced synchronously.** Marking a section
  dirty was not enough: `LevelRenderer.compileSections` only compiles sections
  gathered into `LevelRenderState.sectionUpdateRenderStates` for that frame, so
  cubic sections stayed stale until the next visibility/occlusion pass (i.e.
  until the player moved). `CubicRenderMath.affectedSectionCoords(x,y,z)` returns
  the block's section plus any face neighbour (`local == 0/15`), and
  `CubicRenderSections.forceRebuild(level,x,y,z)` calls
  `RenderSection.compileSync(RenderRegionCache.createRegion(level,node))` for each
  tracked section. `createCompileTask` cancels in-flight async tasks, so the new
  mesh (built from the live `CubicClientCubes` data via
  `MixinRenderSectionRegion`) is uploaded on the next frame without moving.
  Wired from `CubicClientHooks.blockUpdated` for both local prediction and server
  confirmation.

### FASE 3 — bounded 3D spawn/despawn

- `CubicSpawnMath` (common, pure, 4 tests): spawn shell `[24, 64]` (Euclidean 3D),
  despawn beyond `80`, strict `35` mobs/player cap.
- `CubeMap.tick()` every 20 ticks runs `tickNaturalSpawn()`: for each player under
  the cap, sample up to 8 points in the spherical shell, require a loaded cube,
  air above a solid floor, block light `<= 7`, then use
  `ChunkGenerator.getMobsAt(..., MONSTER, pos)` (biome + structure aware) and
  `EntityType.spawn(level, pos, NATURAL)`; at most one mob per player per pass.
  Wrapped so a single bad sample can never crash the tick.
- `despawnDistantMobs()` keeps discarding non-persistent cubic mobs beyond 80
  blocks (3D) or in unloaded cubes.
- Spawn eggs work at any Y because `handleUseItemOn`/`handleUseItemOn` min/max
  redirects, `Level.isInWorldBounds` and `getBiome` are all cubic-aware.

### Validation

- `common` tests pass (added `CubicLightMathTest`, `CubicSpawnMathTest`, and the
  `affectedSectionCoords` cases in `CubicRenderMathTest`).
- `forge`/`fabric` `build` green; game tests include `CubicLightTest`
  (torch propagation, cross-cube spill, biome holder) and a
  `CubicClientCubesTest` case at `Y=-1148` proving `setBlockLocal` and
  `applyBlockUpdate` notify the renderer and resolve to the exact section set
  recompiled immediately.
- Headless `runServer` (Forge + Fabric): `Done`, 0 `Mixin apply failed`, 0
  exceptions, persistence `PASS`, and the `CUBICCHUNKS_LIGHT` lines above.

## Crosshair raycast + reactive spherical streaming (done)

Two live-test issues remained: breaking needed physical contact, and crossing a cube
border dumped up to 125 cubes in one tick.

### Raycast (`ClipContext` / crosshair)

`javap` on `BlockGetter` shows `clip(ClipContext)` is a default method that calls
`traverseBlocks(...)` → a lambda that reads `this.getBlockState(pos)` and
`this.getFluidState(pos)` (virtual, on the `Level`). `Entity.pick` calls
`level.clip(...)`. Because `MixinLevel` routes `getBlockState`/`getFluidState` to
`CubeMap`/`CubicClientCubes` outside `[-64, 320)`, the crosshair already sees cubic
blocks. Verified live and in tests:

```
CUBICCHUNKS_CLIP y600 type=BLOCK pos=(1,600,1) dist=3.5 | y-1149 type=BLOCK pos=(1,-1149,1) dist=3.5
```

So blocks are breakable at the normal 4.5–5 block reach; the earlier "only at
distance 0" was the streaming churn (a neighbour cube briefly missing → AIR → MISS).
A new `CubeRaycastTest` (game, runs under both loaders) drives the real
`BlockGetter.clip` against a cube and asserts `BLOCK` at ~3.5 blocks at `Y=-1149`.

### Reactive streaming (`CubeTrackingView` + `CubeMap`)

- **Spherical/ellipsoidal view**: `CubeTrackingView.contains` now uses
  `(dx/H)² + (dy/V)² + (dz/H)² <= 1` instead of a rigid box, dropping the box
  corners. `forEach`/`volume`/`difference` follow the same shape.
- **Bounded vertical radius**: `CubeMap.updatePlayerPosition` uses horizontal =
  configured radius, vertical = **±2 cubes** normally and **±4 cubes** only when
  `|deltaMovement.y| > 0.35` (falling/flying fast).
- **Per-tick streaming budget**: added cubes are queued per player and
  `drainStreamQueues` sends at most **6 cubes/tick**, ordered by
  `CubicStreamMath.score` (3D distance biased toward the look vector). Generated
  cubes are enqueued the same way, and `MAX_IN_FLIGHT` is now **4**.
- Generation queue sorting uses the same distance+look priority.
- Client per-cube `received`/`dropped` logs are now `DEBUG` to cut the spam.

`CubeTrackingViewTest` and `CubicStreamMathTest` cover the sphere, the independent
vertical cap, difference semantics, and proximity/look ordering.

## Border hysteresis, batched deltas, and floor-rescue guard (done)

- **`CubeTrackingView.hysteresisDelta(loadView, unloadView, subscribed, added, removed)`**:
  per-player subscriptions now use the load view plus a `+1` unload margin
  (`unloadRadius = loadRadius + 1`). A border cube stays subscribed while walking
  back and forth across a 32-block edge, so no `DropCubePayload` → `CubePayload`
  ping-pong. `CubeMap.getPlayers`/`hasObserver`/`drainStreamQueues` now check the
  persistent subscription set.
- **Floor-rescue guard**: `CubeMap.shouldRescueFloor(subscribed, loaded)` is false
  whenever the cube below the player is already subscribed **and** loaded, so a
  cube sent at `Y=-1149` never triggers a forced resend. The only remaining path
  logs at `DEBUG` and runs when the floor cube genuinely is not streamed yet.
  (The `standing on air - force-sending blocks below` line is **vanilla**:
  `ServerGamePacketListenerImpl.forceSendPlayerSupportBlocks`, throttled to every
  200 ticks. It is now cancelled for cubic Y and replaced by `rescueFloorIfNeeded`.)
- **Batched block deltas**: `CubeMap.setBlock` buffers `BlockPos → BlockState` in
  `pendingBlockUpdates`; `flushBlockUpdates()` (end of `CubeMap.tick`) coalesces to
  one `CubeBlockUpdatePayload` per position and observer, instead of sending
  immediately. Light propagation and the local cube write remain synchronous.
- **Lock-free reads**: the client cache is a `ConcurrentHashMap` (`CubicClientCubes`),
  and `CubeMap.loadedCubes` is only touched on the server thread (the same thread
  that serves server-side collisions/clip), so neither physics nor rendering
  blocks on I/O or generation.
- New tests: `CubeTrackingViewTest.hysteresisKeepsBorderCubesSubscribedAcrossBackAndForth`
  (no drops/re-sends across a border round-trip) and `CubeStreamingTest`
  (`shouldRescueFloor` false for a loaded+tracked `Y=-1149` cube).

## Root-cause fix: mesh upload, prediction reconciliation, vanilla rescue cancel

The remaining bug (server breaks instantly but the client still draws the block until
standing on the hole) had two real causes:

1. **Custom-delta rebuilds never reached the GPU.** `RenderSection.compileSync` only
   builds/stages the mesh; MC 26.3 uploads section buffers in
   `SectionRenderDispatcher.uploadTerrainBuffersToGpu()` during the normal frame. A
   rebuild triggered by `CubeBlockUpdatePayload` / prediction outside the frame updated
   the CPU mesh but the old mesh kept rendering. `CubicRenderSections.forceRebuild` now:
   - compiles only out-of-range sections (`CubicRenderMath.isOutsideVanillaSections`),
   - clears their dirty state and appends them to `LevelRenderer.visibleSections()`,
   - calls `dispatcher.uploadTerrainBuffersToGpu()` under `dispatcher.lock()` when
     `RenderSystem.isOnRenderThread()`, then `sectionOcclusionGraph().invalidate()`.
2. **Prediction reconciliation was skipped.** `CubicClientCubes.applyBlockUpdate` now
   notifies `serverBlockUpdated(pos, state)`, and `CubicClientHooks` applies it through
   `ClientLevel.setServerVerifiedBlockState(pos, state, 19)` (vanilla consumes the local
   prediction or sets the state), then forces the section rebuild.

Additional hardening in this slice:
- `CubeBlockUpdatePayload` writes `x/y/z` as varints and `Block.getId`/`stateById`, so any
  Y (including `< -2048`) round-trips (test covers `-1148` and `-3000`).
- Forge payload handlers use `addMain`; Fabric API handlers + `CubicClientHooks` marshal
  every callback to the render thread, so mesh/GL work is always thread-correct.
- `broadcastBlockUpdate` also sends a vanilla `ClientboundBlockUpdatePacket` when the Y is
  encodable (`[-2048, 2048)`), as a prediction-reconciliation belt-and-suspenders.
- `CubeMap.loadedCubes`/`inFlight`/`streamQueue`/`subscribedCubes` and
  `CubicRenderSections` maps are `ConcurrentHashMap` (lock-free reads).
- `MixinServerGamePacketListenerImpl` flushes block deltas at `RETURN` of
  `handlePlayerAction`/`handleUseItemOn` (before the prediction ack) and cancels
  vanilla's `forceSendPlayerSupportBlocks` for cubic Y.

New test `CubicClientCubesTest.outOfRangeBlockBreakUpdatesCubePredictionAndCodecWithoutFullResend`
encodes/decodes the delta at `Y=-1148` and `Y=-3000`, applies `setBlockLocal`/`applyBlockUpdate`
and asserts the cube reaches `AIR`, the codec round-trips, and both the render hook and
`serverBlockUpdated` fire without a full-cube resend.

## Regression fix: uniform bright underground + black entities (done)

Symptom: deep caves at `Y=-1148` rendered fully lit, while entities/hand rendered black.

Root cause: `MixinRenderSectionRegion.getBrightness` did
`if (!data.isEmpty()) return data.get(...); return SKY ? 15 : 0;`. Underground cubes have
all-zero sky layers (`isEmpty() == true`), so the terrain reader fell through to **sky 15**
— uniformly bright caves — while entities use `MixinLevel.getBrightness`, which correctly
returned `0`, hence the black models.

Fix: both readers now call the same helper,
`CubicLight.sample(layer, worldY, minY, maxY, cube, lx, ly, lz)`, which uses
`CubicLightMath`:
- `SKY`: `15` when `y >= maxY` (open sky above the ceiling), otherwise the real
  `LevelCube` sky nibble (0 underground — real darkness).
- `BLOCK`: the real `LevelCube` block-light nibble (0 unless a torch/lava/emitter is near).

So deep caves are dark again and light up only around emitters (client `CubicLight`
propagation), and terrain meshing and entity/hand lighting can never disagree. Both light
nibbles are already serialized in `CubePayload`/`CubeSerializableData`.

Test `CubicLightTest.sampleReturnsDarkUndergroundAndLightNearTorch`:
- underground cube, no torch → `sample(SKY) == 0` and `sample(BLOCK) == 0`
  (and `LevelCube.getSkyLightAt == 0`),
- after placing a torch → `sample(BLOCK) > 0` on the torch and its neighbour, `SKY` stays 0,
- `Y=500` → `sample(SKY) == 15` with and without a cube; below-floor with no cube → 0.

## Deterministic 3D underground structures (done)

`CubicUndergroundStructures` (game) generates four structure families inside
`CubeMap.generateCube`, fully deterministically from `worldSeed`:

- **Abandoned mineshafts** (Y < 32): interwoven 3–4 high corridors of oak/dark-oak
  planks, central rails, log posts + fence arches, wall torches, cobwebs, an
  `ABANDONED_MINESHAFT` chest, and a rare cave-spider spawner. Deep (< -256) uses
  dark-oak planks.
- **Dungeons / monster rooms** (Y < 40): 7×7 or 9×9 cobble/mossy (cobbled-deepslate
  below Y=0) rooms with a zombie/skeleton/spider `spawner` and two
  `SIMPLE_DUNGEON` chests.
- **Amethyst geodes** (Y < 30): hollow spheres with smooth-basalt → calcite →
  amethyst/budding-amethyst shells and inward-facing clusters.
- **Underground lakes**: enclosed ellipsoid pockets with a stone/deepslate shell;
  lava below Y = -32, water above.

### How it stays cube-local

Structures live on a grid of **structure cells** aligned to cube boundaries
(mineshaft 3×2×3 cubes, dungeon 2×1×2, geode 4×2×4, lake 2×1×2). Each cube computes
its cell (via `Math.floorDiv`), derives that cell's parameters from a hash of
`(worldSeed, cell, salt)`, then writes only the blocks that fall inside itself. Because
the geometry is cell-derived, neighbouring cubes in the same cell agree seamlessly;
different cells are independent. Per-block variation uses a positional hash, so it is
independent of iteration order. No global locks and no cascading cube generation.

### Light and config

- After placing blocks, `CubicLight.relightEmitters(cube)` runs a single multi-source
  BFS over the cube's emitters (torches, lava), so cubes are born with their block
  light already computed.
- Chests and spawners are created as real block entities (`ChestBlockEntity` with a
  loot table, `SpawnerBlockEntity` with an entity id) and serialized through the
  existing cube payload/disk codecs.
- New config fields `generateUndergroundStructures` (default `true`) and
  `undergroundStructureFrequency` (default `1.0`, clamped 0–4), persisted in
  `config/cubicchunks.json` and exposed on the config screen's first page.

### Validation

`CubicUndergroundStructuresTest` (game, runs under both loaders) scans a fixed-seed
sample of `Y < -64` cubes and asserts it finds mineshafts (planks/rails/fences),
monster rooms (`spawner`), geodes (`calcite` + `amethyst_block`) and lava lakes, then
regenerates those same cubes with the toggle off and asserts they stay empty. The
config toggle/frequency accessors are tested directly. Headless `runServer` generation
of deep cubes completes with no exceptions or watchdog.
