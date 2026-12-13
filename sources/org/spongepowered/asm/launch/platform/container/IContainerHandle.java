package org.spongepowered.asm.launch.platform.container;

import java.util.Collection;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/launch/platform/container/IContainerHandle.class */
public interface IContainerHandle {
    String getAttribute(String str);

    Collection<IContainerHandle> getNestedContainers();
}
