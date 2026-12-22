package dev.javadiagnostics.inspect;

import dev.javadiagnostics.jvm.RuntimeInspector;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InspectorsTest {
    static final class Sample {
        private int count = 7;
        private String password = "do-not-print";
        private Object nested = new Object() {
            @Override public String toString() { throw new AssertionError("must not call toString"); }
        };
        static int staticField = 2;
        public int getCount() { throw new AssertionError("must not call getter"); }
    }
    @Test void observesClassMetadataWithoutInvokingCode() {
        var result = ClassInspector.inspectClass(Sample.class);
        assertTrue(result.fields().stream().anyMatch(field -> field.name().equals("count")));
        assertTrue(result.methods().stream().anyMatch(method -> method.name().equals("getCount")));
    }
    @Test void inspectsOnlyNamedFieldsAndRedactsSensitiveNames() {
        var sample = new Sample();
        var result = ObjectInspector.inspectFields(sample, "count", "password", "nested", "missing", "staticField");
        assertEquals(7, result.fields().get(0).value());
        assertEquals("REDACTED", result.fields().get(1).status());
        assertNull(result.fields().get(1).value());
        assertInstanceOf(ObjectInspector.ObjectIdentity.class, result.fields().get(2).value());
        assertEquals("NOT_FOUND", result.fields().get(3).status());
        assertEquals("STATIC_SKIPPED", result.fields().get(4).status());
    }
    @Test void inspectObjectHandlesArraysAndNull() {
        assertEquals(3, ObjectInspector.inspectObject(new int[3]).arrayLength());
        assertNull(ObjectInspector.inspectObject(null));
    }
    @Test void reportsExceptionCauseWithoutMessageUnlessExplicit() {
        var reason = new IllegalArgumentException("input");
        var failure = new IllegalStateException("state", reason);
        var result = ExceptionInspector.inspectException(failure);
        assertEquals(2, result.causes().size());
        assertNull(result.causes().get(0).message());
        assertEquals("input", ExceptionInspector.inspectException(failure, true).causes().get(1).message());
    }
    @Test void runtimeInspectorReportsMemoryAndClassLoading() {
        var state = RuntimeInspector.inspectRuntime();
        assertTrue(state.availableProcessors() > 0);
        assertTrue(state.heap().usedBytes() >= 0);
        assertTrue(state.loadedClasses() > 0);
    }
}
