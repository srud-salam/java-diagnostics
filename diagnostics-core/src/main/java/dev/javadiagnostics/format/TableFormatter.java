package dev.javadiagnostics.format;

import java.util.Map;
import java.util.List;

public final class TableFormatter implements DebugFormatter {
    @Override public String format(Object snapshot) {
        var out = new StringBuilder();
        append(out, SnapshotValues.normalize(snapshot), 0);
        return out.toString();
    }
    private static void append(StringBuilder out, Object value, int depth) {
        String indent = "  ".repeat(depth);
        if (value instanceof Map<?,?> map) {
            if (map.isEmpty()) out.append(indent).append("{}").append(System.lineSeparator());
            map.forEach((key, item) -> {
                if (item instanceof Map<?,?> || item instanceof List<?>) {
                    out.append(indent).append(key).append(":").append(System.lineSeparator());
                    append(out, item, depth + 1);
                } else {
                    out.append(String.format("%s%-28s : %s%n", indent, key, item));
                }
            });
        } else if (value instanceof List<?> list) {
            if (list.isEmpty()) out.append(indent).append("[]").append(System.lineSeparator());
            for (int i = 0; i < list.size(); i++) {
                out.append(indent).append("[").append(i).append("]").append(System.lineSeparator());
                append(out, list.get(i), depth + 1);
            }
        } else {
            out.append(indent).append(value).append(System.lineSeparator());
        }
    }
}
