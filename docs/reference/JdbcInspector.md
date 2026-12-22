# JdbcInspector

**Module:** `diagnostics-jdbc`  
**Package:** `dev.javadiagnostics.jdbc`

## Responsibility

Inspect a JDBC connection or generic DataSource without taking ownership.

## Usage

```java
var snapshot = JdbcInspector.inspectConnection(connection);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Connection snapshot may throw SQLException; never closes/commits a supplied connection.

See the [detailed API guide](../api/jdbc.md) for method coverage and practical examples.
