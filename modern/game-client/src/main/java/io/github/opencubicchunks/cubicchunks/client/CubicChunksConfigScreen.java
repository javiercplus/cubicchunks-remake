package io.github.opencubicchunks.cubicchunks.client;

import io.github.opencubicchunks.cubicchunks.config.CubicChunksConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Two-page native config screen (General/Render and Terrain generation). */
public final class CubicChunksConfigScreen extends Screen {
    private final Screen parent;
    private int page;
    private EditBox verticalDistanceField;
    private EditBox structureFrequencyField;
    private EditBox seaLevelField;
    private EditBox terrainScaleField;

    private static boolean pendingOpen;

    private static final java.util.List<Double> ORE_DENSITY_STEPS = java.util.List.of(
            0.0D, 0.25D, 0.5D, 0.75D, 1.0D, 1.25D, 1.5D, 2.0D, 3.0D, 4.0D, 5.0D);

    private static double nearestOreDensityStep(double value) {
        double best = ORE_DENSITY_STEPS.get(0);
        double bestDiff = Double.MAX_VALUE;
        for (double step : ORE_DENSITY_STEPS) {
            double diff = Math.abs(step - value);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = step;
            }
        }
        return best;
    }

    /**
     * Requests the screen. The actual switch happens on the next client tick.
     *
     * <p>Opening directly from a command dispatched by the chat screen is unsafe:
     * the {@code ChatScreen} keeps unwinding after the command returns and its
     * teardown calls {@code setScreen(null)} again, overwriting whatever screen we
     * just installed. Deferring by one tick sidesteps that race.</p>
     */
    public static void open() {
        pendingOpen = true;
    }

    public static void tickPending() {
        if (!pendingOpen) {
            return;
        }
        pendingOpen = false;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            // Still on the title / connecting screens: nothing sensible to configure.
            return;
        }
        // Use Gui.setScreen directly instead of Minecraft.setScreenAndShow: the
        // latter forces a synchronous renderFrame(false) that must not run from
        // inside a tick. Gui.setScreen performs the full screen swap (removed(),
        // added(), init(), mouse grab) and the regular render loop draws it next.
        Screen previous = minecraft.gui.screen();
        minecraft.gui.setScreen(new CubicChunksConfigScreen(previous));
    }

    public CubicChunksConfigScreen(Screen parent) {
        super(Minecraft.getInstance(), Minecraft.getInstance().font, Component.literal("CubicChunks Re:Make"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        org.slf4j.LoggerFactory.getLogger("cubicchunks-client")
                .info("CubicChunks config screen init page={} size={}x{}", this.page, this.width, this.height);
        CubicChunksConfig config = CubicChunksConfig.get();
        int cx = this.width / 2;
        int top = 40;

        if (this.page == 0) {
            int row = top;
            this.addRenderableWidget(CycleButton.onOffBuilder(config.enabled())
                    .create(cx - 100, row, 200, 20, Component.literal("Cubic generation"),
                            (button, value) -> config.setEnabled(value)));
            row += 28;
            this.verticalDistanceField = new EditBox(this.font, cx - 100, row, 200, 20,
                    Component.literal("Vertical render distance (cubes)"));
            this.verticalDistanceField.setMaxLength(3);
            this.verticalDistanceField.setValue(Integer.toString(config.verticalRenderDistance()));
            this.addRenderableWidget(this.verticalDistanceField);
            row += 28;
            this.addRenderableWidget(Button.builder(Component.literal("Next: Underground"),
                    button -> {
                        this.page = 1;
                        this.rebuildWidgets();
                    }).bounds(cx - 100, row, 200, 20).build());
        } else if (this.page == 1) {
            int row = top;
            this.addRenderableWidget(CycleButton.onOffBuilder(config.generateUndergroundStructures())
                    .create(cx - 100, row, 200, 20, Component.literal("Underground structures"),
                            (button, value) -> config.setGenerateUndergroundStructures(value)));
            row += 28;
            this.structureFrequencyField = new EditBox(this.font, cx - 100, row, 200, 20,
                    Component.literal("Structure frequency (0-4)"));
            this.structureFrequencyField.setMaxLength(5);
            this.structureFrequencyField.setValue(Double.toString(config.undergroundStructureFrequency()));
            this.addRenderableWidget(this.structureFrequencyField);
            row += 28;
            this.addRenderableWidget(CycleButton.onOffBuilder(config.generateUndergroundBiomes())
                    .create(cx - 100, row, 200, 20, Component.literal("Underground 3D biomes"),
                            (button, value) -> config.setGenerateUndergroundBiomes(value)));
            row += 28;
            this.addRenderableWidget(CycleButton.<Double>builder(
                            value -> Component.literal(String.format(java.util.Locale.ROOT, "%.2fx", value)),
                            nearestOreDensityStep(config.undergroundOreDensity()))
                    .withValues(ORE_DENSITY_STEPS)
                    .create(cx - 100, row, 200, 20, Component.literal("Underground Ore Density"),
                            (button, value) -> config.setUndergroundOreDensity(value)));
            row += 28;
            this.addRenderableWidget(Button.builder(Component.literal("Back"),
                    button -> {
                        this.page = 0;
                        this.rebuildWidgets();
                    }).bounds(cx - 100, row, 96, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal("Next: Terrain"),
                    button -> {
                        this.page = 2;
                        this.rebuildWidgets();
                    }).bounds(cx + 4, row, 96, 20).build());
        } else {
            int row = top;
            this.seaLevelField = new EditBox(this.font, cx - 100, row, 200, 20, Component.literal("Sea level"));
            this.seaLevelField.setMaxLength(6);
            this.seaLevelField.setValue(Integer.toString(config.seaLevel()));
            this.addRenderableWidget(this.seaLevelField);
            row += 28;
            this.terrainScaleField = new EditBox(this.font, cx - 100, row, 200, 20,
                    Component.literal("Terrain scale"));
            this.terrainScaleField.setMaxLength(6);
            this.terrainScaleField.setValue(Double.toString(config.terrainScale()));
            this.addRenderableWidget(this.terrainScaleField);
            row += 28;
            this.addRenderableWidget(CycleButton.onOffBuilder(config.enable3DVegetation())
                    .create(cx - 100, row, 200, 20, Component.literal("3D vegetation"),
                            (button, value) -> config.setEnable3DVegetation(value)));
            row += 28;
            this.addRenderableWidget(Button.builder(Component.literal("Back: Underground"),
                    button -> {
                        this.page = 1;
                        this.rebuildWidgets();
                    }).bounds(cx - 100, row, 200, 20).build());
        }

        this.addRenderableWidget(Button.builder(Component.literal("Save"), button -> this.saveAndClose())
                .bounds(cx - 100, this.height - 60, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Reset defaults"), button -> {
            CubicChunksConfig.get().resetToDefaults();
            this.rebuildWidgets();
        }).bounds(cx - 100, this.height - 36, 96, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> this.cancel())
                .bounds(cx + 4, this.height - 36, 96, 20).build());
    }

    private void saveAndClose() {
        CubicChunksConfig config = CubicChunksConfig.get();
        if (this.verticalDistanceField != null) {
            config.setVerticalRenderDistance(parseInt(this.verticalDistanceField.getValue(), config.verticalRenderDistance()));
        }
        if (this.structureFrequencyField != null) {
            config.setUndergroundStructureFrequency(parseDouble(this.structureFrequencyField.getValue(),
                    config.undergroundStructureFrequency()));
        }
        if (this.seaLevelField != null) {
            config.setSeaLevel(parseInt(this.seaLevelField.getValue(), config.seaLevel()));
        }
        if (this.terrainScaleField != null) {
            config.setTerrainScale(parseDouble(this.terrainScaleField.getValue(), config.terrainScale()));
        }
        config.apply();
        config.save();
        Minecraft.getInstance().setScreenAndShow(this.parent);
    }

    private void cancel() {
        Minecraft.getInstance().setScreenAndShow(this.parent);
    }

    @Override
    public void onClose() {
        this.cancel();
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double parseDouble(String value, double fallback) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
