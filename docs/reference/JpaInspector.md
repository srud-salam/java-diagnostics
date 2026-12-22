# JpaInspector

**Module:** `diagnostics-jpa`  
**Package:** `dev.javadiagnostics.jpa`

## Responsibility

Inspect a persistence context and an entity identifier, version and lock mode.

## Usage

```java
var snapshot = new JpaInspector(entityManager).inspectEntity(order);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Entity snapshot; version only if loaded; lock mode only for managed entity in joined transaction.

See the [detailed API guide](../api/jpa.md) for method coverage and practical examples.
