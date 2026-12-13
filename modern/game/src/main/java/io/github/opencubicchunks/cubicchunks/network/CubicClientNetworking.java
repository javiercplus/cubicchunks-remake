package io.github.opencubicchunks.cubicchunks.network;

import java.util.function.Consumer;

/**
 * Client-side networking bridge so loader-neutral client mixins can send
 * {@link CubeUseItemOnPayload} without referencing Fabric or Forge networking APIs directly.
 */
public final class CubicClientNetworking {
    private static volatile Consumer<CubeUseItemOnPayload> useItemOnSender;

    private CubicClientNetworking() {
    }

    public static void setUseItemOnSender(Consumer<CubeUseItemOnPayload> sender) {
        useItemOnSender = sender;
    }

    public static void sendUseItemOn(CubeUseItemOnPayload payload) {
        Consumer<CubeUseItemOnPayload> sender = useItemOnSender;
        if (sender != null) {
            sender.accept(payload);
        }
    }
}
