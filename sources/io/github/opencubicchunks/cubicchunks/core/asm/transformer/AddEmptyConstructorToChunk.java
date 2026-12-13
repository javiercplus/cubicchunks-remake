package io.github.opencubicchunks.cubicchunks.core.asm.transformer;

import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.util.Constants;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/transformer/AddEmptyConstructorToChunk.class */
public class AddEmptyConstructorToChunk implements IClassTransformer {
    public static Logger LOGGER = LogManager.getLogger("AddEmptyConstructorToChunk");

    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        try {
            if (!"net.minecraft.world.chunk.Chunk".equals(transformedName)) {
                return basicClass;
            }
            ClassReader cr = new ClassReader(basicClass);
            ClassNode node = new ClassNode();
            cr.accept(node, 0);
            MethodNode constructor = new MethodNode(327680, 1, Constants.CTOR, "(Lio/github/opencubicchunks/cubicchunks/core/CubicChunks;)V", (String) null, (String[]) null);
            constructor.maxLocals = 0;
            constructor.maxStack = 1;
            constructor.instructions.add(new IntInsnNode(25, 0));
            constructor.instructions.add(new MethodInsnNode(183, Constants.OBJECT, Constants.CTOR, "()V", false));
            constructor.instructions.add(new InsnNode(177));
            node.methods.add(constructor);
            ClassWriter cw = new ClassWriter(0);
            node.accept(cw);
            return cw.toByteArray();
        } catch (Throwable t) {
            LOGGER.catching(t);
            throw t;
        }
    }
}
