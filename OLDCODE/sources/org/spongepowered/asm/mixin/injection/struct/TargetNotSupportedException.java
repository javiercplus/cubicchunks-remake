package org.spongepowered.asm.mixin.injection.struct;

import org.spongepowered.asm.mixin.injection.selectors.InvalidSelectorException;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/struct/TargetNotSupportedException.class */
public class TargetNotSupportedException extends InvalidSelectorException {
    private static final long serialVersionUID = 1;

    public TargetNotSupportedException(String message) {
        super(message);
    }

    public TargetNotSupportedException(Throwable cause) {
        super(cause);
    }

    public TargetNotSupportedException(String message, Throwable cause) {
        super(message, cause);
    }
}
