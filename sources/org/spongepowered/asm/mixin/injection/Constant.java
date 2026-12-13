package org.spongepowered.asm.mixin.injection;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/Constant.class */
@Target({})
@Retention(RetentionPolicy.RUNTIME)
public @interface Constant {
    boolean nullValue() default false;

    int intValue() default 0;

    float floatValue() default 0.0f;

    long longValue() default 0;

    double doubleValue() default 0.0d;

    String stringValue() default "";

    Class<?> classValue() default Object.class;

    int ordinal() default -1;

    String slice() default "";

    Condition[] expandZeroConditions() default {};

    boolean log() default false;

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/Constant$Condition.class */
    public enum Condition {
        LESS_THAN_ZERO(155, 156),
        LESS_THAN_OR_EQUAL_TO_ZERO(158, 157),
        GREATER_THAN_OR_EQUAL_TO_ZERO(LESS_THAN_ZERO),
        GREATER_THAN_ZERO(LESS_THAN_OR_EQUAL_TO_ZERO);

        private final int[] opcodes;
        private final Condition equivalence;

        Condition(int... opcodes) {
            this(null, opcodes);
        }

        Condition(Condition equivalence) {
            this(equivalence, equivalence.opcodes);
        }

        Condition(Condition equivalence, int... opcodes) {
            this.equivalence = equivalence != null ? equivalence : this;
            this.opcodes = opcodes;
        }

        public Condition getEquivalentCondition() {
            return this.equivalence;
        }

        public int[] getOpcodes() {
            return this.opcodes;
        }
    }
}
