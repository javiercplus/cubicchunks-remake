package cubicchunks.regionlib.impl.save;

import cubicchunks.regionlib.api.region.IRegionProvider;
import cubicchunks.regionlib.api.storage.SaveSection;
import cubicchunks.regionlib.impl.EntryLocation2D;
import cubicchunks.regionlib.lib.ExtRegion;
import cubicchunks.regionlib.lib.provider.SharedCachedRegionProvider;
import cubicchunks.regionlib.lib.provider.SimpleRegionProvider;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/impl/save/SaveSection2D.class */
public class SaveSection2D extends SaveSection<SaveSection2D, EntryLocation2D> {
    public SaveSection2D(IRegionProvider<EntryLocation2D> regionProvider) {
        super(regionProvider);
    }

    public SaveSection2D(IRegionProvider<EntryLocation2D>... regionProvider) {
        super(Arrays.asList(regionProvider));
    }

    public static SaveSection2D createAt(Path directory) {
        return new SaveSection2D((IRegionProvider<EntryLocation2D>[]) new IRegionProvider[]{new SharedCachedRegionProvider(SimpleRegionProvider.createDefault(new EntryLocation2D.Provider(), directory, 512)), new SharedCachedRegionProvider(new SimpleRegionProvider(new EntryLocation2D.Provider(), directory, (keyProvider, regionKey) -> {
            return new ExtRegion(directory, Collections.emptyList(), keyProvider, regionKey);
        }, (dir, key) -> {
            return Files.exists(dir.resolve(key.getRegionKey().getName() + ".ext"), new LinkOption[0]);
        }))});
    }
}
