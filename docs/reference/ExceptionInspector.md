# ExceptionInspector

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.inspect`

## Responsibility

Capture the bounded cause chain and stack frames of a failure.

## Example

```java
ExceptionInspector.inspectException(exception)
```

## Contract and limitations

Messages excluded by default; opt in deliberately, and review sensitive values.

See [detailed API](../api/inspection.md) for method signatures and usage.
