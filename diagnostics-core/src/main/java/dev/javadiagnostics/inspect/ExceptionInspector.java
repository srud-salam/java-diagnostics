package dev.javadiagnostics.inspect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Bounded exception and cause-chain diagnostics; message capture is opt-in. */
public final class ExceptionInspector {
    private ExceptionInspector() {}
    private static final int MAX_CAUSES = 12;
    private static final int MAX_FRAMES = 32;
    public record Cause(String type, String message, List<String> stackTrace, int suppressedCount) {
        public Cause { stackTrace = List.copyOf(stackTrace); }
    }
    public record ExceptionSnapshot(List<Cause> causes, boolean truncated) {
        public ExceptionSnapshot { causes = List.copyOf(causes); }
    }
    public static ExceptionSnapshot inspectException(Throwable failure) {
        return inspectException(failure, false);
    }
    public static ExceptionSnapshot inspectException(Throwable failure, boolean includeMessages) {
        java.util.Objects.requireNonNull(failure);
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        var result = new ArrayList<Cause>();
        Throwable current = failure;
        while (current != null && result.size() < MAX_CAUSES && seen.add(current)) {
            var frames = java.util.Arrays.stream(current.getStackTrace()).limit(MAX_FRAMES)
                    .map(StackTraceElement::toString).toList();
            String message = includeMessages ? current.getMessage() : null;
            if (message != null && message.length() > 512) message = message.substring(0, 512) + "<truncated>";
            result.add(new Cause(current.getClass().getName(), message, frames, current.getSuppressed().length));
            current = current.getCause();
        }
        return new ExceptionSnapshot(result, current != null);
    }
}
