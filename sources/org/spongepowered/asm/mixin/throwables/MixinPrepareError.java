package org.spongepowered.asm.mixin.throwables;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/throwables/MixinPrepareError.class */
public class MixinPrepareError extends MixinError {
    private static final long serialVersionUID = 1;

    public MixinPrepareError(String message) {
        super(message);
    }

    public MixinPrepareError(Throwable cause) {
        super(cause);
    }

    public MixinPrepareError(String message, Throwable cause) {
        super(message, cause);
    }
}
