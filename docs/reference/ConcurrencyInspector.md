# ConcurrencyInspector

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.concurrent`

## Responsibility

Collect Java concurrency state without coordinating tasks.

## Usage

```java
var snapshot = ConcurrencyInspector.inspectBarrier(barrier);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Public records for threads, futures, executors, barriers, latches, semaphores and locks. Queue/ownership readings are transient.

See the [detailed API guide](../api/concurrency.md) for method coverage and practical examples.
