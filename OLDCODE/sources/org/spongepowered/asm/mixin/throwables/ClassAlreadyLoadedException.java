package org.spongepowered.asm.mixin.throwables;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/throwables/ClassAlreadyLoadedException.class */
public class ClassAlreadyLoadedException extends MixinException {
    private static final long serialVersionUID = 1;

    public ClassAlreadyLoadedException(String message) {
        super(message);
    }

    public ClassAlreadyLoadedException(Throwable cause) {
        super(cause);
    }

    public ClassAlreadyLoadedException(String message, Throwable cause) {
        super(message, cause);
    }
}
