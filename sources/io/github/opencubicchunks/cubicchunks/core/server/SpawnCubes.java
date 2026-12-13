package io.github.opencubicchunks.cubicchunks.core.server;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.ICubeProviderServer;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.util.ticket.ITicket;
import io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/SpawnCubes.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SpawnCubes implements ITicket {

    @Nullable
    private BlockPos spawnPoint = null;
    private int radiusXZGenerate = CubicChunksConfig.spawnGenerateDistanceXZ;
    private int radiusYGenerate = CubicChunksConfig.spawnGenerateDistanceY;
    private int radiusXZForce = CubicChunksConfig.spawnLoadDistanceXZ;
    private int radiusYForce = CubicChunksConfig.spawnLoadDistanceY;
    static final /* synthetic */ boolean $assertionsDisabled;

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/SpawnCubes$XYZConsumer.class */
    @FunctionalInterface
    private interface XYZConsumer {
        void accept(int i, int i2, int i3);
    }

    static {
        $assertionsDisabled = !SpawnCubes.class.desiredAssertionStatus();
    }

    public void update(World world) {
        update(world, CubicChunksConfig.spawnGenerateDistanceXZ, CubicChunksConfig.spawnGenerateDistanceY, CubicChunksConfig.spawnLoadDistanceXZ, CubicChunksConfig.spawnLoadDistanceY);
    }

    public void update(World world, int newRadiusXZGenerate, int newRadiusYGenerate, int newRadiusXZForce, int newRadiusYForce) {
        if (!world.func_175694_M().equals(this.spawnPoint) || this.radiusXZGenerate != newRadiusXZGenerate || this.radiusYGenerate != newRadiusYGenerate || this.radiusXZForce != newRadiusXZForce || this.radiusYForce != newRadiusYForce) {
            removeTickets(world);
            this.spawnPoint = world.func_175694_M();
            this.radiusXZGenerate = newRadiusXZGenerate;
            this.radiusYGenerate = newRadiusYGenerate;
            this.radiusXZForce = newRadiusXZForce;
            this.radiusYForce = newRadiusYForce;
            addTickets(world);
        }
    }

    private void removeTickets(World world) {
        if (this.radiusYForce < 0 || this.radiusXZForce < 0 || this.spawnPoint == null) {
            return;
        }
        ICubeProviderInternal serverCubeCache = world.func_72863_F();
        int spawnCubeX = Coords.blockToCube(this.spawnPoint.func_177958_n());
        int spawnCubeY = Coords.blockToCube(this.spawnPoint.func_177956_o());
        int spawnCubeZ = Coords.blockToCube(this.spawnPoint.func_177952_p());
        for (int cubeX = spawnCubeX - this.radiusXZForce; cubeX <= spawnCubeX + this.radiusXZForce; cubeX++) {
            for (int cubeZ = spawnCubeZ - this.radiusXZForce; cubeZ <= spawnCubeZ + this.radiusXZForce; cubeZ++) {
                for (int cubeY = spawnCubeY + this.radiusYForce; cubeY >= spawnCubeY - this.radiusYForce; cubeY--) {
                    serverCubeCache.getCube(cubeX, cubeY, cubeZ).getTickets().remove(this);
                }
            }
        }
    }

    private void addTickets(World world) {
        if (this.radiusXZGenerate < 0 || this.radiusYGenerate < 0) {
            return;
        }
        CubeProviderServer serverCubeCache = world.func_72863_F();
        CubicChunks.LOGGER.info("Loading cubes for spawn...");
        int spawnCubeX = Coords.blockToCube(this.spawnPoint.func_177958_n());
        int spawnCubeY = Coords.blockToCube(this.spawnPoint.func_177956_o());
        int spawnCubeZ = Coords.blockToCube(this.spawnPoint.func_177952_p());
        AtomicLong lastTime = new AtomicLong(System.currentTimeMillis());
        int totalToGenerate = ((this.radiusXZGenerate * 2) + 1) * ((this.radiusXZGenerate * 2) + 1) * ((this.radiusYGenerate * 2) + 1);
        AtomicInteger generated = new AtomicInteger();
        int r = Math.max(this.radiusXZGenerate, this.radiusXZForce);
        int ry = Math.max(this.radiusYGenerate, this.radiusYForce);
        forEachCube(spawnCubeX, spawnCubeY, spawnCubeZ, r, ry, (cubeX, cubeY, cubeZ) -> {
            serverCubeCache.asyncGetCube(cubeX, cubeY, cubeZ, ICubeProviderServer.Requirement.LOAD, c -> {
            });
        });
        forEachCube(spawnCubeX, spawnCubeY, spawnCubeZ, r, ry, (cubeX2, cubeY2, cubeZ2) -> {
            ICubeProviderServer.Requirement req;
            int dx = Math.abs(cubeX2 - spawnCubeX);
            int dy = Math.abs(cubeY2 - spawnCubeY);
            int dz = Math.abs(cubeZ2 - spawnCubeZ);
            if (dx >= this.radiusXZGenerate || dz >= this.radiusXZGenerate || dy >= this.radiusYGenerate) {
                req = ICubeProviderServer.Requirement.GENERATE;
            } else {
                req = ICubeProviderServer.Requirement.LIGHT;
            }
            Cube cube = serverCubeCache.getCubeNow(cubeX2, cubeY2, cubeZ2, req);
            if (!$assertionsDisabled && cube == null) {
                throw new AssertionError();
            }
            if (dx <= this.radiusXZForce && dz <= this.radiusXZForce) {
                cube.getTickets().add(this);
            }
            generated.incrementAndGet();
            if (System.currentTimeMillis() >= lastTime.get() + 1000) {
                lastTime.set(System.currentTimeMillis());
                CubicChunks.LOGGER.info("Preparing spawn area: {}%", Integer.valueOf((generated.get() * 100) / totalToGenerate));
            }
        });
        CubicChunks.LOGGER.info("Preparing spawn area: 100%");
    }

    private void forEachCube(int spawnCubeX, int spawnCubeY, int spawnCubeZ, int r, int ry, XYZConsumer action) {
        for (int cubeX = spawnCubeX - r; cubeX <= spawnCubeX + r; cubeX++) {
            for (int cubeZ = spawnCubeZ - r; cubeZ <= spawnCubeZ + r; cubeZ++) {
                for (int cubeY = spawnCubeY + ry; cubeY >= spawnCubeY - ry; cubeY--) {
                    action.accept(cubeX, cubeY, cubeZ);
                }
            }
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.util.ticket.ITicket, io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher
    public boolean shouldTick() {
        return false;
    }
}
