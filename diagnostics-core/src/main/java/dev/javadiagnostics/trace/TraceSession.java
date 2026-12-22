package dev.javadiagnostics.trace;

import dev.javadiagnostics.format.SnapshotValues;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/** Explicit, bounded, per-session timeline. Does not install instrumentation or capture arguments/results automatically. */
public final class TraceSession {
    public enum Kind { START, CHECKPOINT, END, ERROR }
    public record Event(long sequence, Instant timestamp, long elapsedNanos, Kind kind, Long spanId,
                         Long parentSpanId, String label, long threadId, String threadName,
                         Long durationNanos, Object detail) {}
    public record Snapshot(List<Event> events, long droppedEvents) {
        public Snapshot { events = List.copyOf(events); }
    }
    private record Span(long id, Long parentId, long startedNanos, String label) {}
    private final long started = System.nanoTime();
    private final int capacity;
    private final List<Event> events = new ArrayList<>();
    private final ThreadLocal<Deque<Span>> spans = ThreadLocal.withInitial(ArrayDeque::new);
    private long nextSequence;
    private long nextSpan;
    private long dropped;

    public TraceSession() { this(256); }
    public TraceSession(int capacity) {
        if (capacity < 1 || capacity > 100_000) throw new IllegalArgumentException("capacity must be 1..100000");
        this.capacity = capacity;
    }
    public <T> T call(String label, Callable<T> operation) throws Exception {
        Objects.requireNonNull(operation, "operation");
        Span span = begin(label);
        try {
            T result = operation.call();
            end(span, Kind.END, null);
            return result;
        } catch (Exception | Error failure) {
            end(span, Kind.ERROR, failure.getClass().getName());
            throw failure;
        } finally { finish(); }
    }
    public <T> T observe(String label, Supplier<T> operation) {
        Objects.requireNonNull(operation, "operation");
        Span span = begin(label);
        try {
            T result = operation.get();
            end(span, Kind.END, null);
            return result;
        } catch (RuntimeException | Error failure) {
            end(span, Kind.ERROR, failure.getClass().getName());
            throw failure;
        } finally { finish(); }
    }
    public void run(String label, Runnable operation) {
        Objects.requireNonNull(operation, "operation");
        observe(label, () -> { operation.run(); return null; });
    }
    public void checkpoint(String label, Object snapshot) {
        Objects.requireNonNull(label, "label");
        var stack = spans.get();
        Span span = stack.peek();
        try {
            Object detail = freeze(SnapshotValues.normalize(snapshot));
            append(Kind.CHECKPOINT, span, label, null, detail);
        } finally { if (stack.isEmpty()) spans.remove(); }
    }
    public synchronized Snapshot snapshot() { return new Snapshot(events, dropped); }
    private Span begin(String label) {
        Objects.requireNonNull(label, "label");
        Deque<Span> stack = spans.get();
        var parent = stack.peek();
        var span = new Span(newSpanId(), parent == null ? null : parent.id(), System.nanoTime(), label);
        append(Kind.START, span, label, null, null);
        stack.push(span);
        return span;
    }
    private synchronized long newSpanId() { return ++nextSpan; }
    private void end(Span span, Kind kind, Object detail) {
        append(kind, span, span.label(), System.nanoTime() - span.startedNanos(), detail);
    }
    private void finish() {
        Deque<Span> stack = spans.get();
        stack.pop();
        if (stack.isEmpty()) spans.remove();
    }
    private synchronized void append(Kind kind, Span span, String label, Long duration, Object detail) {
        long sequence = ++nextSequence;
        if (events.size() >= capacity) { dropped++; return; }
        Thread thread = Thread.currentThread();
        events.add(new Event(sequence, Instant.now(), System.nanoTime() - started, kind,
                span == null ? null : span.id(), span == null ? null : span.parentId(), label,
                thread.threadId(), thread.getName(), duration, detail));
    }
    private static Object freeze(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String,Object> copy = new LinkedHashMap<>();
            map.forEach((k,v) -> copy.put((String) k, freeze(v)));
            return Collections.unmodifiableMap(copy);
        }
        if (value instanceof List<?> list) {
            List<Object> copy = new ArrayList<>();
            list.forEach(item -> copy.add(freeze(item)));
            return Collections.unmodifiableList(copy);
        }
        return value;
    }
}
