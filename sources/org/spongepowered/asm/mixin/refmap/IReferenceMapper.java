package org.spongepowered.asm.mixin.refmap;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/refmap/IReferenceMapper.class */
public interface IReferenceMapper {
    boolean isDefault();

    String getResourceName();

    String getStatus();

    String getContext();

    void setContext(String str);

    String remap(String str, String str2);

    String remapWithContext(String str, String str2, String str3);
}
