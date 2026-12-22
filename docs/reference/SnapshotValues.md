# SnapshotValues

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.format`

## Responsibility

Normalize public diagnostic records and known scalar/collection values.

## Usage

```java
Object normalized = SnapshotValues.normalize(snapshot);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Maps/lists/scalars with circular, depth, size and node limits. Avoid live entities or collections with side effects.

See the [detailed API guide](../api/formatting.md) for method coverage and practical examples.
