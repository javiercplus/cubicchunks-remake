package cubicchunks.regionlib.lib.provider;

import cubicchunks.regionlib.api.region.IRegion;
import cubicchunks.regionlib.api.region.IRegionProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.api.region.key.IKeyProvider;
import cubicchunks.regionlib.api.region.key.RegionKey;
import cubicchunks.regionlib.lib.Region;
import cubicchunks.regionlib.util.CheckedBiConsumer;
import cubicchunks.regionlib.util.CheckedConsumer;
import cubicchunks.regionlib.util.CheckedFunction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/provider/SimpleRegionProvider.class */
public class SimpleRegionProvider<K extends IKey<K>> implements IRegionProvider<K> {
    private final IKeyProvider<K> keyProvider;
    private final Path directory;
    private final RegionFactory<K> regionBuilder;
    private final RegionExistsPredicate<K> regionExists;

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/provider/SimpleRegionProvider$RegionExistsPredicate.class */
    @FunctionalInterface
    public interface RegionExistsPredicate<K extends IKey<K>> {
        boolean test(Path path, K k) throws IOException;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/provider/SimpleRegionProvider$RegionFactory.class */
    @FunctionalInterface
    public interface RegionFactory<K extends IKey<K>> {
        IRegion<K> create(IKeyProvider<K> iKeyProvider, RegionKey regionKey) throws IOException;
    }

    public SimpleRegionProvider(IKeyProvider<K> keyProvider, Path directory, RegionFactory<K> regionBuilder, RegionExistsPredicate<K> regionExists) {
        this.keyProvider = keyProvider;
        this.directory = directory;
        this.regionBuilder = regionBuilder;
        this.regionExists = regionExists;
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public <R> Optional<R> fromExistingRegion(K key, CheckedFunction<? super IRegion<K>, R, IOException> func) throws Throwable {
        IRegion<K> r = getExistingRegion(key).orElse(null);
        if (r != null) {
            R ret = func.apply(r);
            r.close();
            return Optional.of(ret);
        }
        return Optional.empty();
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public <R> R fromRegion(K key, CheckedFunction<? super IRegion<K>, R, IOException> func) throws Throwable {
        IRegion<K> r = getRegion(key);
        R ret = func.apply(r);
        r.close();
        return ret;
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public void forRegion(K key, CheckedConsumer<? super IRegion<K>, IOException> consumer) throws Throwable {
        IRegion<K> r = getRegion(key);
        consumer.accept(r);
        r.close();
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public void forExistingRegion(K key, CheckedConsumer<? super IRegion<K>, IOException> consumer) throws Throwable {
        IRegion<K> r = getExistingRegion(key).orElse(null);
        if (r != null) {
            consumer.accept(r);
            r.close();
        }
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public IRegion<K> getRegion(K key) throws IOException {
        return this.regionBuilder.create(this.keyProvider, key.getRegionKey());
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public Optional<IRegion<K>> getExistingRegion(K key) throws IOException {
        Path regionPath = this.directory.resolve(key.getRegionKey().getName());
        if (!this.regionExists.test(regionPath, key)) {
            return Optional.empty();
        }
        IRegion<K> reg = this.regionBuilder.create(this.keyProvider, key.getRegionKey());
        return Optional.of(reg);
    }

    @Override // cubicchunks.regionlib.api.region.IRegionProvider
    public void forAllRegions(CheckedBiConsumer<RegionKey, ? super IRegion<K>, IOException> consumer) throws IOException {
        Stream<Path> stream = Files.list(this.directory);
        Throwable th = null;
        try {
            Stream map = stream.map((v0) -> {
                return v0.getFileName();
            }).map((v0) -> {
                return v0.toString();
            }).map(RegionKey::new);
            IKeyProvider<K> iKeyProvider = this.keyProvider;
            iKeyProvider.getClass();
            for (RegionKey key : map.filter(iKeyProvider::isValid)) {
                if (this.keyProvider.isValid(key)) {
                    consumer.accept(key, this.regionBuilder.create(this.keyProvider, key));
                }
            }
            if (stream != null) {
                if (0 != 0) {
                    try {
                        stream.close();
                        return;
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                        return;
                    }
                }
                stream.close();
            }
        } catch (Throwable th3) {
            if (stream != null) {
                if (0 != 0) {
                    try {
                        stream.close();
                    } catch (Throwable th4) {
                        th.addSuppressed(th4);
                    }
                } else {
                    stream.close();
                }
            }
            throw th3;
        }
    }

    @Override // java.io.Flushable
    public void flush() throws IOException {
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() {
    }

    public static <K extends IKey<K>> SimpleRegionProvider<K> createDefault(IKeyProvider<K> keyProvider, Path directory, int sectorSize) {
        return new SimpleRegionProvider<>(keyProvider, directory, (keyProv, r) -> {
            return new Region.Builder().setDirectory(directory).setRegionKey(r).setKeyProvider(keyProv).setSectorSize(sectorSize).build();
        }, (dir, key) -> {
            return Files.exists(dir.resolve(key.getRegionKey().getName()), new LinkOption[0]);
        });
    }
}
