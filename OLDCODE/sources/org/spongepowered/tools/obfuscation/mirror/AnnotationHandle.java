package org.spongepowered.tools.obfuscation.mirror;

import com.google.common.collect.ImmutableList;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:org/spongepowered/tools/obfuscation/mirror/AnnotationHandle.class */
public final class AnnotationHandle {
    public static final AnnotationHandle MISSING = new AnnotationHandle(null);
    private final AnnotationMirror annotation;

    private AnnotationHandle(AnnotationMirror annotation) {
        this.annotation = annotation;
    }

    public AnnotationMirror asMirror() {
        return this.annotation;
    }

    public boolean exists() {
        return this.annotation != null;
    }

    public String toString() {
        if (this.annotation == null) {
            return "@{UnknownAnnotation}";
        }
        return "@" + this.annotation.getAnnotationType().asElement().getSimpleName();
    }

    public <T> T getValue(String str, T t) {
        if (this.annotation == null) {
            return t;
        }
        AnnotationValue annotationValue = getAnnotationValue(str);
        if (!(t instanceof Enum) || annotationValue == null) {
            return annotationValue != null ? (T) annotationValue.getValue() : t;
        }
        VariableElement variableElement = (VariableElement) annotationValue.getValue();
        if (variableElement == null) {
            return t;
        }
        return (T) Enum.valueOf(t.getClass(), variableElement.getSimpleName().toString());
    }

    public <T> T getValue() {
        return (T) getValue("value", null);
    }

    public <T> T getValue(String str) {
        return (T) getValue(str, null);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return ((Boolean) getValue(key, Boolean.valueOf(defaultValue))).booleanValue();
    }

    public AnnotationHandle getAnnotation(String key) {
        Object value = getValue(key);
        if (value instanceof AnnotationMirror) {
            return of((AnnotationMirror) value);
        }
        if (value instanceof AnnotationValue) {
            Object mirror = ((AnnotationValue) value).getValue();
            if (mirror instanceof AnnotationMirror) {
                return of((AnnotationMirror) mirror);
            }
            return null;
        }
        return null;
    }

    public <T> List<T> getList() {
        return getList("value");
    }

    public <T> List<T> getList(String key) {
        List<AnnotationValue> list = (List) getValue(key, Collections.emptyList());
        return unwrapAnnotationValueList(list);
    }

    public List<AnnotationHandle> getAnnotationList(String key) {
        Object val = getValue(key, null);
        if (val == null) {
            return Collections.emptyList();
        }
        if (val instanceof AnnotationMirror) {
            return ImmutableList.of(of((AnnotationMirror) val));
        }
        List<AnnotationValue> list = (List) val;
        List<AnnotationHandle> annotations = new ArrayList<>(list.size());
        for (AnnotationValue value : list) {
            annotations.add(new AnnotationHandle((AnnotationMirror) value.getValue()));
        }
        return Collections.unmodifiableList(annotations);
    }

    protected AnnotationValue getAnnotationValue(String key) {
        for (ExecutableElement elem : this.annotation.getElementValues().keySet()) {
            if (elem.getSimpleName().contentEquals(key)) {
                return (AnnotationValue) this.annotation.getElementValues().get(elem);
            }
        }
        return null;
    }

    protected static <T> List<T> unwrapAnnotationValueList(List<AnnotationValue> list) {
        if (list == null) {
            return Collections.emptyList();
        }
        ArrayList arrayList = new ArrayList(list.size());
        for (AnnotationValue value : list) {
            arrayList.add(value.getValue());
        }
        return arrayList;
    }

    protected static AnnotationMirror getAnnotation(Element elem, Class<? extends Annotation> annotationClass) {
        List<? extends AnnotationMirror> annotations;
        if (elem == null || (annotations = elem.getAnnotationMirrors()) == null) {
            return null;
        }
        for (AnnotationMirror annotation : annotations) {
            TypeElement typeElementAsElement = annotation.getAnnotationType().asElement();
            if (typeElementAsElement instanceof TypeElement) {
                TypeElement annotationElement = typeElementAsElement;
                if (annotationElement.getQualifiedName().contentEquals(annotationClass.getName())) {
                    return annotation;
                }
            }
        }
        return null;
    }

    public static AnnotationHandle of(AnnotationMirror annotation) {
        return new AnnotationHandle(annotation);
    }

    public static AnnotationHandle of(Element elem, Class<? extends Annotation> annotationClass) {
        return new AnnotationHandle(getAnnotation(elem, annotationClass));
    }
}
