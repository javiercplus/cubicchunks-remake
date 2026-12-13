package io.github.opencubicchunks.cubicchunks.core.lighting.phosphor;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/PhosphorLightEngine.class */
public class PhosphorLightEngine {
    public static final boolean ENABLE_ILLEGAL_THREAD_ACCESS_WARNINGS = true;
    private static final int MAX_SCHEDULED_COUNT = 4194304;
    private static final int MAX_LIGHT = 15;
    private final World world;
    private final Profiler profiler;
    private final PooledLightUpdateQueue initialBrightenings;
    private final PooledLightUpdateQueue initialDarkenings;
    private static final long neighborShiftsX;
    private static final long neighborShiftsY;
    private static final long neighborShiftsZ;
    private ICube curCube;
    private int curCubeIdentifierX;
    private int curCubeIdentifierY;
    private int curCubeIdentifierZ;
    private int curDataX;
    private int curDataY;
    private int curDataZ;
    private int curDataVal;
    private PooledLightUpdateQueue.LightUpdateQueueIterator queueIt;
    private static int ITEMS_PROCESSED;
    private static int CHUNKS_FETCHED;
    private final Thread ownedThread = Thread.currentThread();
    private final PooledLightUpdateQueue[] queuedLightUpdates = new PooledLightUpdateQueue[EnumSkyBlock.values().length];
    private final PooledLightUpdateQueue[] queuedDarkenings = new PooledLightUpdateQueue[16];
    private final PooledLightUpdateQueue[] queuedBrightenings = new PooledLightUpdateQueue[16];
    private boolean updating = false;
    private final BlockPos.MutableBlockPos curPos = new BlockPos.MutableBlockPos();
    private boolean isNeighborDataValid = false;
    private final NeighborInfo[] neighborInfos = new NeighborInfo[6];
    private final ReentrantLock lock = new ReentrantLock();

    static {
        long sx = 0;
        long sy = 0;
        long sz = 0;
        for (int i = 0; i < 6; i++) {
            Vec3i offset = EnumFacing.field_82609_l[i].func_176730_m();
            sx |= (((long) offset.func_177958_n()) & 255) << (i * 8);
            sy |= (((long) offset.func_177956_o()) & 255) << (i * 8);
            sz |= (((long) offset.func_177952_p()) & 255) << (i * 8);
        }
        neighborShiftsX = sx;
        neighborShiftsY = sy;
        neighborShiftsZ = sz;
        ITEMS_PROCESSED = 0;
        CHUNKS_FETCHED = 0;
    }

    public PhosphorLightEngine(World world) {
        this.world = world;
        this.profiler = world.field_72984_F;
        PooledLightUpdateQueue.Pool pool = new PooledLightUpdateQueue.Pool();
        this.initialBrightenings = new PooledLightUpdateQueue(pool);
        this.initialDarkenings = new PooledLightUpdateQueue(pool);
        for (int i = 0; i < EnumSkyBlock.values().length; i++) {
            this.queuedLightUpdates[i] = new PooledLightUpdateQueue(pool);
        }
        for (int i2 = 0; i2 < this.queuedDarkenings.length; i2++) {
            this.queuedDarkenings[i2] = new PooledLightUpdateQueue(pool);
        }
        for (int i3 = 0; i3 < this.queuedBrightenings.length; i3++) {
            this.queuedBrightenings[i3] = new PooledLightUpdateQueue(pool);
        }
        for (int i4 = 0; i4 < this.neighborInfos.length; i4++) {
            this.neighborInfos[i4] = new NeighborInfo();
        }
    }

    public void scheduleLightUpdate(EnumSkyBlock lightType, BlockPos pos) {
        acquireLock();
        try {
            scheduleLightUpdate(lightType, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
        } finally {
            releaseLock();
        }
    }

    private void scheduleLightUpdate(EnumSkyBlock lightType, int x, int y, int z) {
        PooledLightUpdateQueue queue = this.queuedLightUpdates[lightType.ordinal()];
        queue.add(x, y, z, 0);
        if (queue.size() >= MAX_SCHEDULED_COUNT) {
            processLightUpdatesForType(lightType);
        }
    }

    public boolean hasLightUpdates() {
        return (this.queuedLightUpdates[0].isEmpty() && this.queuedLightUpdates[1].isEmpty()) ? false : true;
    }

    public void processLightUpdates() {
        processLightUpdatesForType(EnumSkyBlock.SKY);
        processLightUpdatesForType(EnumSkyBlock.BLOCK);
    }

    public void processLightUpdatesForType(EnumSkyBlock lightType) {
        if (this.world.field_72995_K && !ClientUtils.isCallingFromMainThread()) {
            return;
        }
        PooledLightUpdateQueue queue = this.queuedLightUpdates[lightType.ordinal()];
        if (queue.isEmpty()) {
            return;
        }
        acquireLock();
        try {
            processLightUpdatesForTypeInner(lightType, queue);
        } finally {
            this.updating = false;
            releaseLock();
        }
    }

    private void acquireLock() {
        if (!this.lock.tryLock()) {
            Thread current = Thread.currentThread();
            if (current != this.ownedThread) {
                IllegalAccessException e = new IllegalAccessException(String.format("World is owned by '%s' (ID: %s), but was accessed from thread '%s' (ID: %s)", this.ownedThread.getName(), Long.valueOf(this.ownedThread.getId()), current.getName(), Long.valueOf(current.getId())));
                CubicChunks.LOGGER.warn("Something (likely another mod) has attempted to modify the world's state from the wrong thread!\nThis is *bad practice* and can cause severe issues in your game. Phosphor has done as best as it can to mitigate this violation, but it may negatively impact performance or introduce stalls.\nIn a future release, this violation may result in a hard crash instead of the current soft warning. You should report this issue to our issue tracker with the following stacktrace information.\n(If you are aware you have misbehaving mods and cannot resolve this issue, you can safely disable this warning by setting `enable_illegal_thread_access_warnings` to `false` in Phosphor's configuration file for the time being.)", e);
            }
            this.lock.lock();
        }
    }

    private void releaseLock() {
        this.lock.unlock();
    }

    private void processLightUpdatesForTypeInner(EnumSkyBlock lightType, PooledLightUpdateQueue queue) {
        int opacity;
        if (this.updating) {
            throw new IllegalStateException("Already processing updates!");
        }
        this.updating = true;
        this.curCubeIdentifierX = Integer.MIN_VALUE;
        this.curCubeIdentifierY = Integer.MIN_VALUE;
        this.curCubeIdentifierZ = Integer.MIN_VALUE;
        this.profiler.func_76320_a("lighting");
        this.profiler.func_76320_a("checking");
        this.queueIt = queue.iterator();
        while (nextItem()) {
            if (this.curCube != null) {
                int oldLight = getCursorCachedLight(lightType);
                int newLight = calculateNewLightFromCursor(lightType);
                if (oldLight < newLight) {
                    this.initialBrightenings.add(this.curDataX, this.curDataY, this.curDataZ, newLight);
                } else if (oldLight > newLight) {
                    this.initialDarkenings.add(this.curDataX, this.curDataY, this.curDataZ, 0);
                }
            }
        }
        this.queueIt = this.initialBrightenings.iterator();
        while (nextItem()) {
            int newLight2 = this.curDataVal;
            if (newLight2 > getCursorCachedLight(lightType)) {
                enqueueBrightening(this.curPos, this.curDataX, this.curDataY, this.curDataZ, newLight2, this.curCube, lightType);
            }
        }
        this.queueIt = this.initialDarkenings.iterator();
        while (nextItem()) {
            int oldLight2 = getCursorCachedLight(lightType);
            if (oldLight2 != 0) {
                enqueueDarkening(this.curPos, this.curDataX, this.curDataY, this.curDataZ, oldLight2, this.curCube, lightType);
            }
        }
        this.profiler.func_76319_b();
        for (int curLight = MAX_LIGHT; curLight >= 0; curLight--) {
            this.profiler.func_76320_a("darkening");
            this.queueIt = this.queuedDarkenings[curLight].iterator();
            while (nextItem()) {
                if (getCursorCachedLight(lightType) < curLight) {
                    IBlockState state = LightingEngineHelpers.posToState((BlockPos) this.curPos, this.curCube);
                    int luminosity = getCursorLuminosity(state, lightType);
                    if (luminosity >= 14) {
                        opacity = 1;
                    } else {
                        opacity = getPosOpacity(this.curPos, state);
                    }
                    if (calculateNewLightFromCursor(luminosity, opacity, lightType) < curLight) {
                        int newLight3 = luminosity;
                        fetchNeighborDataFromCursor(lightType);
                        NeighborInfo[] infos = this.neighborInfos;
                        for (int i = 0; i < infos.length; i++) {
                            NeighborInfo info = infos[i];
                            ICube nCube = info.cube;
                            if (nCube == null) {
                                LightingHooks.flagSecBoundaryForUpdate(this.curCube, this.curPos, lightType, EnumFacing.field_82609_l[i], LightingHooks.EnumBoundaryFacing.OUT);
                            } else {
                                int nLight = info.light;
                                if (nLight != 0) {
                                    BlockPos.MutableBlockPos nPos = info.pos;
                                    if (curLight - getPosOpacity(nPos, LightingEngineHelpers.posToState((BlockPos) nPos, info.section)) >= nLight) {
                                        enqueueDarkening(nPos, info.blockX, info.blockY, info.blockZ, nLight, nCube, lightType);
                                    } else {
                                        newLight3 = Math.max(newLight3, nLight - opacity);
                                    }
                                }
                            }
                        }
                        enqueueBrighteningFromCursor(newLight3, lightType);
                    } else {
                        enqueueBrighteningFromCursor(curLight, lightType);
                    }
                }
            }
            this.profiler.func_76318_c("brightening");
            this.queueIt = this.queuedBrightenings[curLight].iterator();
            while (nextItem()) {
                if (getCursorCachedLight(lightType) == curLight) {
                    this.world.func_175679_n(this.curPos);
                    if (curLight > 1) {
                        spreadLightFromCursor(curLight, lightType);
                    }
                }
            }
            this.profiler.func_76319_b();
        }
        this.profiler.func_76319_b();
    }

    private void fetchNeighborDataFromCursor(EnumSkyBlock lightType) {
        ICube nCube;
        if (this.isNeighborDataValid) {
            return;
        }
        this.isNeighborDataValid = true;
        for (int i = 0; i < this.neighborInfos.length; i++) {
            NeighborInfo info = this.neighborInfos[i];
            int bitIdx = i << 3;
            int nPosX = this.curDataX + ((byte) (neighborShiftsX >> bitIdx));
            info.blockX = nPosX;
            int nPosY = this.curDataY + ((byte) (neighborShiftsY >> bitIdx));
            info.blockY = nPosY;
            int nPosZ = this.curDataZ + ((byte) (neighborShiftsZ >> bitIdx));
            info.blockZ = nPosZ;
            BlockPos.MutableBlockPos nPos = info.pos.func_181079_c(nPosX, nPosY, nPosZ);
            int nCubeX = Coords.blockToCube(nPosX);
            int nCubeY = Coords.blockToCube(nPosY);
            int nCubeZ = Coords.blockToCube(nPosZ);
            if (nCubeX == this.curCubeIdentifierX && nCubeY == this.curCubeIdentifierY && nCubeZ == this.curCubeIdentifierZ) {
                ICube iCube = this.curCube;
                info.cube = iCube;
                nCube = iCube;
            } else {
                ICube cube = getCube(nPos);
                info.cube = cube;
                nCube = cube;
            }
            if (nCube != null) {
                ExtendedBlockStorage nSection = nCube.getStorage();
                info.light = getCachedLightFor(nCube, nSection, nPos, lightType);
                info.section = nSection;
            }
        }
    }

    private static boolean canSeeSky(ICube cube, BlockPos pos) {
        int topY = cube.getColumn().getTopYWithStaging(Coords.blockToLocal(pos.func_177958_n()), Coords.blockToLocal(pos.func_177952_p()));
        return pos.func_177956_o() > topY;
    }

    private static int getCachedLightFor(ICube cube, ExtendedBlockStorage storage, BlockPos pos, EnumSkyBlock type) {
        int localX = Coords.blockToLocal(pos.func_177958_n());
        int localY = Coords.blockToLocal(pos.func_177956_o());
        int localZ = Coords.blockToLocal(pos.func_177952_p());
        if (storage == Chunk.field_186036_a) {
            if (type == EnumSkyBlock.SKY && canSeeSky(cube, pos)) {
                return type.field_77198_c;
            }
            return 0;
        }
        if (type == EnumSkyBlock.SKY) {
            if (!cube.getWorld().field_73011_w.func_191066_m()) {
                return 0;
            }
            return storage.func_76670_c(localX, localY, localZ);
        }
        if (type == EnumSkyBlock.BLOCK) {
            return storage.func_76674_d(localX, localY, localZ);
        }
        return type.field_77198_c;
    }

    private int calculateNewLightFromCursor(EnumSkyBlock lightType) {
        int opacity;
        IBlockState state = LightingEngineHelpers.posToState((BlockPos) this.curPos, this.curCube);
        int luminosity = getCursorLuminosity(state, lightType);
        if (luminosity >= 14) {
            opacity = 1;
        } else {
            opacity = getPosOpacity(this.curPos, state);
        }
        return calculateNewLightFromCursor(luminosity, opacity, lightType);
    }

    private int calculateNewLightFromCursor(int luminosity, int opacity, EnumSkyBlock lightType) {
        if (luminosity >= MAX_LIGHT - opacity) {
            return luminosity;
        }
        int newLight = luminosity;
        fetchNeighborDataFromCursor(lightType);
        NeighborInfo[] infos = this.neighborInfos;
        for (int i = 0; i < infos.length; i++) {
            NeighborInfo info = infos[i];
            if (info.cube == null) {
                LightingHooks.flagSecBoundaryForUpdate(this.curCube, this.curPos, lightType, EnumFacing.field_82609_l[i], LightingHooks.EnumBoundaryFacing.IN);
            } else {
                int nLight = info.light;
                newLight = Math.max(nLight - opacity, newLight);
            }
        }
        return newLight;
    }

    private void spreadLightFromCursor(int curLight, EnumSkyBlock lightType) {
        fetchNeighborDataFromCursor(lightType);
        NeighborInfo[] infos = this.neighborInfos;
        for (int i = 0; i < infos.length; i++) {
            NeighborInfo info = infos[i];
            ICube nCube = info.cube;
            if (nCube == null) {
                LightingHooks.flagSecBoundaryForUpdate(this.curCube, this.curPos, lightType, EnumFacing.field_82609_l[i], LightingHooks.EnumBoundaryFacing.OUT);
            } else {
                int newLight = curLight - getPosOpacity(info.pos, LightingEngineHelpers.posToState((BlockPos) info.pos, info.section));
                if (newLight > info.light) {
                    enqueueBrightening(info.pos, info.blockX, info.blockY, info.blockZ, newLight, nCube, lightType);
                }
            }
        }
    }

    private void enqueueBrighteningFromCursor(int newLight, EnumSkyBlock lightType) {
        enqueueBrightening(this.curPos, this.curDataX, this.curDataY, this.curDataZ, newLight, this.curCube, lightType);
    }

    private void enqueueBrightening(BlockPos pos, int posX, int posY, int posZ, int newLight, ICube cube, EnumSkyBlock lightType) {
        this.queuedBrightenings[newLight].add(posX, posY, posZ, newLight);
        cube.setLightFor(lightType, pos, newLight);
    }

    private void enqueueDarkening(BlockPos pos, int posX, int posY, int posZ, int oldLight, ICube cube, EnumSkyBlock lightType) {
        this.queuedDarkenings[oldLight].add(posX, posY, posZ, 0);
        cube.setLightFor(lightType, pos, 0);
    }

    private boolean nextItem() {
        if (!this.queueIt.hasNext()) {
            this.queueIt.finish();
            this.queueIt = null;
            return false;
        }
        this.curDataX = this.queueIt.x();
        this.curDataY = this.queueIt.y();
        this.curDataZ = this.queueIt.z();
        this.curDataVal = this.queueIt.val();
        this.queueIt.next();
        this.isNeighborDataValid = false;
        this.curPos.func_181079_c(this.curDataX, this.curDataY, this.curDataZ);
        int cubeX = Coords.blockToCube(this.curDataX);
        int cubeY = Coords.blockToCube(this.curDataY);
        int cubeZ = Coords.blockToCube(this.curDataZ);
        if (this.curCubeIdentifierX != cubeX || this.curCubeIdentifierY != cubeY || this.curCubeIdentifierZ != cubeZ) {
            this.curCube = getCube(this.curPos);
            this.curCubeIdentifierX = cubeX;
            this.curCubeIdentifierY = cubeY;
            this.curCubeIdentifierZ = cubeZ;
            CHUNKS_FETCHED++;
        }
        ITEMS_PROCESSED++;
        return true;
    }

    private int getCursorCachedLight(EnumSkyBlock lightType) {
        return ((Cube) this.curCube).getCachedLightFor(lightType, this.curPos);
    }

    private int getCursorLuminosity(IBlockState state, EnumSkyBlock lightType) {
        if (lightType == EnumSkyBlock.SKY) {
            if (canSeeSky(this.curCube, this.curPos)) {
                return EnumSkyBlock.SKY.field_77198_c;
            }
            return 0;
        }
        return MathHelper.func_76125_a(state.getLightValue(this.world, this.curPos), 0, MAX_LIGHT);
    }

    private int getPosOpacity(BlockPos pos, IBlockState state) {
        return MathHelper.func_76125_a(state.getLightOpacity(this.world, pos), 1, MAX_LIGHT);
    }

    private ICube getCube(BlockPos pos) {
        return this.world.func_72863_F().getLoadedCube(Coords.blockToCube(pos.func_177958_n()), Coords.blockToCube(pos.func_177956_o()), Coords.blockToCube(pos.func_177952_p()));
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/PhosphorLightEngine$NeighborInfo.class */
    private static class NeighborInfo {
        ICube cube;
        ExtendedBlockStorage section;
        int light;
        int blockX;
        int blockY;
        int blockZ;
        final BlockPos.MutableBlockPos pos;

        private NeighborInfo() {
            this.pos = new BlockPos.MutableBlockPos();
        }

        /* synthetic */ NeighborInfo() {
            this();
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/PhosphorLightEngine$ClientUtils.class */
    static class ClientUtils {
        ClientUtils() {
        }

        static boolean isCallingFromMainThread() {
            return Minecraft.func_71410_x().func_152345_ab();
        }
    }
}
