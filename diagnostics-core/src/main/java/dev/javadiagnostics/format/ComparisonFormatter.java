package dev.javadiagnostics.format;

import java.util.LinkedHashSet;
import java.util.Map;

public final class ComparisonFormatter {
    public String format(String firstLabel, Object first, String secondLabel, Object second) {
        if (!(SnapshotValues.normalize(first) instanceof Map<?,?> a)
                || !(SnapshotValues.normalize(second) instanceof Map<?,?> b))
            throw new IllegalArgumentException("Compare two records or maps");
        var keys = new LinkedHashSet<Object>(a.keySet());
        keys.addAll(b.keySet());
        String pattern = "%-28s | %-30s | %-30s%n";
        var out = new StringBuilder(String.format(pattern, "PROPERTY", firstLabel, secondLabel));
        out.append("-".repeat(94)).append(System.lineSeparator());
        for (Object key : keys) {
            out.append(String.format(pattern, key, a.containsKey(key) ? a.get(key) : "<missing>",
                    b.containsKey(key) ? b.get(key) : "<missing>"));
        }
        return out.toString();
    }
}
