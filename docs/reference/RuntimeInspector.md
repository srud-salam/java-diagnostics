# RuntimeInspector

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.jvm`

## Responsibility

Inspect memory, class-loading and garbage-collection counters.

## Example

```java
RuntimeInspector.inspectRuntime()
```

## Contract and limitations

An instantaneous snapshot; unsupported counters may use -1. No forced GC.

See [detailed API](../api/inspection.md) for method signatures and usage.
