package org.spongepowered.asm.launch;

import org.spongepowered.asm.mixin.throwables.MixinError;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/launch/MixinInitialisationError.class */
public class MixinInitialisationError extends MixinError {
    private static final long serialVersionUID = 1;

    public MixinInitialisationError() {
    }

    public MixinInitialisationError(String message) {
        super(message);
    }

    public MixinInitialisationError(Throwable cause) {
        super(cause);
    }

    public MixinInitialisationError(String message, Throwable cause) {
        super(message, cause);
    }
}
