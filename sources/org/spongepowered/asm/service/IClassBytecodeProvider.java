package org.spongepowered.asm.service;

import java.io.IOException;
import org.objectweb.asm.tree.ClassNode;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/service/IClassBytecodeProvider.class */
public interface IClassBytecodeProvider {
    ClassNode getClassNode(String str) throws ClassNotFoundException, IOException;

    ClassNode getClassNode(String str, boolean z) throws ClassNotFoundException, IOException;
}
