package com.terraformersmc.modmenu.api;

import net.minecraft.client.gui.screens.Screen;

/** Minimal compile-only stub of ModMenu's API (excluded from the built jar). */
public interface ConfigScreenFactory<S extends Screen> {
    S create(Screen parent);
}
