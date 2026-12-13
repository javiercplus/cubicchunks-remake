package org.spongepowered.asm.mixin.injection.code;

import org.spongepowered.asm.mixin.injection.IInjectionPointContext;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/code/ISliceContext.class */
public interface ISliceContext extends IInjectionPointContext {
    MethodSlice getSlice(String str);
}
