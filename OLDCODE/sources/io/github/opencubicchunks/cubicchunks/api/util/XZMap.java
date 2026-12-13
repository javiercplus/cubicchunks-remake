package io.github.opencubicchunks.cubicchunks.api.util;

import io.github.opencubicchunks.cubicchunks.api.util.XZAddressable;
import java.util.Arrays;
import java.util.Iterator;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/util/XZMap.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class XZMap<T extends XZAddressable> implements Iterable<T> {
    private static final int HASH_SEED = 1183822147;
    private XZAddressable[] buckets;
    private int size;
    private float loadFactor;
    private int loadThreshold;
    private int mask;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !XZMap.class.desiredAssertionStatus();
    }

    public XZMap(float loadFactor, int capacity) {
        if (loadFactor > 1.0d) {
            throw new IllegalArgumentException("You really dont want to be using a " + loadFactor + " load loadFactor with this hash table!");
        }
        this.loadFactor = loadFactor;
        int i = 1;
        while (true) {
            int tCapacity = i;
            if (tCapacity < capacity) {
                i = tCapacity << 1;
            } else {
                this.buckets = new XZAddressable[tCapacity];
                refreshFields();
                return;
            }
        }
    }

    public int getSize() {
        return this.size;
    }

    private static int hash(int x, int z) {
        int hash = HASH_SEED + x;
        return ((hash * HASH_SEED) + z) * HASH_SEED;
    }

    private int getIndex(int x, int z) {
        return hash(x, z) & this.mask;
    }

    private int getNextIndex(int index) {
        return (index + 1) & this.mask;
    }

    public void clear() {
        Arrays.fill(this.buckets, (Object) null);
        this.size = 0;
    }

    @Nullable
    public T put(T t) {
        int x = t.getX();
        int z = t.getZ();
        int index = getIndex(x, z);
        XZAddressable xZAddressable = this.buckets[index];
        while (true) {
            T t2 = (T) xZAddressable;
            if (t2 != null) {
                if (t2.getX() == x && t2.getZ() == z) {
                    this.buckets[index] = t;
                    return t2;
                }
                index = getNextIndex(index);
                xZAddressable = this.buckets[index];
            } else {
                this.buckets[index] = t;
                this.size++;
                if (this.size > this.loadThreshold) {
                    grow();
                    return null;
                }
                return null;
            }
        }
    }

    @Nullable
    public T remove(int i, int i2) {
        int index = getIndex(i, i2);
        XZAddressable xZAddressable = this.buckets[index];
        while (true) {
            T t = (T) xZAddressable;
            if (t != null) {
                if (t.getX() == i && t.getZ() == i2) {
                    collapseBucket(index);
                    return t;
                }
                index = getNextIndex(index);
                xZAddressable = this.buckets[index];
            } else {
                return null;
            }
        }
    }

    @Nullable
    public T remove(T t) {
        return (T) remove(t.getX(), t.getZ());
    }

    @Nullable
    public T get(int i, int i2) {
        int index = getIndex(i, i2);
        XZAddressable xZAddressable = this.buckets[index];
        while (true) {
            T t = (T) xZAddressable;
            if (t != null) {
                if (t.getX() == i && t.getZ() == i2) {
                    return t;
                }
                index = getNextIndex(index);
                xZAddressable = this.buckets[index];
            } else {
                return null;
            }
        }
    }

    public boolean contains(int x, int z) {
        int index = getIndex(x, z);
        XZAddressable xZAddressable = this.buckets[index];
        while (true) {
            XZAddressable bucket = xZAddressable;
            if (bucket != null) {
                if (bucket.getX() == x && bucket.getZ() == z) {
                    return true;
                }
                index = getNextIndex(index);
                xZAddressable = this.buckets[index];
            } else {
                return false;
            }
        }
    }

    public boolean contains(T value) {
        return contains(value.getX(), value.getZ());
    }

    private void grow() {
        XZAddressable[] oldBuckets = this.buckets;
        this.buckets = new XZAddressable[this.buckets.length * 2];
        refreshFields();
        for (XZAddressable oldBucket : oldBuckets) {
            if (oldBucket != null) {
                int index = getIndex(oldBucket.getX(), oldBucket.getZ());
                XZAddressable xZAddressable = this.buckets[index];
                while (bucket != null) {
                    XZAddressable[] xZAddressableArr = this.buckets;
                    int nextIndex = getNextIndex(index);
                    index = nextIndex;
                    xZAddressable = xZAddressableArr[nextIndex];
                }
                this.buckets[index] = oldBucket;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void collapseBucket(int hole) {
        if (!$assertionsDisabled && this.buckets[hole] == null) {
            throw new AssertionError();
        }
        this.size--;
        int currentIndex = hole;
        while (true) {
            currentIndex = getNextIndex(currentIndex);
            XZAddressable bucket = this.buckets[currentIndex];
            if (bucket == null) {
                this.buckets[hole] = null;
                return;
            }
            int targetIndex = getIndex(bucket.getX(), bucket.getZ());
            if (hole < currentIndex) {
                if (targetIndex <= hole || currentIndex < targetIndex) {
                    this.buckets[hole] = bucket;
                    hole = currentIndex;
                }
            } else if (hole >= targetIndex && targetIndex > currentIndex) {
                this.buckets[hole] = bucket;
                hole = currentIndex;
            }
        }
    }

    private void refreshFields() {
        this.loadThreshold = Math.min(this.buckets.length - 1, (int) (this.buckets.length * this.loadFactor));
        this.mask = this.buckets.length - 1;
    }

    @Override // java.lang.Iterable
    public Iterator<T> iterator() {
        return (Iterator<T>) new Iterator<T>() { // from class: io.github.opencubicchunks.cubicchunks.api.util.XZMap.1
            int at = -1;
            int next = -1;

            @Override // java.util.Iterator
            public boolean hasNext() {
                if (this.next > this.at) {
                    return true;
                }
                this.next++;
                while (this.next < XZMap.this.buckets.length) {
                    if (XZMap.this.buckets[this.next] == null) {
                        this.next++;
                    } else {
                        return true;
                    }
                }
                return false;
            }

            @Override // java.util.Iterator
            @Nullable
            public T next() {
                if (this.next > this.at) {
                    this.at = this.next;
                    return (T) XZMap.this.buckets[this.at];
                }
                this.next++;
                while (this.next < XZMap.this.buckets.length) {
                    if (XZMap.this.buckets[this.next] == null) {
                        this.next++;
                    } else {
                        this.at = this.next;
                        return (T) XZMap.this.buckets[this.at];
                    }
                }
                return null;
            }

            @Override // java.util.Iterator
            public void remove() {
                XZMap.this.collapseBucket(this.at);
                int i = this.at - 1;
                this.at = i;
                this.next = i;
            }
        };
    }
}
