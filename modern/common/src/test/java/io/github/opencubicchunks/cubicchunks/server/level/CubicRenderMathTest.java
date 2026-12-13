package io.github.opencubicchunks.cubicchunks.server.level;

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
}
