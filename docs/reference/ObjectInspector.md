# ObjectInspector

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.inspect`

## Responsibility

Inspect object identity or selected instance fields.

## Example

```java
ObjectInspector.inspectFields(order, "status", "version")
```

## Contract and limitations

Explicit field allowlist; statuses for missing, inaccessible, static and redacted fields. No arbitrary getter invocation.

See [detailed API](../api/inspection.md) for method signatures and usage.
