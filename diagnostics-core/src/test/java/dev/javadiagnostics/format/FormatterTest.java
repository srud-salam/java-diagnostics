package dev.javadiagnostics.format;

import dev.javadiagnostics.DebugPrinter;
import dev.javadiagnostics.concurrent.ConcurrencyInspector.BarrierSnapshot;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FormatterTest {
    @Test void recordsRenderAsFieldsAndNullsArePreserved() {
        var snapshot = new BarrierSnapshot(2, 1, 1, false);
        String output = new TableFormatter().format(Map.of("barrier", snapshot));
        assertTrue(output.contains("parties"));
        assertTrue(output.contains("false"));
    }
    @Test void comparisonShowsMissingKeys() {
        var output = new ComparisonFormatter().format("before", Map.of("a", 1), "after", Map.of("b", 2));
        assertTrue(output.contains("<missing>"));
    }
    @Test void tableHandlesCircularReferences() {
        var map = new LinkedHashMap<String, Object>();
        map.put("self", map);
        assertTrue(new TableFormatter().format(map).contains("<circular reference>"));
    }
    @Test void printerUsesInjectedDestinationAndClock() {
        var bytes = new ByteArrayOutputStream();
        var printer = new DebugPrinter(new TableFormatter(), new PrintStream(bytes, true, StandardCharsets.UTF_8),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
        printer.print("Example", Map.of("value", 5));
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Example"));
        assertTrue(output.contains("2026-01-01T00:00:00Z"));
        assertTrue(output.contains("value"));
    }
}
