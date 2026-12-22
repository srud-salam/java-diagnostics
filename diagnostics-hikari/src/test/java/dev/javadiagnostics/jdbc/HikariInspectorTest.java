package dev.javadiagnostics.jdbc;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HikariInspectorTest {
    @Test void doesNotStartLazyPool() {
        try (var pool = new HikariDataSource()) {
            var state = HikariInspector.inspectPool(pool);
            assertFalse(state.running());
            assertNull(state.metrics());
        }
    }
}
