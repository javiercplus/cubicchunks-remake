package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import io.github.opencubicchunks.cubicchunks.api.util.IntRange;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinWorld;
import io.github.opencubicchunks.cubicchunks.core.client.CubeProviderClient;
import io.github.opencubicchunks.cubicchunks.core.lighting.LightingManager;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinWorldClient.class */
@MethodsReturnNonnullByDefault
@Mixin({WorldClient.class})
@ParametersAreNonnullByDefault
@Implements({@Interface(iface = ICubicWorldInternal.Client.class, prefix = "world$")})
public abstract class MixinWorldClient extends MixinWorld implements ICubicWorldInternal.Client {

    @Shadow
    private ChunkProviderClient field_73033_b;

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Client
    public void initCubicWorldClient(IntRange heightRange, IntRange generationRange) {
        super.initCubicWorld(heightRange, generationRange);
        this.isCubicWorld = true;
        CubeProviderClient cubeProviderClient = new CubeProviderClient(this);
        this.field_73020_y = cubeProviderClient;
        this.field_73033_b = cubeProviderClient;
        this.lightingManager = new LightingManager((World) this);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinWorld, io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal
    public void tickCubicWorld() {
        getLightingManager().onTick();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinWorld, io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public CubeProviderClient getCubeCache() {
        return (CubeProviderClient) this.field_73033_b;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal.Client
    public void setHeightBounds(int minHeight1, int maxHeight1) {
        this.minHeight = minHeight1;
        this.maxHeight = maxHeight1;
    }
}
