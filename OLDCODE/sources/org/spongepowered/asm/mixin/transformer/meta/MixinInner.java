package org.spongepowered.asm.mixin.transformer.meta;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/transformer/meta/MixinInner.class */
@Target({})
@Retention(RetentionPolicy.CLASS)
public @interface MixinInner {
    String mixin();

    String name();
}
