package org.spongepowered.tools.obfuscation.mirror;

import com.google.common.collect.ImmutableList;
import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import org.spongepowered.asm.mixin.injection.selectors.ITargetSelectorByName;
import org.spongepowered.asm.obfuscation.mapping.common.MappingMethod;
import org.spongepowered.asm.util.Bytecode;
import org.spongepowered.tools.obfuscation.mirror.mapping.MappingMethodResolvable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/tools/obfuscation/mirror/TypeHandle.class */
public class TypeHandle {
    private final String name;
    private final PackageElement pkg;
    private final TypeElement element;
    private TypeReference reference;

    public TypeHandle(PackageElement pkg, String name) {
        this.name = name.replace('.', '/');
        this.pkg = pkg;
        this.element = null;
    }

    public TypeHandle(TypeElement element) {
        this.pkg = TypeUtils.getPackage(element);
        this.name = TypeUtils.getInternalName(element);
        this.element = element;
    }

    public TypeHandle(DeclaredType type) {
        this(type.asElement());
    }

    public final String toString() {
        return this.name.replace('/', '.');
    }

    public final String getName() {
        return this.name;
    }

    public final String getSimpleName() {
        return Bytecode.getSimpleName(this.name);
    }

    public final PackageElement getPackage() {
        return this.pkg;
    }

    public final TypeElement getElement() {
        return this.element;
    }

    protected TypeElement getTargetElement() {
        return this.element;
    }

    public AnnotationHandle getAnnotation(Class<? extends Annotation> annotationClass) {
        return AnnotationHandle.of(getTargetElement(), annotationClass);
    }

    public final List<? extends Element> getEnclosedElements() {
        return getEnclosedElements(getTargetElement());
    }

    public <T extends Element> List<T> getEnclosedElements(ElementKind... kind) {
        return getEnclosedElements(getTargetElement(), kind);
    }

    public TypeMirror getType() {
        if (getTargetElement() != null) {
            return getTargetElement().asType();
        }
        return null;
    }

    public TypeHandle getSuperclass() {
        DeclaredType superclass;
        TypeElement targetElement = getTargetElement();
        if (targetElement == null || (superclass = targetElement.getSuperclass()) == null || superclass.getKind() == TypeKind.NONE) {
            return null;
        }
        return new TypeHandle(superclass);
    }

    public List<TypeHandle> getInterfaces() {
        if (getTargetElement() == null) {
            return Collections.emptyList();
        }
        ImmutableList.Builder<TypeHandle> list = ImmutableList.builder();
        Iterator it = getTargetElement().getInterfaces().iterator();
        while (it.hasNext()) {
            list.add(new TypeHandle((DeclaredType) it.next()));
        }
        return list.build();
    }

    public boolean isPublic() {
        TypeElement targetElement = getTargetElement();
        if (targetElement == null || !targetElement.getModifiers().contains(Modifier.PUBLIC)) {
            return false;
        }
        Element enclosingElement = targetElement.getEnclosingElement();
        while (true) {
            Element e = enclosingElement;
            if (e != null && e.getKind() != ElementKind.PACKAGE) {
                if (e.getModifiers().contains(Modifier.PUBLIC)) {
                    enclosingElement = e.getEnclosingElement();
                } else {
                    return false;
                }
            } else {
                return true;
            }
        }
    }

    public boolean isImaginary() {
        return getTargetElement() == null;
    }

    public boolean isSimulated() {
        return false;
    }

    public final TypeReference getReference() {
        if (this.reference == null) {
            this.reference = new TypeReference(this);
        }
        return this.reference;
    }

    public MappingMethod getMappingMethod(String name, String desc) {
        return new MappingMethodResolvable(this, name, desc);
    }

    public String findDescriptor(ITargetSelectorByName selector) {
        String desc = selector.getDesc();
        if (desc == null) {
            for (ExecutableElement method : getEnclosedElements(ElementKind.METHOD)) {
                if (method.getSimpleName().toString().equals(selector.getName())) {
                    desc = TypeUtils.getDescriptor(method);
                    break;
                }
            }
        }
        return desc;
    }

    public final FieldHandle findField(VariableElement element) {
        return findField(element, true);
    }

    public final FieldHandle findField(VariableElement element, boolean caseSensitive) {
        return findField(element.getSimpleName().toString(), TypeUtils.getTypeName(element.asType()), caseSensitive);
    }

    public final FieldHandle findField(String name, String type) {
        return findField(name, type, true);
    }

    public FieldHandle findField(String name, String type, boolean caseSensitive) {
        String rawType = TypeUtils.stripGenerics(type);
        for (VariableElement field : getEnclosedElements(ElementKind.FIELD)) {
            if (compareElement(field, name, type, caseSensitive)) {
                return new FieldHandle(getTargetElement(), field);
            }
            if (compareElement(field, name, rawType, caseSensitive)) {
                return new FieldHandle(getTargetElement(), field, true);
            }
        }
        return null;
    }

    public final MethodHandle findMethod(ExecutableElement element) {
        return findMethod(element, true);
    }

    public final MethodHandle findMethod(ExecutableElement element, boolean caseSensitive) {
        return findMethod(element.getSimpleName().toString(), TypeUtils.getJavaSignature((Element) element), caseSensitive);
    }

    public final MethodHandle findMethod(String name, String signature) {
        return findMethod(name, signature, true);
    }

    public MethodHandle findMethod(String name, String signature, boolean matchCase) {
        String rawSignature = TypeUtils.stripGenerics(signature);
        return findMethod(this, name, signature, rawSignature, matchCase);
    }

    protected static MethodHandle findMethod(TypeHandle target, String name, String signature, String rawSignature, boolean matchCase) {
        for (ExecutableElement method : getEnclosedElements(target.getTargetElement(), ElementKind.CONSTRUCTOR, ElementKind.METHOD)) {
            if (compareElement(method, name, signature, matchCase) || compareElement(method, name, rawSignature, matchCase)) {
                return new MethodHandle(target, method);
            }
        }
        return null;
    }

    protected static boolean compareElement(Element elem, String name, String type, boolean matchCase) {
        try {
            String elementName = elem.getSimpleName().toString();
            String elementType = TypeUtils.getJavaSignature(elem);
            String rawElementType = TypeUtils.stripGenerics(elementType);
            boolean compared = matchCase ? name.equals(elementName) : name.equalsIgnoreCase(elementName);
            return compared && (type.length() == 0 || type.equals(elementType) || type.equals(rawElementType));
        } catch (NullPointerException e) {
            return false;
        }
    }

    protected static <T extends Element> List<T> getEnclosedElements(TypeElement typeElement, ElementKind... elementKindArr) {
        if (elementKindArr == null || elementKindArr.length < 1) {
            return (List<T>) getEnclosedElements(typeElement);
        }
        if (typeElement == null) {
            return Collections.emptyList();
        }
        ImmutableList.Builder builder = ImmutableList.builder();
        for (Element element : typeElement.getEnclosedElements()) {
            for (ElementKind elementKind : elementKindArr) {
                if (element.getKind() == elementKind) {
                    builder.add(element);
                    break;
                }
            }
        }
        return builder.build();
    }

    protected static List<? extends Element> getEnclosedElements(TypeElement targetElement) {
        return targetElement != null ? targetElement.getEnclosedElements() : Collections.emptyList();
    }
}
