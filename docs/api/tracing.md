# TraceSession and TimelineFormatter

Module: diagnostics-core. Explicitly observe a selected invocation and capture
a local timeline. No automatic instrumentation or sampling is installed.

| Method | Behaviour |
|---|---|
| new TraceSession() | Capacity 256 events |
| new TraceSession(int capacity) | Explicit bounded capacity, 1..100000 |
| observe(String, Supplier<T>) | Record START and END/ERROR; return original result or propagate unchecked exception |
| call(String, Callable<T>) | Same semantics for checked exceptions |
| run(String, Runnable) | Observe void operation |
| checkpoint(String, Object) | Capture explicitly supplied diagnostic data at this point |
| snapshot() | Copy retained event list and dropped-event count |

```java
var trace = new TraceSession(128);
try {
    trace.run("validateOrder", () -> {
        trace.checkpoint("validation start", Map.of("quantity", -1));
        trace.run("checkQuantity", () -> {
            throw new IllegalArgumentException("Quantity must be positive");
        });
    });
} catch (IllegalArgumentException e) {
    printer.print("EXCEPTION", ExceptionInspector.inspectException(e));
}
new DebugPrinter(new TimelineFormatter(), System.out)
    .print("TIMELINE", trace.snapshot());
new DebugPrinter(new TableFormatter(), System.out)
    .print("DETAILS", trace.snapshot());
```

Each event includes sequence, wall timestamp, monotonic elapsed nanoseconds,
kind, span/parent ID, label, thread ID/name, duration for END/ERROR and optional
detail. ERROR records exception type only. TimelineFormatter renders concise
chronological rows with elapsed milliseconds and duration; the full trace
contains checkpoint values.

Nested scopes within a thread create parent-child relationships. Separate
threads have separate root scopes unless explicit cross-thread correlation is
added in a future release. A single session may be used by several threads.
The earliest events are retained and subsequent events are counted as dropped.
Do not assume an END event exists for each retained START when capacity is reached.

Checkpoint normalization reads public record components, supplied maps,
iterables and arrays. Capture detached, small and safe data; it may execute
record accessor or collection code. Do not pass live proxies/entities or
unbounded collections. Explicitly capturing a value is not equivalent to
observing every local variable automatically. Timing includes overhead and is not
a microbenchmark; use JMH for reliable benchmark comparisons.
