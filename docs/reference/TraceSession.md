# TraceSession

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.trace`

## Responsibility

Record explicit execution scopes, checkpoints and failures.

## Example

```java
trace.observe("calculate", () -> calculateTotal())
```

## Contract and limitations

Original result or exception retained; bounded session and per-thread nesting. No automatic instrumentation.

See [detailed API](../api/tracing.md) for method signatures and usage.
