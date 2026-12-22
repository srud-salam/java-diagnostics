package dev.javadiagnostics.inspect;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Explicit field observation, not arbitrary getter/bean serialization. */
public final class ObjectInspector {
    private ObjectInspector() {}
    private static final int MAX_FIELDS = 64;
    private static final int MAX_STRING = 256;
    public record ObjectIdentity(String type, int identityHash, boolean array, Integer arrayLength) {}
    public record FieldValue(String field, String declaredType, String status, Object value) {}
    public record ObjectSnapshot(ObjectIdentity identity, List<FieldValue> fields) {
        public ObjectSnapshot { fields = List.copyOf(fields); }
    }
    public static ObjectIdentity inspectObject(Object value) {
        if (value == null) return null;
        boolean array = value.getClass().isArray();
        return new ObjectIdentity(value.getClass().getName(), System.identityHashCode(value),
                array, array ? java.lang.reflect.Array.getLength(value) : null);
    }
    /** Reads only named instance fields. Private fields require normal JVM module access. */
    public static ObjectSnapshot inspectFields(Object target, String... fieldNames) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(fieldNames, "fieldNames");
        if (fieldNames.length > MAX_FIELDS) throw new IllegalArgumentException("Too many fields");
        var values = new ArrayList<FieldValue>();
        for (String name : fieldNames) {
            Objects.requireNonNull(name, "field name");
            if (sensitive(name)) {
                values.add(new FieldValue(name, null, "REDACTED", null));
                continue;
            }
            Field f = find(target.getClass(), name);
            if (f == null) {
                values.add(new FieldValue(name, null, "NOT_FOUND", null)); continue;
            }
            var type = f.getType().getTypeName();
            if (Modifier.isStatic(f.getModifiers())) {
                values.add(new FieldValue(name, type, "STATIC_SKIPPED", null)); continue;
            }
            try {
                if (!f.canAccess(target) && !f.trySetAccessible()) {
                    values.add(new FieldValue(name, type, "INACCESSIBLE", null)); continue;
                }
                values.add(new FieldValue(name, type, "READ", safeValue(f.get(target))));
            } catch (IllegalAccessException | SecurityException e) {
                values.add(new FieldValue(name, type, "INACCESSIBLE", null));
            }
        }
        return new ObjectSnapshot(inspectObject(target), values);
    }
    private static Field find(Class<?> type, String name) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try { return c.getDeclaredField(name); }
            catch (NoSuchFieldException ignored) { }
        }
        return null;
    }
    private static boolean sensitive(String name) {
        String n = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        return n.contains("password") || n.contains("secret") || n.contains("token")
                || n.contains("credential") || n.contains("apikey") || n.contains("privatekey")
                || n.contains("authorization") || n.contains("cookie") || n.equals("pwd");
    }
    private static Object safeValue(Object value) {
        if (value == null || value instanceof Boolean || value instanceof Character
                || value instanceof Byte || value instanceof Short || value instanceof Integer
                || value instanceof Long || value instanceof Float || value instanceof Double)
            return value;
        if (value instanceof String s)
            return s.length() <= MAX_STRING ? s : s.substring(0, MAX_STRING) + "<truncated>";
        if (value instanceof Enum<?> e) return e.name();
        // Do not traverse live lists, proxies or entities; never invoke their toString().
        return inspectObject(value);
    }
}
