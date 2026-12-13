package io.github.opencubicchunks.cubicchunks.core.asm.mixin;

import io.github.opencubicchunks.cubicchunks.api.util.IntRange;
import io.github.opencubicchunks.cubicchunks.api.util.XYZMap;
import io.github.opencubicchunks.cubicchunks.api.util.XZMap;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer;
import io.github.opencubicchunks.cubicchunks.core.client.CubeProviderClient;
import io.github.opencubicchunks.cubicchunks.core.lighting.ILightingManager;
import io.github.opencubicchunks.cubicchunks.core.server.CubeProviderServer;
import io.github.opencubicchunks.cubicchunks.core.server.SpawnCubes;
import io.github.opencubicchunks.cubicchunks.core.server.VanillaNetworkHandler;
import io.github.opencubicchunks.cubicchunks.core.util.world.CubeSplitTickList;
import io.github.opencubicchunks.cubicchunks.core.util.world.CubeSplitTickSet;
import io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/ICubicWorldInternal.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface ICubicWorldInternal extends ICubicWorld {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/ICubicWorldInternal$Client.class */
    public interface Client extends ICubicWorldInternal {
        void initCubicWorldClient(IntRange intRange, IntRange intRange2);

        @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
        CubeProviderClient getCubeCache();

        void setHeightBounds(int i, int i2);
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/ICubicWorldInternal$CompatGenerationScope.class */
    public interface CompatGenerationScope extends AutoCloseable {
        @Override // java.lang.AutoCloseable
        void close();
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/ICubicWorldInternal$Server.class */
    public interface Server extends ICubicWorldInternal, ICubicWorldServer {
        void initCubicWorldServer(IntRange intRange, IntRange intRange2);

        @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
        CubeProviderServer getCubeCache();

        void removeForcedCube(ICube iCube);

        void addForcedCube(ICube iCube);

        XYZMap<ICube> getForcedCubes();

        XZMap<IColumn> getForcedColumns();

        CubeSplitTickSet getScheduledTicks();

        CubeSplitTickList getThisTickScheduledTicks();

        SpawnCubes getSpawnArea();

        void setSpawnArea(SpawnCubes spawnCubes);

        CompatGenerationScope doCompatibilityGeneration();

        boolean isCompatGenerationScope();

        VanillaNetworkHandler getVanillaNetworkHandler();
    }

    void tickCubicWorld();

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    ICubeProviderInternal getCubeCache();

    ILightingManager getLightingManager();

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    Cube getCubeFromCubeCoords(int i, int i2, int i3);

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    Cube getCubeFromBlockCoords(BlockPos blockPos);

    void fakeWorldHeight(int i);

    default BlockPos getTopSolidOrLiquidBlockVanilla(BlockPos pos) {
        BlockPos current;
        Chunk chunk = ((World) this).func_175726_f(pos);
        BlockPos blockPos = new BlockPos(pos.func_177958_n(), chunk.func_76625_h() + 16, pos.func_177952_p());
        while (true) {
            current = blockPos;
            if (current.func_177956_o() < 0) {
                break;
            }
            BlockPos next = current.func_177977_b();
            IBlockState state = chunk.func_177435_g(next);
            if (state.func_185904_a().func_76230_c() && !state.func_177230_c().isLeaves(state, (World) this, next) && !state.func_177230_c().isFoliage((World) this, next)) {
                break;
            }
            blockPos = next;
        }
        return current;
    }
}
