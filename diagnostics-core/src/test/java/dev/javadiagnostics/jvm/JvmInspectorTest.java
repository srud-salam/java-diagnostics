package dev.javadiagnostics.jvm;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class JvmInspectorTest {
    @Test void reportsCurrentPlatformThreadAndMetrics() {
        assertTrue(JvmInspector.inspectJvmThreads().threadCount() > 0);
        assertTrue(JvmInspector.inspectAllThreads().stream().allMatch(t -> !t.virtual()));
        assertNotNull(JvmInspector.inspectStackTrace(Thread.currentThread()));
        assertNotNull(JvmInspector.inspectDeadlocks());
    }
}
