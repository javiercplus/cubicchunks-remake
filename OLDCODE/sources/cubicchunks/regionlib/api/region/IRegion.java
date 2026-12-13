package cubicchunks.regionlib.api.region;

import cubicchunks.regionlib.MultiUnsupportedDataException;
import cubicchunks.regionlib.UnsupportedDataException;
import cubicchunks.regionlib.api.region.key.IKey;
import cubicchunks.regionlib.util.CheckedConsumer;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/api/region/IRegion.class */
public interface IRegion<K extends IKey<K>> extends Flushable, Closeable {
    void writeValue(K k, ByteBuffer byteBuffer) throws IOException;

    void writeSpecial(K k, Object obj) throws IOException;

    Optional<ByteBuffer> readValue(K k) throws IOException;

    boolean hasValue(K k);

    void forEachKey(CheckedConsumer<? super K, IOException> checkedConsumer) throws IOException;

    default void writeValues(Map<K, ByteBuffer> entries) throws IOException {
        List<UnsupportedDataException.WithKey> exceptions = new ArrayList<>();
        for (Map.Entry<K, ByteBuffer> entry : entries.entrySet()) {
            try {
                writeValue(entry.getKey(), entry.getValue());
            } catch (UnsupportedDataException.WithKey e) {
                exceptions.add(e);
            } catch (UnsupportedDataException e2) {
                exceptions.add(new UnsupportedDataException.WithKey(e2, entry.getKey()));
            }
        }
        if (!exceptions.isEmpty()) {
            throw new MultiUnsupportedDataException(exceptions);
        }
    }
}
