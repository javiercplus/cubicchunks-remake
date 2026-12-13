package io.github.opencubicchunks.cubicchunks.core.lighting;

import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/ILightingManager.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ILightingManager {
    void updateLightBetween(Chunk chunk, int i, int i2, int i3, int i4);

    void onCubeLoad(ICube iCube);

    void onCreateCubeStorage(ICube iCube, ExtendedBlockStorage extendedBlockStorage);

    boolean checkLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos);

    void processUpdates();

    void processUpdatesOnAccess();

    String getId();

    void writeToNbt(ICube iCube, NBTTagCompound nBTTagCompound);

    void readFromNbt(ICube iCube, NBTTagCompound nBTTagCompound);

    Cube.ICubeLightTrackingInfo createLightData(ICube iCube);

    boolean hasPendingLightUpdates(ICube iCube);

    void onHeightUpdate(BlockPos blockPos);

    void onTrackCubeSurface(ICube iCube);

    void doFirstLight(ICube iCube);

    default void doOnBlockSetLightUpdates(Chunk column, int localX, int y1, int y2, int localZ) {
        updateLightBetween(column, localX, y1, y2, localZ);
    }

    default void onSendCubes(Iterable<? extends ICube> cubes) {
        processUpdates();
    }

    default void onCubeUnload(ICube cube) {
        processUpdatesOnAccess();
    }

    default void onGetLight(EnumSkyBlock type, BlockPos pos) {
        processUpdatesOnAccess();
    }

    default void onGetLightSubtracted(BlockPos pos) {
        processUpdatesOnAccess();
    }

    default void onTick() {
        processUpdates();
    }
}
