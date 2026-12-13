package org.spongepowered.tools.obfuscation.mapping.mcp;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Iterator;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import org.spongepowered.asm.obfuscation.mapping.common.MappingField;
import org.spongepowered.asm.obfuscation.mapping.common.MappingMethod;
import org.spongepowered.tools.obfuscation.ObfuscationType;
import org.spongepowered.tools.obfuscation.mapping.IMappingConsumer;
import org.spongepowered.tools.obfuscation.mapping.common.MappingWriter;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/tools/obfuscation/mapping/mcp/MappingWriterSrg.class */
public class MappingWriterSrg extends MappingWriter {
    public MappingWriterSrg(Messager messager, Filer filer) {
        super(messager, filer);
    }

    @Override // org.spongepowered.tools.obfuscation.mapping.IMappingWriter
    public void write(String output, ObfuscationType type, IMappingConsumer.MappingSet<MappingField> fields, IMappingConsumer.MappingSet<MappingMethod> methods) {
        if (output == null) {
            return;
        }
        PrintWriter writer = null;
        try {
            try {
                writer = openFileWriter(output, type);
                writeHeader(writer);
                writeFieldMappings(writer, fields);
                writeMethodMappings(writer, methods);
                if (writer != null) {
                    try {
                        writer.close();
                    } catch (Exception e) {
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                if (writer != null) {
                    try {
                        writer.close();
                    } catch (Exception e2) {
                    }
                }
            }
        } catch (Throwable th) {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception e3) {
                }
            }
            throw th;
        }
    }

    protected PrintWriter openFileWriter(String output, ObfuscationType type) throws IOException {
        return openFileWriter(output, type + " output SRGs");
    }

    protected void writeHeader(PrintWriter writer) {
    }

    protected void writeFieldMappings(PrintWriter writer, IMappingConsumer.MappingSet<MappingField> fields) {
        Iterator it = fields.iterator();
        while (it.hasNext()) {
            IMappingConsumer.MappingSet.Pair<MappingField> field = (IMappingConsumer.MappingSet.Pair) it.next();
            writer.println(formatFieldMapping(field));
        }
    }

    protected void writeMethodMappings(PrintWriter writer, IMappingConsumer.MappingSet<MappingMethod> methods) {
        Iterator it = methods.iterator();
        while (it.hasNext()) {
            IMappingConsumer.MappingSet.Pair<MappingMethod> method = (IMappingConsumer.MappingSet.Pair) it.next();
            writer.println(formatMethodMapping(method));
        }
    }

    protected String formatFieldMapping(IMappingConsumer.MappingSet.Pair<MappingField> mapping) {
        return String.format("FD: %s/%s %s/%s", ((MappingField) mapping.from).getOwner(), ((MappingField) mapping.from).getName(), ((MappingField) mapping.to).getOwner(), ((MappingField) mapping.to).getName());
    }

    protected String formatMethodMapping(IMappingConsumer.MappingSet.Pair<MappingMethod> mapping) {
        return String.format("MD: %s %s %s %s", ((MappingMethod) mapping.from).getName(), ((MappingMethod) mapping.from).getDesc(), ((MappingMethod) mapping.to).getName(), ((MappingMethod) mapping.to).getDesc());
    }
}
