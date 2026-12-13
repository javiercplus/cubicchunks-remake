package org.spongepowered.tools.obfuscation.mapping.fg3;

import java.io.IOException;
import java.io.PrintWriter;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import org.spongepowered.asm.obfuscation.mapping.common.MappingField;
import org.spongepowered.asm.obfuscation.mapping.common.MappingMethod;
import org.spongepowered.tools.obfuscation.ObfuscationType;
import org.spongepowered.tools.obfuscation.mapping.IMappingConsumer;
import org.spongepowered.tools.obfuscation.mapping.mcp.MappingWriterSrg;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/tools/obfuscation/mapping/fg3/MappingWriterTSrg.class */
public class MappingWriterTSrg extends MappingWriterSrg {
    private final MappingProviderTSrg provider;
    private final boolean mergeExisting;

    public MappingWriterTSrg(Messager messager, Filer filer, MappingProviderTSrg provider, boolean mergeExisting) {
        super(messager, filer);
        this.provider = provider;
        this.mergeExisting = mergeExisting;
    }

    @Override // org.spongepowered.tools.obfuscation.mapping.mcp.MappingWriterSrg
    protected PrintWriter openFileWriter(String output, ObfuscationType type) throws IOException {
        return openFileWriter(output, type + " composite mappings");
    }

    @Override // org.spongepowered.tools.obfuscation.mapping.mcp.MappingWriterSrg
    protected void writeHeader(PrintWriter writer) {
        if (this.mergeExisting) {
            for (String line : this.provider.getInputMappings()) {
                writer.println(line);
            }
        }
    }

    @Override // org.spongepowered.tools.obfuscation.mapping.mcp.MappingWriterSrg
    protected String formatFieldMapping(IMappingConsumer.MappingSet.Pair<MappingField> field) {
        return String.format("%s %s %s", ((MappingField) field.from).getOwner(), ((MappingField) field.from).getSimpleName(), ((MappingField) field.to).getSimpleName());
    }

    @Override // org.spongepowered.tools.obfuscation.mapping.mcp.MappingWriterSrg
    protected String formatMethodMapping(IMappingConsumer.MappingSet.Pair<MappingMethod> method) {
        return String.format("%s %s %s %s", ((MappingMethod) method.from).getOwner(), ((MappingMethod) method.from).getSimpleName(), ((MappingMethod) method.from).getDesc(), ((MappingMethod) method.to).getSimpleName());
    }
}
