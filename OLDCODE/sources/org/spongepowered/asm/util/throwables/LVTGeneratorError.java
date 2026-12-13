package org.spongepowered.asm.util.throwables;

import org.spongepowered.asm.mixin.throwables.MixinError;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/util/throwables/LVTGeneratorError.class */
public class LVTGeneratorError extends MixinError {
    private static final long serialVersionUID = 1;

    public LVTGeneratorError(String message) {
        super(message);
    }

    public LVTGeneratorError(String message, Throwable cause) {
        super(message, cause);
    }
}
