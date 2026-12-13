package org.spongepowered.asm.mixin.throwables;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/throwables/CompanionPluginError.class */
public class CompanionPluginError extends LinkageError {
    private static final long serialVersionUID = 1;

    public CompanionPluginError() {
    }

    public CompanionPluginError(String message) {
        super(message);
    }

    public CompanionPluginError(String message, Throwable cause) {
        super(message, cause);
    }
}
