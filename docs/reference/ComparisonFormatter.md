# ComparisonFormatter

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.format`

## Responsibility

Render two snapshots side by side.

## Usage

```java
String output = new ComparisonFormatter().format("BEFORE", before, "AFTER", after);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Returns a String, comparing top-level keys and showing missing separately from null.

See the [detailed API guide](../api/formatting.md) for method coverage and practical examples.
