package io.github.opencubicchunks.cubicchunks.core.world.column;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/column/ColumnTileEntityMap.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ColumnTileEntityMap implements Map<BlockPos, TileEntity> {
    private final IColumn column;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !ColumnTileEntityMap.class.desiredAssertionStatus();
    }

    public ColumnTileEntityMap(IColumn column) {
        this.column = column;
    }

    @Override // java.util.Map
    public int size() {
        return ((Integer) this.column.getLoadedCubes().stream().map((v0) -> {
            return v0.getTileEntityMap();
        }).map((v0) -> {
            return v0.size();
        }).reduce((v0, v1) -> {
            return Integer.sum(v0, v1);
        }).orElse(0)).intValue();
    }

    @Override // java.util.Map
    public boolean isEmpty() {
        return this.column.getLoadedCubes().stream().map((v0) -> {
            return v0.getTileEntityMap();
        }).allMatch((v0) -> {
            return v0.isEmpty();
        });
    }

    @Override // java.util.Map
    public boolean containsKey(Object o) {
        if (!(o instanceof BlockPos)) {
            return false;
        }
        BlockPos pos = (BlockPos) o;
        int y = Coords.blockToCube(pos.func_177956_o());
        ICube cube = this.column.getCube(y);
        return cube.getTileEntityMap().containsKey(o);
    }

    @Override // java.util.Map
    public boolean containsValue(Object o) {
        if (!(o instanceof TileEntity)) {
            return false;
        }
        BlockPos pos = ((TileEntity) o).func_174877_v();
        int y = Coords.blockToCube(pos.func_177956_o());
        ICube cube = this.column.getLoadedCube(y);
        if ($assertionsDisabled || cube != null) {
            return cube.getTileEntityMap().containsValue(o);
        }
        throw new AssertionError("Cube is null but tile entity in it exists!");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.util.Map
    @Nullable
    public TileEntity get(Object o) {
        if (!(o instanceof BlockPos)) {
            return null;
        }
        BlockPos pos = (BlockPos) o;
        int y = Coords.blockToCube(pos.func_177956_o());
        ICube cube = this.column.getCube(y);
        return cube.getTileEntityMap().get(o);
    }

    @Override // java.util.Map
    public TileEntity put(BlockPos blockPos, TileEntity tileEntity) {
        int y = Coords.blockToCube(blockPos.func_177956_o());
        ICube cube = this.column.getCube(y);
        return cube.getTileEntityMap().put(blockPos, tileEntity);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.util.Map
    @Nullable
    public TileEntity remove(Object o) {
        if (!(o instanceof BlockPos)) {
            return null;
        }
        BlockPos pos = (BlockPos) o;
        int y = Coords.blockToCube(pos.func_177956_o());
        ICube cube = this.column.getLoadedCube(y);
        if (cube == null) {
            return null;
        }
        return cube.getTileEntityMap().remove(pos);
    }

    @Override // java.util.Map
    public void putAll(Map<? extends BlockPos, ? extends TileEntity> map) {
        map.forEach(this::put);
    }

    @Override // java.util.Map
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override // java.util.Map
    public Set<BlockPos> keySet() {
        return new AbstractSet<BlockPos>() { // from class: io.github.opencubicchunks.cubicchunks.core.world.column.ColumnTileEntityMap.1
            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public int size() {
                return ColumnTileEntityMap.this.size();
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public boolean isEmpty() {
                return ColumnTileEntityMap.this.isEmpty();
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public boolean contains(Object o) {
                return ColumnTileEntityMap.this.containsKey(o);
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.Set
            @Nonnull
            public Iterator<BlockPos> iterator() {
                return new Iterator<BlockPos>() { // from class: io.github.opencubicchunks.cubicchunks.core.world.column.ColumnTileEntityMap.1.1
                    Iterator<? extends ICube> cubes;
                    Iterator<BlockPos> curIt;
                    BlockPos nextVal;

                    {
                        this.cubes = ColumnTileEntityMap.this.column.getLoadedCubes().iterator();
                        this.curIt = !this.cubes.hasNext() ? null : this.cubes.next().getTileEntityMap().keySet().iterator();
                    }

                    @Override // java.util.Iterator
                    public boolean hasNext() {
                        if (this.nextVal != null) {
                            return true;
                        }
                        if (this.curIt == null) {
                            return false;
                        }
                        while (!this.curIt.hasNext() && this.cubes.hasNext()) {
                            this.curIt = this.cubes.next().getTileEntityMap().keySet().iterator();
                        }
                        if (!this.curIt.hasNext()) {
                            return false;
                        }
                        this.nextVal = this.curIt.next();
                        return true;
                    }

                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.util.Iterator
                    public BlockPos next() {
                        if (hasNext()) {
                            BlockPos next = this.nextVal;
                            this.nextVal = null;
                            return next;
                        }
                        throw new NoSuchElementException();
                    }
                };
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public boolean remove(Object o) {
                return ColumnTileEntityMap.this.remove(o) != null;
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public void clear() {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override // java.util.Map
    public Collection<TileEntity> values() {
        return new AbstractCollection<TileEntity>() { // from class: io.github.opencubicchunks.cubicchunks.core.world.column.ColumnTileEntityMap.2
            @Override // java.util.AbstractCollection, java.util.Collection
            public int size() {
                return ColumnTileEntityMap.this.size();
            }

            @Override // java.util.AbstractCollection, java.util.Collection
            public boolean isEmpty() {
                return ColumnTileEntityMap.this.isEmpty();
            }

            @Override // java.util.AbstractCollection, java.util.Collection
            public boolean contains(Object o) {
                return ColumnTileEntityMap.this.containsValue(o);
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable
            public Iterator<TileEntity> iterator() {
                return new Iterator<TileEntity>() { // from class: io.github.opencubicchunks.cubicchunks.core.world.column.ColumnTileEntityMap.2.1
                    Iterator<? extends ICube> cubes;
                    Iterator<TileEntity> curIt;
                    TileEntity nextVal;

                    {
                        this.cubes = ColumnTileEntityMap.this.column.getLoadedCubes().iterator();
                        this.curIt = !this.cubes.hasNext() ? null : this.cubes.next().getTileEntityMap().values().iterator();
                    }

                    @Override // java.util.Iterator
                    public boolean hasNext() {
                        if (this.nextVal != null) {
                            return true;
                        }
                        if (this.curIt == null) {
                            return false;
                        }
                        while (!this.curIt.hasNext() && this.cubes.hasNext()) {
                            this.curIt = this.cubes.next().getTileEntityMap().values().iterator();
                        }
                        if (!this.curIt.hasNext()) {
                            return false;
                        }
                        this.nextVal = this.curIt.next();
                        return true;
                    }

                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.util.Iterator
                    public TileEntity next() {
                        if (hasNext()) {
                            TileEntity next = this.nextVal;
                            this.nextVal = null;
                            return next;
                        }
                        throw new NoSuchElementException();
                    }
                };
            }

            @Override // java.util.AbstractCollection, java.util.Collection
            public boolean add(TileEntity tileEntity) {
                return ColumnTileEntityMap.this.put(tileEntity.func_174877_v(), tileEntity) == null;
            }

            @Override // java.util.AbstractCollection, java.util.Collection
            public boolean remove(Object o) {
                if (!(o instanceof TileEntity)) {
                    return false;
                }
                TileEntity te = (TileEntity) o;
                return ColumnTileEntityMap.this.remove(te.func_174877_v(), te);
            }

            @Override // java.util.AbstractCollection, java.util.Collection
            public void clear() {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override // java.util.Map
    public Set<Map.Entry<BlockPos, TileEntity>> entrySet() {
        return new AbstractSet<Map.Entry<BlockPos, TileEntity>>() { // from class: io.github.opencubicchunks.cubicchunks.core.world.column.ColumnTileEntityMap.3
            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public int size() {
                return ColumnTileEntityMap.this.size();
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public boolean isEmpty() {
                return ColumnTileEntityMap.this.isEmpty();
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public boolean contains(Object o) {
                return ColumnTileEntityMap.this.containsKey(o);
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.Set
            @Nonnull
            public Iterator<Map.Entry<BlockPos, TileEntity>> iterator() {
                return new Iterator<Map.Entry<BlockPos, TileEntity>>() { // from class: io.github.opencubicchunks.cubicchunks.core.world.column.ColumnTileEntityMap.3.1
                    Iterator<? extends ICube> cubes;
                    Iterator<Map.Entry<BlockPos, TileEntity>> curIt;
                    Map.Entry<BlockPos, TileEntity> nextVal;

                    {
                        this.cubes = ColumnTileEntityMap.this.column.getLoadedCubes().iterator();
                        this.curIt = !this.cubes.hasNext() ? null : this.cubes.next().getTileEntityMap().entrySet().iterator();
                    }

                    @Override // java.util.Iterator
                    public boolean hasNext() {
                        if (this.nextVal != null) {
                            return true;
                        }
                        if (this.curIt == null) {
                            return false;
                        }
                        while (!this.curIt.hasNext() && this.cubes.hasNext()) {
                            this.curIt = this.cubes.next().getTileEntityMap().entrySet().iterator();
                        }
                        if (!this.curIt.hasNext()) {
                            return false;
                        }
                        this.nextVal = this.curIt.next();
                        return true;
                    }

                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.util.Iterator
                    public Map.Entry<BlockPos, TileEntity> next() {
                        if (hasNext()) {
                            Map.Entry<BlockPos, TileEntity> e = this.nextVal;
                            this.nextVal = null;
                            return e;
                        }
                        throw new NoSuchElementException();
                    }
                };
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public boolean remove(Object o) {
                return ColumnTileEntityMap.this.remove(o) != null;
            }

            @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
            public void clear() {
                throw new UnsupportedOperationException();
            }
        };
    }
}
