package org.spongepowered.asm.mixin.extensibility;

import java.util.Set;
import org.spongepowered.asm.mixin.MixinEnvironment;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/extensibility/IMixinConfig.class */
public interface IMixinConfig {
    public static final int DEFAULT_PRIORITY = 1000;

    MixinEnvironment getEnvironment();

    String getName();

    String getMixinPackage();

    int getPriority();

    IMixinConfigPlugin getPlugin();

    boolean isRequired();

    Set<String> getTargets();
}
