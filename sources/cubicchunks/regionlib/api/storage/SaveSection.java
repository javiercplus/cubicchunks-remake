package cubicchunks.regionlib.api.storage;

import cubicchunks.regionlib.MultiUnsupportedDataException;
import cubicchunks.regionlib.UnsupportedDataException;
import cubicchunks.regionlib.api.region.IRegionProvider;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.api.region.key.RegionKey;
import cubicchunks.regionlib.api.storage.SaveSection;
import cubicchunks.regionlib.util.CheckedConsumer;
import cubicchunks.regionlib.util.SaveSectionException;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/api/storage/SaveSection.class */
public abstract class SaveSection<S extends SaveSection<S, K>, K extends IKey<K>> implements Flushable, Closeable {
    private static final ByteBuffer DUMMY_EMPTY = ByteBuffer.allocate(0);
    private final List<IRegionProvider<K>> regionProviders;

    public SaveSection(IRegionProvider<K> regionProvider) {
        this(Arrays.asList(regionProvider));
    }

    public SaveSection(List<IRegionProvider<K>> regionProviders) {
        this.regionProviders = regionProviders;
    }

    public void save(K key, ByteBuffer value) throws IOException {
        ByteBuffer toWrite = value;
        List<UnsupportedDataException> exceptions = new ArrayList<>();
        for (IRegionProvider<K> prov : this.regionProviders) {
            ByteBuffer toWriteFinal = toWrite;
            prov.forRegion(key, r -> {
                try {
                    r.writeValue(key, toWriteFinal);
                    exceptions.clear();
                } catch (UnsupportedDataException ex) {
                    exceptions.add(ex);
                    r.writeValue(key, null);
                }
            });
            if (exceptions.isEmpty()) {
                toWrite = null;
            }
        }
        if (!exceptions.isEmpty()) {
            throw new SaveSectionException("No region provider supporting key " + key + " with data size " + value.capacity(), exceptions);
        }
    }

    public void save(Map<K, ByteBuffer> entries) throws IOException {
        Map<K, ByteBuffer> pendingEntries = new HashMap<>((Map<? extends K, ? extends ByteBuffer>) entries);
        Map<K, List<UnsupportedDataException>> exceptions = new HashMap<>();
        Map<RegionKey, List<K>> positionsByRegion = (Map) pendingEntries.keySet().stream().collect(Collectors.groupingBy((v0) -> {
            return v0.getRegionKey();
        }, Collectors.toList()));
        for (List<K> positionsIn : positionsByRegion.values()) {
            for (IRegionProvider<K> prov : this.regionProviders) {
                prov.forRegion(positionsIn.get(0), r -> {
                    List list = positionsIn;
                    try {
                        HashMap map = new HashMap(list.size());
                        list.forEach(k -> {
                        });
                        r.writeValues(map);
                    } catch (MultiUnsupportedDataException ex) {
                        Map<K, UnsupportedDataException> children = ex.getChildren();
                        Stream stream = list.stream();
                        children.getClass();
                        Predicate predicate = (v1) -> {
                            return r1.containsKey(v1);
                        };
                        list = (List) stream.filter(predicate.negate()).collect(Collectors.toList());
                        children.forEach((k2, e) -> {
                            ((List) exceptions.computeIfAbsent(k2, unused -> {
                                return new ArrayList();
                            })).add(e);
                        });
                        HashMap map2 = new HashMap(list.size());
                        children.forEach((k3, v) -> {
                        });
                        r.writeValues(map2);
                    }
                    list.forEach(k4 -> {
                        exceptions.remove(k4);
                        pendingEntries.put(k4, null);
                    });
                });
            }
        }
        if (!exceptions.isEmpty()) {
            throw new SaveSectionException("multiple write errors", (Collection) exceptions.entrySet().stream().map(e -> {
                return new SaveSectionException("No region provider supporting key " + e.getKey() + " with data size " + entries.get(e.getKey()), (Collection) e.getValue());
            }).collect(Collectors.toList()));
        }
    }

    public Optional<ByteBuffer> load(K key, boolean createRegion) throws IOException {
        ByteBuffer byteBuffer;
        for (IRegionProvider<K> prov : this.regionProviders) {
            if (createRegion) {
                byteBuffer = (ByteBuffer) ((Optional) prov.fromRegion(key, r -> {
                    return r.readValue(key);
                })).orElse(null);
            } else {
                byteBuffer = (ByteBuffer) ((Optional) prov.fromExistingRegion(key, r2 -> {
                    return r2.readValue(key);
                }).orElse(Optional.of(DUMMY_EMPTY))).orElse(null);
            }
            ByteBuffer buf = byteBuffer;
            if (buf != null) {
                return buf == DUMMY_EMPTY ? Optional.empty() : Optional.of(buf);
            }
        }
        return Optional.empty();
    }

    public void forAllKeys(CheckedConsumer<? super K, IOException> cons) throws IOException {
        for (int i = 0; i < this.regionProviders.size(); i++) {
            IRegionProvider<K> p = this.regionProviders.get(i);
            if (i == 0) {
                p.forAllRegions((key, reg) -> {
                    reg.forEachKey(cons);
                    reg.close();
                });
            } else {
                int max = i;
                p.forAllRegions((regionKey, reg2) -> {
                    reg2.forEachKey(key2 -> {
                        for (int j = 0; j < max; j++) {
                            if (((IKey) this.regionProviders.get(j).getExistingRegion(key2).flatMap(r -> {
                                return r.hasValue(key2) ? Optional.of(key2) : Optional.empty();
                            }).orElse(null)) != null) {
                                return;
                            }
                        }
                        cons.accept(key2);
                    });
                    reg2.close();
                });
            }
        }
    }

    public boolean hasEntry(K key) throws IOException {
        for (IRegionProvider<K> prov : this.regionProviders) {
            if (((Boolean) prov.fromExistingRegion(key, r -> {
                return Boolean.valueOf(r.hasValue(key));
            }).orElse(false)).booleanValue()) {
                return true;
            }
        }
        return false;
    }

    @Override // java.io.Flushable
    public void flush() throws IOException {
        for (IRegionProvider<K> prov : this.regionProviders) {
            prov.flush();
        }
    }

    @Override // java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        for (IRegionProvider<K> prov : this.regionProviders) {
            prov.close();
        }
    }
}
