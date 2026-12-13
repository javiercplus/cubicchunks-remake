package io.github.opencubicchunks.cubicchunks.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

/**
 * Guards cubic-mode checks so CubicChunks Re:Make operates exclusively in {@link Level#OVERWORLD};
 * the Nether, the End, and any other dimensions remain 100% vanilla.
 */
public final class CubicLevels {
    private CubicLevels() {
    }

    public static boolean isCubicLevel(Level level) {
        return level != null && CubicRuntime.isCubicEnabled() && level.dimension() == Level.OVERWORLD;
    }

    public static boolean isCubicLevel(LevelReader reader) {
        return reader instanceof Level level && isCubicLevel(level);
    }

    public static boolean isCubicDimension(ResourceKey<Level> dimension) {
        return CubicRuntime.isCubicEnabled() && dimension == Level.OVERWORLD;
    }
}
