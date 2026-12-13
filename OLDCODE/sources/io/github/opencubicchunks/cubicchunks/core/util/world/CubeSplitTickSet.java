package io.github.opencubicchunks.cubicchunks.core.util.world;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.NextTickListEntry;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/world/CubeSplitTickSet.class */
public class CubeSplitTickSet implements Set<NextTickListEntry> {
    private final Map<CubePos, NextTickListEntryHashSet> byCube = new HashMap();
    private final NextTickListEntryHashSet all = new NextTickListEntryHashSet();

    public Set<NextTickListEntry> getForCube(CubePos pos) {
        Set<NextTickListEntry> val = this.byCube.get(pos);
        return val == null ? Collections.emptySet() : val;
    }

    @Override // java.util.Set, java.util.Collection
    public int size() {
        return this.all.size();
    }

    @Override // java.util.Set, java.util.Collection
    public boolean isEmpty() {
        return this.all.isEmpty();
    }

    @Override // java.util.Set, java.util.Collection
    public boolean contains(Object o) {
        return this.all.contains(o);
    }

    @Override // java.util.Set, java.util.Collection, java.lang.Iterable
    public Iterator<NextTickListEntry> iterator() {
        return new Iterator<NextTickListEntry>() { // from class: io.github.opencubicchunks.cubicchunks.core.util.world.CubeSplitTickSet.1
            private final Iterator<NextTickListEntry> it;
            private NextTickListEntry lastEntry = null;

            {
                this.it = CubeSplitTickSet.this.all.iterator();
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
                CubeSplitTickSet.this.removeByCube(this.lastEntry);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeByCube(NextTickListEntry e) {
        CubePos pos = CubePos.fromBlockCoords(e.field_180282_a);
        Set<NextTickListEntry> set = this.byCube.get(pos);
        set.remove(e);
        if (set.isEmpty()) {
            this.byCube.remove(pos);
        }
    }

    @Override // java.util.Set, java.util.Collection
    public Object[] toArray() {
        return this.all.toArray();
    }

    @Override // java.util.Set, java.util.Collection
    public <T> T[] toArray(T[] tArr) {
        return (T[]) this.all.toArray(tArr);
    }

    @Override // java.util.Set, java.util.Collection
    public boolean add(NextTickListEntry e) {
        boolean ret = this.all.add(e);
        this.byCube.computeIfAbsent(CubePos.fromBlockCoords(e.field_180282_a), x -> {
            return new NextTickListEntryHashSet();
        }).add(e);
        return ret;
    }

    @Override // java.util.Set, java.util.Collection
    public boolean remove(Object o) {
        boolean ret = this.all.remove(o);
        if (ret) {
            removeByCube((NextTickListEntry) o);
        }
        return ret;
    }

    @Override // java.util.Set, java.util.Collection
    public boolean containsAll(Collection<?> c) {
        return this.all.containsAll(c);
    }

    @Override // java.util.Set, java.util.Collection
    public boolean addAll(Collection<? extends NextTickListEntry> c) {
        boolean ret = false;
        for (NextTickListEntry entry : c) {
            if (add(entry)) {
                ret = true;
            }
        }
        return ret;
    }

    @Override // java.util.Set, java.util.Collection
    public boolean retainAll(Collection<?> c) {
        Iterator<NextTickListEntry> it = iterator();
        boolean changed = false;
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override // java.util.Set, java.util.Collection
    public boolean removeAll(Collection<?> c) {
        boolean ret = false;
        for (Object entry : c) {
            if (remove(entry)) {
                ret = true;
            }
        }
        return ret;
    }

    @Override // java.util.Set, java.util.Collection
    public void clear() {
        this.all.clear();
        this.byCube.clear();
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/world/CubeSplitTickSet$EqualsHashCodeWrapper.class */
    public static final class EqualsHashCodeWrapper<T extends Comparable<T>> implements Comparable<EqualsHashCodeWrapper<T>> {
        final T entry;

        public EqualsHashCodeWrapper(T entry) {
            this.entry = entry;
        }

        public int hashCode() {
            return this.entry.hashCode();
        }

        public boolean equals(Object entry) {
            if (!(entry instanceof EqualsHashCodeWrapper)) {
                return false;
            }
            return this.entry.equals(((EqualsHashCodeWrapper) entry).entry);
        }

        @Override // java.lang.Comparable
        public int compareTo(EqualsHashCodeWrapper<T> other) {
            if (equals(other)) {
                return 0;
            }
            return this.entry.compareTo(other.entry);
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/world/CubeSplitTickSet$NextTickListEntryHashSet.class */
    public static final class NextTickListEntryHashSet extends AbstractSet<NextTickListEntry> {
        private final Set<EqualsHashCodeWrapper<NextTickListEntry>> backingSet = new HashSet();

        @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.Set
        public Iterator<NextTickListEntry> iterator() {
            return new Iterator<NextTickListEntry>() { // from class: io.github.opencubicchunks.cubicchunks.core.util.world.CubeSplitTickSet.NextTickListEntryHashSet.1
                final Iterator<EqualsHashCodeWrapper<NextTickListEntry>> it;

                {
                    this.it = NextTickListEntryHashSet.this.backingSet.iterator();
                }

                @Override // java.util.Iterator
                public boolean hasNext() {
                    return this.it.hasNext();
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // java.util.Iterator
                public NextTickListEntry next() {
                    return this.it.next().entry;
                }
            };
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
        public int size() {
            return this.backingSet.size();
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
        public boolean contains(Object entry) {
            if (!(entry instanceof NextTickListEntry)) {
                return false;
            }
            return this.backingSet.contains(new EqualsHashCodeWrapper((NextTickListEntry) entry));
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
        public boolean add(NextTickListEntry entry) {
            return this.backingSet.add(new EqualsHashCodeWrapper<>(entry));
        }

        @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
        public boolean remove(Object entry) {
            if (!(entry instanceof NextTickListEntry)) {
                return false;
            }
            return this.backingSet.remove(new EqualsHashCodeWrapper((NextTickListEntry) entry));
        }
    }
}
