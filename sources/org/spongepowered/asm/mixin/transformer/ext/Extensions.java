package org.spongepowered.asm.mixin.transformer.ext;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.service.ISyntheticClassRegistry;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/asm/mixin/transformer/ext/Extensions.class */
public final class Extensions implements IExtensionRegistry {
    private final ISyntheticClassRegistry syntheticClassRegistry;
    private final List<IExtension> extensions = new ArrayList();
    private final Map<Class<? extends IExtension>, IExtension> extensionMap = new HashMap();
    private final List<IClassGenerator> generators = new ArrayList();
    private final List<IClassGenerator> generatorsView = Collections.unmodifiableList(this.generators);
    private final Map<Class<? extends IClassGenerator>, IClassGenerator> generatorMap = new HashMap();
    private List<IExtension> activeExtensions = Collections.emptyList();

    public Extensions(ISyntheticClassRegistry syntheticClassRegistry) {
        this.syntheticClassRegistry = syntheticClassRegistry;
    }

    public void add(IExtension iExtension) {
        this.extensions.add(iExtension);
        this.extensionMap.put((Class<? extends IExtension>) iExtension.getClass(), iExtension);
    }

    @Override // org.spongepowered.asm.mixin.transformer.ext.IExtensionRegistry
    public List<IExtension> getExtensions() {
        return Collections.unmodifiableList(this.extensions);
    }

    @Override // org.spongepowered.asm.mixin.transformer.ext.IExtensionRegistry
    public List<IExtension> getActiveExtensions() {
        return this.activeExtensions;
    }

    @Override // org.spongepowered.asm.mixin.transformer.ext.IExtensionRegistry
    public <T extends IExtension> T getExtension(Class<? extends IExtension> extensionClass) {
        return (T) lookup(extensionClass, this.extensionMap, this.extensions);
    }

    @Override // org.spongepowered.asm.mixin.transformer.ext.IExtensionRegistry
    public ISyntheticClassRegistry getSyntheticClassRegistry() {
        return this.syntheticClassRegistry;
    }

    public void select(MixinEnvironment environment) {
        ImmutableList.Builder<IExtension> activeExtensions = ImmutableList.builder();
        for (IExtension extension : this.extensions) {
            if (extension.checkActive(environment)) {
                activeExtensions.add(extension);
            }
        }
        this.activeExtensions = activeExtensions.build();
    }

    public void preApply(ITargetClassContext context) {
        for (IExtension extension : this.activeExtensions) {
            extension.preApply(context);
        }
    }

    public void postApply(ITargetClassContext context) {
        for (IExtension extension : this.activeExtensions) {
            extension.postApply(context);
        }
    }

    public void export(MixinEnvironment env, String name, boolean force, ClassNode classNode) {
        for (IExtension extension : this.activeExtensions) {
            extension.export(env, name, force, classNode);
        }
    }

    public void add(IClassGenerator iClassGenerator) {
        this.generators.add(iClassGenerator);
        this.generatorMap.put((Class<? extends IClassGenerator>) iClassGenerator.getClass(), iClassGenerator);
    }

    public List<IClassGenerator> getGenerators() {
        return this.generatorsView;
    }

    public <T extends IClassGenerator> T getGenerator(Class<? extends IClassGenerator> generatorClass) {
        return (T) lookup(generatorClass, this.generatorMap, this.generators);
    }

    private static <T> T lookup(Class<? extends T> extensionClass, Map<Class<? extends T>, T> map, List<T> list) {
        T extension = map.get(extensionClass);
        if (extension == null) {
            for (T classGenerator : list) {
                if (extensionClass.isAssignableFrom(classGenerator.getClass())) {
                    extension = classGenerator;
                    break;
                }
            }
            if (extension == null) {
                throw new IllegalArgumentException("Extension for <" + extensionClass.getName() + "> could not be found");
            }
            map.put(extensionClass, extension);
        }
        return extension;
    }
}
