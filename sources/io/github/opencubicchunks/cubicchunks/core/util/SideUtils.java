package io.github.opencubicchunks.cubicchunks.core.util;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraftforge.fml.common.FMLCommonHandler;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/SideUtils.class */
public class SideUtils {
    public static <T> T getForSide(Supplier<Supplier<T>> client, Supplier<Supplier<T>> server) {
        if (FMLCommonHandler.instance().getSide().isClient()) {
            return client.get().get();
        }
        return server.get().get();
    }

    public static <T, R> R getForSide(T param, Supplier<Function<T, R>> client, Supplier<Function<T, R>> server) {
        if (FMLCommonHandler.instance().getSide().isClient()) {
            return client.get().apply(param);
        }
        return server.get().apply(param);
    }

    public static void runForSide(Supplier<Runnable> client, Supplier<Runnable> server) {
        if (FMLCommonHandler.instance().getSide().isClient()) {
            client.get().run();
        } else {
            server.get().run();
        }
    }

    public static void runForClient(Supplier<Runnable> toRun) {
        if (FMLCommonHandler.instance().getSide().isClient()) {
            toRun.get().run();
        }
    }
}
