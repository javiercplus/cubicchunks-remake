package org.spongepowered.asm.mixin.injection.throwables;

import org.spongepowered.asm.mixin.injection.struct.InjectionInfo;
import org.spongepowered.asm.mixin.refmap.IMixinContext;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/throwables/InvalidInjectionPointException.class */
public class InvalidInjectionPointException extends InvalidInjectionException {
    private static final long serialVersionUID = 2;

    public InvalidInjectionPointException(IMixinContext context, String format, Object... args) {
        super(context, String.format(format, args));
    }

    public InvalidInjectionPointException(InjectionInfo info, String format, Object... args) {
        super(info, String.format(format, args));
    }

    public InvalidInjectionPointException(IMixinContext context, Throwable cause, String format, Object... args) {
        super(context, String.format(format, args), cause);
    }

    public InvalidInjectionPointException(InjectionInfo info, Throwable cause, String format, Object... args) {
        super(info, String.format(format, args), cause);
    }
}
