package dev.javadiagnostics.testsupport;

import dev.javadiagnostics.spring.TransactionInspector;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class ConcurrentTransactionSupportTest {
    private static final Duration WAIT = Duration.ofSeconds(5);
    @Test void commitsAndRollsBackTransactionsAndClearsContext() throws Exception {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE sample (id INT PRIMARY KEY)");
        try (var support = new ConcurrentTransactionSupport(new DataSourceTransactionManager(ds))) {
            var result = Await.result(support.submit(() -> {
                assertFalse(TransactionInspector.inspectTransaction().active());
                support.executeInTransaction(-1, () -> {
                    assertTrue(Thread.currentThread().isVirtual());
                    assertTrue(TransactionInspector.inspectTransaction().active());
                    jdbc.update("INSERT INTO sample VALUES (1)");
                    return null;
                });
                return TransactionInspector.inspectTransaction().active();
            }), WAIT);
            assertFalse(result);
            assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM sample", Integer.class));
            var failed = support.submitInTransaction(() -> {
                jdbc.update("INSERT INTO sample VALUES (2)");
                throw new IllegalStateException("rollback");
            });
            assertInstanceOf(IllegalStateException.class,
                    assertThrows(ExecutionException.class, () -> Await.result(failed, WAIT)).getCause());
            assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM sample", Integer.class));
        }
    }
}
