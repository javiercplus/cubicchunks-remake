package io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/async/forge/AsyncIOProvider.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
abstract class AsyncIOProvider<T> implements Runnable {
    private final ConcurrentLinkedQueue<Consumer<T>> callbacks = new ConcurrentLinkedQueue<>();
    volatile boolean finished = false;

    abstract void runSynchronousPart();

    @Nullable
    abstract T get();

    AsyncIOProvider() {
    }

    void addCallback(Consumer<T> callback) {
        this.callbacks.add(callback);
    }

    void removeCallback(Consumer<T> callback) {
        this.callbacks.remove(callback);
    }

    void runCallbacks() {
        T value = get();
        for (Consumer<T> callback : this.callbacks) {
            callback.accept(value);
        }
        this.callbacks.clear();
    }

    boolean isFinished() {
        return this.finished;
    }

    boolean hasCallbacks() {
        return !this.callbacks.isEmpty();
    }
}
