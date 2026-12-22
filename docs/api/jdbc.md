# JdbcInspector

Module: `diagnostics-jdbc`. Package: `dev.javadiagnostics.jdbc`.

`inspectConnection(Connection)` returns type, identity, closed, auto-commit,
read-only, catalog, schema, transaction isolation name/code and network timeout.
When closed, live properties are null. JDBC getter failures propagate as
SQLException rather than producing a false healthy snapshot.

`inspectDataSource(DataSource)` returns type and identity. It does not obtain
a connection. Pool-specific metrics belong to HikariInspector.

```java
// If the current transaction owns a connection, let Spring manage its lifetime.
var connection = org.springframework.jdbc.datasource.DataSourceUtils.getConnection(dataSource);
try {
    printer.print("JDBC CONNECTION", JdbcInspector.inspectConnection(connection));
} finally {
    org.springframework.jdbc.datasource.DataSourceUtils.releaseConnection(connection, dataSource);
}
```

In non-Spring code, use try-with-resources for a connection you explicitly
borrow and own. Never close a transaction-bound connection directly.
The inspector does not borrow, commit, rollback, change isolation or close a connection.
Some JDBC getters may execute driver work; inspect in a controlled environment.
