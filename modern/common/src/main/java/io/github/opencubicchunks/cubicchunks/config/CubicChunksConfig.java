package io.github.opencubicchunks.cubicchunks.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.opencubicchunks.cubicchunks.util.CubicRuntime;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Central, loader-neutral configuration backed by {@code config/cubicchunks.json}.
 * Values are hot-applied: the cubic runtime switch and world generation read the
 * live instance.
 */
public final class CubicChunksConfig {
    public static final String FILE_NAME = "cubicchunks.json";
    private static final Logger LOGGER = LogManager.getLogger("cubicchunks");

    private static volatile CubicChunksConfig instance;

    private boolean enabled = true;
    private int verticalRenderDistance = 8;
    private boolean enable3DVegetation = true;
    private boolean generateUndergroundStructures = true;
    private boolean generateUndergroundBiomes = true;
    private double undergroundStructureFrequency = 1.0D;
    private double undergroundOreDensity = 1.0D;
    private int seaLevel = 63;
    private double terrainScale = 1.0D;
    private Path file;
    private String loadedSource = "default";

    private CubicChunksConfig() {
    }

    public static CubicChunksConfig load(Path configDir) {
        CubicChunksConfig config = new CubicChunksConfig();
        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            LOGGER.error("Could not create config directory {}", configDir, e);
        }
        config.file = configDir.resolve(FILE_NAME);
        config.read();
        String override = override();
        if (override != null) {
            config.enabled = Boolean.parseBoolean(override);
            config.loadedSource = "env:CUBICCHUNKS_CUBIC";
        } else {
            config.loadedSource = "config/" + FILE_NAME;
        }
        instance = config;
        config.apply();
        return config;
    }

    /** For tests without touching a real config directory. */
    public static CubicChunksConfig defaults() {
        CubicChunksConfig config = new CubicChunksConfig();
        config.loadedSource = "default";
        return config;
    }

    public static CubicChunksConfig get() {
        CubicChunksConfig config = instance;
        return config != null ? config : defaults();
    }

    public static boolean isLoaded() {
        return instance != null;
    }

    private static String override() {
        String value = System.getProperty("cubicchunks.cubic");
        if (value == null) {
            value = System.getenv("CUBICCHUNKS_CUBIC");
        }
        return value == null ? null : value.trim();
    }

    private void read() {
        if (this.file == null || !Files.exists(this.file)) {
            this.save();
            return;
        }
        try {
            String json = Files.readString(this.file, StandardCharsets.UTF_8);
            this.enabled = bool(json, "enabled", this.enabled);
            this.verticalRenderDistance = integer(json, "verticalRenderDistance", this.verticalRenderDistance);
            this.enable3DVegetation = bool(json, "enable3DVegetation", this.enable3DVegetation);
            this.generateUndergroundStructures = bool(json, "generateUndergroundStructures", this.generateUndergroundStructures);
            this.generateUndergroundBiomes = bool(json, "generateUndergroundBiomes", this.generateUndergroundBiomes);
            this.undergroundStructureFrequency = decimal(json, "undergroundStructureFrequency", this.undergroundStructureFrequency);
            this.undergroundOreDensity = decimal(json, "undergroundOreDensity", this.undergroundOreDensity);
            this.seaLevel = integer(json, "seaLevel", this.seaLevel);
            this.terrainScale = decimal(json, "terrainScale", this.terrainScale);
        } catch (IOException e) {
            LOGGER.error("Could not read {}; using defaults", this.file, e);
        }
    }

    public synchronized void save() {
        if (this.file == null) {
            return;
        }
        String json = "{\n"
                + "  \"enabled\": " + this.enabled + ",\n"
                + "  \"verticalRenderDistance\": " + this.verticalRenderDistance + ",\n"
                + "  \"enable3DVegetation\": " + this.enable3DVegetation + ",\n"
                + "  \"generateUndergroundStructures\": " + this.generateUndergroundStructures + ",\n"
                + "  \"generateUndergroundBiomes\": " + this.generateUndergroundBiomes + ",\n"
                + "  \"undergroundStructureFrequency\": " + this.undergroundStructureFrequency + ",\n"
                + "  \"undergroundOreDensity\": " + this.undergroundOreDensity + ",\n"
                + "  \"seaLevel\": " + this.seaLevel + ",\n"
                + "  \"terrainScale\": " + this.terrainScale + "\n"
                + "}\n";
        try {
            Files.createDirectories(this.file.getParent());
            Files.writeString(this.file, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Could not save {}", this.file, e);
        }
    }

    public void resetToDefaults() {
        this.enabled = true;
        this.verticalRenderDistance = 8;
        this.enable3DVegetation = true;
        this.generateUndergroundStructures = true;
        this.generateUndergroundBiomes = true;
        this.undergroundStructureFrequency = 1.0D;
        this.undergroundOreDensity = 1.0D;
        this.seaLevel = 63;
        this.terrainScale = 1.0D;
        this.apply();
    }

    /** Hot-applies the cubic runtime switch. Explicit env/property still wins. */
    public void apply() {
        String override = override();
        CubicRuntime.setCubicEnabled(override != null ? Boolean.parseBoolean(override) : this.enabled);
    }

    public boolean effectiveEnabled() {
        String override = override();
        return override != null ? Boolean.parseBoolean(override) : this.enabled;
    }

    public String source() {
        return this.loadedSource;
    }

    public Path file() {
        return this.file;
    }

    public boolean enabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        this.apply();
    }

    public int verticalRenderDistance() {
        return this.verticalRenderDistance;
    }

    public void setVerticalRenderDistance(int distance) {
        this.verticalRenderDistance = Math.max(1, Math.min(32, distance));
    }

    public boolean enable3DVegetation() {
        return this.enable3DVegetation;
    }

    public void setEnable3DVegetation(boolean enabled) {
        this.enable3DVegetation = enabled;
    }

    public boolean generateUndergroundStructures() {
        return this.generateUndergroundStructures;
    }

    public void setGenerateUndergroundStructures(boolean enabled) {
        this.generateUndergroundStructures = enabled;
    }

    public boolean generateUndergroundBiomes() {
        return this.generateUndergroundBiomes;
    }

    public void setGenerateUndergroundBiomes(boolean enabled) {
        this.generateUndergroundBiomes = enabled;
    }

    public double undergroundStructureFrequency() {
        return this.undergroundStructureFrequency;
    }

    public void setUndergroundStructureFrequency(double frequency) {
        this.undergroundStructureFrequency = Math.max(0.0D, Math.min(4.0D, frequency));
    }

    public double undergroundOreDensity() {
        return this.undergroundOreDensity;
    }

    public void setUndergroundOreDensity(double density) {
        this.undergroundOreDensity = Math.max(0.0D, Math.min(5.0D, density));
    }

    public int seaLevel() {
        return this.seaLevel;
    }

    public void setSeaLevel(int seaLevel) {
        this.seaLevel = Math.max(-1024, Math.min(1024, seaLevel));
    }

    public double terrainScale() {
        return this.terrainScale;
    }

    public void setTerrainScale(double terrainScale) {
        this.terrainScale = Math.max(0.1D, Math.min(8.0D, terrainScale));
    }

    private static boolean bool(String json, String key, boolean fallback) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(true|false)").matcher(json);
        return m.find() ? Boolean.parseBoolean(m.group(1)) : fallback;
    }

    private static int integer(String json, String key, int fallback) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : fallback;
    }

    private static double decimal(String json, String key, double fallback) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)").matcher(json);
        return m.find() ? Double.parseDouble(m.group(1)) : fallback;
    }
}
