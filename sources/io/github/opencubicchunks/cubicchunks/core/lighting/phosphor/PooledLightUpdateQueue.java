package io.github.opencubicchunks.cubicchunks.core.lighting.phosphor;

import java.util.ArrayDeque;
import java.util.Deque;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/PooledLightUpdateQueue.class */
public class PooledLightUpdateQueue {
    private static final int CACHED_QUEUE_SEGMENTS_COUNT = 4096;
    private static final int QUEUE_SEGMENT_SIZE = 1024;
    private final Pool pool;
    private Segment cur;
    private Segment last;
    private int size = 0;
    private volatile boolean empty;

    public PooledLightUpdateQueue(Pool pool) {
        this.pool = pool;
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.empty;
    }

    public void add(int x, int y, int z, int val) {
        if (this.cur == null) {
            this.empty = false;
            Segment segmentAcquire = this.pool.acquire();
            this.last = segmentAcquire;
            this.cur = segmentAcquire;
        }
        if (this.last.index == 1024) {
            Segment ret = this.last.next = this.last.pool.acquire();
            int i = Segment.access$108(ret) << 2;
            ret.dataArray[i] = x;
            ret.dataArray[i | 1] = y;
            ret.dataArray[i | 2] = z;
            ret.dataArray[i | 3] = val;
            this.last = ret;
        } else {
            int i2 = Segment.access$108(this.last) << 2;
            this.last.dataArray[i2] = x;
            this.last.dataArray[i2 | 1] = y;
            this.last.dataArray[i2 | 2] = z;
            this.last.dataArray[i2 | 3] = val;
        }
        this.size++;
    }

    public LightUpdateQueueIterator iterator() {
        return new LightUpdateQueueIterator(this.cur);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clear() {
        Segment segment = this.cur;
        while (true) {
            Segment segment2 = segment;
            if (segment2 == null) {
                this.size = 0;
                this.cur = null;
                this.last = null;
                this.empty = true;
                return;
            }
            Segment next = segment2.next;
            segment2.release();
            segment = next;
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/PooledLightUpdateQueue$LightUpdateQueueIterator.class */
    public class LightUpdateQueueIterator {
        private Segment cur;
        private int[] curArray;
        private int index;
        private int capacity;

        private LightUpdateQueueIterator(Segment cur) {
            this.cur = cur;
            if (this.cur != null) {
                this.curArray = cur.dataArray;
                this.capacity = cur.index;
            }
        }

        public boolean hasNext() {
            return this.cur != null;
        }

        public int x() {
            return this.curArray[this.index << 2];
        }

        public int y() {
            return this.curArray[(this.index << 2) | 1];
        }

        public int z() {
            return this.curArray[(this.index << 2) | 2];
        }

        public int val() {
            return this.curArray[(this.index << 2) | 3];
        }

        public void next() {
            this.index++;
            if (this.index == this.capacity) {
                this.index = 0;
                this.cur = this.cur.next;
                if (this.cur != null) {
                    this.curArray = this.cur.dataArray;
                    this.capacity = this.cur.index;
                }
            }
        }

        public void finish() {
            PooledLightUpdateQueue.this.clear();
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/PooledLightUpdateQueue$Pool.class */
    public static class Pool {
        private final Deque<Segment> segmentPool = new ArrayDeque();

        /* JADX INFO: Access modifiers changed from: private */
        public Segment acquire() {
            if (this.segmentPool.isEmpty()) {
                return new Segment(this);
            }
            return this.segmentPool.pop();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void release(Segment segment) {
            if (this.segmentPool.size() < 4096) {
                this.segmentPool.push(segment);
            }
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/lighting/phosphor/PooledLightUpdateQueue$Segment.class */
    private static class Segment {
        private final int[] dataArray;
        private int index;
        private Segment next;
        private final Pool pool;

        static /* synthetic */ int access$108(Segment x0) {
            int i = x0.index;
            x0.index = i + 1;
            return i;
        }

        private Segment(Pool pool) {
            this.dataArray = new int[4096];
            this.index = 0;
            this.pool = pool;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void release() {
            this.index = 0;
            this.next = null;
            this.pool.release(this);
        }
    }
}
