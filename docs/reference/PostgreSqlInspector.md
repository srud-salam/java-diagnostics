# PostgreSqlInspector

**Module:** `diagnostics-postgresql`  
**Package:** `dev.javadiagnostics.postgresql`

## Responsibility

Inspect PostgreSQL sessions, transactions, blocking and row/table locks.

## Usage

```java
var postgres = new PostgreSqlInspector(jdbcTemplate);
printer.print("BLOCKING", postgres.inspectBlockingSessions());
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Parameterized read-oriented diagnostic SQL, maps/lists; pgrowlocks needs explicit extension.

See the [detailed API guide](../api/postgresql.md) for method coverage and practical examples.
