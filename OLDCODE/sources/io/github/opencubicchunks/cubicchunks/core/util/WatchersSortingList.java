package io.github.opencubicchunks.cubicchunks.core.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.function.Predicate;
import javax.annotation.Nonnull;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/WatchersSortingList.class */
public class WatchersSortingList<T> implements Iterable<T> {
    private final Comparator<T> order;
    private Object[] data = new Object[32768];
    private int start = this.data.length / 4;
    private int size = 0;
    private int removed = 0;
    private final Object2IntMap<T> indexMap = new Object2IntOpenHashMap();
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !WatchersSortingList.class.desiredAssertionStatus();
    }

    public WatchersSortingList(Comparator<T> orderIn) {
        this.indexMap.defaultReturnValue(-1);
        this.order = (o1, o2) -> {
            boolean o1Removed = o1 == null;
            boolean o2Removed = o2 == null;
            if (o1Removed && o2Removed) {
                return 0;
            }
            if (o1Removed) {
                return Integer.MAX_VALUE;
            }
            if (o2Removed) {
                return Integer.MIN_VALUE;
            }
            return orderIn.compare(o1, o2);
        };
    }

    public void sort() {
        Arrays.sort(this.data, this.start, this.start + this.size, this.order);
        int newSize = Integer.MIN_VALUE;
        for (int i = this.start; i <= this.start + this.size; i++) {
            if (this.data[i] == null) {
                newSize = i - this.start;
                break;
            }
            this.indexMap.put(this.data[i], i);
        }
        if (!$assertionsDisabled && newSize == Integer.MIN_VALUE) {
            throw new AssertionError();
        }
        this.size = newSize;
        this.removed = 0;
    }

    public boolean isEmpty() {
        return this.size - this.removed == 0;
    }

    @Override // java.lang.Iterable
    @Nonnull
    public Iterator<T> iterator() {
        return new Iterator<T>() { // from class: io.github.opencubicchunks.cubicchunks.core.util.WatchersSortingList.1
            int i;
            T prev = null;
            T next = null;

            {
                this.i = WatchersSortingList.this.start;
            }

            private void peekNext() {
                while (this.next == null && this.i < WatchersSortingList.this.start + WatchersSortingList.this.size) {
                    Object[] objArr = WatchersSortingList.this.data;
                    int i = this.i;
                    this.i = i + 1;
                    T t = (T) objArr[i];
                    if (t != null) {
                        this.next = t;
                    }
                }
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                peekNext();
                return this.next != null;
            }

            @Override // java.util.Iterator
            public T next() {
                peekNext();
                if (this.next == null) {
                    throw new ArrayIndexOutOfBoundsException();
                }
                this.prev = this.next;
                this.next = null;
                return this.prev;
            }

            @Override // java.util.Iterator
            public void remove() {
                WatchersSortingList.this.remove(this.prev);
            }
        };
    }

    public void remove(T entry) {
        int idx = this.indexMap.removeInt(entry);
        if (idx >= 0) {
            this.data[idx] = null;
            this.removed++;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void removeIf(Predicate<T> predicate) {
        for (int i = this.start; i < this.start + this.size; i++) {
            Object obj = this.data[i];
            if (obj != null && predicate.test(obj)) {
                this.indexMap.remove(obj);
                this.data[i] = null;
                this.removed++;
            }
        }
    }

    public void appendToStart(T element) {
        if (element == null) {
            throw new NullPointerException("This list does not allow null elements.");
        }
        if (this.start <= 0) {
            grow();
        }
        this.start--;
        this.data[this.start] = element;
        this.indexMap.put(element, this.start);
        this.size++;
    }

    public void appendToEnd(T element) {
        if (element == null) {
            throw new NullPointerException("This list does not allow null elements.");
        }
        if (this.start + this.size >= this.data.length) {
            grow();
        }
        this.data[this.start + this.size] = element;
        this.indexMap.put(element, this.start + this.size);
        this.size++;
    }

    public boolean contains(T element) {
        return this.indexMap.containsKey(element);
    }

    private void grow() {
        Object[] newData = new Object[this.data.length * 2];
        int newStart = newData.length / 4;
        System.arraycopy(this.data, this.start, newData, newStart, this.size);
        this.data = newData;
        this.start = newStart;
        for (int i = this.start; i < this.start + this.size; i++) {
            if (this.data[i] != null) {
                this.indexMap.put(this.data[i], i);
            }
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (Object datum : this.data) {
            sb.append(datum).append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}
