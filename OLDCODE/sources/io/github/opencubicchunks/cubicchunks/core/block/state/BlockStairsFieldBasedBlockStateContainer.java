package io.github.opencubicchunks.cubicchunks.core.block.state;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/block/state/BlockStairsFieldBasedBlockStateContainer.class */
public class BlockStairsFieldBasedBlockStateContainer extends BlockStateContainer {
    private IBlockState[] propertyValueArray;

    public BlockStairsFieldBasedBlockStateContainer(Block blockIn, IProperty<?>[] properties) {
        super(blockIn, properties);
        this.propertyValueArray = new IBlockState[127];
    }

    protected BlockStateContainer.StateImplementation createState(Block block, ImmutableMap<IProperty<?>, Comparable<?>> properties, @Nullable ImmutableMap<IUnlistedProperty<?>, Optional<?>> unlistedProperties) {
        if (this.propertyValueArray == null) {
            this.propertyValueArray = new IBlockState[127];
        }
        return new BlockStairsFieldBasedStateImplementation(block, properties, this.propertyValueArray);
    }
}
