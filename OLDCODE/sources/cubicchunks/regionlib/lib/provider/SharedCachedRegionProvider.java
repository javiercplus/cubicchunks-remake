package cubicchunks.regionlib.lib.provider;

import cubicchunks.regionlib.api.region.IRegion;
import cubicchunks.regionlib.api.region.IRegionProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.api.region.key.RegionKey;
import cubicchunks.regionlib.util.CheckedBiConsumer;
import cubicchunks.regionlib.util.CheckedConsumer;
import cubicchunks.regionlib.util.CheckedFunction;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/provider/SharedCachedRegionProvider.class */
public class SharedCachedRegionProvider<K extends IKey<K>> implements IRegionProvider<K> {
    private final IRegionProvider<K> sourceProvider;
    private static final ReadWriteLock lock = new ReentrantReadWriteLock();
    private static final Map<SharedCacheKey<?>, IRegion<?>> regionLocationToRegion = new ConcurrentHashMap(512);
    private static final int maxCacheSize = 256;
    private boolean closed;

    public SharedCachedRegionProvider(IRegionProvider<K> sourceProvider) {
        this.sourceProvider = sourceProvider;
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public <R> Optional<R> fromExistingRegion(K key, CheckedFunction<? super IRegion<K>, R, IOException> func) throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        return fromRegion(key, func, false);
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public <R> R fromRegion(K key, CheckedFunction<? super IRegion<K>, R, IOException> func) throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        return fromRegion(key, func, true).get();
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public void forRegion(K key, CheckedConsumer<? super IRegion<K>, IOException> cons) throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        forRegion(key, cons, true);
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public void forExistingRegion(K key, CheckedConsumer<? super IRegion<K>, IOException> cons) throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        forRegion(key, cons, false);
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public IRegion<K> getRegion(K key) throws IOException {
        SharedCacheKey<?> sharedKey = new SharedCacheKey<>(key.getRegionKey(), this.sourceProvider);
        Lock writeLock = lock.writeLock();
        writeLock.lock();
        try {
            IRegion<K> r = (IRegion) regionLocationToRegion.get(sharedKey);
            if (r != null) {
                regionLocationToRegion.remove(sharedKey);
                return r;
            }
            return this.sourceProvider.getRegion(key);
        } finally {
            writeLock.unlock();
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public Optional<IRegion<K>> getExistingRegion(K key) throws IOException {
        SharedCacheKey<?> sharedKey = new SharedCacheKey<>(key.getRegionKey(), this.sourceProvider);
        Lock writeLock = lock.writeLock();
        writeLock.lock();
        try {
            IRegion<?> iRegion = regionLocationToRegion.get(sharedKey);
            if (iRegion != null) {
                regionLocationToRegion.remove(sharedKey);
                return Optional.of(iRegion);
            }
            return this.sourceProvider.getExistingRegion(key);
        } finally {
            writeLock.unlock();
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public void forAllRegions(CheckedBiConsumer<RegionKey, ? super IRegion<K>, IOException> consumer) throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        this.sourceProvider.forAllRegions(consumer);
    }

    @Override // java.io.Flushable
    public void flush() throws IOException {
        synchronized (regionLocationToRegion) {
            if (this.closed) {
                throw new IllegalStateException("Already closed");
            }
            flushRegions();
            this.sourceProvider.flush();
        }
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        synchronized (regionLocationToRegion) {
            if (this.closed) {
                throw new IllegalStateException("Already closed");
            }
            clearRegions();
            this.sourceProvider.close();
            this.closed = true;
        }
    }

    private void forRegion(K location, CheckedConsumer<? super IRegion<K>, IOException> cons, boolean canCreate) throws IOException {
        Lock readLock = lock.readLock();
        Lock writeLock = lock.writeLock();
        SharedCacheKey<?> sharedKey = new SharedCacheKey<>(location.getRegionKey(), this.sourceProvider);
        boolean createNew = false;
        readLock.lock();
        try {
            try {
                IRegion<?> iRegionComputeIfAbsent = regionLocationToRegion.computeIfAbsent(sharedKey, shared -> {
                    try {
                        return this.sourceProvider.getExistingRegion(location).orElse(null);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });
                if (iRegionComputeIfAbsent == null && canCreate) {
                    createNew = true;
                }
                if (iRegionComputeIfAbsent != null) {
                    cons.accept(iRegionComputeIfAbsent);
                }
                readLock.unlock();
                if (createNew) {
                    writeLock.lock();
                    try {
                        if (regionLocationToRegion.size() > maxCacheSize) {
                            clearRegions();
                        }
                        IRegion<K> region = this.sourceProvider.getRegion(location);
                        regionLocationToRegion.put(sharedKey, region);
                        cons.accept(region);
                    } finally {
                        writeLock.unlock();
                    }
                }
            } catch (UncheckedIOException e) {
                throw e.getCause();
            }
        } catch (Throwable th) {
            readLock.unlock();
            throw th;
        }
    }

    public <R> Optional<R> fromRegion(K location, CheckedFunction<? super IRegion<K>, R, IOException> func, boolean canCreate) throws IOException {
        Lock readLock = lock.readLock();
        Lock writeLock = lock.writeLock();
        SharedCacheKey<?> sharedKey = new SharedCacheKey<>(location.getRegionKey(), this.sourceProvider);
        boolean createNew = false;
        readLock.lock();
        try {
            try {
                IRegion<?> iRegionComputeIfAbsent = regionLocationToRegion.computeIfAbsent(sharedKey, shared -> {
                    try {
                        return this.sourceProvider.getExistingRegion(location).orElse(null);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });
                if (iRegionComputeIfAbsent == null && canCreate) {
                    createNew = true;
                }
                if (iRegionComputeIfAbsent != null) {
                    Optional<R> optionalOf = Optional.of(func.apply(iRegionComputeIfAbsent));
                    readLock.unlock();
                    return optionalOf;
                }
                readLock.unlock();
                if (createNew) {
                    writeLock.lock();
                    try {
                        if (regionLocationToRegion.size() > maxCacheSize) {
                            clearRegions();
                        }
                        IRegion<K> region = this.sourceProvider.getRegion(location);
                        regionLocationToRegion.put(sharedKey, region);
                        return Optional.of(func.apply(region));
                    } finally {
                        writeLock.unlock();
                    }
                }
                return Optional.empty();
            } catch (UncheckedIOException e) {
                throw e.getCause();
            }
        } catch (Throwable th) {
            readLock.unlock();
            throw th;
        }
    }

    public static synchronized void flushRegions() throws IOException {
        lock.writeLock().lock();
        try {
            Iterator<IRegion<?>> it = regionLocationToRegion.values().iterator();
            while (it.hasNext()) {
                it.next().flush();
            }
            ReadWriteLock readWriteLock = lock;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public static synchronized void clearRegions() throws IOException {
        lock.writeLock().lock();
        try {
            Iterator<IRegion<?>> it = regionLocationToRegion.values().iterator();
            while (it.hasNext()) {
                it.next().close();
            }
            regionLocationToRegion.clear();
            ReadWriteLock readWriteLock = lock;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/provider/SharedCachedRegionProvider$SharedCacheKey.class */
    private static class SharedCacheKey<K extends IKey<K>> {
        private final RegionKey regionKey;
        private final IRegionProvider<K> regionProvider;

        private SharedCacheKey(RegionKey regionKey, IRegionProvider<K> regionProvider) {
            this.regionKey = regionKey;
            this.regionProvider = regionProvider;
        }

        public RegionKey getRegionKey() {
            return this.regionKey;
        }

        public IRegionProvider<K> getRegionProvider() {
            return this.regionProvider;
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof SharedCacheKey)) {
                return false;
            }
            SharedCacheKey<?> that = (SharedCacheKey) o;
            if (!getRegionKey().equals(that.getRegionKey()) || !getRegionProvider().equals(that.getRegionProvider())) {
                return false;
            }
            return true;
        }

        public int hashCode() {
            int result = getRegionKey().hashCode();
            return (31 * result) + getRegionProvider().hashCode();
        }
    }
}
