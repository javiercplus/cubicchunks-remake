package io.github.opencubicchunks.cubicchunks.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

import io.github.opencubicchunks.cc_core.api.CubicConstants;
import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import it.unimi.dsi.fastutil.longs.LongList;
import org.junit.jupiter.api.Test;

class CubicTrackerMathTest {
    @Test
    void cubeHasSixOrthogonalNeighboursAndColumns() {
        long pos = CloPos.cube(0, 0, 0).asLong();
        LongList neighbours = CubicTrackerMath.neighboursOf(pos);
        assertEquals(6 + CubicConstants.CHUNK_COUNT, neighbours.size());
        assertTrue(neighbours.contains(CloPos.cube(1, 0, 0).asLong()));
        assertTrue(neighbours.contains(CloPos.cube(-1, 0, 0).asLong()));
        assertTrue(neighbours.contains(CloPos.cube(0, 1, 0).asLong()));
        assertTrue(neighbours.contains(CloPos.cube(0, -1, 0).asLong()));
        assertTrue(neighbours.contains(CloPos.cube(0, 0, 1).asLong()));
        assertTrue(neighbours.contains(CloPos.cube(0, 0, -1).asLong()));
        assertFalse(neighbours.contains(CloPos.cube(1, 1, 1).asLong()));
    }

    @Test
    void columnHasFourHorizontalNeighbours() {
        long pos = CloPos.column(0, 0).asLong();
        LongList neighbours = CubicTrackerMath.neighboursOf(pos);
        assertEquals(4, neighbours.size());
        assertTrue(neighbours.contains(CloPos.column(1, 0).asLong()));
        assertTrue(neighbours.contains(CloPos.column(0, 1).asLong()));
    }

    @Test
    void levelAttenuatesOnAllThreeAxes() {
        Map<Long, Integer> levels = propagate(CloPos.cube(0, 0, 0), 8);
        assertEquals(3, levels.get(CloPos.cube(3, 0, 0).asLong()));
        assertEquals(2, levels.get(CloPos.cube(0, 2, 0).asLong()));
        assertEquals(4, levels.get(CloPos.cube(0, 0, 4).asLong()));
        assertEquals(6, levels.get(CloPos.cube(2, 1, 3).asLong()));
    }

    private static Map<Long, Integer> propagate(CloPos source, int maxDepth) {
        Map<Long, Integer> levels = new HashMap<>();
        Queue<Long> queue = new ArrayDeque<>();
        long sourceLong = source.asLong();
        levels.put(sourceLong, 0);
        queue.add(sourceLong);
        while (!queue.isEmpty()) {
            long pos = queue.remove();
            int level = levels.get(pos);
            if (level >= maxDepth) {
                continue;
            }
            LongList neighbours = CubicTrackerMath.neighboursOf(pos);
            for (int i = 0; i < neighbours.size(); i++) {
                long neighbour = neighbours.getLong(i);
                // Ignore cube->column boundary for this pure cube-distance test.
                if (!CloPos.isCube(neighbour) || levels.containsKey(neighbour)) {
                    continue;
                }
                levels.put(neighbour, level + 1);
                queue.add(neighbour);
            }
        }
        return levels;
    }
}
