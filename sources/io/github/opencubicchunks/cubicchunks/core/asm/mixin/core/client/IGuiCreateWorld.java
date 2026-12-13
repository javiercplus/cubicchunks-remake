package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import net.minecraft.client.gui.GuiCreateWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/IGuiCreateWorld.class */
@Mixin({GuiCreateWorld.class})
public interface IGuiCreateWorld {
    @Accessor
    int getSelectedIndex();
}
