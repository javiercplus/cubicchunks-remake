package org.spongepowered.asm.mixin;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/Interface.class */
@Target({})
@Retention(RetentionPolicy.CLASS)
public @interface Interface {
    Class<?> iface();

    String prefix();

    boolean unique() default false;

    Remap remap() default Remap.ALL;

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/Interface$Remap.class */
    public enum Remap {
        ALL,
        FORCE(true),
        ONLY_PREFIXED,
        NONE;

        private final boolean forceRemap;

        Remap() {
            this(false);
        }

        Remap(boolean forceRemap) {
            this.forceRemap = forceRemap;
        }

        public boolean forceRemap() {
            return this.forceRemap;
        }
    }
}
