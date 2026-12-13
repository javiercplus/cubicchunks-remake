package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.util.IntRange;
import io.github.opencubicchunks.cubicchunks.api.util.NotCubicChunksWorldException;
import io.github.opencubicchunks.cubicchunks.api.util.XYZMap;
import io.github.opencubicchunks.cubicchunks.api.util.XZMap;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubeProviderServer;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer;
import io.github.opencubicchunks.cubicchunks.api.worldgen.ICubeGenerator;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.lighting.LightingManager;
import io.github.opencubicchunks.cubicchunks.core.server.ChunkGc;
import io.github.opencubicchunks.cubicchunks.core.server.CubeProviderServer;
import io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap;
import io.github.opencubicchunks.cubicchunks.core.server.SpawnCubes;
import io.github.opencubicchunks.cubicchunks.core.server.VanillaNetworkHandler;
import io.github.opencubicchunks.cubicchunks.core.util.ReflectionUtil;
import io.github.opencubicchunks.cubicchunks.core.util.world.CubeSplitTickList;
import io.github.opencubicchunks.cubicchunks.core.util.world.CubeSplitTickSet;
import io.github.opencubicchunks.cubicchunks.core.world.CubeWorldEntitySpawner;
import io.github.opencubicchunks.cubicchunks.core.world.IWorldEntitySpawner;
import io.github.opencubicchunks.cubicchunks.core.world.chunkloader.CubicChunkManager;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.passive.EntitySkeletonHorse;
import net.minecraft.init.Blocks;
import net.minecraft.server.management.PlayerChunkMap;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.ForgeChunkManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinWorldServer.class */
@MethodsReturnNonnullByDefault
@Mixin({WorldServer.class})
@ParametersAreNonnullByDefault
@Implements({@Interface(iface = ICubicWorldServer.class, prefix = "world$")})
public abstract class MixinWorldServer extends MixinWorld implements ICubicWorldInternal.Server {

    @Shadow
    @Mutable
    @Final
    private PlayerChunkMap field_73063_M;

    @Shadow
    @Mutable
    @Final
    private WorldEntitySpawner field_175742_R;

    @Shadow
    @Mutable
    @Final
    private EntityTracker field_73062_L;

    @Shadow
    public boolean field_73058_d;
    private Map<Chunk, Set<ICube>> forcedChunksCubes;
    private XYZMap<ICube> forcedCubes;
    private XZMap<IColumn> forcedColumns;
    private ChunkGc worldChunkGc;
    private SpawnCubes spawnArea;
    private boolean runningCompatibilityGenerator;
    private VanillaNetworkHandler vanillaNetworkHandler;

    @Shadow
    @Mutable
    @Final
    private Set<NextTickListEntry> field_73064_N;

    @Shadow
    @Mutable
    @Final
    private List<NextTickListEntry> field_94579_S;

    @Shadow
    protected abstract void func_184162_i();

    @Shadow
    public abstract boolean func_72942_c(Entity entity);

    @Shadow
    public abstract PlayerChunkMap func_184164_w();

    @Shadow
    protected abstract boolean func_184165_i(Entity entity);

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public void initCubicWorldServer(IntRange heightRange, IntRange generationRange) {
        super.initCubicWorld(heightRange, generationRange);
        this.isCubicWorld = true;
        IWorldEntitySpawner spawner = new CubeWorldEntitySpawner();
        IWorldEntitySpawner.Handler spawnHandler = (IWorldEntitySpawner.Handler) ReflectionUtil.cast(this.field_175742_R);
        spawnHandler.setEntitySpawner(spawner);
        this.field_73020_y = new CubeProviderServer((WorldServer) this, this.field_73011_w.createCubeGenerator());
        this.vanillaNetworkHandler = new VanillaNetworkHandler((WorldServer) this);
        this.field_73063_M = new PlayerCubeMap((WorldServer) this);
        this.forcedChunksCubes = new HashMap();
        this.forcedCubes = new XYZMap<>(0.75f, 65536);
        this.forcedColumns = new XZMap<>(0.75f, 2048);
        this.field_73064_N = new CubeSplitTickSet();
        this.field_94579_S = new CubeSplitTickList();
        this.worldChunkGc = new ChunkGc(getCubeCache());
        this.lightingManager = new LightingManager((World) this);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public VanillaNetworkHandler getVanillaNetworkHandler() {
        return this.vanillaNetworkHandler;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public void setSpawnArea(SpawnCubes spawn) {
        this.spawnArea = spawn;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public SpawnCubes getSpawnArea() {
        return this.spawnArea;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public CubeSplitTickSet getScheduledTicks() {
        return (CubeSplitTickSet) this.field_73064_N;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public CubeSplitTickList getThisTickScheduledTicks() {
        return (CubeSplitTickList) this.field_94579_S;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinWorld, io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal
    public void tickCubicWorld() {
        if (!isCubicWorld()) {
            throw new NotCubicChunksWorldException();
        }
        getLightingManager().onTick();
        if (this.spawnArea != null) {
            this.spawnArea.update((World) this);
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinWorld, io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public CubeProviderServer getCubeCache() {
        if (!isCubicWorld()) {
            throw new NotCubicChunksWorldException();
        }
        return this.field_73020_y;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer
    public ICubeGenerator getCubeGenerator() {
        return getCubeCache().getCubeGenerator();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public void removeForcedCube(ICube cube) {
        if (!this.forcedChunksCubes.get(cube.getColumn()).remove(cube)) {
            CubicChunks.LOGGER.error("Trying to remove forced cube " + cube.getCoords() + ", but it's not forced!");
        }
        this.forcedCubes.remove(cube);
        if (this.forcedChunksCubes.get(cube.getColumn()).isEmpty()) {
            this.forcedChunksCubes.remove(cube.getColumn());
            this.forcedColumns.remove(cube.getColumn());
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public void addForcedCube(ICube cube) {
        if (!this.forcedChunksCubes.computeIfAbsent(cube.getColumn(), chunk -> {
            return new HashSet();
        }).add(cube)) {
            CubicChunks.LOGGER.error("Trying to add forced cube " + cube.getCoords() + ", but it's already forced!");
        }
        this.forcedCubes.put(cube);
        this.forcedColumns.put(cube.getColumn());
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public XYZMap<ICube> getForcedCubes() {
        return this.forcedCubes;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public XZMap<IColumn> getForcedColumns() {
        return this.forcedColumns;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer
    public void unloadOldCubes() {
        this.worldChunkGc.chunkGc();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer
    public void forceChunk(ForgeChunkManager.Ticket ticket, CubePos chunk) {
        CubicChunkManager.forceChunk(ticket, chunk);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer
    public void reorderChunk(ForgeChunkManager.Ticket ticket, CubePos chunk) {
        CubicChunkManager.reorderChunk(ticket, chunk);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer
    public void unforceChunk(ForgeChunkManager.Ticket ticket, CubePos chunk) {
        CubicChunkManager.unforceChunk(ticket, chunk);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public ICubicWorldInternal.CompatGenerationScope doCompatibilityGeneration() {
        this.runningCompatibilityGenerator = true;
        return () -> {
            this.runningCompatibilityGenerator = false;
        };
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Server
    public boolean isCompatGenerationScope() {
        return this.runningCompatibilityGenerator;
    }

    @Inject(method = {"updateBlocks"}, at = {@At("HEAD")}, cancellable = true)
    private void updateBlocksCubicChunks(CallbackInfo cbi) {
        ICube cube;
        if (!isCubicWorld()) {
            return;
        }
        cbi.cancel();
        func_184162_i();
        int tickSpeed = func_82736_K().func_180263_c("randomTickSpeed");
        boolean raining = func_72896_J();
        boolean thundering = func_72911_I();
        this.field_72984_F.func_76320_a("pollingChunks");
        PlayerCubeMap.TickableChunkContainer chunks = ((PlayerCubeMap) this.field_73063_M).getTickableChunks();
        for (Chunk chunk : chunks.columns()) {
            tickColumn(raining, thundering, chunk);
        }
        this.field_72984_F.func_76318_c("pollingCubes");
        if (tickSpeed > 0) {
            long worldTime = this.field_72986_A.func_82573_f();
            Iterator<ICube> it = chunks.forcedCubes().iterator();
            while (it.hasNext()) {
                tickCube(tickSpeed, it.next(), worldTime);
            }
            ICube[] iCubeArrPlayerTickableCubes = chunks.playerTickableCubes();
            int length = iCubeArrPlayerTickableCubes.length;
            for (int i = 0; i < length && (cube = iCubeArrPlayerTickableCubes[i]) != null; i++) {
                tickCube(tickSpeed, cube, worldTime);
            }
        }
        this.field_72984_F.func_76319_b();
    }

    private void tickCube(int tickSpeed, ICube cube, long worldTime) {
        if (!((Cube) cube).checkAndUpdateTick(worldTime)) {
            return;
        }
        int chunkBlockX = Coords.cubeToMinBlock(cube.getX());
        int chunkBlockZ = Coords.cubeToMinBlock(cube.getZ());
        this.field_72984_F.func_76320_a("tickBlocks");
        ExtendedBlockStorage ebs = cube.getStorage();
        if (ebs != Chunk.field_186036_a && ebs.func_76675_b()) {
            for (int i = 0; i < tickSpeed; i++) {
                tickNextBlock(chunkBlockX, chunkBlockZ, ebs);
            }
        }
        this.field_72984_F.func_76319_b();
    }

    private void tickNextBlock(int chunkBlockX, int chunkBlockZ, ExtendedBlockStorage ebs) {
        this.field_73005_l = (this.field_73005_l * 3) + 1013904223;
        int rand = this.field_73005_l >> 2;
        int localX = rand & 15;
        int localZ = (rand >> 8) & 15;
        int localY = (rand >> 16) & 15;
        IBlockState state = ebs.func_177485_a(localX, localY, localZ);
        Block block = state.func_177230_c();
        this.field_72984_F.func_76320_a("randomTick");
        if (block.func_149653_t()) {
            block.func_180645_a((World) this, new BlockPos(localX + chunkBlockX, localY + ebs.func_76662_d(), localZ + chunkBlockZ), state, this.field_73012_v);
        }
        this.field_72984_F.func_76319_b();
    }

    private void tickColumn(boolean raining, boolean thundering, Chunk chunk) {
        int chunkBlockX = chunk.field_76635_g * 16;
        int chunkBlockZ = chunk.field_76647_h * 16;
        this.field_72984_F.func_76320_a("checkNextLight");
        chunk.func_76594_o();
        this.field_72984_F.func_76318_c("tickChunk");
        chunk.func_150804_b(false);
        this.field_72984_F.func_76318_c("thunder");
        if (this.field_73011_w.canDoLightning(chunk) && raining && thundering && this.field_73012_v.nextInt(100000) == 0) {
            this.field_73005_l = (this.field_73005_l * 3) + 1013904223;
            int rand = this.field_73005_l >> 2;
            BlockPos strikePos = adjustPosToNearbyEntityCubicChunks(new BlockPos(chunkBlockX + (rand & 15), 0, chunkBlockZ + ((rand >> 8) & 15)));
            if (strikePos != null && func_175727_C(strikePos)) {
                DifficultyInstance difficultyinstance = func_175649_E(strikePos);
                if (func_82736_K().func_82766_b("doMobSpawning") && this.field_73012_v.nextDouble() < ((double) difficultyinstance.func_180168_b()) * 0.01d) {
                    EntitySkeletonHorse skeletonHorse = new EntitySkeletonHorse((World) this);
                    skeletonHorse.func_190691_p(true);
                    skeletonHorse.func_70873_a(0);
                    skeletonHorse.func_70107_b(strikePos.func_177958_n(), strikePos.func_177956_o(), strikePos.func_177952_p());
                    if (func_184165_i(skeletonHorse)) {
                        func_72838_d(skeletonHorse);
                    }
                    func_72942_c(new EntityLightningBolt((World) this, strikePos.func_177958_n(), strikePos.func_177956_o(), strikePos.func_177952_p(), true));
                } else {
                    func_72942_c(new EntityLightningBolt((World) this, strikePos.func_177958_n(), strikePos.func_177956_o(), strikePos.func_177952_p(), false));
                }
            }
        }
        this.field_72984_F.func_76318_c("iceandsnow");
        if (this.field_73011_w.canDoRainSnowIce(chunk) && this.field_73012_v.nextInt(16) == 0) {
            this.field_73005_l = (this.field_73005_l * 3) + 1013904223;
            int j2 = this.field_73005_l >> 2;
            BlockPos block = func_175725_q(new BlockPos(chunkBlockX + (j2 & 15), 0, chunkBlockZ + ((j2 >> 8) & 15)));
            BlockPos blockBelow = block.func_177977_b();
            if (func_175697_a(blockBelow, 1) && func_175662_w(blockBelow)) {
                func_175656_a(blockBelow, Blocks.field_150432_aD.func_176223_P());
            }
            if (raining && func_175667_e(block) && func_175708_f(block, true)) {
                func_175656_a(block, Blocks.field_150431_aC.func_176223_P());
            }
            if (raining && func_175667_e(blockBelow) && func_180494_b(blockBelow).func_76738_d()) {
                func_180495_p(blockBelow).func_177230_c().func_176224_k((World) this, blockBelow);
            }
        }
        this.field_72984_F.func_76319_b();
    }

    private BlockPos adjustPosToNearbyEntityCubicChunks(BlockPos strikeTarget) {
        Chunk column = getCubeCache().getColumn(Coords.blockToCube(strikeTarget.func_177958_n()), Coords.blockToCube(strikeTarget.func_177952_p()), ICubeProviderServer.Requirement.GET_CACHED);
        BlockPos strikeTarget2 = column.func_177440_h(strikeTarget);
        Cube cube = getCubeCache().getLoadedCube(CubePos.fromBlockCoords(strikeTarget2));
        if (cube == null) {
            return null;
        }
        AxisAlignedBB aabb = new AxisAlignedBB(strikeTarget2).func_186662_g(3.0d);
        Iterable<EntityLivingBase> setOfLiving = cube.getEntityContainer().getEntitySet().func_180215_b(EntityLivingBase.class);
        for (EntityLivingBase entity : setOfLiving) {
            if (entity.func_70089_S()) {
                BlockPos entityPos = entity.func_180425_c();
                if (entityPos.func_177956_o() >= column.func_76611_b(Coords.blockToLocal(entityPos.func_177958_n()), Coords.blockToLocal(entityPos.func_177952_p())) && entity.func_174813_aQ().func_72326_a(aabb)) {
                    return entityPos;
                }
            }
        }
        return strikeTarget2;
    }
}
