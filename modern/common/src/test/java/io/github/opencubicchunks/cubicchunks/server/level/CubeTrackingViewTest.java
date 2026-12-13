package io.github.opencubicchunks.cubicchunks.server.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import org.junit.jupiter.api.Test;

class CubeTrackingViewTest {
    @Test
    void containsCenterAndRespectsEllipsoidBounds() {
        CubeTrackingView view = CubeTrackingView.of(5, -3, 7, 2, 2);
        assertTrue(view.contains(5, -3, 7));
        assertTrue(view.contains(6, -3, 8)); // dx=1, dz=1 -> 2 <= 4
        assertTrue(view.contains(5, -4, 7)); // dy=-1
        // Box corners are excluded by the ellipsoid.
        assertFalse(view.contains(7, -3, 9)); // dx=2, dz=2 -> 8 > 4
        assertFalse(view.contains(7, -4, 8)); // dx=2, dy=-1, dz=1 -> 6 > 4
        assertFalse(view.contains(8, -3, 7)); // dx=3 -> outside
        assertFalse(view.contains(5, -6, 7)); // dy=-3 -> outside
        assertFalse(view.contains(CloPos.column(5, 7)));
        assertTrue(view.contains(CloPos.cube(5, -3, 7)));
    }

    @Test
    void sphericalViewIsMuchSmallerThanTheBox() {
        CubeTrackingView view = CubeTrackingView.of(0, 0, 0, 2, 2);
        List<CloPos> cubes = new ArrayList<>();
        view.forEach(cubes::add);
        assertEquals(33, cubes.size(), "sphere of radius 2 lattice points");
        assertEquals(33, view.volume());
        assertEquals(125, 5 * 5 * 5, "the old rigid box would have been 125");
        assertTrue(cubes.stream().allMatch(view::contains));
        // Explicit corner checks.
        assertFalse(view.contains(2, 2, 2));
        assertTrue(view.contains(2, 0, 0));
        assertTrue(view.contains(0, 2, 0));
        assertTrue(view.contains(1, 1, 1));
    }

    @Test
    void verticalRadiusIsBoundedIndependently() {
        // Horizontal ±4, vertical only ±2 (the moving-fast cap).
        CubeTrackingView view = CubeTrackingView.of(0, 0, 0, 4, 2);
        assertTrue(view.contains(4, 0, 0));
        assertTrue(view.contains(0, 2, 0));
        assertFalse(view.contains(0, 3, 0), "vertical must be capped at ±2");
        assertTrue(view.contains(3, 1, 0)); // 9/16 + 1/4 <= 1
        assertFalse(view.contains(4, 2, 0)); // 1 + 1 > 1
    }

    @Test
    void differenceMovingPlusXEmitsOnlyEnteringAndLeavingCubes() {
        CubeTrackingView oldView = CubeTrackingView.of(0, 0, 0, 2, 2);
        CubeTrackingView newView = CubeTrackingView.of(1, 0, 0, 2, 2);
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.difference(oldView, newView, added::add, removed::add);
        assertEquals(added.size(), removed.size());
        assertFalse(added.isEmpty());
        assertTrue(added.stream().allMatch(p -> newView.contains(p) && !oldView.contains(p)));
        assertTrue(removed.stream().allMatch(p -> oldView.contains(p) && !newView.contains(p)));
    }

    @Test
    void differenceMovingPlusAndMinusYEmitsHorizontalCaps() {
        CubeTrackingView down = CubeTrackingView.of(0, -1, 0, 2, 2);
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.difference(CubeTrackingView.of(0, 0, 0, 2, 2), down, added::add, removed::add);
        assertEquals(added.size(), removed.size());
        assertTrue(added.stream().allMatch(p -> down.contains(p) && p.getY() < 0));
        assertTrue(removed.stream().allMatch(p -> p.getY() > -1));
    }

    @Test
    void differenceForFarTeleportReplacesWholeVolume() {
        CubeTrackingView oldView = CubeTrackingView.of(0, 0, 0, 2, 2);
        CubeTrackingView newView = CubeTrackingView.of(100, 50, -100, 2, 2);
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();
        CubeTrackingView.difference(oldView, newView, added::add, removed::add);
        assertEquals(newView.volume(), added.size());
        assertEquals(oldView.volume(), removed.size());
        assertTrue(added.stream().allMatch(newView::contains));
        assertTrue(removed.stream().allMatch(oldView::contains));
    }

    @Test
    void emptyViewEmitsEverythingAsAdded() {
        List<CloPos> added = new ArrayList<>();
        CubeTrackingView.difference(CubeTrackingView.EMPTY, CubeTrackingView.of(0, 0, 0, 1, 1),
                added::add, pos -> {
                    throw new AssertionError("unexpected removal " + pos);
                });
        assertEquals(7, added.size(), "sphere of radius 1 lattice points");
    }

    @Test
    void hysteresisKeepsBorderCubesSubscribedAcrossBackAndForth() {
        // Flat (vertical 0) horizontal radius 1 keeps the arithmetic easy to reason about.
        CubeTrackingView load0 = CubeTrackingView.of(0, 0, 0, 1, 0);
        CubeTrackingView unload0 = CubeTrackingView.of(0, 0, 0, 2, 1);
        LongOpenHashSet subscribed = new LongOpenHashSet();
        List<CloPos> added = new ArrayList<>();
        List<CloPos> removed = new ArrayList<>();

        CubeTrackingView.hysteresisDelta(load0, unload0, subscribed, added::add, removed::add);
        assertEquals(5, added.size()); // centre + 4 neighbours
        assertEquals(0, removed.size());
        int base = subscribed.size();

        // Step +X: only the leading cubes are added; the trailing ones stay inside unload0.
        added.clear();
        removed.clear();
        CubeTrackingView load1 = CubeTrackingView.of(1, 0, 0, 1, 0);
        CubeTrackingView unload1 = CubeTrackingView.of(1, 0, 0, 2, 1);
        CubeTrackingView.hysteresisDelta(load1, unload1, subscribed, added::add, removed::add);
        assertEquals(3, added.size());
        assertEquals(0, removed.size(), "stepping one cube must not drop the trailing edge");
        int afterStep = subscribed.size();

        // Step back -X: the cubes that just came into range are still within unload radius,
        // so nothing is dropped and nothing is re-added (no churn).
        added.clear();
        removed.clear();
        CubeTrackingView.hysteresisDelta(load0, unload0, subscribed, added::add, removed::add);
        assertEquals(0, added.size(), "no re-send churn when stepping back");
        assertEquals(0, removed.size(), "no premature DropCubePayload at the border");
        assertEquals(afterStep, subscribed.size());
        assertTrue(subscribed.size() >= base);
    }
}
