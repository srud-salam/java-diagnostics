package dev.javadiagnostics.trace;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TraceSessionTest {
    @Test void capturesNestedStepsAndPreservesReturnValue() {
        var trace = new TraceSession();
        int result = trace.observe("outer", () -> {
            trace.checkpoint("input", Map.of("quantity", 3));
            return trace.observe("inner", () -> 3 * 4);
        });
        assertEquals(12, result);
        var events = trace.snapshot().events();
        assertEquals(5, events.size());
        assertEquals(TraceSession.Kind.START, events.get(0).kind());
        assertEquals(events.get(0).spanId(), events.get(2).parentSpanId());
        assertEquals(TraceSession.Kind.END, events.get(3).kind());
        assertTrue(events.get(3).durationNanos() >= 0);
        assertEquals(TraceSession.Kind.END, events.get(4).kind());
    }
    @Test void recordsErrorWithoutWrappingFailureOrLeakingItsMessage() {
        var trace = new TraceSession();
        var failure = new IllegalStateException("private text");
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> trace.run("failed", () -> { throw failure; })));
        var event = trace.snapshot().events().get(1);
        assertEquals(TraceSession.Kind.ERROR, event.kind());
        assertEquals(IllegalStateException.class.getName(), event.detail());
        trace.run("next", () -> {});
        assertNull(trace.snapshot().events().get(2).parentSpanId());
    }
    @Test void supportsCheckedExceptionsAndDoesNotRetainUnboundedEvents() throws Exception {
        var trace = new TraceSession(2);
        assertEquals("result", trace.call("operation", () -> "result"));
        trace.checkpoint("extra", Map.of());
        assertEquals(1, trace.snapshot().droppedEvents());
        assertEquals(2, trace.snapshot().events().size());
    }
    @Test void snapshotsExplicitCheckpointValuesAtCaptureTime() {
        var trace = new TraceSession();
        var state = new LinkedHashMap<String, Object>();
        state.put("count", 1);
        trace.checkpoint("before", state);
        state.put("count", 2);
        assertEquals(Map.of("count", 1), trace.snapshot().events().getFirst().detail());
    }
    @Test void multipleThreadsHaveIndependentRootSpans() throws Exception {
        var trace = new TraceSession();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var first = executor.submit(() -> trace.observe("first", () -> 1));
            var second = executor.submit(() -> trace.observe("second", () -> 2));
            assertEquals(1, first.get(3, TimeUnit.SECONDS));
            assertEquals(2, second.get(3, TimeUnit.SECONDS));
        }
        var starts = trace.snapshot().events().stream().filter(e -> e.kind() == TraceSession.Kind.START).toList();
        assertEquals(2, starts.size());
        assertTrue(starts.stream().allMatch(e -> e.parentSpanId() == null));
        assertNotEquals(starts.get(0).threadId(), starts.get(1).threadId());
    }
}
