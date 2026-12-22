# Orders Service integration example

The library intentionally knows nothing about `orders.orders`. This guide
shows how the consuming Spring Boot service can compose the reusable modules
and implement its own domain inspector.

## Installation

Publish locally first using the [installation guide](../installation.md).
Add core, Spring and PostgreSQL as implementation for runtime inspection, or testImplementation for tests only. Add JPA and Hikari only where needed; use diagnostics-test-support with testImplementation for the concurrent test below.

## Test-support architecture in the consumer

```text
orders-service/
└── src/test/java/com/example/orders/
    ├── concurrency/
    │   └── ConcurrentTransactionInfrastructureTest.java
    └── support/
        └── OrderInspector.java
```

Remove the old monolithic DebugUtils after migrating imports. The service's
AbstractPostgreSqlIntegrationTest, repositories, domain entities and fixture
data stay local to that service. The library provides ConcurrentTransactionSupport,
Await, the inspectors and output strategies.

## Application-specific OrderInspector

```java
package com.example.orders.support;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

public final class OrderInspector {
    private final JdbcTemplate jdbc;

    public OrderInspector(JdbcTemplate jdbc) {
        this.jdbc = java.util.Objects.requireNonNull(jdbc);
    }

    public Optional<Map<String, Object>> inspectVersion(UUID id) {
        return jdbc.queryForList("""
            SELECT id, version, xmin::text AS xmin, xmax::text AS xmax,
                   ctid::text AS row_location
            FROM orders.orders WHERE id = ?
            """, id).stream().findFirst();
    }

    // Requires pgrowlocks. No row means the order is not visible to this session.
    public Optional<Map<String, Object>> inspectLock(UUID id) {
        return jdbc.queryForList("""
            SELECT o.id, o.version, o.ctid::text AS row_location,
                   r.locked_row IS NOT NULL AS is_locked,
                   r.locker::text AS locker,
                   r.multi,
                   r.xids::text AS transaction_ids,
                   r.modes::text AS lock_modes,
                   r.pids::text AS backend_pids,
                   pg_backend_pid() AS inspecting_backend_pid,
                   COALESCE(pg_backend_pid() = ANY(r.pids), false) AS locked_by_me
            FROM orders.orders o
            LEFT JOIN pgrowlocks('orders.orders') r ON o.ctid = r.locked_row
            WHERE o.id = ?
            """, id).stream().findFirst();
    }
}
```

The result uses Optional rather than assuming that a row exists. An observed
`is_locked=false` is not proof that no competing update can happen.

## Test independent sessions

```java
import static dev.javadiagnostics.testsupport.Await.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import java.util.concurrent.CyclicBarrier;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import dev.javadiagnostics.DebugPrinter;
import dev.javadiagnostics.concurrent.ConcurrencyInspector;
import dev.javadiagnostics.format.TableFormatter;
import dev.javadiagnostics.postgresql.PostgreSqlInspector;
import dev.javadiagnostics.testsupport.ConcurrentTransactionSupport;
import dev.javadiagnostics.spring.TransactionInspector;
import com.example.orders.config.AbstractPostgreSqlIntegrationTest;

@Timeout(30)
class ConcurrentTransactionInfrastructureTest
        extends AbstractPostgreSqlIntegrationTest {

    @Autowired PlatformTransactionManager transactionManager;
    @Autowired JdbcTemplate jdbcTemplate;

    @Test
    void shouldUseIndependentDatabaseSessions() throws Exception {
        var timeout = Duration.ofSeconds(10);
        var postgres = new PostgreSqlInspector(jdbcTemplate);
        var printer = new DebugPrinter(new TableFormatter(), System.out);
        var barrier = new CyclicBarrier(2);

        try (var concurrency = new ConcurrentTransactionSupport(transactionManager)) {
            var first = concurrency.submitInTransaction(() -> {
                var context = TransactionInspector.inspectTransactionContext(postgres::inspectSession);
                printer.print("TRANSACTION 1", context);
                barrier(barrier, timeout);
                return ((Number) context.database().get("backend_pid")).intValue();
            });
            var second = concurrency.submitInTransaction(() -> {
                var context = TransactionInspector.inspectTransactionContext(postgres::inspectSession);
                printer.print("TRANSACTION 2", context);
                barrier(barrier, timeout);
                return ((Number) context.database().get("backend_pid")).intValue();
            });
            int firstPid = result(first, timeout);
            int secondPid = result(second, timeout);
            printer.print("BARRIER", ConcurrencyInspector.inspectBarrier(barrier));
            assertNotEquals(firstPid, secondPid);
        }
    }
}
```

A CyclicBarrier ensures the transactions overlap; both hold their own
transaction-bound connection. Ensure your connection pool supports at least
two concurrent transactions (and another connection for a live observer).
The barrier is invoked exactly once per participant.

## Pessimistic locking

After an existing order is loaded with the application repository's
`@Lock(LockModeType.PESSIMISTIC_WRITE)` in an active transaction:

```java
var order = orderRepository.findByIdForUpdate(orderId).orElseThrow();
printer.print("JPA ENTITY", new JpaInspector(entityManager).inspectEntity(order));
printer.print("ROW LOCK", new OrderInspector(jdbcTemplate).inspectLock(orderId).orElseThrow());
printer.print("SESSION LOCKS", postgres.inspectLocks());
```

Use an independent observer connection to verify from a separate transaction:

```sql
BEGIN;
SELECT id FROM orders.orders WHERE id = 'REPLACE-WITH-ORDER-UUID'
FOR UPDATE NOWAIT;
-- Expected while another transaction holds a conflicting write lock:
-- SQLSTATE 55P03 (lock_not_available).
ROLLBACK;
```

Release the owning transaction and repeat: the query should now succeed if no
other lock conflicts. Finish with ROLLBACK. A plain SELECT can still read a
committed row version under MVCC. Do not run the NOWAIT probe in your owner
transaction, where reacquiring your own lock proves nothing.

## Optimistic locking

Use the service's JPA @Version column, reference the value before an update,
flush/commit the update and inspect the version again from an appropriate
transaction. A version increment and an expected stale-update exception are
stronger correctness checks than observing xmin/xmax/ctid alone.

```java
var orders = new OrderInspector(jdbcTemplate);
var before = orders.inspectVersion(orderId).orElseThrow();
// Run your normal service update, flush/commit, then inspect fresh state.
var after = orders.inspectVersion(orderId).orElseThrow();
printer.printFormatted("ORDER VERSION",
    new ComparisonFormatter().format("BEFORE", before, "AFTER", after));
```

The example assumes the schema, UUID identifier, and version column already
exist; adapt it for your service. No Orders Service SQL is shipped in the
generic published artifacts.

## Inspect ordinary service code

Within an active service method, call the same runtime inspectors directly or from a debugger. Use TraceSession to wrap selected operations and checkpoint your own safe variables. The example is not limited to test execution.
