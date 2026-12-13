package io.github.opencubicchunks.cubicchunks.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class CubicStreamMathTest {
    @Test
    void centerCubeHasTopPriority() {
        double center = CubicStreamMath.score(0, 0, 0, 0, 0, 1);
        double near = CubicStreamMath.score(0, 0, 1, 0, 0, 1);
        assertTrue(center < near);
    }

    @Test
    void closerCubesOutrankFartherOnes() {
        double near = CubicStreamMath.score(0, 0, 32, 0, 0, 1);
        double far = CubicStreamMath.score(0, 0, 96, 0, 0, 1);
        assertTrue(near < far);
    }

    @Test
    void cubesInFrontOutrankCubesBehind() {
        // Same distance (64 blocks away), one in front (+Z), one behind (-Z).
        double inFront = CubicStreamMath.score(0, 0, 64, 0, 0, 1);
        double behind = CubicStreamMath.score(0, 0, -64, 0, 0, 1);
        assertTrue(inFront < behind);
    }

    @Test
    void ordersTheLocalNeighbourhoodAsExpected() {
        // Player looks toward +Z. Score favours proximity first, then look alignment, so the
        // expected order is: centre, forward-near, side, behind, forward-far.
        double[] offsets = {
                CubicStreamMath.score(0, 0, 0, 0, 0, 1),    // centre (top priority)
                CubicStreamMath.score(0, 0, 32, 0, 0, 1),   // forward near (dist 32)
                CubicStreamMath.score(32, 0, 0, 0, 0, 1),   // side (dist 32)
                CubicStreamMath.score(0, 0, -64, 0, 0, 1),  // behind (dist 64)
                CubicStreamMath.score(0, 0, 96, 0, 0, 1)    // forward far (dist 96)
        };
        List<Double> ordered = new ArrayList<>();
        for (double d : offsets) {
            ordered.add(d);
        }
        List<Double> sorted = new ArrayList<>(ordered);
        sorted.sort(Double::compare);
        assertTrue(sorted.equals(ordered), "neighbourhood should already be ranked by score");
    }
}
