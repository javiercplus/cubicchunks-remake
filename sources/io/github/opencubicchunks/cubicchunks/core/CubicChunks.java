package io.github.opencubicchunks.cubicchunks.core;

import io.github.opencubicchunks.cubicchunks.api.world.storage.ICubicStorage;
import io.github.opencubicchunks.cubicchunks.api.world.storage.StorageFormatProviderBase;
import io.github.opencubicchunks.cubicchunks.api.worldgen.VanillaCompatibilityGeneratorProviderBase;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldSettings;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.IIntegratedServer;
import io.github.opencubicchunks.cubicchunks.core.client.ClientEventHandler;
import io.github.opencubicchunks.cubicchunks.core.network.PacketDispatcher;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.RegionCubeStorage;
import io.github.opencubicchunks.cubicchunks.core.util.CompatHandler;
import io.github.opencubicchunks.cubicchunks.core.util.ReflectionUtil;
import io.github.opencubicchunks.cubicchunks.core.util.SideUtils;
import io.github.opencubicchunks.cubicchunks.core.world.type.VanillaCubicWorldType;
import io.github.opencubicchunks.cubicchunks.core.worldgen.WorldgenHangWatchdog;
import io.github.opencubicchunks.cubicchunks.core.worldgen.generator.vanilla.VanillaCompatibilityGenerator;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.ICrashCallable;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.internal.NetworkModHolder;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.common.versioning.InvalidVersionSpecificationException;
import net.minecraftforge.fml.common.versioning.VersionRange;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/CubicChunks.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
@Mod(modid = CubicChunks.MODID, useMetadata = true)
@Mod.EventBusSubscriber
public class CubicChunks {
    public static final int MAX_RENDER_DISTANCE = 64;
    public static final VersionRange SUPPORTED_SERVER_VERSIONS;
    public static final VersionRange SUPPORTED_CLIENT_VERSIONS;
    public static final int MIN_SUPPORTED_BLOCK_Y = -2147479552;
    public static final int MAX_SUPPORTED_BLOCK_Y = 2147479552;
    public static final boolean DEBUG_ENABLED;
    public static final String MODID = "cubicchunks";

    @Nonnull
    public static Logger LOGGER;
    private static final String MOD_VERSION;

    static {
        try {
            SUPPORTED_SERVER_VERSIONS = VersionRange.createFromVersionSpec("[1.12.2-0.0.887.0,)");
            SUPPORTED_CLIENT_VERSIONS = VersionRange.createFromVersionSpec("[1.12.2-0.0.887.0,)");
            DEBUG_ENABLED = System.getProperty("cubicchunks.debug", "false").equalsIgnoreCase("true");
            LOGGER = LogManager.getLogger("EarlyCubicChunks");
            String implementationVersion = CubicChunks.class.getPackage().getImplementationVersion();
            if (implementationVersion == null) {
                LOGGER.error("No implementation version! If this is dev environment, this is normal");
                implementationVersion = "9999.9999.9999.9";
            }
            MOD_VERSION = implementationVersion;
        } catch (InvalidVersionSpecificationException e) {
            throw new Error((Throwable) e);
        }
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        LOGGER = e.getModLog();
        FMLCommonHandler.instance().registerCrashCallable(new ICrashCallable() { // from class: io.github.opencubicchunks.cubicchunks.core.CubicChunks.1
            AnonymousClass1() {
            }

            public String getLabel() {
                return "CubicChunks WorldGen Hang Watchdog samples";
            }

            /* JADX INFO: renamed from: call */
            public String m30call() throws Exception {
                String message = WorldgenHangWatchdog.getCrashInfo();
                if (message == null) {
                    return "(no data)";
                }
                return message;
            }
        });
        VanillaCubicWorldType.create();
        LOGGER.debug("Registered world types");
        NetworkModHolder holder = (NetworkModHolder) NetworkRegistry.INSTANCE.registry().get(Loader.instance().activeModContainer());
        holder.testVanillaAcceptance();
    }

    /* JADX INFO: renamed from: io.github.opencubicchunks.cubicchunks.core.CubicChunks$1 */
    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/CubicChunks$1.class */
    class AnonymousClass1 implements ICrashCallable {
        AnonymousClass1() {
        }

        public String getLabel() {
            return "CubicChunks WorldGen Hang Watchdog samples";
        }

        /* JADX INFO: renamed from: call */
        public String m30call() throws Exception {
            String message = WorldgenHangWatchdog.getCrashInfo();
            if (message == null) {
                return "(no data)";
            }
            return message;
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new CommonEventHandler());
        SideUtils.runForClient(() -> {
            return () -> {
                MinecraftForge.EVENT_BUS.register(new ClientEventHandler());
            };
        });
        PacketDispatcher.registerPackets();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        CompatHandler.init();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent evt) {
        CubicChunksConfig.registerCommands(evt);
    }

    @Mod.EventHandler
    public void onServerAboutToStart(FMLServerAboutToStartEvent event) {
        SideUtils.runForSide(() -> {
            return () -> {
                IIntegratedServer integratedServer = (IIntegratedServer) ReflectionUtil.cast(event.getServer());
                ICubicWorldSettings settings = (ICubicWorldSettings) ReflectionUtil.cast(integratedServer.getWorldSettings());
                if (settings.isCubic()) {
                    event.getServer().func_71191_d(MAX_SUPPORTED_BLOCK_Y);
                }
            };
        }, () -> {
            return () -> {
            };
        });
    }

    @SubscribeEvent
    public static void registerRegistries(RegistryEvent.NewRegistry evt) {
        VanillaCompatibilityGeneratorProviderBase.init();
        StorageFormatProviderBase.init();
    }

    /* JADX INFO: renamed from: io.github.opencubicchunks.cubicchunks.core.CubicChunks$2 */
    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/CubicChunks$2.class */
    static class AnonymousClass2 extends VanillaCompatibilityGeneratorProviderBase {
        AnonymousClass2() {
        }

        @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.VanillaCompatibilityGeneratorProviderBase
        public VanillaCompatibilityGenerator provideGenerator(IChunkGenerator vanillaChunkGenerator, World world) {
            return new VanillaCompatibilityGenerator(vanillaChunkGenerator, world);
        }
    }

    @SubscribeEvent
    public static void registerVanillaCompatibilityGeneratorProvider(RegistryEvent.Register<VanillaCompatibilityGeneratorProviderBase> event) {
        event.getRegistry().register(new VanillaCompatibilityGeneratorProviderBase() { // from class: io.github.opencubicchunks.cubicchunks.core.CubicChunks.2
            AnonymousClass2() {
            }

            @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.VanillaCompatibilityGeneratorProviderBase
            public VanillaCompatibilityGenerator provideGenerator(IChunkGenerator vanillaChunkGenerator, World world) {
                return new VanillaCompatibilityGenerator(vanillaChunkGenerator, world);
            }
        }.mo26setRegistryName(VanillaCompatibilityGeneratorProviderBase.DEFAULT).setUnlocalizedName("cubicchunks.gui.worldmenu.cc_default"));
    }

    /* JADX INFO: renamed from: io.github.opencubicchunks.cubicchunks.core.CubicChunks$3 */
    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/CubicChunks$3.class */
    static class AnonymousClass3 extends StorageFormatProviderBase {
        AnonymousClass3() {
        }

        @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.StorageFormatProviderBase
        public ICubicStorage provideStorage(World world, Path path) throws IOException {
            return new RegionCubeStorage(path);
        }
    }

    @SubscribeEvent
    public static void registerAnvil3dStorageFormatProvider(RegistryEvent.Register<StorageFormatProviderBase> event) {
        event.getRegistry().register(new StorageFormatProviderBase() { // from class: io.github.opencubicchunks.cubicchunks.core.CubicChunks.3
            AnonymousClass3() {
            }

            @Override // io.github.opencubicchunks.cubicchunks.api.world.storage.StorageFormatProviderBase
            public ICubicStorage provideStorage(World world, Path path) throws IOException {
                return new RegionCubeStorage(path);
            }
        }.mo18setRegistryName(StorageFormatProviderBase.DEFAULT).setUnlocalizedName("cubicchunks.gui.storagefmt.anvil3d"));
    }

    @NetworkCheckHandler
    public static boolean checkCanConnectWithMods(Map<String, String> modVersions, Side remoteSide) {
        String remoteFullVersion = modVersions.get(MODID);
        if (remoteFullVersion == null) {
            if (remoteSide.isClient()) {
                return CubicChunksConfig.allowVanillaClients;
            }
            return true;
        }
        if (!checkVersionFormat(MOD_VERSION, remoteSide.isClient() ? Side.SERVER : Side.CLIENT) || !checkVersionFormat(remoteFullVersion, remoteSide)) {
            return true;
        }
        DefaultArtifactVersion defaultArtifactVersion = new DefaultArtifactVersion(remoteFullVersion);
        if (new DefaultArtifactVersion(MOD_VERSION).compareTo(defaultArtifactVersion) < 0) {
            return true;
        }
        return (remoteSide.isClient() ? SUPPORTED_CLIENT_VERSIONS : SUPPORTED_SERVER_VERSIONS).containsVersion(defaultArtifactVersion);
    }

    private static boolean checkVersionFormat(String version, @Nullable Side remoteSide) {
        int mcVersionSplit = version.indexOf(45);
        if (mcVersionSplit < 0) {
            LOGGER.warn("Connection attempt with unexpected " + remoteSide + " version string: " + version + ". Cannot split into MC version and mod version. Assuming dev environment or special/unknown version, connection will be allowed.");
            return false;
        }
        String modVersion = version.substring(mcVersionSplit + 1);
        if (modVersion.isEmpty()) {
            LOGGER.warn("Connection attempt with unexpected " + remoteSide + " version string: " + version + ". Mod version part not found. Assuming dev environment or special/unknown version,, connection will be allowed");
            return false;
        }
        if (!modVersion.matches("\\d+\\.\\d+\\.\\d+\\.\\d+(-.+)?")) {
            LOGGER.warn("Connection attempt with unexpected " + remoteSide + " version string: " + version + ". Mod version part (" + modVersion + ") does not match expected format ('MAJORMOD.MAJORAPI.MINOR.PATCH(-optionalText)'). Assuming dev environment or special/unknown version, connection will be allowed");
            return false;
        }
        return true;
    }

    public static void bigWarning(String format, Object... data) {
        StackTraceElement[] trace = Thread.currentThread().getStackTrace();
        LOGGER.log(Level.WARN, "****************************************");
        LOGGER.log(Level.WARN, "* " + format, data);
        int i = 2;
        while (i < 10 && i < trace.length) {
            LOGGER.log(Level.WARN, "*  at {}{}", trace[i].toString(), i == 9 ? "..." : "");
            i++;
        }
        LOGGER.log(Level.WARN, "****************************************");
    }

    public static boolean hasOptifine() {
        return ((Boolean) SideUtils.getForSide(() -> {
            return () -> {
                return Boolean.valueOf(FMLClientHandler.instance().hasOptifine());
            };
        }, () -> {
            return () -> {
                return false;
            };
        })).booleanValue();
    }
}
