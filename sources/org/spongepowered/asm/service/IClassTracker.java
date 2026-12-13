package org.spongepowered.asm.service;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/service/IClassTracker.class */
public interface IClassTracker {
    void registerInvalidClass(String str);

    boolean isClassLoaded(String str);

    String getClassRestrictions(String str);
}
