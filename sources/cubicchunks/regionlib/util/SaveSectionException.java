package cubicchunks.regionlib.util;

import java.io.IOException;
import java.util.Collection;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/util/SaveSectionException.class */
public class SaveSectionException extends IOException {
    public SaveSectionException(String description, Collection<? extends Throwable> causes) {
        super(description);
        causes.forEach(this::addSuppressed);
    }
}
