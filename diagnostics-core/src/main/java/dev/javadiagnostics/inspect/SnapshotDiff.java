package dev.javadiagnostics.inspect;

import dev.javadiagnostics.format.SnapshotValues;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Compare detached snapshots structurally; differences are reported at field/index paths. */
public final class SnapshotDiff {
    private SnapshotDiff() {}
    public enum ChangeKind { ADDED, REMOVED, CHANGED }
    public record Change(String path, ChangeKind kind, Object before, Object after) {}
    public record Diff(List<Change> changes, boolean truncated) {
        public Diff { changes = List.copyOf(changes); }
    }
    public static Diff compare(Object before, Object after) {
        var changes = new ArrayList<Change>();
        boolean truncated = !visit("$", SnapshotValues.normalize(before), SnapshotValues.normalize(after), changes);
        return new Diff(changes, truncated);
    }
    private static boolean visit(String path, Object a, Object b, List<Change> changes) {
        if (Objects.equals(a, b)) return true;
        if (changes.size() >= 256) return false;
        if (a instanceof Map<?,?> first && b instanceof Map<?,?> second) {
            var keys = new LinkedHashSet<Object>(first.keySet());
            keys.addAll(second.keySet());
            for (Object key : keys) {
                String child = path + "[" + String.valueOf(key).replace("\\", "\\\\").replace("]", "\\]") + "]";
                if (!first.containsKey(key)) {
                    if (!add(changes, new Change(child, ChangeKind.ADDED, null, second.get(key)))) return false;
                } else if (!second.containsKey(key)) {
                    if (!add(changes, new Change(child, ChangeKind.REMOVED, first.get(key), null))) return false;
                } else if (!visit(child, first.get(key), second.get(key), changes)) return false;
            }
            return true;
        }
        if (a instanceof List<?> first && b instanceof List<?> second) {
            for (int i = 0; i < Math.max(first.size(), second.size()); i++) {
                String child = path + "[" + i + "]";
                if (i >= first.size()) {
                    if (!add(changes, new Change(child, ChangeKind.ADDED, null, second.get(i)))) return false;
                } else if (i >= second.size()) {
                    if (!add(changes, new Change(child, ChangeKind.REMOVED, first.get(i), null))) return false;
                } else if (!visit(child, first.get(i), second.get(i), changes)) return false;
            }
            return true;
        }
        return add(changes, new Change(path, ChangeKind.CHANGED, a, b));
    }
    private static boolean add(List<Change> changes, Change change) {
        if (changes.size() >= 256) return false;
        changes.add(change);
        return true;
    }
}
