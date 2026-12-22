package dev.javadiagnostics.format;

import dev.javadiagnostics.trace.TraceSession;
import java.util.Locale;

/** Concise chronological execution timeline; detailed checkpoints remain in the snapshot. */
public final class TimelineFormatter implements DebugFormatter {
    @Override public String format(Object snapshot) {
        if (!(snapshot instanceof TraceSession.Snapshot trace))
            throw new IllegalArgumentException("TimelineFormatter expects TraceSession.Snapshot");
        var out = new StringBuilder();
        out.append(String.format("%-6s %10s %-11s %-8s %-8s %-8s %12s %s%n",
                "SEQ", "+MS", "EVENT", "THREAD", "SPAN", "PARENT", "DURATION MS", "LABEL"));
        for (var event : trace.events()) {
            String duration = event.durationNanos() == null ? "-" :
                    String.format(Locale.ROOT, "%.3f", event.durationNanos() / 1_000_000.0);
            out.append(String.format(Locale.ROOT, "%-6d %10.3f %-11s %-8d %-8s %-8s %12s %s%n",
                    event.sequence(), event.elapsedNanos() / 1_000_000.0, event.kind(), event.threadId(),
                    event.spanId() == null ? "-" : event.spanId(), event.parentSpanId() == null ? "-" : event.parentSpanId(),
                    duration, event.label()));
        }
        if (trace.droppedEvents() > 0) out.append("Dropped events: ").append(trace.droppedEvents()).append(System.lineSeparator());
        return out.toString();
    }
}
