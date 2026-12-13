package io.github.opencubicchunks.cubicchunks.server.level;

import javax.annotation.Nullable;


/** Duck interface mixed into vanilla {@code ServerPlayer}. */
public interface CubicPlayerTracker {
    @Nullable
    CubeTrackingView cubicchunks$getCubeTrackingView();

    void cubicchunks$setCubeTrackingView(CubeTrackingView view);
}
