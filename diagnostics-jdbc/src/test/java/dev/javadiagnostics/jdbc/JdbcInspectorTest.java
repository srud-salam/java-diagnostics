package dev.javadiagnostics.jdbc;
import org.junit.jupiter.api.Test;
import java.sql.DriverManager;
import static org.junit.jupiter.api.Assertions.*;
class JdbcInspectorTest {
    @Test void inspectsExistingConnectionWithoutClosingOrCommitting() throws Exception {
        try (var c = DriverManager.getConnection("jdbc:h2:mem:inspect", "sa", "")) {
            c.setAutoCommit(false);
            var snapshot = JdbcInspector.inspectConnection(c);
            assertFalse(snapshot.closed());
            assertFalse(snapshot.autoCommit());
            assertFalse(c.isClosed());
            assertFalse(c.getAutoCommit());
        }
    }
}
