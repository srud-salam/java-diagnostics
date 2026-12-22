# SpringInspector

**Module:** `diagnostics-spring`  
**Package:** `dev.javadiagnostics.spring`

## Responsibility

Inspect runtime AOP proxy and Spring bean metadata.

## Example

```java
SpringInspector.inspectProxy(orderService)
```

## Contract and limitations

No target business method call, bean creation or automatic advisor interception.

See [detailed API](../api/spring.md) for method signatures and usage.
