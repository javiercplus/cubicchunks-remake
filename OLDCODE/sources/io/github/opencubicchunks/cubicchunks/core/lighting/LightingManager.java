package io.github.opencubicchunks.cubicchunks.core.lighting;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.lighting.phosphor.LightingHooks;
import io.github.opencubicchunks.cubicchunks.core.lighting.phosphor.PhosphorLightEngine;
import io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap;
import io.github.opencubicchunks.cubicchunks.core.world.IColumnInternal;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.Arrays;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/LightingManager.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class LightingManager implements ILightingManager {
    public static final int MAX_CLIENT_LIGHT_SCAN_DEPTH = 64;
    private final World world;
    private final PhosphorLightEngine lightEngine;

    @Nullable
    private final FirstLightProcessor firstLightProcessor;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !LightingManager.class.desiredAssertionStatus();
    }

    public LightingManager(World world) {
        this.world = world;
        this.lightEngine = new PhosphorLightEngine(world);
        if (!world.field_72995_K) {
            this.firstLightProcessor = new FirstLightProcessor();
        } else {
            this.firstLightProcessor = null;
        }
    }

    private CubeLightData getLightData(ICube cube) {
        return (CubeLightData) ((Cube) cube).getCubeLightData();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void updateLightBetween(Chunk column, int localX, int y1, int y2, int localZ) {
        if (CubicChunksConfig.disableLighting) {
            return;
        }
        LightingHooks.relightSkylightColumn(this.world, column, localX, localZ, y1, y2);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void onCubeLoad(ICube cube) {
        if (CubicChunksConfig.disableLighting) {
            return;
        }
        LightingHooks.scheduleRelightChecksForCubeBoundaries(this.world, cube);
        tryScheduleOnLoadHeightChangeRelight(cube);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void onCreateCubeStorage(ICube cube, ExtendedBlockStorage storage) {
        LightingHooks.initSkylightForSection(this.world, cube.getColumn(), storage);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public boolean checkLightFor(EnumSkyBlock lightType, BlockPos pos) {
        if (CubicChunksConfig.disableLighting) {
            return true;
        }
        this.lightEngine.scheduleLightUpdate(lightType, pos);
        return true;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void processUpdates() {
        if (CubicChunksConfig.disableLighting) {
            return;
        }
        this.lightEngine.processLightUpdates();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void processUpdatesOnAccess() {
        if (!this.world.field_72995_K) {
            processUpdates();
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public String getId() {
        return "phosphor_cc";
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void writeToNbt(ICube cube, NBTTagCompound lightingInfo) {
        int[] lastHeightmap = cube.getColumn().func_177445_q();
        lightingInfo.func_74783_a("LastHeightMap", lastHeightmap);
        LightingHooks.writeNeighborLightChecksToNBT(cube, lightingInfo);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void readFromNbt(ICube cube, NBTTagCompound lightingInfo) {
        CubeLightData lightData = getLightData(cube);
        lightData.lastHeightMap = lightingInfo.func_74764_b("LastHeightMap") ? lightingInfo.func_74759_k("LastHeightMap") : null;
        if (lightData.lastHeightMap != null) {
            Arrays.fill(lightData.lastSaveHeightMapInfo, 0L);
            for (int i = 0; i < lightData.lastHeightMap.length; i++) {
                int cy = Coords.blockToCube(lightData.lastHeightMap[i] - 1);
                int flags = 0;
                if (cy >= cube.getY()) {
                    flags = 0 | 1;
                }
                if (cy <= cube.getY()) {
                    flags |= 2;
                }
                int idx = i >> 5;
                int bit = (i & 31) << 1;
                long v = lightData.lastSaveHeightMapInfo[idx];
                lightData.lastSaveHeightMapInfo[idx] = v | (((long) flags) << bit);
            }
        }
        LightingHooks.readNeighborLightChecksFromNBT(cube, lightingInfo);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public Cube.ICubeLightTrackingInfo createLightData(ICube cube) {
        return new CubeLightData();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public boolean hasPendingLightUpdates(ICube cube) {
        if (CubicChunksConfig.disableLighting) {
            return false;
        }
        return this.lightEngine.hasLightUpdates();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void onHeightUpdate(BlockPos pos) {
        if (!this.world.field_72995_K) {
            ((PlayerCubeMap) this.world.func_184164_w()).heightUpdated(pos.func_177958_n(), pos.func_177952_p());
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void onTrackCubeSurface(ICube cube) {
        if (!this.world.field_72995_K) {
            BlockPos min = cube.getCoords().getMinBlockPos();
            BlockPos max = cube.getCoords().getMaxBlockPos();
            for (BlockPos.MutableBlockPos pos : BlockPos.func_177975_b(min, max.func_177982_a(1, 1, 1))) {
                ((PlayerCubeMap) this.world.func_184164_w()).heightUpdated(pos.func_177958_n(), pos.func_177952_p());
            }
            tryScheduleOnLoadHeightChangeRelight(cube);
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager
    public void doFirstLight(ICube cube) {
        if (CubicChunksConfig.disableLighting) {
            return;
        }
        if (!$assertionsDisabled && this.firstLightProcessor == null) {
            throw new AssertionError();
        }
        this.firstLightProcessor.diffuseSkylight(cube);
    }

    private void tryScheduleOnLoadHeightChangeRelight(ICube cube) {
        CubeLightData data = (CubeLightData) ((Cube) cube).getCubeLightData();
        if (data.lastHeightMap == null || !cube.isSurfaceTracked()) {
            return;
        }
        IColumnInternal column = cube.getColumn();
        LightingManager lightManager = (LightingManager) cube.getWorld().getLightingManager();
        for (int i = 0; i < data.lastHeightMap.length; i++) {
            int localX = i & 15;
            int localZ = i >> 4;
            int currentY = column.getTopYWithStaging(localX, localZ) + 1;
            int lastY = data.lastHeightMap[i];
            if (currentY != lastY) {
                int minUpdateY = Math.min(currentY, lastY);
                int maxUpdateY = Math.max(currentY, lastY) - 1;
                int maxCubeY = Coords.blockToCube(maxUpdateY);
                int minCubeY = Coords.blockToCube(minUpdateY);
                int cubeY = cube.getY();
                if (minCubeY <= cubeY && maxCubeY >= cubeY) {
                    int minLocal = 0;
                    int maxLocal = 15;
                    if (maxCubeY == cubeY) {
                        maxLocal = Coords.blockToLocal(maxUpdateY);
                    }
                    if (minCubeY == cubeY) {
                        minLocal = Coords.blockToLocal(minUpdateY);
                    }
                    lightManager.updateLightBetween(cube.getColumn(), localX, Coords.localToBlock(cubeY, minLocal), Coords.localToBlock(cubeY, maxLocal), localZ);
                }
            }
        }
        data.lastHeightMap = null;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/LightingManager$CubeLightData.class */
    public static class CubeLightData implements Cube.ICubeLightTrackingInfo {
        public long neighborLightChecksBlock;
        public long neighborLightChecksSky;
        public int[] lastHeightMap = null;
        public long[] lastSaveHeightMapInfo = new long[8];

        @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube.ICubeLightTrackingInfo
        public boolean needsSaving(ICube cube) {
            int[] heightmap = cube.getColumn().func_177445_q();
            for (int i = 0; i < heightmap.length; i++) {
                int cy = Coords.blockToCube(heightmap[i] - 1);
                int idx = i >> 5;
                int bit = (i & 31) << 1;
                int flags = (int) ((this.lastSaveHeightMapInfo[idx] >>> bit) & 3);
                if (flags == 0) {
                    return true;
                }
                int newFlags = 0;
                if (cy >= cube.getY()) {
                    newFlags = 0 | 1;
                }
                if (cy <= cube.getY()) {
                    newFlags |= 2;
                }
                if (flags != newFlags) {
                    return true;
                }
            }
            return false;
        }

        @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube.ICubeLightTrackingInfo
        public void markSaved(ICube cube) {
            Arrays.fill(this.lastSaveHeightMapInfo, 0L);
            int[] heightmap = cube.getColumn().func_177445_q();
            for (int i = 0; i < heightmap.length; i++) {
                int cy = Coords.blockToCube(heightmap[i] - 1);
                int flags = 0;
                if (cy >= cube.getY()) {
                    flags = 0 | 1;
                }
                if (cy <= cube.getY()) {
                    flags |= 2;
                }
                int idx = i >> 5;
                int bit = (i & 31) << 1;
                long v = this.lastSaveHeightMapInfo[idx];
                this.lastSaveHeightMapInfo[idx] = v | (((long) flags) << bit);
            }
        }
    }
}
