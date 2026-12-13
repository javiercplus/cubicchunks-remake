package cubicchunks.regionlib.util;

import java.lang.Throwable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/util/CheckedBiConsumer.class */
public interface CheckedBiConsumer<T, U, E extends Throwable> {
    void accept(T t, U u) throws Throwable;
}
