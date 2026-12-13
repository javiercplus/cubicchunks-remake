package cubicchunks.regionlib.lib.provider;

import cubicchunks.regionlib.api.region.IRegion;
import cubicchunks.regionlib.api.region.IRegionProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.api.region.key.RegionKey;
import cubicchunks.regionlib.util.CheckedBiConsumer;
import cubicchunks.regionlib.util.CheckedConsumer;
import cubicchunks.regionlib.util.CheckedFunction;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/provider/CachedRegionProvider.class */
@Deprecated
public class CachedRegionProvider<K extends IKey<K>> implements IRegionProvider<K> {
    private final IRegionProvider<K> sourceProvider;
    private final Map<RegionKey, IRegion<K>> regionLocationToRegion;
    private int maxCacheSize;
    private boolean closed;

    public CachedRegionProvider(IRegionProvider<K> sourceProvider, int maxCacheSize) {
        this.sourceProvider = sourceProvider;
        this.regionLocationToRegion = new HashMap(maxCacheSize * 2);
        this.maxCacheSize = maxCacheSize;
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
    public synchronized void forRegion(K key, CheckedConsumer<? super IRegion<K>, IOException> cons) throws Throwable {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        forRegion(key, cons, true);
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public synchronized void forExistingRegion(K key, CheckedConsumer<? super IRegion<K>, IOException> cons) throws Throwable {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        forRegion(key, cons, false);
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public IRegion<K> getRegion(K key) throws IOException {
        IRegion<K> r = this.regionLocationToRegion.get(key.getRegionKey());
        if (r != null) {
            this.regionLocationToRegion.remove(key.getRegionKey());
            return r;
        }
        return this.sourceProvider.getRegion(key);
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public Optional<IRegion<K>> getExistingRegion(K key) throws IOException {
        IRegion<K> r = this.regionLocationToRegion.get(key.getRegionKey());
        if (r != null) {
            this.regionLocationToRegion.remove(key.getRegionKey());
            return Optional.of(r);
        }
        return this.sourceProvider.getExistingRegion(key);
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
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        flushRegions();
        this.sourceProvider.flush();
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        if (this.closed) {
            throw new IllegalStateException("Already closed");
        }
        clearRegions();
        this.sourceProvider.close();
        this.closed = true;
    }

    private synchronized void forRegion(K location, CheckedConsumer<? super IRegion<K>, IOException> cons, boolean canCreate) throws Throwable {
        IRegion<K> region;
        if (this.regionLocationToRegion.size() > this.maxCacheSize) {
            clearRegions();
        }
        IRegion<K> region2 = this.regionLocationToRegion.get(location.getRegionKey());
        if (region2 == null) {
            if (canCreate) {
                region = this.sourceProvider.getRegion(location);
            } else {
                region = this.sourceProvider.getExistingRegion(location).orElse(null);
            }
            if (region != null) {
                this.regionLocationToRegion.put(location.getRegionKey(), region);
                cons.accept(region);
                return;
            }
            return;
        }
        cons.accept(region2);
    }

    private synchronized <R> Optional<R> fromRegion(K location, CheckedFunction<? super IRegion<K>, R, IOException> func, boolean canCreate) throws IOException {
        if (this.regionLocationToRegion.size() > this.maxCacheSize) {
            clearRegions();
        }
        IRegion<K> region = this.regionLocationToRegion.get(location.getRegionKey());
        if (region == null) {
            if (canCreate) {
                region = this.sourceProvider.getRegion(location);
            } else {
                region = this.sourceProvider.getExistingRegion(location).orElse(null);
            }
            if (region != null) {
                this.regionLocationToRegion.put(location.getRegionKey(), region);
                return Optional.of(func.apply(region));
            }
        }
        if (region == null) {
            return Optional.empty();
        }
        return Optional.of(func.apply(region));
    }

    private void flushRegions() throws IOException {
        Iterator<IRegion<K>> it = this.regionLocationToRegion.values().iterator();
        while (it.hasNext()) {
            it.next().flush();
        }
    }

    private void clearRegions() throws IOException {
        Iterator<IRegion<K>> it = this.regionLocationToRegion.values().iterator();
        while (it.hasNext()) {
            it.next().close();
        }
        this.regionLocationToRegion.clear();
    }
}
