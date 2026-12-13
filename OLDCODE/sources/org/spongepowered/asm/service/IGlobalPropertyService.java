package org.spongepowered.asm.service;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/service/IGlobalPropertyService.class */
public interface IGlobalPropertyService {
    IPropertyKey resolveKey(String str);

    <T> T getProperty(IPropertyKey iPropertyKey);

    void setProperty(IPropertyKey iPropertyKey, Object obj);

    <T> T getProperty(IPropertyKey iPropertyKey, T t);

    String getPropertyString(IPropertyKey iPropertyKey, String str);
}
