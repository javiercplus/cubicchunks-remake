package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import java.util.List;
import net.minecraft.client.gui.GuiOptionsRowList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/IGuiOptionsRowList.class */
@Mixin({GuiOptionsRowList.class})
public interface IGuiOptionsRowList {
    @Accessor
    List<GuiOptionsRowList.Row> getOptions();
}
