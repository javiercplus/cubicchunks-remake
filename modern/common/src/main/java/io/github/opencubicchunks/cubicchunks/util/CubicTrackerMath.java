package io.github.opencubicchunks.cubicchunks.util;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cc_core.utils.Coords;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;

/** Shared 3D neighbour logic used by the tracker mixins and by unit tests. */
public final class CubicTrackerMath {
    private CubicTrackerMath() {
    }

    public static LongList neighboursOf(long packedPos) {
        LongList out = new LongArrayList(10);
        if (CloPos.isCube(packedPos)) {
            int x = CloPos.extractRawX(packedPos);
            int y = CloPos.extractRawY(packedPos);
            int z = CloPos.extractRawZ(packedPos);
            out.add(CloPos.asLong(x + 1, y, z));
            out.add(CloPos.asLong(x - 1, y, z));
            out.add(CloPos.asLong(x, y + 1, z));
            out.add(CloPos.asLong(x, y - 1, z));
            out.add(CloPos.asLong(x, y, z + 1));
            out.add(CloPos.asLong(x, y, z - 1));
            // Cube -> column boundary (one column per 16x16 section of the cube).
            for (int dx = 0; dx < CubicConstants.DIAMETER_IN_SECTIONS; dx++) {
                for (int dz = 0; dz < CubicConstants.DIAMETER_IN_SECTIONS; dz++) {
                    out.add(CloPos.asLong(
                            Coords.cubeToSection(x, dx),
                            Coords.cubeToSection(z, dz)));
                }
            }
        } else {
            int x = CloPos.extractX(packedPos);
            int z = CloPos.extractZ(packedPos);
            out.add(CloPos.asLong(x + 1, z));
            out.add(CloPos.asLong(x - 1, z));
            out.add(CloPos.asLong(x, z + 1));
            out.add(CloPos.asLong(x, z - 1));
        }
        return out;
    }
}
