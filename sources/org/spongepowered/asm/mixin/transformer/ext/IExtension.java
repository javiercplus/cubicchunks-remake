package org.spongepowered.asm.mixin.transformer.ext;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/transformer/ext/IExtension.class */
public interface IExtension {
    boolean checkActive(MixinEnvironment mixinEnvironment);

    void preApply(ITargetClassContext iTargetClassContext);

    void postApply(ITargetClassContext iTargetClassContext);

    void export(MixinEnvironment mixinEnvironment, String str, boolean z, ClassNode classNode);
}
