package io.github.opencubicchunks.cubicchunks.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Minimal mixin used to validate the Mixin pipeline on Fabric 26.3.
 */
@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer {
}
