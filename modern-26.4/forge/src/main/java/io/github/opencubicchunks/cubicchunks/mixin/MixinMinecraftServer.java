package io.github.opencubicchunks.cubicchunks.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Minimal mixin used to validate the Mixin pipeline on Forge 26.3.
 * Real CubicChunks mixins replace the 1.12 ones progressively.
 */
@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer {
}
