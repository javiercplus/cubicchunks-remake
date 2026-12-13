package io.github.opencubicchunks.cubicchunks.mixin.core.common.client;

import io.github.opencubicchunks.cubicchunks.client.CubicChunksConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a "CubicChunks..." button to the vanilla Options screen so the config can be
 * opened without ModMenu (Fabric) or the Forge mods list.
 *
 * <p>The mixin extends {@link Screen} only to gain access to the protected
 * {@link Screen#addRenderableWidget} helper; the constructor body is never used
 * because Mixin merges the methods straight into {@link OptionsScreen}.</p>
 */
@Mixin(OptionsScreen.class)
public abstract class MixinOptionsScreen extends Screen {
    @Unique
    private Button cc$configButton;

    protected MixinOptionsScreen() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void cc$addConfigButton(CallbackInfo ci) {
        Button button = Button.builder(Component.literal("CubicChunks..."),
                        b -> Minecraft.getInstance().setScreenAndShow(new CubicChunksConfigScreen(this)))
                .bounds(8, this.height - 28, 130, 20)
                .build();
        this.cc$configButton = button;
        this.addRenderableWidget(button);
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void cc$repositionConfigButton(CallbackInfo ci) {
        if (this.cc$configButton != null) {
            this.cc$configButton.setX(8);
            this.cc$configButton.setY(this.height - 28);
        }
    }
}
