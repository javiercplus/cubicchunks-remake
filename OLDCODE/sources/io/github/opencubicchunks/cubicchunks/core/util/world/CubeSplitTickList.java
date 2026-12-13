package io.github.opencubicchunks.cubicchunks.core.util.world;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.world.NextTickListEntry;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/world/CubeSplitTickList.class */
public class CubeSplitTickList extends AbstractList<NextTickListEntry> {
    private final Map<CubePos, List<NextTickListEntry>> byCube = new HashMap();
    private final List<NextTickListEntry> all = new ArrayList();

    public List<NextTickListEntry> getForCube(CubePos pos) {
        List<NextTickListEntry> val = this.byCube.get(pos);
        return val == null ? Collections.emptyList() : val;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public int size() {
        return this.all.size();
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean isEmpty() {
        return this.all.isEmpty();
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean contains(Object o) {
        return this.all.contains(o);
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.List
    public Iterator<NextTickListEntry> iterator() {
        return new Iterator<NextTickListEntry>() { // from class: io.github.opencubicchunks.cubicchunks.core.util.world.CubeSplitTickList.1
            private final Iterator<NextTickListEntry> it;
            private NextTickListEntry lastEntry = null;

            {
                this.it = CubeSplitTickList.this.all.iterator();
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                return this.it.hasNext();
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.Iterator
            public NextTickListEntry next() {
                NextTickListEntry next = this.it.next();
                this.lastEntry = next;
                return next;
            }

            @Override // java.util.Iterator
            public void remove() {
                this.it.remove();
                CubeSplitTickList.this.removeByCube(this.lastEntry);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeByCube(NextTickListEntry e) {
        CubePos pos = CubePos.fromBlockCoords(e.field_180282_a);
        List<NextTickListEntry> list = this.byCube.get(pos);
        list.remove(e);
        if (list.isEmpty()) {
            this.byCube.remove(pos);
        }
    }

    private void addByCube(NextTickListEntry e) {
        this.byCube.computeIfAbsent(CubePos.fromBlockCoords(e.field_180282_a), x -> {
            return new ArrayList();
        }).add(e);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public Object[] toArray() {
        return this.all.toArray();
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public <T> T[] toArray(T[] tArr) {
        return (T[]) this.all.toArray(tArr);
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean add(NextTickListEntry e) {
        this.all.add(e);
        addByCube(e);
        return true;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean remove(Object o) {
        boolean ret = this.all.remove(o);
        if (ret) {
            removeByCube((NextTickListEntry) o);
        }
        return ret;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean containsAll(Collection<?> c) {
        return this.all.containsAll(c);
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public void clear() {
        this.all.clear();
        this.byCube.clear();
    }

    @Override // java.util.AbstractList, java.util.List
    public NextTickListEntry get(int index) {
        return this.all.get(index);
    }

    @Override // java.util.AbstractList, java.util.List
    public NextTickListEntry set(int index, NextTickListEntry e) {
        NextTickListEntry old = this.all.set(index, e);
        removeByCube(old);
        addByCube(e);
        return null;
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(int index, NextTickListEntry element) {
        this.all.add(index, element);
        addByCube(element);
    }

    @Override // java.util.AbstractList, java.util.List
    public NextTickListEntry remove(int index) {
        NextTickListEntry old = this.all.remove(index);
        removeByCube(old);
        return old;
    }

    @Override // java.util.AbstractList, java.util.List
    public int indexOf(Object o) {
        return this.all.indexOf(o);
    }

    @Override // java.util.AbstractList, java.util.List
    public int lastIndexOf(Object o) {
        return this.all.lastIndexOf(o);
    }
}
