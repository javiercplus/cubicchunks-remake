package io.github.opencubicchunks.cubicchunks.mixin.core.common.server.level;

import javax.annotation.Nullable;

import io.github.opencubicchunks.cubicchunks.server.level.CubeTrackingView;
import io.github.opencubicchunks.cubicchunks.server.level.CubicPlayerTracker;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer implements CubicPlayerTracker {
    @Unique private CubeTrackingView cc_cubeTrackingView;

    @Override
    @Nullable
    public CubeTrackingView cubicchunks$getCubeTrackingView() {
        return this.cc_cubeTrackingView;
    }

    @Override
    public void cubicchunks$setCubeTrackingView(CubeTrackingView view) {
        this.cc_cubeTrackingView = view;
    }
}
