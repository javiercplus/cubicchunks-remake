package io.github.opencubicchunks.cubicchunks.core.util;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/ReflectionUtil.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ReflectionUtil {
    /* JADX WARN: Multi-variable type inference failed */
    public static <T> T cast(Object obj) {
        return obj;
    }

    public static <T> Class<? extends T> getClassOrDefault(String name, Class<? extends T> cl) {
        try {
            return (Class) cast(Class.forName(name));
        } catch (ClassNotFoundException e) {
            return cl;
        }
    }

    public static MethodHandle constructHandle(Class<?> owner, Class<?>... args) {
        try {
            Constructor<?> constr = owner.getDeclaredConstructor(args);
            constr.setAccessible(true);
            return MethodHandles.lookup().unreflectConstructor(constr);
        } catch (IllegalAccessException | NoSuchMethodException e) {
            throw new Error(e);
        }
    }
}
