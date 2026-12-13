package org.spongepowered.tools.obfuscation;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/tools/obfuscation/SuppressedBy.class */
public enum SuppressedBy {
    CONSTRAINTS("constraints"),
    VISIBILITY("visibility"),
    TARGET("target"),
    MAPPING("mapping"),
    OVERWRITE("overwrite"),
    DEFAULT_PACKAGE("default-package"),
    PUBLIC_TARGET("public-target"),
    RAW_TYPES("rawtypes");

    private final String token;

    SuppressedBy(String token) {
        this.token = token;
    }

    public String getToken() {
        return this.token;
    }
}
