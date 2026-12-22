# DebugFormatter

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.format`

## Responsibility

Define the pluggable single-snapshot formatting strategy.

## Usage

```java
DebugFormatter compact = value -> new TableFormatter().format(value).strip();
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

String format(Object snapshot). Keep custom formatters free from database/context inspection.

See the [detailed API guide](../api/formatting.md) for method coverage and practical examples.
