package io.github.opencubicchunks.cubicchunks.core.block.state;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/block/state/BlockStairsFieldBasedStateImplementation.class */
public class BlockStairsFieldBasedStateImplementation extends BlockStateContainer.StateImplementation {
    private final IBlockState[] propertyValueArray;
    private final EnumFacing facing;
    private final BlockStairs.EnumHalf half;
    private final BlockStairs.EnumShape shape;

    /* JADX WARN: Multi-variable type inference failed */
    public BlockStairsFieldBasedStateImplementation(Block blockIn, ImmutableMap<IProperty<?>, Comparable<?>> propertiesIn, IBlockState[] propertyValueArrayIn) {
        super(blockIn, propertiesIn);
        this.facing = (EnumFacing) propertiesIn.get(BlockStairs.field_176309_a);
        this.half = (BlockStairs.EnumHalf) propertiesIn.get(BlockStairs.field_176308_b);
        this.shape = (BlockStairs.EnumShape) propertiesIn.get(BlockStairs.field_176310_M);
        this.propertyValueArray = propertyValueArrayIn;
        this.propertyValueArray[propertyIndex(this.facing, this.half, this.shape)] = this;
    }

    private static int propertyIndex(EnumFacing facingIn, BlockStairs.EnumHalf halfIn, BlockStairs.EnumShape shapeIn) {
        return facingIn.ordinal() | (halfIn.ordinal() << 3) | (shapeIn.ordinal() << 4);
    }

    public <T extends Comparable<T>> T func_177229_b(IProperty<T> property) {
        if (property == BlockStairs.field_176309_a) {
            return this.facing;
        }
        if (property == BlockStairs.field_176308_b) {
            return this.half;
        }
        if (property == BlockStairs.field_176310_M) {
            return this.shape;
        }
        throw new IllegalArgumentException("Cannot get property " + property + " as it does not exist in " + func_177230_c().func_176194_O());
    }

    /* JADX WARN: Incorrect types in method signature: <T::Ljava/lang/Comparable<TT;>;V:TT;>(Lnet/minecraft/block/properties/IProperty<TT;>;TV;)Lnet/minecraft/block/state/IBlockState; */
    public IBlockState func_177226_a(IProperty iProperty, Comparable comparable) {
        int index;
        if (iProperty == BlockStairs.field_176309_a) {
            index = propertyIndex((EnumFacing) comparable, this.half, this.shape);
        } else if (iProperty == BlockStairs.field_176308_b) {
            index = propertyIndex(this.facing, (BlockStairs.EnumHalf) comparable, this.shape);
        } else if (iProperty == BlockStairs.field_176310_M) {
            index = propertyIndex(this.facing, this.half, (BlockStairs.EnumShape) comparable);
        } else {
            throw new IllegalArgumentException("Cannot set property " + iProperty + " as it does not exist in " + func_177230_c().func_176194_O());
        }
        return this.propertyValueArray[index];
    }

    public void func_185908_a(World worldIn, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes, @Nullable Entity entityIn, boolean isActualState) {
        int x1 = pos.func_177958_n();
        int y1 = pos.func_177956_o();
        int z1 = pos.func_177952_p();
        int x2 = x1 + 1;
        int y2 = y1 + 1;
        int z2 = z1 + 1;
        if (entityBox.field_72340_a < x2 && entityBox.field_72336_d > x1 && entityBox.field_72338_b < y2 && entityBox.field_72337_e > y1 && entityBox.field_72339_c < z2 && entityBox.field_72334_f > z1) {
            func_177230_c().func_185477_a(this, worldIn, pos, entityBox, collidingBoxes, entityIn, isActualState);
        }
    }
}
