package io.github.opencubicchunks.cubicchunks.server.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import org.junit.jupiter.api.Test;

class CubeTrackingViewTest {
    @Test
    void containsCenterAndRespectsBounds() {
        CubeTrackingView view = CubeTrackingView.of(CloPos.cube(5, -3, 7), 2);
        assertTrue(view.contains(5, -3, 7));
        assertTrue(view.contains(7, -3, 9));
        assertTrue(view.contains(3, -1, 5));
        assertFalse(view.contains(8, -3, 7));
        assertFalse(view.contains(5, -6, 7));
        assertFalse(view.contains(CloPos.column(5, 7)));
        assertTrue(view.contains(CloPos.cube(5, -3, 7)));
    }

    @Test
    void forEachEnumeratesExactCubeCount() {
        int r = 2;
        CubeTrackingView view = CubeTrackingView.of(0, 0, 0, r);
        List<CloPos> cubes = new ArrayList<>();
        view.forEach(cubes::add);
        int side = 2 * r + 1;
        assertEquals(side * side * side, cubes.size());
        assertEquals(side * side * side, view.volume());
        assertTrue(cubes.stream().allMatch(view::contains));
    }

    @Test
    void differenceMovingPlusXEmitsShellPlanes() {
        CubeTrackingView oldView = CubeTrackingView.of(0, 0, 0, 2);
        CubeTrackingView newView = CubeTrackingView.of(1, 0, 0, 2);
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.difference(oldView, newView, added::add, removed::add);
        assertEquals(25, added.size());
        assertEquals(25, removed.size());
        assertTrue(added.stream().allMatch(p -> p.getX() == 3));
        assertTrue(removed.stream().allMatch(p -> p.getX() == -2));
    }

    @Test
    void differenceMovingPlusAndMinusYEmitsHorizontalPlanes() {
        CubeTrackingView up = CubeTrackingView.of(0, 1, 0, 2);
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.difference(CubeTrackingView.of(0, 0, 0, 2), up, added::add, removed::add);
        assertEquals(25, added.size());
        assertEquals(25, removed.size());
        assertTrue(added.stream().allMatch(p -> p.getY() == 3));
        assertTrue(removed.stream().allMatch(p -> p.getY() == -2));

        added.clear();
        removed.clear();
        CubeTrackingView.difference(CubeTrackingView.of(0, 0, 0, 2),
                CubeTrackingView.of(0, -1, 0, 2), added::add, removed::add);
        assertEquals(25, added.size());
        assertEquals(25, removed.size());
        assertTrue(added.stream().allMatch(p -> p.getY() == -3));
        assertTrue(removed.stream().allMatch(p -> p.getY() == 2));
    }

    @Test
    void differenceForFarTeleportReplacesWholeVolume() {
        CubeTrackingView oldView = CubeTrackingView.of(0, 0, 0, 2);
        CubeTrackingView newView = CubeTrackingView.of(100, 50, -100, 2);
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.difference(oldView, newView, added::add, removed::add);
        assertEquals(125, added.size());
        assertEquals(125, removed.size());
        assertTrue(added.stream().allMatch(newView::contains));
        assertTrue(removed.stream().allMatch(oldView::contains));
    }

    @Test
    void emptyViewEmitsEverythingAsAdded() {
        List<CloPos> added = new ArrayList<>();
        CubeTrackingView.difference(CubeTrackingView.EMPTY, CubeTrackingView.of(0, 0, 0, 1),
                added::add, pos -> {
                    throw new AssertionError("unexpected removal " + pos);
                });
        assertEquals(27, added.size());
    }
}
