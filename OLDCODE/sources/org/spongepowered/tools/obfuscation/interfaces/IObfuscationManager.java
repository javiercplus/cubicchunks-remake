package org.spongepowered.tools.obfuscation.interfaces;

import java.util.List;
import org.spongepowered.tools.obfuscation.ObfuscationEnvironment;
import org.spongepowered.tools.obfuscation.mapping.IMappingConsumer;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/tools/obfuscation/interfaces/IObfuscationManager.class */
public interface IObfuscationManager {
    void init();

    IObfuscationDataProvider getDataProvider();

    IReferenceManager getReferenceManager();

    IMappingConsumer createMappingConsumer();

    List<ObfuscationEnvironment> getEnvironments();

    void writeMappings();

    void writeReferences();
}
