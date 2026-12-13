package io.github.opencubicchunks.cubicchunks.api.worldgen.structure.event;

import io.github.opencubicchunks.cubicchunks.api.worldgen.structure.ICubicStructureGenerator;
import javax.annotation.Nullable;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/structure/event/InitCubicStructureGeneratorEvent.class */
public class InitCubicStructureGeneratorEvent extends Event {
    private final InitMapGenEvent.EventType type;
    private final ICubicStructureGenerator originalGen;
    private ICubicStructureGenerator newGen;
    private World world;

    @Deprecated
    public InitCubicStructureGeneratorEvent(InitMapGenEvent.EventType type, ICubicStructureGenerator original) {
        this.type = type;
        this.originalGen = original;
        setNewGen(original);
    }

    public InitCubicStructureGeneratorEvent(InitMapGenEvent.EventType type, ICubicStructureGenerator original, World world) {
        this.type = type;
        this.originalGen = original;
        this.world = world;
        setNewGen(original);
    }

    @Nullable
    public World getWorld() {
        return this.world;
    }

    public InitMapGenEvent.EventType getType() {
        return this.type;
    }

    public ICubicStructureGenerator getOriginalGen() {
        return this.originalGen;
    }

    public ICubicStructureGenerator getNewGen() {
        return this.newGen;
    }

    public void setNewGen(ICubicStructureGenerator newGen) {
        this.newGen = newGen;
    }
}
