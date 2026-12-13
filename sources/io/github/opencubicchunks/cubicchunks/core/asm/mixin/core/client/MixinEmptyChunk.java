package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinChunk_Column;
import io.github.opencubicchunks.cubicchunks.core.world.cube.BlankCube;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.Collection;
import java.util.Collections;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.util.Constants;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinEmptyChunk.class */
@MethodsReturnNonnullByDefault
@Mixin({EmptyChunk.class})
@ParametersAreNonnullByDefault
@Implements({@Interface(iface = IColumn.class, prefix = "chunk$")})
public abstract class MixinEmptyChunk extends MixinChunk_Column {
    private Cube blankCube;

    @Inject(method = {Constants.CTOR}, at = {@At("RETURN")})
    private void cubicChunkColumn_construct(World worldIn, int x, int z, CallbackInfo cbi) {
        if (((ICubicWorld) worldIn).isCubicWorld()) {
            this.blankCube = new BlankCube((Chunk) this);
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinChunk_Column
    public ICube chunk$getCube(int cubeY) {
        return this.blankCube;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinChunk_Column
    public ICube chunk$removeCube(int cubeY) {
        return this.blankCube;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinChunk_Column
    public void chunk$addCube(ICube cube) {
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinChunk_Column
    public Collection<ICube> chunk$getLoadedCubes() {
        return Collections.emptySet();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.MixinChunk_Column
    public Iterable<ICube> chunk$getLoadedCubes(int startY, int endY) {
        return Collections.emptySet();
    }
}
