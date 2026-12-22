# TableFormatter

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.format`

## Responsibility

Create human-readable nested key/value output.

## Usage

```java
String output = new TableFormatter().format(snapshot);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Returns a String. Accepts public records, string-key maps, lists, arrays and scalar values.

See the [detailed API guide](../api/formatting.md) for method coverage and practical examples.
