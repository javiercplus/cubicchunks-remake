package org.spongepowered.asm.service;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/service/ServiceInitialisationException.class */
public class ServiceInitialisationException extends RuntimeException {
    private static final long serialVersionUID = 1;

    public ServiceInitialisationException() {
    }

    public ServiceInitialisationException(String message) {
        super(message);
    }

    public ServiceInitialisationException(Throwable cause) {
        super(cause);
    }

    public ServiceInitialisationException(String message, Throwable cause) {
        super(message, cause);
    }
}
