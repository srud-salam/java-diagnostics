# ClassInspector

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.inspect`

## Responsibility

Inspect declared class metadata without calling business methods.

## Example

```java
ClassInspector.inspectClass(OrderService.class)
```

## Contract and limitations

Declared fields, constructors and method signatures; superclass and interfaces; not source or automatic execution tracking.

See [detailed API](../api/inspection.md) for method signatures and usage.
