package cubicchunks.regionlib.impl.save;

import cubicchunks.regionlib.api.region.IRegionProvider;
import cubicchunks.regionlib.api.storage.SaveSection;
import cubicchunks.regionlib.impl.EntryLocation3D;
import cubicchunks.regionlib.impl.MinecraftChunkLocation;
import cubicchunks.regionlib.impl.header.TimestampHeaderEntryProvider;
import cubicchunks.regionlib.lib.Region;
import cubicchunks.regionlib.lib.provider.SharedCachedRegionProvider;
import cubicchunks.regionlib.lib.provider.SimpleRegionProvider;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/impl/save/MinecraftSaveSection.class */
public class MinecraftSaveSection extends SaveSection<MinecraftSaveSection, MinecraftChunkLocation> {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/impl/save/MinecraftSaveSection$MinecraftRegionType.class */
    public enum MinecraftRegionType {
        MCR,
        MCA
    }

    public MinecraftSaveSection(IRegionProvider<MinecraftChunkLocation> regionProvider) {
        super(regionProvider);
    }

    public static MinecraftSaveSection createAt(Path directory, MinecraftRegionType type) {
        return new MinecraftSaveSection(new SharedCachedRegionProvider(new SimpleRegionProvider(new MinecraftChunkLocation.Provider(type.name().toLowerCase()), directory, (keyProvider, regionKey) -> {
            return Region.builder().setDirectory(directory).setSectorSize(EntryLocation3D.ENTRIES_PER_REGION).setKeyProvider(keyProvider).setRegionKey(regionKey).addHeaderEntry(new TimestampHeaderEntryProvider(TimeUnit.MILLISECONDS)).build();
        }, (dir, key) -> {
            return Files.exists(dir.resolve(key.getRegionKey().getName()), new LinkOption[0]);
        })));
    }
}
