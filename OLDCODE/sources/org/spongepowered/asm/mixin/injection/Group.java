package org.spongepowered.asm.mixin.injection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/Group.class */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.CLASS)
public @interface Group {
    String name() default "";

    int min() default -1;

    int max() default -1;
}
