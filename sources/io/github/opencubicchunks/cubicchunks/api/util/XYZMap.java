package io.github.opencubicchunks.cubicchunks.api.util;

import io.github.opencubicchunks.cubicchunks.api.util.XYZAddressable;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/util/XYZMap.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class XYZMap<T extends XYZAddressable> implements Iterable<T> {
    private static final Logger LOGGER = LogManager.getLogger(CubicChunks.MODID);
    private static final boolean CHECK_THREADED_WRITES = "true".equalsIgnoreCase(System.getProperty("cubicchunks.debug.checkThreadedXYZMapWrites"));
    private static final int HASH_SEED = 1183822147;

    @Nonnull
    private XYZAddressable[] bucketsByPointer;

    @Nonnull
    private XYZAddressable[] bucketsByHash;

    @Nonnull
    private int[] pointers;
    private float loadFactor;
    private int loadThreshold;
    private int mask;
    private int size = 0;
    private final Thread debugStartThreadRef = Thread.currentThread();

    public XYZMap(float loadFactor, int capacity) {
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
                this.bucketsByPointer = new XYZAddressable[tCapacity];
                this.bucketsByHash = new XYZAddressable[tCapacity];
                this.pointers = new int[tCapacity];
                refreshFields();
                return;
            }
        }
    }

    public int getSize() {
        return this.size;
    }

    private static int hash(int x, int y, int z) {
        int hash = HASH_SEED + x;
        return ((((hash * HASH_SEED) + y) * HASH_SEED) + z) * HASH_SEED;
    }

    private int getPointerIndex(int x, int y, int z) {
        return hash(x, y, z) & this.mask;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getNextPointerIndex(int pointerIndex) {
        return (pointerIndex + 1) & this.mask;
    }

    public void clear() {
        checkThreadedWrite();
        Arrays.fill(this.bucketsByHash, (Object) null);
        Arrays.fill(this.bucketsByPointer, (Object) null);
        Arrays.fill(this.pointers, 0);
        this.size = 0;
    }

    @Nullable
    public T put(T t) {
        checkThreadedWrite();
        int x = t.getX();
        int y = t.getY();
        int z = t.getZ();
        int pointerIndex = getPointerIndex(x, y, z);
        int i = this.pointers[pointerIndex];
        while (true) {
            int i2 = i;
            if (i2 != 0) {
                T t2 = (T) this.bucketsByPointer[i2];
                if (t2.getX() == x && t2.getY() == y && t2.getZ() == z) {
                    this.bucketsByPointer[i2] = t;
                    this.bucketsByHash[pointerIndex] = t;
                    return t2;
                }
                pointerIndex = getNextPointerIndex(pointerIndex);
                i = this.pointers[pointerIndex];
            } else {
                XYZAddressable[] xYZAddressableArr = this.bucketsByPointer;
                int i3 = this.size + 1;
                this.size = i3;
                xYZAddressableArr[i3] = t;
                this.bucketsByHash[pointerIndex] = t;
                this.pointers[pointerIndex] = this.size;
                if (this.size > this.loadThreshold) {
                    grow();
                    return null;
                }
                return null;
            }
        }
    }

    @Nullable
    public T remove(int i, int i2, int i3) {
        checkThreadedWrite();
        int pointerIndex = getPointerIndex(i, i2, i3);
        int i4 = this.pointers[pointerIndex];
        while (true) {
            int i5 = i4;
            if (i5 != 0) {
                T t = (T) this.bucketsByPointer[i5];
                if (t.getX() == i && t.getY() == i2 && t.getZ() == i3) {
                    collapseBucket(pointerIndex, i5);
                    return t;
                }
                pointerIndex = getNextPointerIndex(pointerIndex);
                i4 = this.pointers[pointerIndex];
            } else {
                return null;
            }
        }
    }

    @Nullable
    public T remove(T t) {
        return (T) remove(t.getX(), t.getY(), t.getZ());
    }

    @Nullable
    public T get(int i, int i2, int i3) {
        int pointerIndex = getPointerIndex(i, i2, i3);
        XYZAddressable xYZAddressable = this.bucketsByHash[pointerIndex];
        while (true) {
            T t = (T) xYZAddressable;
            if (t != null) {
                if (t.getX() == i && t.getY() == i2 && t.getZ() == i3) {
                    return t;
                }
                pointerIndex = getNextPointerIndex(pointerIndex);
                xYZAddressable = this.bucketsByHash[pointerIndex];
            } else {
                return null;
            }
        }
    }

    public boolean contains(int x, int y, int z) {
        int index = getPointerIndex(x, y, z);
        XYZAddressable xYZAddressable = this.bucketsByHash[index];
        while (true) {
            XYZAddressable bucket = xYZAddressable;
            if (bucket != null) {
                if (bucket.getX() == x && bucket.getY() == y && bucket.getZ() == z) {
                    return true;
                }
                index = getNextPointerIndex(index);
                xYZAddressable = this.bucketsByHash[index];
            } else {
                return false;
            }
        }
    }

    public boolean contains(T value) {
        return contains(value.getX(), value.getY(), value.getZ());
    }

    private void grow() {
        int pointerIndex;
        int newLength = this.bucketsByPointer.length * 2;
        int newMask = newLength - 1;
        XYZAddressable[] newBucketsByPointer = new XYZAddressable[newLength];
        XYZAddressable[] newBucketsByHash = new XYZAddressable[newLength];
        int[] newPointers = new int[newLength];
        for (int i = 1; i <= this.size; i++) {
            XYZAddressable bucket = this.bucketsByPointer[i];
            newBucketsByPointer[i] = bucket;
            int iHash = hash(bucket.getX(), bucket.getY(), bucket.getZ());
            while (true) {
                pointerIndex = iHash & newMask;
                if (newPointers[pointerIndex] != 0) {
                    iHash = pointerIndex + 1;
                }
            }
            newPointers[pointerIndex] = i;
            newBucketsByHash[pointerIndex] = bucket;
        }
        this.bucketsByPointer = newBucketsByPointer;
        this.bucketsByHash = newBucketsByHash;
        this.pointers = newPointers;
        this.mask = newMask;
        this.loadThreshold = ((int) (newLength * this.loadFactor)) - 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void collapseBucket(int holePointerIndex, int holeIndex) {
        int lastElement = this.size;
        int oldLastPointerIndex = getElementPointerIndex(lastElement);
        List<XYZAddressable> nextPointersBuckets = new ArrayList<>(10);
        List<Integer> nextBucketIndexes = new ArrayList<>(10);
        this.pointers[oldLastPointerIndex] = holeIndex;
        this.pointers[holePointerIndex] = 0;
        this.bucketsByPointer[holeIndex] = this.bucketsByPointer[lastElement];
        this.bucketsByPointer[lastElement] = null;
        this.bucketsByHash[holePointerIndex] = null;
        this.size--;
        int pointerIndex = getNextPointerIndex(holePointerIndex);
        int i = this.pointers[pointerIndex];
        while (true) {
            int index = i;
            if (index == 0) {
                break;
            }
            nextPointersBuckets.add(this.bucketsByPointer[index]);
            nextBucketIndexes.add(Integer.valueOf(index));
            this.pointers[pointerIndex] = 0;
            this.bucketsByHash[pointerIndex] = null;
            pointerIndex = getNextPointerIndex(pointerIndex);
            i = this.pointers[pointerIndex];
        }
        for (int i2 = 0; i2 < nextPointersBuckets.size(); i2++) {
            XYZAddressable bucket = nextPointersBuckets.get(i2);
            int x = bucket.getX();
            int y = bucket.getY();
            int z = bucket.getZ();
            int newBucketPointerIndex = getPointerIndex(x, y, z);
            int i3 = this.pointers[newBucketPointerIndex];
            while (newIndex != 0) {
                newBucketPointerIndex = getNextPointerIndex(newBucketPointerIndex);
                i3 = this.pointers[newBucketPointerIndex];
            }
            this.pointers[newBucketPointerIndex] = nextBucketIndexes.get(i2).intValue();
            this.bucketsByHash[newBucketPointerIndex] = bucket;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getElementPointerIndex(int index) {
        XYZAddressable lastElement = this.bucketsByPointer[index];
        int pointerIndex = getPointerIndex(lastElement.getX(), lastElement.getY(), lastElement.getZ());
        while (true) {
            int pointerIndex2 = pointerIndex;
            if (this.pointers[pointerIndex2] != index) {
                pointerIndex = getNextPointerIndex(pointerIndex2);
            } else {
                return pointerIndex2;
            }
        }
    }

    private void refreshFields() {
        this.loadThreshold = ((int) (this.bucketsByPointer.length * this.loadFactor)) - 2;
        this.mask = this.bucketsByPointer.length - 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkThreadedWrite() {
        if (CHECK_THREADED_WRITES && Thread.currentThread() != this.debugStartThreadRef) {
            LOGGER.error("Invalid threaded write access", new RuntimeException("Detected XYZ map write access from unexpected thread!"));
        }
    }

    @Override // java.lang.Iterable
    public Iterator<T> iterator() {
        return (Iterator<T>) new Iterator<T>() { // from class: io.github.opencubicchunks.cubicchunks.api.util.XYZMap.1
            int at = 1;

            @Override // java.util.Iterator
            public boolean hasNext() {
                return this.at <= XYZMap.this.size;
            }

            @Override // java.util.Iterator
            @Nullable
            public T next() {
                XYZAddressable[] xYZAddressableArr = XYZMap.this.bucketsByPointer;
                int i = this.at;
                this.at = i + 1;
                return (T) xYZAddressableArr[i];
            }

            @Override // java.util.Iterator
            public void remove() {
                XYZMap.this.checkThreadedWrite();
                XYZMap xYZMap = XYZMap.this;
                int i = this.at - 1;
                this.at = i;
                int pointerIndex = xYZMap.getElementPointerIndex(i);
                XYZMap.this.collapseBucket(pointerIndex, this.at);
            }
        };
    }

    public Iterator<T> randomWrappedIterator(final int i) {
        return (Iterator<T>) new Iterator<T>() { // from class: io.github.opencubicchunks.cubicchunks.api.util.XYZMap.2
            boolean start;
            int startFrom;
            int at;

            {
                this.start = XYZMap.this.size > 0;
                this.startFrom = this.start ? (XYZMap.this.getNextPointerIndex(i) % XYZMap.this.size) | 1 : 0;
                this.at = this.startFrom;
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                return this.at != this.startFrom || this.start;
            }

            @Override // java.util.Iterator
            public T next() {
                this.start = false;
                XYZAddressable[] xYZAddressableArr = XYZMap.this.bucketsByPointer;
                int i2 = this.at;
                this.at = i2 + 1;
                T t = (T) xYZAddressableArr[i2];
                if (this.at > XYZMap.this.size) {
                    this.at = 1;
                }
                return t;
            }

            @Override // java.util.Iterator
            public void remove() {
                XYZMap.this.checkThreadedWrite();
                XYZMap xYZMap = XYZMap.this;
                int i2 = this.at - 1;
                this.at = i2;
                int pointerIndex = xYZMap.getElementPointerIndex(i2);
                XYZMap.this.collapseBucket(pointerIndex, this.at);
            }
        };
    }
}
