package dev.javadiagnostics.inspect;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Reflective metadata only; does not invoke application methods or constructors. */
public final class ClassInspector {
    private ClassInspector() {}
    public record FieldInfo(String name, String type, String modifiers, boolean synthetic) {}
    public record MethodInfo(String name, String returnType, List<String> parameters,
                             String modifiers, boolean synthetic) {
        public MethodInfo { parameters = List.copyOf(parameters); }
    }
    public record ConstructorInfo(List<String> parameters, String modifiers) {
        public ConstructorInfo { parameters = List.copyOf(parameters); }
    }
    public record ClassSnapshot(String name, String module, String superclass,
            List<String> interfaces, List<String> annotations, List<FieldInfo> fields,
            List<MethodInfo> methods, List<ConstructorInfo> constructors) {
        public ClassSnapshot {
            interfaces = List.copyOf(interfaces); annotations = List.copyOf(annotations);
            fields = List.copyOf(fields); methods = List.copyOf(methods); constructors = List.copyOf(constructors);
        }
    }
    public static ClassSnapshot inspectClass(Class<?> type) {
        var fields = Arrays.stream(type.getDeclaredFields())
                .map(f -> new FieldInfo(f.getName(), f.getType().getTypeName(),
                        Modifier.toString(f.getModifiers()), f.isSynthetic()))
                .sorted(Comparator.comparing(FieldInfo::name)).toList();
        var methods = Arrays.stream(type.getDeclaredMethods())
                .map(m -> new MethodInfo(m.getName(), m.getReturnType().getTypeName(), names(m.getParameterTypes()),
                        Modifier.toString(m.getModifiers()), m.isSynthetic()))
                .sorted(Comparator.comparing(MethodInfo::name).thenComparing(m -> m.parameters().toString())
                        .thenComparing(MethodInfo::returnType)).toList();
        var constructors = Arrays.stream(type.getDeclaredConstructors())
                .map(c -> new ConstructorInfo(names(c.getParameterTypes()), Modifier.toString(c.getModifiers())))
                .sorted(Comparator.comparing(c -> c.parameters().toString())).toList();
        return new ClassSnapshot(type.getName(), type.getModule().getName(),
                type.getSuperclass() == null ? null : type.getSuperclass().getName(),
                names(type.getInterfaces()),
                Arrays.stream(type.getDeclaredAnnotations()).map(a -> a.annotationType().getName()).sorted().toList(),
                fields, methods, constructors);
    }
    private static List<String> names(Class<?>[] types) {
        return Arrays.stream(types).map(Class::getTypeName).toList();
    }
}
