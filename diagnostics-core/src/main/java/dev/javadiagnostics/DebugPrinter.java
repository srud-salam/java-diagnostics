package dev.javadiagnostics;

import dev.javadiagnostics.format.DebugFormatter;
import java.io.PrintStream;
import java.time.Clock;
import java.util.Objects;

/** Output only. One print call per block to reduce interleaving. */
public final class DebugPrinter {
    private final DebugFormatter formatter;
    private final PrintStream output;
    private final Clock clock;
    public DebugPrinter(DebugFormatter formatter, PrintStream output) {
        this(formatter, output, Clock.systemUTC());
    }
    public DebugPrinter(DebugFormatter formatter, PrintStream output, Clock clock) {
        this.formatter = Objects.requireNonNull(formatter);
        this.output = Objects.requireNonNull(output);
        this.clock = Objects.requireNonNull(clock);
    }
    public void print(String label, Object snapshot) {
        printFormatted(label, formatter.format(snapshot));
    }
    public void printFormatted(String label, String formatted) {
        var thread = Thread.currentThread();
        var name = thread.getName().isBlank() ? "<unnamed>" : thread.getName();
        output.print(String.format("%n%s%n[%s] [Thread: %s | ID: %d | Virtual: %b]%n%s%n%s%n%s%n",
                "=".repeat(80), clock.instant(), name, thread.threadId(), thread.isVirtual(),
                label, "-".repeat(80), formatted));
    }
}
