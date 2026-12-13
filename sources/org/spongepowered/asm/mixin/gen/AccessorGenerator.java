package org.spongepowered.asm.mixin.gen;

import cubicchunks.regionlib.impl.EntryLocation3D;
import java.util.ArrayList;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.injection.throwables.InvalidInjectionException;
import org.spongepowered.asm.mixin.refmap.IMixinContext;
import org.spongepowered.asm.util.asm.ASM;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/gen/AccessorGenerator.class */
public abstract class AccessorGenerator {
    protected final AccessorInfo info;
    protected final boolean targetIsStatic;

    public abstract MethodNode generate();

    public AccessorGenerator(AccessorInfo info, boolean isStatic) {
        this.info = info;
        this.targetIsStatic = isStatic;
    }

    protected void checkModifiers() {
        if (this.info.isStatic() && !this.targetIsStatic) {
            IMixinContext context = this.info.getContext();
            Object[] objArr = new Object[2];
            objArr[0] = this.info;
            objArr[1] = this.info.isStatic() ? "" : " not";
            throw new InvalidInjectionException(context, String.format("%s is invalid. Accessor method is%s static but the target is not.", objArr));
        }
    }

    protected final MethodNode createMethod(int maxLocals, int maxStack) {
        MethodNode method = this.info.getMethod();
        MethodNode accessor = new MethodNode(ASM.API_VERSION, (method.access & (-1025)) | EntryLocation3D.ENTRIES_PER_REGION, method.name, method.desc, (String) null, (String[]) null);
        accessor.visibleAnnotations = new ArrayList();
        accessor.visibleAnnotations.add(this.info.getAnnotation());
        accessor.maxLocals = maxLocals;
        accessor.maxStack = maxStack;
        return accessor;
    }

    public void validate() {
    }
}
