package org.spongepowered.asm.launch.platform;

import org.spongepowered.asm.launch.platform.container.IContainerHandle;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/launch/platform/IMixinPlatformAgent.class */
public interface IMixinPlatformAgent {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/launch/platform/IMixinPlatformAgent$AcceptResult.class */
    public enum AcceptResult {
        ACCEPTED,
        REJECTED,
        INVALID
    }

    AcceptResult accept(MixinPlatformManager mixinPlatformManager, IContainerHandle iContainerHandle);

    String getPhaseProvider();

    void prepare();

    void initPrimaryContainer();

    void inject();
}
