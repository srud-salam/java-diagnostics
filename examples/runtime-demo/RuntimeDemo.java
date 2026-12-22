import dev.javadiagnostics.DebugPrinter;
import dev.javadiagnostics.format.TableFormatter;
import dev.javadiagnostics.format.TimelineFormatter;
import dev.javadiagnostics.format.ComparisonFormatter;
import dev.javadiagnostics.inspect.ClassInspector;
import dev.javadiagnostics.inspect.ObjectInspector;
import dev.javadiagnostics.inspect.ExceptionInspector;
import dev.javadiagnostics.inspect.SnapshotDiff;
import dev.javadiagnostics.jvm.RuntimeInspector;
import dev.javadiagnostics.trace.TraceSession;
import java.util.Map;

public class RuntimeDemo {
    static final class Counter {
        int value = 0;
        int increment(int quantity) {
            if (quantity < 0) throw new IllegalArgumentException("quantity must not be negative");
            return value += quantity;
        }
    }
    public static void main(String[] args) {
        var printer = new DebugPrinter(new TableFormatter(), System.out);
        var timelinePrinter = new DebugPrinter(new TimelineFormatter(), System.out);
        var trace = new TraceSession();
        var counter = new Counter();
        printer.print("CLASS STRUCTURE", ClassInspector.inspectClass(Counter.class));
        var before = ObjectInspector.inspectFields(counter, "value");
        try {
            trace.run("process", () -> {
                trace.checkpoint("initial", ObjectInspector.inspectFields(counter, "value"));
                int updated = trace.observe("increment", () -> counter.increment(3));
                trace.checkpoint("after increment", Map.of("value", updated));
                trace.observe("invalid increment", () -> counter.increment(-1));
            });
        } catch (IllegalArgumentException error) {
            printer.print("FAILURE", ExceptionInspector.inspectException(error, true));
        }
        var after = ObjectInspector.inspectFields(counter, "value");
        printer.printFormatted("BEFORE / AFTER", new ComparisonFormatter().format("BEFORE", before, "AFTER", after));
        printer.print("FIELD-LEVEL DIFF", SnapshotDiff.compare(before, after));
        timelinePrinter.print("EXECUTION FLOW", trace.snapshot());
        printer.print("CHECKPOINT DETAILS", trace.snapshot());
        printer.print("JVM RUNTIME", RuntimeInspector.inspectRuntime());
    }
}
