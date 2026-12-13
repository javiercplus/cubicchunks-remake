package com.terraformersmc.modmenu.api;

/** Minimal compile-only stub of ModMenu's API (excluded from the built jar). */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> null;
    }
}
