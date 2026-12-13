package io.github.opencubicchunks.cubicchunks.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import io.github.opencubicchunks.cc_core.world.CubicLevelHeightAccessor.WorldStyle;
import io.github.opencubicchunks.cubicchunks.platform.CubicPlatform;
import io.github.opencubicchunks.cubicchunks.platform.ICubicPlatform;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void commonConfigRoundTrip() {
        CommonConfig config = CommonConfig.getConfig(this.tempDir);
        assertEquals(8, config.getVerticalViewDistance());
        assertTrue(config.shouldGenerateNewWorldsAsCC());

        config.setVerticalViewDistance(12);
        config.setGenerateNewWorldsAsCC(false);
        config.markDirty();

        CommonConfig reloaded = CommonConfig.getConfig(this.tempDir);
        assertEquals(12, reloaded.getVerticalViewDistance());
        assertFalse(reloaded.shouldGenerateNewWorldsAsCC());
    }

    @Test
    void serverConfigDefaultsAndOverrides() {
        ServerConfig.generateIfNecessary(this.tempDir, true);
        ServerConfig config = ServerConfig.load(this.tempDir);
        assertNotNull(config);
        assertEquals(WorldStyle.CUBIC, config.getWorldStyle("minecraft:overworld"));
        assertEquals(WorldStyle.CHUNK, config.getWorldStyle("minecraft:the_end"));
    }

    @Test
    void platformConfigDir() {
        CubicPlatform.set(new ICubicPlatform() {
            @Override public Path getConfigDir() {
                return ConfigTest.this.tempDir;
            }

            @Override public boolean isProduction() {
                return false;
            }

            @Override public String getLoaderName() {
                return "test";
            }

            @Override public void onCommonSetup(Runnable action) {
                action.run();
            }

            @Override public void onServerStarted(Runnable action) {
            }

            @Override public void onServerStopping(Runnable action) {
            }
        });

        assertEquals(this.tempDir, CubicPlatform.configDir());
        assertEquals("test", CubicPlatform.loaderName());
    }
}
