# Await

**Module:** `diagnostics-test-support`  
**Package:** `dev.javadiagnostics.testsupport`

## Responsibility

Provide bounded synchronization operations, separate from observation.

## Usage

```java
Await.barrier(barrier, Duration.ofSeconds(5));
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

result returns task result; barrier returns arrival index; latch returns void. Always call one time for each intended coordination operation.

See the [detailed API guide](../api/test-support.md) for method coverage and practical examples.
