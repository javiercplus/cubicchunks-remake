package io.github.opencubicchunks.cubicchunks.core.block.state;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/block/state/FullBlockStateImplementation.class */
public class FullBlockStateImplementation extends BlockStateContainer.StateImplementation {
    public FullBlockStateImplementation(Block blockIn, ImmutableMap<IProperty<?>, Comparable<?>> propertiesIn) {
        super(blockIn, propertiesIn);
    }

    public void func_185908_a(World worldIn, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes, @Nullable Entity entityIn, boolean isActualState) {
        int x1 = pos.func_177958_n();
        int y1 = pos.func_177956_o();
        int z1 = pos.func_177952_p();
        int x2 = x1 + 1;
        int y2 = y1 + 1;
        int z2 = z1 + 1;
        if (entityBox.field_72340_a < x2 && entityBox.field_72336_d > x1 && entityBox.field_72338_b < y2 && entityBox.field_72337_e > y1 && entityBox.field_72339_c < z2 && entityBox.field_72334_f > z1) {
            collidingBoxes.add(new AxisAlignedBB(x1, y1, z1, x2, y2, z2));
        }
    }
}
