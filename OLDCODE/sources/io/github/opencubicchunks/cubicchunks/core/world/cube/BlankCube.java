package io.github.opencubicchunks.cubicchunks.core.world.cube;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.core.util.ticket.TicketList;
import io.github.opencubicchunks.cubicchunks.core.world.BlankEntityContainer;
import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.chunk.Chunk;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/cube/BlankCube.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class BlankCube extends Cube {
    public BlankCube(Chunk column) {
        super(new TicketList(null), column.func_177412_p(), column, new CubePos(0, 0, 0), null, new BlankEntityContainer(), new HashMap(), new ConcurrentLinkedQueue(), null);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    public boolean isEmpty() {
        return true;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    public boolean containsBlockPos(BlockPos blockPos) {
        return false;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    public IBlockState getBlockState(BlockPos pos) {
        return Blocks.field_150350_a.func_176223_P();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    public IBlockState getBlockState(int blockX, int localOrBlockY, int blockZ) {
        return Blocks.field_150350_a.func_176223_P();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    @Nullable
    public TileEntity getTileEntity(BlockPos pos, Chunk.EnumCreateEntityType creationType) {
        return null;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube
    public void onLoad() {
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube
    public void onUnload() {
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    public boolean needsSaving() {
        return false;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube
    public void markSaved() {
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    public int getLightFor(EnumSkyBlock lightType, BlockPos pos) {
        return lightType.field_77198_c;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube, io.github.opencubicchunks.cubicchunks.api.world.ICube
    public void setLightFor(EnumSkyBlock lightType, BlockPos pos, int light) {
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.world.cube.Cube
    public void markForRenderUpdate() {
    }
}
