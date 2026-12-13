package io.github.opencubicchunks.cubicchunks.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CubicChunksConfigTest {
    @AfterEach
    void clearOverride() {
        System.clearProperty("cubicchunks.cubic");
    }

    @Test
    void createsFileWithDefaultsEnabled(@TempDir Path dir) {
        CubicChunksConfig config = CubicChunksConfig.load(dir);
        assertTrue(config.enabled());
        assertTrue(config.file().toFile().exists());
        assertEquals(8, config.verticalRenderDistance());
        assertTrue(config.enable3DVegetation());
        assertEquals(63, config.seaLevel());
        assertEquals(1.0D, config.terrainScale());
    }

    @Test
    void savesAndReloadsValues(@TempDir Path dir) {
        CubicChunksConfig config = CubicChunksConfig.load(dir);
        config.setEnabled(false);
        config.setVerticalRenderDistance(16);
        config.setEnable3DVegetation(false);
        config.setSeaLevel(80);
        config.setTerrainScale(2.5D);
        config.save();

        CubicChunksConfig reloaded = CubicChunksConfig.load(dir);
        assertEquals(false, reloaded.enabled());
        assertEquals(16, reloaded.verticalRenderDistance());
        assertEquals(false, reloaded.enable3DVegetation());
        assertEquals(80, reloaded.seaLevel());
        assertEquals(2.5D, reloaded.terrainScale());
    }

    @Test
    void envOrPropertyOverrideWinsOverFile(@TempDir Path dir) {
        CubicChunksConfig config = CubicChunksConfig.load(dir);
        config.setEnabled(false);
        config.save();
        System.setProperty("cubicchunks.cubic", "true");
        CubicChunksConfig overridden = CubicChunksConfig.load(dir);
        assertTrue(overridden.effectiveEnabled());
        assertEquals("env:CUBICCHUNKS_CUBIC", overridden.source());
    }
}
