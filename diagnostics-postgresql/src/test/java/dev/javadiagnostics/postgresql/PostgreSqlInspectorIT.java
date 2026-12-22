package dev.javadiagnostics.postgresql;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_POSTGRES_TESTS", matches = "true")
@Timeout(120)
class PostgreSqlInspectorIT {
    @Test void inspectsActualRowLockAndIndependentSessions() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:16")) {
            pg.start();
            var ds = new DriverManagerDataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword());
            var observationDs = new DriverManagerDataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword());
            var jdbc = new JdbcTemplate(ds);
            var observer = new JdbcTemplate(observationDs);
            jdbc.execute("CREATE EXTENSION IF NOT EXISTS pgrowlocks");
            jdbc.execute("CREATE TABLE sample (id INT PRIMARY KEY, version INT NOT NULL)");
            jdbc.update("INSERT INTO sample VALUES (1, 0)");
            var owner = new PostgreSqlInspector(jdbc);
            var watcher = new PostgreSqlInspector(observer);
            assertEquals(true, watcher.inspectRowLocksExtension().get("installed"));
            var tx = new TransactionTemplate(new DataSourceTransactionManager(ds));
            tx.executeWithoutResult(status -> {
                jdbc.queryForObject("SELECT id FROM sample WHERE id=1 FOR UPDATE", Integer.class);
                int pid = ((Number) owner.inspectSession().get("backend_pid")).intValue();
                assertNotEquals(pid, watcher.inspectSession().get("backend_pid"));
                assertTrue(watcher.inspectTableLocks("public.sample").stream()
                        .anyMatch(row -> row.get("pid").equals(pid) && Boolean.TRUE.equals(row.get("granted"))));
                assertFalse(watcher.inspectRowLocks("public.sample").isEmpty());
                assertFalse(watcher.inspectTransactionLocks(pid).isEmpty());
                assertFalse(watcher.inspectAllLocks().isEmpty());
                assertTrue(watcher.inspectActivity().stream().anyMatch(row -> row.get("pid").equals(pid)));
                assertTrue(watcher.inspectTransactions().stream().anyMatch(row -> row.get("pid").equals(pid)));
                var error = assertThrows(DataAccessException.class,
                        () -> observer.queryForObject("SELECT id FROM sample WHERE id=1 FOR UPDATE NOWAIT", Integer.class));
                assertInstanceOf(SQLException.class, error.getMostSpecificCause());
                assertEquals("55P03", ((SQLException) error.getMostSpecificCause()).getSQLState());
            });
            assertTrue(watcher.inspectRowLocks("public.sample").isEmpty());
            assertEquals(1, observer.queryForObject("SELECT id FROM sample WHERE id=1 FOR UPDATE NOWAIT", Integer.class));

            // Observe a real wait from a third session. Return the waiter Future
            // before closing the owner transaction, then retrieve it after commit.
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var waiter = tx.execute(status -> {
                    jdbc.queryForObject("SELECT id FROM sample WHERE id=1 FOR UPDATE", Integer.class);
                    int ownerPid = ((Number) owner.inspectSession().get("backend_pid")).intValue();
                    var pending = executor.submit(() ->
                            new TransactionTemplate(new DataSourceTransactionManager(observationDs)).execute(other -> {
                                observer.execute("SET LOCAL lock_timeout = '10s'");
                                return observer.queryForObject("SELECT id FROM sample WHERE id=1 FOR UPDATE", Integer.class);
                            }));
                    long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
                    boolean found = false;
                    while (System.nanoTime() < deadline && !found) {
                        found = watcher.inspectBlockingSessions().stream()
                                .anyMatch(row -> Integer.valueOf(ownerPid).equals(row.get("blocking_pid")));
                        if (!found) {
                            try { Thread.sleep(25); }
                            catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                throw new IllegalStateException(e);
                            }
                        }
                    }
                    assertTrue(found, "Expected the second session to wait for the owner");
                    return pending;
                });
                assertEquals(1, waiter.get(5, TimeUnit.SECONDS));
            }
        }
    }
}
