package io.github.opencubicchunks.cubicchunks.command;

import com.mojang.brigadier.CommandDispatcher;

import io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.platform.CubicPlatform;
import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubeMap;
import io.github.opencubicchunks.cubicchunks.world.level.cube.CubicChunkMapHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;

/** Shared {@code /cubicchunks} command tree. */
public final class CubicCommand {
    private CubicCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cubicchunks")
                .then(Commands.literal("status").executes(context -> status(context.getSource())))
                .then(Commands.literal("reload").executes(context -> reload(context.getSource())))
                .then(Commands.literal("config").executes(context -> config(context.getSource()))));
    }

    private static int status(CommandSourceStack source) {
        CubicChunksConfig config = CubicChunksConfig.get();
        int cubes = loadedCubes(source);
        source.sendSuccess(() -> Component.literal("CubicChunks Re:Make: enabled=" + CubicRuntime.isCubicEnabled()
                + " source=" + config.source()
                + " verticalRenderDistance=" + config.verticalRenderDistance()
                + " loadedCubes=" + cubes
                + " compiledClientSections=see client log"), false);
        return 1;
    }

    private static int reload(CommandSourceStack source) {
        CubicChunksConfig config = CubicChunksConfig.load(CubicPlatform.configDir());
        config.apply();
        source.sendSuccess(() -> Component.literal("CubicChunks Re:Make config reloaded: enabled="
                + config.effectiveEnabled() + " source=" + config.source()), false);
        return 1;
    }

    private static int config(CommandSourceStack source) {
        CubicChunksConfig config = CubicChunksConfig.get();
        source.sendSuccess(() -> Component.literal("CubicChunks Re:Make config: " + config.file()
                + " (edit in-game via the Forge Mods config button)"), false);
        return 1;
    }

    private static int loadedCubes(CommandSourceStack source) {
        try {
            ServerLevel level = source.getLevel();
            CubeMap map = ((CubicChunkMapHolder) ((ServerChunkCache) level.getChunkSource()).chunkMap)
                    .cubicchunks$getCubeMap();
            return map == null ? 0 : map.loadedCubeCount();
        } catch (RuntimeException e) {
            return 0;
        }
    }
}
