package dev.javadiagnostics.format;

@FunctionalInterface
public interface DebugFormatter {
    String format(Object snapshot);
}
