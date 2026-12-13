package io.github.opencubicchunks.cubicchunks.core.util;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/BucketSorterEntry.class */
public interface BucketSorterEntry {
    long[] getBucketEntryData();

    void setBucketEntryData(long[] jArr);

    default long getSorterStorage(int id) {
        long[] containerData = getBucketEntryData();
        if (containerData == null || id >= containerData.length) {
            return 0L;
        }
        return containerData[id];
    }

    default void setSorterStorage(int id, long value) {
        long[] containerData = getBucketEntryData();
        if (containerData == null || id >= containerData.length) {
            long[] newData = new long[id + 1];
            if (containerData != null) {
                System.arraycopy(containerData, 0, newData, 0, containerData.length);
            }
            containerData = newData;
            setBucketEntryData(newData);
        }
        containerData[id] = value;
    }
}
