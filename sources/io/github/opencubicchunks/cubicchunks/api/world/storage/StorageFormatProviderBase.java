package io.github.opencubicchunks.cubicchunks.api.world.storage;

import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import net.minecraftforge.registries.RegistryBuilder;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/storage/StorageFormatProviderBase.class */
public abstract class StorageFormatProviderBase implements IForgeRegistryEntry<StorageFormatProviderBase> {
    public static final ResourceLocation DEFAULT = new ResourceLocation(CubicChunks.MODID, "anvil3d");
    public static IForgeRegistry<StorageFormatProviderBase> REGISTRY;
    public ResourceLocation registryName;
    public String unlocalizedName;

    public abstract ICubicStorage provideStorage(World world, Path path) throws IOException;

    public static void init() {
        REGISTRY = new RegistryBuilder().setType(StorageFormatProviderBase.class).setIDRange(0, 256).setName(new ResourceLocation(CubicChunks.MODID, "storage_format_provider_registry")).addCallback(StorageFormatCallbacks.INSTANCE).create();
    }

    public static ResourceLocation defaultStorageFormatProviderName(String fallback) {
        if (!fallback.isEmpty()) {
            return new ResourceLocation(fallback);
        }
        ResourceLocation[] providersThatCanBeDefault = (ResourceLocation[]) REGISTRY.getValuesCollection().stream().filter((v0) -> {
            return v0.canBeDefault();
        }).map((v0) -> {
            return v0.getRegistryName();
        }).toArray(x$0 -> {
            return new ResourceLocation[x$0];
        });
        return providersThatCanBeDefault.length == 1 ? providersThatCanBeDefault[0] : DEFAULT;
    }

    public ResourceLocation getRegistryName() {
        return this.registryName;
    }

    @Override // 
    /* JADX INFO: renamed from: setRegistryName, reason: merged with bridge method [inline-methods] */
    public StorageFormatProviderBase mo18setRegistryName(ResourceLocation registryNameIn) {
        this.registryName = registryNameIn;
        return this;
    }

    public Class<StorageFormatProviderBase> getRegistryType() {
        return StorageFormatProviderBase.class;
    }

    public String getUnlocalizedName() {
        return this.unlocalizedName;
    }

    public StorageFormatProviderBase setUnlocalizedName(String nameIn) {
        this.unlocalizedName = nameIn;
        return this;
    }

    public boolean canBeDefault() {
        return false;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/storage/StorageFormatProviderBase$StorageFormatCallbacks.class */
    private static class StorageFormatCallbacks implements IForgeRegistry.MissingFactory<StorageFormatProviderBase> {
        private static final StorageFormatCallbacks INSTANCE = new StorageFormatCallbacks();

        private StorageFormatCallbacks() {
        }

        /* JADX INFO: renamed from: createMissing, reason: merged with bridge method [inline-methods] */
        public StorageFormatProviderBase m20createMissing(ResourceLocation key, boolean isNetwork) {
            if (isNetwork) {
                return new DummyStorageFormat().mo18setRegistryName(key);
            }
            return null;
        }

        /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/world/storage/StorageFormatProviderBase$StorageFormatCallbacks$DummyStorageFormat.class */
        private static class DummyStorageFormat extends StorageFormatProviderBase {
            private DummyStorageFormat() {
            }

            @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.StorageFormatProviderBase
            /* JADX INFO: renamed from: setRegistryName */
            public /* bridge */ /* synthetic */ Object mo18setRegistryName(ResourceLocation resourceLocation) {
                return super.mo18setRegistryName(resourceLocation);
            }

            @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.StorageFormatProviderBase
            public ICubicStorage provideStorage(World world, Path path) throws IOException {
                throw new IllegalStateException("attempted to initialize storage for world " + world + " using dummy storage format " + getRegistryName());
            }
        }
    }
}
