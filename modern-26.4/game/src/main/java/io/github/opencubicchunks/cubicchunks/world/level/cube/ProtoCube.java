package io.github.opencubicchunks.cubicchunks.world.level.cube;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import net.minecraft.world.level.chunk.PalettedContainerFactory;

/** Worldgen-side cube state; status is inherited from LevelCube. */
public class ProtoCube extends LevelCube {
    public ProtoCube(CloPos pos, PalettedContainerFactory factory) {
        super(pos, factory);
        setStatus(CubeStatus.EMPTY);
    }
}
