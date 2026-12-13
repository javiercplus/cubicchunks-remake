package cubicchunks.regionlib.lib.header;

import cubicchunks.regionlib.api.region.header.IHeaderDataEntry;
import java.nio.ByteBuffer;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/lib/header/IntHeaderEntry.class */
public class IntHeaderEntry implements IHeaderDataEntry {
    private final int data;

    public IntHeaderEntry(int data) {
        this.data = data;
    }

    @Override // cubicchunks.regionlib.api.region.header.IHeaderDataEntry
    public void write(ByteBuffer buffer) {
        buffer.putInt(this.data);
    }
}
