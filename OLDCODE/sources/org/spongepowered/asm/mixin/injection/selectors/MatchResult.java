package org.spongepowered.asm.mixin.injection.selectors;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/selectors/MatchResult.class */
public enum MatchResult {
    NONE,
    WEAK,
    MATCH,
    EXACT_MATCH;

    public boolean isAtLeast(MatchResult other) {
        return other == null || other.ordinal() <= ordinal();
    }

    public boolean isMatch() {
        return ordinal() >= MATCH.ordinal();
    }

    public boolean isExactMatch() {
        return this == EXACT_MATCH;
    }
}
