package org.spongepowered.asm.mixin.injection.selectors;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/injection/selectors/ITargetSelectorByName.class */
public interface ITargetSelectorByName extends ITargetSelector {
    String getOwner();

    String getName();

    String getDesc();

    boolean isFullyQualified();

    boolean isField();

    boolean isConstructor();

    boolean isClassInitialiser();

    boolean isInitialiser();

    String toDescriptor();

    MatchResult matches(String str, String str2, String str3);
}
