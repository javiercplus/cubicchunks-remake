package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.client.CubicChunksConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a "CubicChunks..." button to the vanilla Options screen so the config can be
 * opened without ModMenu (Fabric) or the Forge mods list.
 *
 * <p>The button is appended as an extra (6th) row of the option {@link GridLayout} so
 * that the surrounding {@link HeaderAndFooterLayout} reflows and it never collides with
 * the footer "Done" button. After the grid is arranged, the widget width is stretched so
 * it spans both columns exactly. On resize the width is reset before re-arranging so the
 * grid's column math stays intact. The mixin extends {@link Screen} only to reach the
 * protected {@code addRenderableWidget} helper; Mixin merges the members straight into
 * {@link OptionsScreen}.</p>
 */
@Mixin(OptionsScreen.class)
public abstract class MixinOptionsScreen extends Screen {
    @Unique
    private static final int CC_DEFAULT_WIDTH = 150;

    @Shadow
    @Final
    private HeaderAndFooterLayout layout;

    @Unique
    private GridLayout cc$grid;

    @Unique
    private Button cc$configButton;

    protected MixinOptionsScreen() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void cc$addConfigButton(CallbackInfo ci) {
        GridLayout[] found = new GridLayout[1];
        this.layout.visitChildren(element -> {
            if (element instanceof GridLayout g) {
                found[0] = g;
            }
        });
        this.cc$grid = found[0];

        this.cc$configButton = Button.builder(Component.literal("CubicChunks Re:Make..."),
                        b -> Minecraft.getInstance().setScreenAndShow(new CubicChunksConfigScreen(this)))
                .build();

        if (this.cc$grid != null) {
            // Vanilla fills rows 0..4 (2 columns); claim row 5 spanning both columns.
            this.cc$grid.addChild(this.cc$configButton, 5, 0, 2, 1);
        }
        this.addRenderableWidget(this.cc$configButton);
        this.cc$placeConfigButton();
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void cc$repositionConfigButton(CallbackInfo ci) {
        this.cc$placeConfigButton();
    }

    @Unique
    private void cc$placeConfigButton() {
        if (this.cc$configButton == null) {
            return;
        }
        if (this.cc$grid == null) {
            this.cc$configButton.setWidth(200);
            this.cc$configButton.setX((this.width - 200) / 2);
            this.cc$configButton.setY(this.height - 33 - 24);
            return;
        }

        // Reset to the default width before arranging so our stretched width from a
        // previous pass does not skew the grid's column layout.
        this.cc$configButton.setWidth(CC_DEFAULT_WIDTH);
        this.layout.arrangeElements();

        java.util.List<AbstractWidget> widgets = new java.util.ArrayList<>();
        this.cc$grid.visitChildren(element -> {
            if (element instanceof AbstractWidget w && w != this.cc$configButton) {
                widgets.add(w);
            }
        });
        int minX = Integer.MAX_VALUE;
        int maxRight = Integer.MIN_VALUE;
        for (AbstractWidget w : widgets) {
            minX = Math.min(minX, w.getX());
            maxRight = Math.max(maxRight, w.getX() + w.getWidth());
        }
        if (maxRight > minX) {
            this.cc$configButton.setX(minX);
            this.cc$configButton.setWidth(maxRight - minX);
        }
    }
}
