# HikariInspector

Module: `diagnostics-hikari`. Package: `dev.javadiagnostics.jdbc`.

`inspectPool(HikariDataSource)` returns pool name, running/closed state,
configured max/min sizes and timeouts, plus active, idle, total connections and
threads awaiting a connection. The nested metrics field is null when the pool
has not started. It does not borrow a connection or start a lazy pool.

```java
if (dataSource instanceof com.zaxxer.hikari.HikariDataSource hikari) {
    printer.print("CONNECTION POOL", HikariInspector.inspectPool(hikari));
}
```

A Spring proxy may wrap the Hikari DataSource; obtain the actual pool through
the supported DataSource unwrapping mechanism in your application. Do not cast
blindly. Counters are transient independent readings. Virtual threads can
outnumber the database connections, so inspect pool waiters separately from
PostgreSQL lock waiters.
