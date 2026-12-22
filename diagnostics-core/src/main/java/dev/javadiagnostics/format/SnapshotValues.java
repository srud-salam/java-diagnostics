package dev.javadiagnostics.format;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.time.temporal.TemporalAccessor;
import java.util.*;

/** Bounded normalization of diagnostic records/maps, not arbitrary bean serialization. */
public final class SnapshotValues {
    private SnapshotValues() {}
    private static final int MAX_ITEMS = 128;
    private static final int MAX_NODES = 2048;
    private static final int MAX_STRING = 1024;
    public static Object normalize(Object value) {
        return normalize(value, Collections.newSetFromMap(new IdentityHashMap<>()), 0, new int[]{MAX_NODES});
    }
    private static Object normalize(Object value, Set<Object> path, int depth, int[] budget) {
        if (budget[0]-- <= 0) return "<node limit>";
        if (value == null || value instanceof Boolean || value instanceof Byte || value instanceof Short
                || value instanceof Integer || value instanceof Long || value instanceof Float || value instanceof Double
                || value instanceof java.math.BigDecimal || value instanceof java.math.BigInteger)
            return value;
        if (value instanceof String s) return s.length() <= MAX_STRING ? s : s.substring(0, MAX_STRING) + "<truncated>";
        if (value instanceof Enum<?> e) return e.name();
        if (value instanceof TemporalAccessor || value instanceof java.time.Duration
                || value instanceof UUID || value instanceof java.util.Date || value instanceof Character)
            return value.toString();
        if (depth >= 16) return "<depth limit>";
        if (!path.add(value)) return "<circular reference>";
        try {
            if (value instanceof Map<?,?> map) {
                var result = new LinkedHashMap<String,Object>();
                int count = 0;
                for (var entry : map.entrySet()) {
                    if (count++ >= MAX_ITEMS || budget[0] <= 0) {
                        result.putIfAbsent("<truncated>", "Additional entries omitted"); break;
                    }
                    if (!(entry.getKey() instanceof String name))
                        throw new IllegalArgumentException("Snapshot keys must be strings");
                    result.put(name, normalize(entry.getValue(), path, depth + 1, budget));
                }
                return result;
            }
            if (value instanceof Iterable<?> items) {
                var result = new ArrayList<Object>();
                for (Object item : items) {
                    if (result.size() >= MAX_ITEMS || budget[0] <= 0) { result.add("<truncated>"); break; }
                    result.add(normalize(item, path, depth + 1, budget));
                }
                return result;
            }
            if (value.getClass().isArray()) {
                var result = new ArrayList<Object>();
                for (int i = 0; i < Array.getLength(value); i++) {
                    if (i >= MAX_ITEMS || budget[0] <= 0) { result.add("<truncated>"); break; }
                    result.add(normalize(Array.get(value, i), path, depth + 1, budget));
                }
                return result;
            }
            if (value.getClass().isRecord()) {
                var result = new LinkedHashMap<String,Object>();
                int count = 0;
                for (var component : value.getClass().getRecordComponents()) {
                    if (count++ >= MAX_ITEMS || budget[0] <= 0) {
                        result.put("<truncated>", "Additional components omitted"); break;
                    }
                    try {
                        result.put(component.getName(), normalize(component.getAccessor().invoke(value), path, depth + 1, budget));
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        throw new IllegalArgumentException("Use public diagnostic records", e);
                    }
                }
                return result;
            }
            return "<" + value.getClass().getName() + ">";
        } finally {
            path.remove(value);
        }
    }
}
