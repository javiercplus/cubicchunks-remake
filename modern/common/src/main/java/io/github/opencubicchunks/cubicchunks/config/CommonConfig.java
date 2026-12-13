package io.github.opencubicchunks.cubicchunks.config;

import java.io.File;
import java.nio.file.Path;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;

import io.github.opencubicchunks.cubicchunks.platform.CubicPlatform;

public class CommonConfig extends BaseConfig {
    private static final String FILE_NAME = "cubicchunks_common.toml";

    private static final String KEY_GENERAL = "general";
    private static final String KEY_VERTICAL_VIEW_DISTANCE = KEY_GENERAL + ".verticalViewDistance";
    private static final String KEY_GENERATE_NEW_WORLDS_AS_CC = KEY_GENERAL + ".generateNewWorldsAsCC";

    private final File file;
    private final CommentedConfig config;

    private CommonConfig(File file, CommentedConfig config) {
        this.file = file;
        this.config = config;
    }

    private static CommentedConfig createDefaultConfig() {
        Config.setInsertionOrderPreserved(true);
        var config = CommentedConfig.inMemory();
        config.set(KEY_VERTICAL_VIEW_DISTANCE, 8);
        config.setComment(KEY_VERTICAL_VIEW_DISTANCE, """
 The vertical view distance for players in Cubic Chunks dimensions (similar to vanilla render distance for the horizontal axes).\
""");
        config.set(KEY_GENERATE_NEW_WORLDS_AS_CC, true);
        config.setComment(KEY_GENERATE_NEW_WORLDS_AS_CC, """
 Whether or not newly-created worlds generate using Cubic Chunks. (On the client, this is toggled by the button in the world creation GUI.)\
""");
        return config;
    }

    public void markDirty() {
        write(this.file, this.config);
    }

    public int getVerticalViewDistance() {
        return this.config.getInt(KEY_VERTICAL_VIEW_DISTANCE);
    }

    public boolean shouldGenerateNewWorldsAsCC() {
        return this.config.get(KEY_GENERATE_NEW_WORLDS_AS_CC);
    }

    public void setVerticalViewDistance(int verticalViewDistance) {
        this.config.set(KEY_VERTICAL_VIEW_DISTANCE, verticalViewDistance);
    }

    public void setGenerateNewWorldsAsCC(boolean generateNewWorldsAsCC) {
        this.config.set(KEY_GENERATE_NEW_WORLDS_AS_CC, generateNewWorldsAsCC);
    }

    /** Uses the platform config directory ({@code FMLPaths.CONFIGDIR} / Fabric config dir). */
    public static CommonConfig getConfig() {
        return getConfig(CubicPlatform.configDir());
    }

    /** Explicit path overload, used by tests and by the loader bridge. */
    public static CommonConfig getConfig(Path configDir) {
        File file = configDir.resolve(FILE_NAME).toFile();
        var config = createDefaultConfig();
        if (file.exists()) {
            read(file, config);
        }
        var commonConfig = new CommonConfig(file, config);
        write(file, config);
        return commonConfig;
    }
}
