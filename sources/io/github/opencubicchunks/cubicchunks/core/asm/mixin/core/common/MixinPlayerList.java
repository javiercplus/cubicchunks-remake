package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.server.ICubicPlayerList;
import io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinPlayerList.class */
@MethodsReturnNonnullByDefault
@Mixin({PlayerList.class})
@ParametersAreNonnullByDefault
public abstract class MixinPlayerList implements ICubicPlayerList {

    @Shadow
    private int field_72402_d;

    @Shadow
    @Final
    private MinecraftServer field_72400_f;
    protected int verticalViewDistance = -1;

    @Override // io.github.opencubicchunks.cubicchunks.core.server.ICubicPlayerList
    public int getVerticalViewDistance() {
        return this.verticalViewDistance < 0 ? this.field_72402_d : this.verticalViewDistance;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.ICubicPlayerList
    public int getRawVerticalViewDistance() {
        return this.verticalViewDistance;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.server.ICubicPlayerList
    public void setVerticalViewDistance(int dist) {
        this.verticalViewDistance = dist;
        if (this.field_72400_f.field_71305_c != null) {
            for (ICubicWorld iCubicWorld : this.field_72400_f.field_71305_c) {
                if (iCubicWorld != null && iCubicWorld.isCubicWorld()) {
                    ((PlayerCubeMap) iCubicWorld.func_184164_w()).setPlayerViewDistance(this.field_72402_d, dist);
                    iCubicWorld.func_73039_n().setVertViewDistance(dist);
                }
            }
        }
    }
}
