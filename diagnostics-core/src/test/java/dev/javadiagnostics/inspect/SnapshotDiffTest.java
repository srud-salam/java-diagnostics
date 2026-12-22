package dev.javadiagnostics.inspect;

import dev.javadiagnostics.format.SnapshotValues;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SnapshotDiffTest {
    @Test void reportsNestedChangeAndAddition() {
        var before = Map.of("order", Map.of("quantity", 1));
        var after = Map.of("order", Map.of("quantity", 2, "status", "NEW"));
        var result = SnapshotDiff.compare(before, after);
        assertEquals(2, result.changes().size());
        assertTrue(result.changes().stream().anyMatch(c -> c.path().equals("$[order][quantity]")
                && c.kind() == SnapshotDiff.ChangeKind.CHANGED && c.before().equals(1) && c.after().equals(2)));
        assertTrue(result.changes().stream().anyMatch(c -> c.kind() == SnapshotDiff.ChangeKind.ADDED));
    }
    @Test void boundsLargeArrays() {
        var result = (List<?>) SnapshotValues.normalize(IntStream.range(0, 500).toArray());
        assertEquals(129, result.size());
        assertEquals("<truncated>", result.getLast());
    }
}
