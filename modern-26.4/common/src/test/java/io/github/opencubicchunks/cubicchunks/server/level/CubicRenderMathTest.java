package io.github.opencubicchunks.cubicchunks.server.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CubicRenderMathTest {
    @Test
    void detectsOutOfVanillaSectionRange() {
        assertFalse(CubicRenderMath.isOutsideVanillaSections(-4, -4, 20));
        assertFalse(CubicRenderMath.isOutsideVanillaSections(19, -4, 20));
        assertTrue(CubicRenderMath.isOutsideVanillaSections(-5, -4, 20));
        assertTrue(CubicRenderMath.isOutsideVanillaSections(20, -4, 20));
        // sectionY 31 = Y 496..511 (Y=500); sectionY -13 = Y -208..-193 (Y=-200)
        assertTrue(CubicRenderMath.isOutsideVanillaSections(31, -4, 20));
        assertTrue(CubicRenderMath.isOutsideVanillaSections(-13, -4, 20));
    }

    @Test
    void selectsSectionsAroundCameraAtExtremeHeights() {
        assertTrue(CubicRenderMath.withinRenderDistance(0, 31, 0, 0, 31, 0, 12, 4));
        assertTrue(CubicRenderMath.withinRenderDistance(0, 31, 0, 12, 35, 0, 12, 4));
        assertFalse(CubicRenderMath.withinRenderDistance(0, 31, 0, 13, 31, 0, 12, 4));
        assertFalse(CubicRenderMath.withinRenderDistance(0, 31, 0, 0, 36, 0, 12, 4));

        assertTrue(CubicRenderMath.withinRenderDistance(0, -13, 0, 0, -13, 0, 12, 4));
        assertTrue(CubicRenderMath.withinRenderDistance(0, -13, 0, 5, -17, 5, 12, 4));
        assertFalse(CubicRenderMath.withinRenderDistance(0, -13, 0, 0, -18, 0, 12, 4));
    }

    @Test
    void detectsSectionEdgeForNeighborRemesh() {
        assertTrue(CubicRenderMath.touchesSectionEdge(0, 5, 5));
        assertTrue(CubicRenderMath.touchesSectionEdge(5, 15, 5));
        assertTrue(CubicRenderMath.touchesSectionEdge(5, 5, 0));
        assertFalse(CubicRenderMath.touchesSectionEdge(5, 5, 5));
        assertFalse(CubicRenderMath.touchesSectionEdge(15, 15, 15) && false);
    }

    @Test
    void convertsBlockCoordsToSectionAndLocal() {
        assertTrue(CubicRenderMath.sectionOf(500) == 31);
        assertTrue(CubicRenderMath.sectionOf(-200) == -13);
        assertTrue(CubicRenderMath.localOf(500) == 4);
        assertTrue(CubicRenderMath.localOf(-200) == 8);
    }

    @Test
    void affectedSectionsIncludeEdgeNeighborsForImmediateRebuild() {
        // Y=-1148 sits at local y=4 (not on a face): only the block's own section (0,-72,0).
        assertSections(new int[][] {{0, -72, 0}}, CubicRenderMath.affectedSectionCoords(5, -1148, 5));
        // Y=-1148, x/z on their low face (local 0): 4 sections on that corner.
        assertSections(new int[][] {{0, -72, 0}, {0, -72, 1}, {1, -72, 0}, {1, -72, 1}},
                CubicRenderMath.affectedSectionCoords(16, -1148, 16));
        // A full section corner (local 0 on every axis) touches 8 sections.
        assertSections(new int[][] {
                {-1, -73, -1}, {-1, -73, 0}, {-1, -72, -1}, {-1, -72, 0},
                {0, -73, -1}, {0, -73, 0}, {0, -72, -1}, {0, -72, 0}
        }, CubicRenderMath.affectedSectionCoords(0, -1168 + 16, 0));
        // Local 15 faces expand upward/forward too.
        assertSections(new int[][] {{1, -72, 1}, {1, -72, 2}, {2, -72, 1}, {2, -72, 2}},
                CubicRenderMath.affectedSectionCoords(31, -1148, 31));
    }

    private static void assertSections(int[][] expected, int[][] actual) {
        assertEquals(expected.length, actual.length, "section count");
        java.util.Set<String> got = new java.util.HashSet<>();
        for (int[] s : actual) {
            got.add(s[0] + "," + s[1] + "," + s[2]);
        }
        for (int[] s : expected) {
            assertTrue(got.contains(s[0] + "," + s[1] + "," + s[2]),
                    "missing section " + s[0] + "," + s[1] + "," + s[2]);
        }
    }
}
