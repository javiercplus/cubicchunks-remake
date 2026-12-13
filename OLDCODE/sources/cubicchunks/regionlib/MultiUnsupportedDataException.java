package cubicchunks.regionlib;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/MultiUnsupportedDataException.class */
public class MultiUnsupportedDataException extends IOException {
    public MultiUnsupportedDataException(List<UnsupportedDataException.WithKey> children) {
        children.forEach((v1) -> {
            addSuppressed(v1);
        });
    }

    public <K> Map<K, UnsupportedDataException> getChildren() {
        return (Map) Stream.of((Object[]) getSuppressed()).map(t -> {
            return (UnsupportedDataException.WithKey) t;
        }).collect(Collectors.toMap((v0) -> {
            return v0.getKey();
        }, e -> {
            return e;
        }));
    }
}
