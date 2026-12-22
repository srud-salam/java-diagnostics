package dev.javadiagnostics.trace;

import dev.javadiagnostics.format.TimelineFormatter;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TimelineFormatterTest {
    @Test void rendersSequenceAndLabels() {
        var trace = new TraceSession(2);
        trace.run("calculate", () -> {});
        trace.checkpoint("discarded", null);
        String output = new TimelineFormatter().format(trace.snapshot());
        assertTrue(output.contains("START"));
        assertTrue(output.contains("END"));
        assertTrue(output.contains("calculate"));
        assertTrue(output.contains("Dropped events: 1"));
    }
}
