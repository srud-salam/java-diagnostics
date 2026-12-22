# JvmInspector

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.jvm`

## Responsibility

Inspect JVM platform threads, stack traces and supported deadlocks.

## Usage

```java
var deadlocks = JvmInspector.inspectDeadlocks();
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Records, lists and current platform-thread metrics; not a PostgreSQL or virtual-thread deadlock detector.

See the [detailed API guide](../api/jvm.md) for method coverage and practical examples.
