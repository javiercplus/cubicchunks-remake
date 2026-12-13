package org.spongepowered.tools.obfuscation.interfaces;

import java.util.List;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/tools/obfuscation/interfaces/IOptionProvider.class */
public interface IOptionProvider {
    String getOption(String str);

    String getOption(String str, String str2);

    boolean getOption(String str, boolean z);

    List<String> getOptions(String str);
}
