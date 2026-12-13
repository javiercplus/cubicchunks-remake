package io.github.opencubicchunks.cubicchunks.api.worldgen.populator.event;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldServer;
import java.util.Random;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/event/PopulateCubeEvent.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class PopulateCubeEvent extends CubeGeneratorEvent {
    private final World world;
    private final Random rand;
    private final int cubeX;
    private final int cubeY;
    private final int cubeZ;
    private final boolean hasVillageGenerated;

    public PopulateCubeEvent(World world, Random rand, int cubeX, int cubeY, int cubeZ, boolean hasVillageGenerated) {
        super(((ICubicWorldServer) world).getCubeGenerator());
        this.world = world;
        this.rand = rand;
        this.cubeX = cubeX;
        this.cubeY = cubeY;
        this.cubeZ = cubeZ;
        this.hasVillageGenerated = hasVillageGenerated;
    }

    public World getWorld() {
        return this.world;
    }

    public Random getRand() {
        return this.rand;
    }

    public int getCubeX() {
        return this.cubeX;
    }

    public int getCubeY() {
        return this.cubeY;
    }

    public int getCubeZ() {
        return this.cubeZ;
    }

    public boolean isHasVillageGenerated() {
        return this.hasVillageGenerated;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/event/PopulateCubeEvent$Pre.class */
    public static class Pre extends PopulateCubeEvent {
        public Pre(World world, Random rand, int cubeX, int cubeY, int cubeZ, boolean hasVillageGenerated) {
            super(world, rand, cubeX, cubeY, cubeZ, hasVillageGenerated);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/event/PopulateCubeEvent$Post.class */
    public static class Post extends PopulateCubeEvent {
        public Post(World world, Random rand, int cubeX, int cubeY, int cubeZ, boolean hasVillageGenerated) {
            super(world, rand, cubeX, cubeY, cubeZ, hasVillageGenerated);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/event/PopulateCubeEvent$Populate.class */
    @Event.HasResult
    public static class Populate extends PopulateCubeEvent {
        private final PopulateChunkEvent.Populate.EventType type;

        public PopulateChunkEvent.Populate.EventType getType() {
            return this.type;
        }

        public Populate(World world, Random rand, int cubeX, int cubeY, int cubeZ, boolean hasVillageGenerated, PopulateChunkEvent.Populate.EventType type) {
            super(world, rand, cubeX, cubeY, cubeZ, hasVillageGenerated);
            this.type = type;
        }
    }
}
