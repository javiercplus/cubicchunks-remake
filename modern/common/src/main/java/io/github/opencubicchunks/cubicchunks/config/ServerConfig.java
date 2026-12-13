package io.github.opencubicchunks.cubicchunks.config;

import static io.github.opencubicchunks.cc_core.world.CubicLevelHeightAccessor.WorldStyle;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;

/**
 * Per-world configuration. Dimension identifiers are kept as strings
 * ({@code "minecraft:overworld"}) so this class stays loader- and
 * Minecraft-free. The loader bridge converts {@code ResourceKey<Level>} /
 * {@code Identifier} to {@code location().toString()} before calling
 * {@link #getWorldStyle(String)}.
 */
public class ServerConfig extends BaseConfig {
    private static final String FILE_PATH = "serverconfig/cubicchunks.toml";
    private static final String DEFAULT_END_DIMENSION = "minecraft:the_end";

    private static final String KEY_WORLDSTYLES = "worldStyles";
    private static final String KEY_DEFAULT_WORLD_STYLE = KEY_WORLDSTYLES + ".defaultWorldStyle";
    private static final String KEY_CUBIC_DIMENSIONS = KEY_WORLDSTYLES + ".cubicDimensions";
    private static final String KEY_HYBRID_DIMENSIONS = KEY_WORLDSTYLES + ".hybridDimensions";
    private static final String KEY_CHUNK_DIMENSIONS = KEY_WORLDSTYLES + ".vanillaDimensions";

    private final WorldStyle defaultWorldStyle;
    private final Map<String, WorldStyle> overrides = new HashMap<>();

    private ServerConfig(CommentedConfig config) {
        this.defaultWorldStyle = worldStyleFromString(config.get(KEY_DEFAULT_WORLD_STYLE));

        config.<List<String>>get(KEY_CUBIC_DIMENSIONS).forEach(s -> this.overrides.put(s, WorldStyle.CUBIC));
        config.<List<String>>get(KEY_HYBRID_DIMENSIONS).forEach(s -> this.overrides.put(s, WorldStyle.HYBRID));
        config.<List<String>>get(KEY_CHUNK_DIMENSIONS).forEach(s -> this.overrides.put(s, WorldStyle.CHUNK));
    }

    private static WorldStyle worldStyleFromString(String string) {
        if (string.equals("VANILLA")) {
            return WorldStyle.CHUNK;
        }
        return WorldStyle.valueOf(string);
    }

    public WorldStyle getWorldStyle(String dimensionId) {
        return this.overrides.getOrDefault(dimensionId, this.defaultWorldStyle);
    }

    private static CommentedConfig createDefaultConfig() {
        Config.setInsertionOrderPreserved(true);
        var config = CommentedConfig.inMemory();
        config.set(KEY_DEFAULT_WORLD_STYLE, WorldStyle.CUBIC);
        config.setComment(KEY_DEFAULT_WORLD_STYLE, """
 The default world style used for dimensions that are not explicitly defined in one of the three lists below.
 Possible values:
     "CUBIC" - the dimension uses cubic chunks.
     "HYBRID" - the dimension has cubic chunks enabled, but uses vanilla world generation. This may improve mod compatibility in some cases.
     "VANILLA" - the dimension does NOT use cubic chunks; it behaves the same as in vanilla, with limited height, etc.\
""");
        config.set(KEY_CUBIC_DIMENSIONS, List.of());
        config.set(KEY_HYBRID_DIMENSIONS, List.of());
        config.set(KEY_CHUNK_DIMENSIONS, List.of(DEFAULT_END_DIMENSION));
        config.setComment(KEY_CUBIC_DIMENSIONS, """
 Explicitly sets the world style for each dimension. Overrides the default in defaultWorldStyle.
 Note that this only affects dimensions that have not yet been generated.
 If you want to change the world style of an existing dimension, you will need to delete it manually to make it regenerate.

 By default, the only dimension listed here is the End, which is set to Vanilla so that you don't fall forever if you fall off.\
""");
        return config;
    }

    private static Path getConfigPath(Path worldFolder) {
        return worldFolder.resolve(FILE_PATH);
    }

    private static void createConfig(Path worldFolder) {
        Path configPath = getConfigPath(worldFolder);
        if (Files.exists(configPath)) {
            return;
        }
        try {
            Files.createDirectories(configPath.getParent());
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        write(configPath.toFile(), createDefaultConfig());
    }

    /** Loads the server config for a world folder, or {@code null} if it does not exist. */
    @Nullable
    public static ServerConfig load(Path worldFolder) {
        Path configPath = getConfigPath(worldFolder);
        if (!Files.exists(configPath)) {
            return null;
        }
        var config = createDefaultConfig();
        read(configPath.toFile(), config);
        var serverConfig = new ServerConfig(config);
        write(configPath.toFile(), config);
        return serverConfig;
    }

    /** Creates the per-world config when new worlds are configured to use Cubic Chunks. */
    public static void generateIfNecessary(Path worldFolder, boolean generateNewWorldsAsCubic) {
        if (generateNewWorldsAsCubic) {
            createConfig(worldFolder);
        }
    }
}
