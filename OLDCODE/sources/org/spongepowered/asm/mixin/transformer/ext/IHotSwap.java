package org.spongepowered.asm.mixin.transformer.ext;

import org.objectweb.asm.tree.ClassNode;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/transformer/ext/IHotSwap.class */
public interface IHotSwap {
    void registerMixinClass(String str);

    void registerTargetClass(String str, ClassNode classNode);
}
