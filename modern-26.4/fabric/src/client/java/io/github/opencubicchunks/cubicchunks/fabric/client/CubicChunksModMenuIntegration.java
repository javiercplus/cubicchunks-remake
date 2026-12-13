package io.github.opencubicchunks.cubicchunks.fabric.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import io.github.opencubicchunks.cubicchunks.client.CubicChunksConfigScreen;

public final class CubicChunksModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new CubicChunksConfigScreen(parent);
    }
}
