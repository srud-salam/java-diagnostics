# HikariInspector

**Module:** `diagnostics-hikari`  
**Package:** `dev.javadiagnostics.jdbc`

## Responsibility

Inspect Hikari configuration and pool counters.

## Usage

```java
var pool = HikariInspector.inspectPool(hikariDataSource);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Typed pool snapshot; null metrics when not running; does not borrow a connection.

See the [detailed API guide](../api/hikari.md) for method coverage and practical examples.
