package io.github.opencubicchunks.cubicchunks.core.util;

import com.google.common.base.Throwables;
import com.google.common.collect.ImmutableSet;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight.IASMEventHandler;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight.IEventBus;
import java.lang.reflect.Constructor;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import net.minecraftforge.fml.common.eventhandler.IEventListener;
import net.minecraftforge.fml.common.eventhandler.ListenerList;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/CompatHandler.class */
public class CompatHandler {
    private static final Set<String> IWORLDGENERATOR_FAKE_HEIGHT = ImmutableSet.of("ic2", "thaumcraft", "fossil", "realistictorches", "iceandfire", "tg", new String[]{"industrialupgrade"});
    private static final Set<String> POPULATE_EVENT_PRE_FAKE_HEIGHT = ImmutableSet.of("reccomplex");
    private static final Set<String> DECORATE_EVENT_FAKE_HEIGHT = ImmutableSet.of("reccomplex");
    private static final Set<String> POST_DECORATE_EVENT_FAKE_HEIGHT = ImmutableSet.of("joshxmas");
    private static final Set<String> FAKE_CHUNK_LOAD = ImmutableSet.of("zerocore");
    private static Set<String> vanillaCompatPopulationFakeHeight = ImmutableSet.of("biomesoplenty");
    private static final Map<String, String> packageToModId = getPackageToModId();
    private static IEventListener[] fakeChunkLoadListeners;

    public static void init() {
        try {
            Constructor<Chunk> uninitializedConstructor = Chunk.class.getConstructor(CubicChunks.class);
            Chunk uninitializedChunk = uninitializedConstructor.newInstance(null);
            fakeChunkLoadListeners = getFakeEventListeners(new ChunkEvent.Load(uninitializedChunk).getListenerList(), MinecraftForge.EVENT_BUS, FAKE_CHUNK_LOAD);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Map<String, String> getPackageToModId() {
        return Collections.unmodifiableMap((Map) Loader.instance().getActiveModList().stream().flatMap(mod -> {
            return mod.getOwnedPackages().stream().map(pkg -> {
                return new AbstractMap.SimpleEntry(pkg, mod.getModId());
            });
        }).collect(Collectors.toMap((v0) -> {
            return v0.getKey();
        }, (v0) -> {
            return v0.getValue();
        }, (a, b) -> {
            return a.equals(b) ? a : a + " or " + b;
        })));
    }

    private static String getPackageName(Class<?> clazz) {
        String canonicalName = clazz.getCanonicalName();
        int dot = canonicalName.lastIndexOf(46);
        return dot < 0 ? "" : canonicalName.substring(0, dot);
    }

    public static Set<String> getModsForStacktrace(StackTraceElement[] stacktrace) {
        String modid;
        Set<String> mods = new HashSet<>();
        for (StackTraceElement traceElement : stacktrace) {
            try {
                Class<?> cl = Class.forName(traceElement.getClassName());
                if (cl != null && (modid = packageToModId.get(getPackageName(cl))) != null && !modid.equals("minecraft") && !modid.equals("forge") && !modid.equals(CubicChunks.MODID)) {
                    mods.add(modid);
                }
            } catch (ClassNotFoundException e) {
            }
        }
        return mods;
    }

    public static String getModForStacktraceElement(StackTraceElement traceElement) {
        String modid;
        try {
            Class<?> cl = Class.forName(traceElement.getClassName());
            if (cl != null && (modid = packageToModId.get(getPackageName(cl))) != null) {
                return modid;
            }
            return "(no mod)";
        } catch (ClassNotFoundException e) {
            return "(no mod)";
        }
    }

    public static void beforePopulate(World world, IChunkGenerator vanilla) {
        String modid = packageToModId.get(getPackageName(vanilla.getClass()));
        if (vanillaCompatPopulationFakeHeight.contains(modid)) {
            ((ICubicWorldInternal.Server) world).fakeWorldHeight(256);
        }
    }

    public static void afterPopulate(World world) {
        ((ICubicWorldInternal.Server) world).fakeWorldHeight(0);
    }

    public static void beforeGenerate(World world, IWorldGenerator generator) {
        Class<?> cls = generator.getClass();
        String modid = packageToModId.get(getPackageName(cls));
        if (modid == null) {
            CubicChunks.bigWarning("Found IWorldGenerator %s that doesn't come from any mod! This is most likely a bug.", cls);
        } else if (IWORLDGENERATOR_FAKE_HEIGHT.contains(modid)) {
            ((ICubicWorldInternal.Server) world).fakeWorldHeight(256);
        }
    }

    public static void afterGenerate(World world) {
        ((ICubicWorldInternal.Server) world).fakeWorldHeight(0);
    }

    public static boolean postChunkPopulatePreWithFakeWorldHeight(PopulateChunkEvent.Pre event) {
        if (!(MinecraftForge.EVENT_BUS instanceof IEventBus)) {
            MinecraftForge.EVENT_BUS.post(event);
        }
        return postEventPerModFakeHeight(event.getWorld(), event, MinecraftForge.EVENT_BUS, POPULATE_EVENT_PRE_FAKE_HEIGHT);
    }

    public static boolean postBiomeDecorateWithFakeWorldHeight(DecorateBiomeEvent.Decorate event) {
        if (!(MinecraftForge.EVENT_BUS instanceof IEventBus)) {
            MinecraftForge.EVENT_BUS.post(event);
        }
        return postEventPerModFakeHeight(event.getWorld(), event, MinecraftForge.EVENT_BUS, DECORATE_EVENT_FAKE_HEIGHT);
    }

    public static boolean postBiomePostDecorateWithFakeWorldHeight(DecorateBiomeEvent.Post event) {
        if (!(MinecraftForge.EVENT_BUS instanceof IEventBus)) {
            MinecraftForge.EVENT_BUS.post(event);
        }
        return postEventPerModFakeHeight(event.getWorld(), event, MinecraftForge.EVENT_BUS, POST_DECORATE_EVENT_FAKE_HEIGHT);
    }

    private static boolean postEventPerModFakeHeight(World world, Event event, EventBus eventBus, Set<String> modIds) {
        if (!((ICubicWorld) world).isCubicWorld()) {
            return eventBus.post(event);
        }
        return postEvent((ICubicWorldInternal.Server) world, event, eventBus, modIds, w -> {
            w.fakeWorldHeight(256);
        }, w2 -> {
            w2.fakeWorldHeight(0);
        });
    }

    public static void onCubeLoad(ChunkEvent.Load load) {
        if (fakeChunkLoadListeners == null || fakeChunkLoadListeners.length == 0) {
            return;
        }
        onChunkLoadImpl(load);
    }

    private static void onChunkLoadImpl(ChunkEvent.Load load) {
        IEventBus bus = MinecraftForge.EVENT_BUS;
        if (bus.isShutdown()) {
            return;
        }
        int i = 0;
        while (i < fakeChunkLoadListeners.length) {
            try {
                IEventListener fakeChunkLoadListener = fakeChunkLoadListeners[i];
                fakeChunkLoadListener.invoke(load);
                i++;
            } catch (Throwable throwable) {
                bus.getExceptionHandler().handleException(MinecraftForge.EVENT_BUS, load, fakeChunkLoadListeners, i, throwable);
                Throwables.throwIfUnchecked(throwable);
                throw new RuntimeException(throwable);
            }
        }
    }

    /* JADX WARN: Bottom block not found for handler: Throwable -> 0x008d */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static <T> boolean postEvent(T r7, net.minecraftforge.fml.common.eventhandler.Event r8, net.minecraftforge.fml.common.eventhandler.EventBus r9, java.util.Set<java.lang.String> r10, java.util.function.Consumer<T> r11, java.util.function.Consumer<T> r12) {
        /*
            r0 = r9
            io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight.IEventBus r0 = (io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight.IEventBus) r0
            r13 = r0
            r0 = r13
            boolean r0 = r0.isShutdown()
            if (r0 == 0) goto L12
            r0 = 0
            return r0
        L12:
            r0 = r8
            net.minecraftforge.fml.common.eventhandler.ListenerList r0 = r0.getListenerList()
            r1 = r13
            int r1 = r1.getBusID()
            net.minecraftforge.fml.common.eventhandler.IEventListener[] r0 = r0.getListeners(r1)
            r14 = r0
            r0 = 0
            r15 = r0
        L25:
            r0 = r15
            r1 = r14
            int r1 = r1.length     // Catch: java.lang.Throwable -> L8d
            if (r0 >= r1) goto L8a
            r0 = r14
            r1 = r15
            r0 = r0[r1]     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
            r16 = r0
            r0 = r16
            boolean r0 = r0 instanceof io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight.IASMEventHandler     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
            if (r0 == 0) goto L64
            r0 = r16
            io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight.IASMEventHandler r0 = (io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight.IASMEventHandler) r0     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
            r17 = r0
            r0 = r17
            net.minecraftforge.fml.common.ModContainer r0 = r0.getOwner()     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
            java.lang.String r0 = r0.getModId()     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
            r18 = r0
            r0 = r10
            r1 = r18
            boolean r0 = r0.contains(r1)     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
            if (r0 == 0) goto L64
            r0 = r11
            r1 = r7
            r0.accept(r1)     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
        L64:
            r0 = r16
            r1 = r8
            r0.invoke(r1)     // Catch: java.lang.Throwable -> L77 java.lang.Throwable -> L8d
            r0 = r12
            r1 = r7
            r0.accept(r1)     // Catch: java.lang.Throwable -> L8d
            goto L84
        L77:
            r19 = move-exception
            r0 = r12
            r1 = r7
            r0.accept(r1)     // Catch: java.lang.Throwable -> L8d
            r0 = r19
            throw r0     // Catch: java.lang.Throwable -> L8d
        L84:
            int r15 = r15 + 1
            goto L25
        L8a:
            goto Lb2
        L8d:
            r16 = move-exception
            r0 = r13
            net.minecraftforge.fml.common.eventhandler.IEventExceptionHandler r0 = r0.getExceptionHandler()
            r1 = r9
            r2 = r8
            r3 = r14
            r4 = r15
            r5 = r16
            r0.handleException(r1, r2, r3, r4, r5)
            r0 = r16
            com.google.common.base.Throwables.throwIfUnchecked(r0)
            java.lang.RuntimeException r0 = new java.lang.RuntimeException
            r1 = r0
            r2 = r16
            r1.<init>(r2)
            throw r0
        Lb2:
            r0 = r8
            boolean r0 = r0.isCancelable()
            if (r0 == 0) goto Lc4
            r0 = r8
            boolean r0 = r0.isCanceled()
            if (r0 == 0) goto Lc4
            r0 = 1
            goto Lc5
        Lc4:
            r0 = 0
        Lc5:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: io.github.opencubicchunks.cubicchunks.core.util.CompatHandler.postEvent(java.lang.Object, net.minecraftforge.fml.common.eventhandler.Event, net.minecraftforge.fml.common.eventhandler.EventBus, java.util.Set, java.util.function.Consumer, java.util.function.Consumer):boolean");
    }

    private static <T> IEventListener[] getFakeEventListeners(ListenerList listenerList, EventBus eventBus, Set<String> modIds) {
        if (!(eventBus instanceof IEventBus)) {
            CubicChunks.LOGGER.error("Failed to initialize CompatHandler! No event bus mixin!");
            return null;
        }
        IEventBus forgeEventBus = (IEventBus) eventBus;
        IASMEventHandler[] listeners = listenerList.getListeners(forgeEventBus.getBusID());
        List<IEventListener> newList = new ArrayList<>();
        for (IASMEventHandler iASMEventHandler : listeners) {
            if (iASMEventHandler instanceof IASMEventHandler) {
                IASMEventHandler handler = iASMEventHandler;
                String modid = handler.getOwner().getModId();
                if (modid.equals("forge")) {
                    String desc = handler.toString();
                    if (desc.startsWith("ASM: ") && desc.contains("@")) {
                        String modClass = desc.split("@")[0].substring("ASM: ".length());
                        try {
                            Class<?> cl = Class.forName(modClass);
                            String newModid = cl.getPackage() == null ? null : getPackageToModId().get(cl.getPackage().getName());
                            if (newModid != null) {
                                modid = newModid;
                            }
                        } catch (ClassNotFoundException e) {
                        }
                    }
                }
                if (modIds.contains(modid)) {
                    newList.add(iASMEventHandler);
                }
            }
        }
        return (IEventListener[]) newList.toArray(new IEventListener[0]);
    }
}
