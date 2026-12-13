package io.github.opencubicchunks.cubicchunks.core.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/worldgen/WorldgenHangWatchdog.class */
public class WorldgenHangWatchdog {
    private final WeakHashMap<Thread, Entry> entries = new WeakHashMap<>();
    public static final boolean ENABLED = "true".equalsIgnoreCase(System.getProperty("cubicchunks.wgen_hang_watchdog", "true"));
    private static final WorldgenHangWatchdog INSTANCE = new WorldgenHangWatchdog();
    private static final Thread thread = init();
    private static volatile String crashInfo = null;

    private WorldgenHangWatchdog() {
        if (INSTANCE != null) {
            throw new IllegalStateException("Already initialized");
        }
    }

    public static String getCrashInfo() {
        return crashInfo;
    }

    public static void startWorldGen() {
        synchronized (INSTANCE.entries) {
            INSTANCE.entries.compute(Thread.currentThread(), (t, old) -> {
                if (old == null) {
                    return new Entry();
                }
                old.count++;
                return old;
            });
        }
    }

    public static void endWorldGen() {
        synchronized (INSTANCE.entries) {
            Entry e = INSTANCE.entries.get(Thread.currentThread());
            if (e != null) {
                if (e.count <= 0) {
                    INSTANCE.entries.remove(Thread.currentThread());
                } else {
                    e.count--;
                }
            }
        }
    }

    private static Thread init() {
        WorldgenHangWatchdog worldgenHangWatchdog = INSTANCE;
        worldgenHangWatchdog.getClass();
        Thread t = new Thread(worldgenHangWatchdog::run);
        t.setName("WorldGen hang watchdog thread");
        t.setDaemon(true);
        t.start();
        return t;
    }

    /* JADX WARN: Bottom block not found for handler: all -> 0x0178 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void run() {
        /*
            Method dump skipped, instruction units count: 386
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: io.github.opencubicchunks.cubicchunks.core.worldgen.WorldgenHangWatchdog.run():void");
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/worldgen/WorldgenHangWatchdog$Entry.class */
    private static class Entry {
        int count;
        List<StackTraceElement[]> samples = new ArrayList();
        long startTime = System.nanoTime();

        Entry() {
        }
    }
}
