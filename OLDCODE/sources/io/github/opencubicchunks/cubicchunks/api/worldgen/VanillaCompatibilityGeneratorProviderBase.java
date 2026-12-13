package io.github.opencubicchunks.cubicchunks.api.worldgen;

import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import net.minecraftforge.registries.RegistryBuilder;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/VanillaCompatibilityGeneratorProviderBase.class */
public abstract class VanillaCompatibilityGeneratorProviderBase implements IForgeRegistryEntry<VanillaCompatibilityGeneratorProviderBase> {
    public static final ResourceLocation DEFAULT = new ResourceLocation(CubicChunks.MODID, "default");
    public static IForgeRegistry<VanillaCompatibilityGeneratorProviderBase> REGISTRY;
    public ResourceLocation registryName;
    public String unlocalizedName;

    public abstract ICubeGenerator provideGenerator(IChunkGenerator iChunkGenerator, World world);

    public static void init() {
        REGISTRY = new RegistryBuilder().setType(VanillaCompatibilityGeneratorProviderBase.class).setIDRange(0, 256).setName(new ResourceLocation(CubicChunks.MODID, "vanilla_compatibility_generators_registry")).setDefaultKey(DEFAULT).addCallback(VanillaCompatibilityGeneratorCallbacks.INSTANCE).create();
    }

    @Override // 
    /* JADX INFO: renamed from: setRegistryName, reason: merged with bridge method [inline-methods] */
    public VanillaCompatibilityGeneratorProviderBase mo26setRegistryName(ResourceLocation registryNameIn) {
        this.registryName = registryNameIn;
        return this;
    }

    public ResourceLocation getRegistryName() {
        return this.registryName;
    }

    public Class<VanillaCompatibilityGeneratorProviderBase> getRegistryType() {
        return VanillaCompatibilityGeneratorProviderBase.class;
    }

    public VanillaCompatibilityGeneratorProviderBase setUnlocalizedName(String nameIn) {
        this.unlocalizedName = nameIn;
        return this;
    }

    public String getUnlocalizedName() {
        return this.unlocalizedName;
    }

    public boolean supportsWorldType(WorldType type) {
        return true;
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/VanillaCompatibilityGeneratorProviderBase$VanillaCompatibilityGeneratorCallbacks.class */
    private static class VanillaCompatibilityGeneratorCallbacks implements IForgeRegistry.MissingFactory<VanillaCompatibilityGeneratorProviderBase> {
        private static final VanillaCompatibilityGeneratorCallbacks INSTANCE = new VanillaCompatibilityGeneratorCallbacks();

        private VanillaCompatibilityGeneratorCallbacks() {
        }

        /* JADX INFO: renamed from: createMissing, reason: merged with bridge method [inline-methods] */
        public VanillaCompatibilityGeneratorProviderBase m28createMissing(ResourceLocation key, boolean isNetwork) {
            if (isNetwork) {
                return new DummyVanillaCompatibilityGenerator().mo26setRegistryName(key);
            }
            return null;
        }

        /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/VanillaCompatibilityGeneratorProviderBase$VanillaCompatibilityGeneratorCallbacks$DummyVanillaCompatibilityGenerator.class */
        private static class DummyVanillaCompatibilityGenerator extends VanillaCompatibilityGeneratorProviderBase {
            private DummyVanillaCompatibilityGenerator() {
            }

            @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.VanillaCompatibilityGeneratorProviderBase
            /* JADX INFO: renamed from: setRegistryName */
            public /* bridge */ /* synthetic */ Object mo26setRegistryName(ResourceLocation resourceLocation) {
                return super.mo26setRegistryName(resourceLocation);
            }

            @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.VanillaCompatibilityGeneratorProviderBase
            public ICubeGenerator provideGenerator(IChunkGenerator vanillaChunkGenerator, World world) {
                throw new IllegalStateException("attempted to initialize generator for world " + world + " using dummy vanilla compatibility generator " + getRegistryName());
            }
        }
    }
}
