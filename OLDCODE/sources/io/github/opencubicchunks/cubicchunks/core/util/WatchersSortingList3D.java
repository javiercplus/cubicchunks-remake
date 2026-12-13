package io.github.opencubicchunks.cubicchunks.core.util;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.XYZAddressable;
import io.github.opencubicchunks.cubicchunks.core.util.BucketSorterEntry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import net.minecraft.entity.player.EntityPlayer;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/WatchersSortingList3D.class */
public class WatchersSortingList3D<T extends BucketSorterEntry & XYZAddressable> implements Iterable<T> {
    private static final int BUCKET_COUNT = ((int) (64.0d * Math.sqrt(3.0d))) + 1;
    private final int intrusiveCollectionId;
    private final Supplier<Collection<EntityPlayer>> playersSupplier;
    private final ObjectArrayList<T>[] buckets = new ObjectArrayList[BUCKET_COUNT];
    private final int[] bucketSizes = new int[BUCKET_COUNT];
    private long[] playerPositions = new long[0];
    private int distributingBucket = 0;

    public WatchersSortingList3D(int intrusiveCollectionId, Supplier<Collection<EntityPlayer>> playersSupplier) {
        this.intrusiveCollectionId = intrusiveCollectionId;
        this.playersSupplier = playersSupplier;
        for (int i = 0; i < this.buckets.length; i++) {
            this.buckets[i] = new ObjectArrayList<>();
        }
        updatePlayerPositions();
    }

    public void tick() {
        updatePlayerPositions();
        int i = 0;
        for (int j = 0; i < 10 && j < BUCKET_COUNT; j++) {
            if (this.bucketSizes[this.distributingBucket] == 0) {
                this.distributingBucket++;
                if (this.distributingBucket >= BUCKET_COUNT) {
                    this.distributingBucket = 0;
                }
            } else {
                int i2 = this.distributingBucket;
                this.distributingBucket = i2 + 1;
                redistributeBucket(i2);
                if (this.distributingBucket >= BUCKET_COUNT) {
                    this.distributingBucket = 0;
                }
                i++;
            }
        }
    }

    private void updatePlayerPositions() {
        Collection<EntityPlayer> players = this.playersSupplier.get();
        int newSize = players.size() * 3;
        if (this.playerPositions.length != newSize) {
            this.playerPositions = new long[newSize];
        }
        int i = 0;
        for (EntityPlayer player : players) {
            int i2 = i;
            int i3 = i + 1;
            this.playerPositions[i2] = Coords.blockToCube(player.field_70165_t);
            int i4 = i3 + 1;
            this.playerPositions[i3] = Coords.blockToCube(player.field_70163_u);
            i = i4 + 1;
            this.playerPositions[i4] = Coords.blockToCube(player.field_70161_v);
        }
    }

    public void redistributeBucket(int bucket) {
        ObjectArrayList<T> list = this.buckets[bucket];
        int i = 0;
        while (i < list.size()) {
            BucketSorterEntry bucketSorterEntry = (BucketSorterEntry) list.get(i);
            int newBucket = computeBucketIdx(bucketSorterEntry);
            if (newBucket == bucket) {
                i++;
            } else {
                long oldElementNewData = 1 | (((long) newBucket) << 1);
                int[] iArr = this.bucketSizes;
                iArr[bucket] = iArr[bucket] - 1;
                if (i != list.size() - 1) {
                    BucketSorterEntry bucketSorterEntry2 = (BucketSorterEntry) list.pop();
                    list.set(i, bucketSorterEntry2);
                    long replacementElementData = bucketSorterEntry2.getSorterStorage(this.intrusiveCollectionId) & 4294967295L;
                    bucketSorterEntry2.setSorterStorage(this.intrusiveCollectionId, replacementElementData | (((long) i) << 32));
                } else {
                    list.pop();
                }
                ObjectArrayList<T> newList = this.buckets[newBucket];
                int[] iArr2 = this.bucketSizes;
                iArr2[newBucket] = iArr2[newBucket] + 1;
                bucketSorterEntry.setSorterStorage(this.intrusiveCollectionId, oldElementNewData | (((long) newList.size()) << 32));
                newList.add(bucketSorterEntry);
            }
        }
    }

    public boolean isEmpty() {
        return false;
    }

    @Override // java.lang.Iterable
    @Nonnull
    public Iterator<T> iterator() {
        return iteratorUpToDistance(BUCKET_COUNT - 1);
    }

    public Iterator<T> iteratorUpToDistance(final int i) {
        return (Iterator<T>) new Iterator<T>() { // from class: io.github.opencubicchunks.cubicchunks.core.util.WatchersSortingList3D.1
            int bucket = 0;
            int idx = 0;
            T next;

            private T peekNext() {
                if (this.next != null) {
                    return this.next;
                }
                if (this.bucket <= i) {
                    while (this.idx >= WatchersSortingList3D.this.bucketSizes[this.bucket]) {
                        this.bucket++;
                        this.idx = 0;
                        if (this.bucket > i) {
                            return null;
                        }
                    }
                    ObjectArrayList objectArrayList = WatchersSortingList3D.this.buckets[this.bucket];
                    int i2 = this.idx;
                    this.idx = i2 + 1;
                    T t = (T) ((BucketSorterEntry) objectArrayList.get(i2));
                    this.next = t;
                    return t;
                }
                return null;
            }

            @Override // java.util.Iterator
            public boolean hasNext() {
                return peekNext() != null;
            }

            @Override // java.util.Iterator
            public T next() {
                T t = (T) peekNext();
                this.next = null;
                return t;
            }

            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Iterator
            public void remove() {
                this.next = null;
                this.idx--;
                if (this.idx < 0) {
                    this.bucket--;
                    this.idx = WatchersSortingList3D.this.bucketSizes[this.bucket] - 1;
                }
                WatchersSortingList3D.this.remove((BucketSorterEntry) WatchersSortingList3D.this.buckets[this.bucket].get(this.idx));
                if (this.idx >= WatchersSortingList3D.this.bucketSizes[this.bucket]) {
                    this.bucket++;
                    this.idx = 0;
                }
            }
        };
    }

    public void remove(T entry) {
        long sorterStorage = entry.getSorterStorage(this.intrusiveCollectionId);
        if (sorterStorage == 0) {
            return;
        }
        entry.setSorterStorage(this.intrusiveCollectionId, 0L);
        int bucket = ((int) sorterStorage) >> 1;
        int[] iArr = this.bucketSizes;
        iArr[bucket] = iArr[bucket] - 1;
        int index = (int) (sorterStorage >>> 32);
        ObjectArrayList<T> list = this.buckets[bucket];
        if (index == list.size() - 1) {
            list.pop();
            return;
        }
        BucketSorterEntry bucketSorterEntry = (BucketSorterEntry) list.pop();
        list.set(index, bucketSorterEntry);
        long replacementData = bucketSorterEntry.getSorterStorage(this.intrusiveCollectionId) & 4294967295L;
        bucketSorterEntry.setSorterStorage(this.intrusiveCollectionId, replacementData | (((long) index) << 32));
    }

    public void removeIf(Predicate<T> predicate) {
        Iterator<T> iterator = iterator();
        while (iterator.hasNext()) {
            T t = iterator.next();
            if (predicate.test(t)) {
                iterator.remove();
            }
        }
    }

    public void add(T element) {
        if (contains(element)) {
            return;
        }
        int bucket = computeBucketIdx(element);
        ObjectArrayList<T> list = this.buckets[bucket];
        int[] iArr = this.bucketSizes;
        iArr[bucket] = iArr[bucket] + 1;
        int indexInBucket = list.size();
        list.add(element);
        element.setSorterStorage(this.intrusiveCollectionId, (((long) indexInBucket) << 32) | (((long) bucket) << 1) | 1);
    }

    private int computeBucketIdx(T element) {
        if (this.playerPositions.length == 0) {
            return BUCKET_COUNT - 1;
        }
        long x = element.getX();
        long y = element.getY();
        long z = element.getZ();
        long dx = x - this.playerPositions[0];
        long dy = y - this.playerPositions[1];
        long dz = z - this.playerPositions[2];
        long dx2 = dx * dx;
        long dy2 = dy * dy;
        long dz2 = dz * dz;
        long masked = dx2 | dy2 | dz2;
        long distSqMin = masked > 2147483647L ? 2147483647L : dx2 + dy2 + dz2;
        for (int i = 3; i < this.playerPositions.length; i += 3) {
            long dx3 = x - this.playerPositions[i];
            long dy3 = y - this.playerPositions[i + 1];
            long dz3 = z - this.playerPositions[i + 2];
            long dx4 = dx3 * dx3;
            long dy4 = dy3 * dy3;
            long dz4 = dz3 * dz3;
            long masked2 = dx4 | dy4 | dz4;
            long distSq = masked2 > 2147483647L ? 2147483647L : dx4 + dy4 + dz4;
            if (distSq < distSqMin) {
                distSqMin = distSq;
            }
        }
        int log2dist = 64 - Long.numberOfLeadingZeros(distSqMin);
        int bitsToCutOff = log2dist >> 1;
        long approxDist = distSqMin >> bitsToCutOff;
        int min = (int) Math.min(approxDist, BUCKET_COUNT - 1);
        return min;
    }

    public boolean contains(T element) {
        return element.getSorterStorage(this.intrusiveCollectionId) != 0;
    }
}
