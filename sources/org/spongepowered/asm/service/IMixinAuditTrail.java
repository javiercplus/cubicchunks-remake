package org.spongepowered.asm.service;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/service/IMixinAuditTrail.class */
public interface IMixinAuditTrail {
    void onApply(String str, String str2);

    void onPostProcess(String str);

    void onGenerate(String str, String str2);
}
