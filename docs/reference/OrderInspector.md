# OrderInspector

**Module:** `consumer example`  
**Package:** `com.example.orders.support`

## Responsibility

Inspect application-specific order version and row lock.

## Usage

```java
var snapshot = new OrderInspector(jdbcTemplate).inspectLock(orderId);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Optional map (empty when row is not visible). This class belongs in your service, not a published generic module.

See the [detailed API guide](../examples/orders-service.md) for method coverage and practical examples.
