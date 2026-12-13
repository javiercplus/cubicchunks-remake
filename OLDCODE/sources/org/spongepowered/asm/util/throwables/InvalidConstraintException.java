package org.spongepowered.asm.util.throwables;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/util/throwables/InvalidConstraintException.class */
public class InvalidConstraintException extends IllegalArgumentException {
    private static final long serialVersionUID = 1;

    public InvalidConstraintException() {
    }

    public InvalidConstraintException(String s) {
        super(s);
    }

    public InvalidConstraintException(Throwable cause) {
        super(cause);
    }

    public InvalidConstraintException(String message, Throwable cause) {
        super(message, cause);
    }
}
