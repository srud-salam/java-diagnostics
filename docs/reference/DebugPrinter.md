# DebugPrinter

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics`

## Responsibility

Render a supplied snapshot and write a timestamped block to a destination.

## Usage

```java
var printer = new DebugPrinter(new TableFormatter(), System.out);
printer.print("THREAD", ConcurrencyInspector.inspectCurrentThread());
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

print and printFormatted return void. Inject PrintStream and optional Clock, not a global logger.

See the [detailed API guide](../api/formatting.md) for method coverage and practical examples.
