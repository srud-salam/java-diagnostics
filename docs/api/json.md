# JsonFormatter

Module: `diagnostics-json`. Package: `dev.javadiagnostics.format`.

Constructor: `JsonFormatter(JsonMapper mapper)`. Implements DebugFormatter
with Jackson 3 (`tools.jackson.databind.json.JsonMapper`).

```java
var mapper = tools.jackson.databind.json.JsonMapper.builder().build();
var formatter = new JsonFormatter(mapper);
var printer = new DebugPrinter(formatter, System.out);
printer.print("THREAD", ConcurrencyInspector.inspectCurrentThread());
```

The supplied mapper handles a normalized snapshot, with no arbitrary bean
serialization. This prevents automatic traversal of a managed entity's
properties but does not make data automatically safe to publish.
Choose an application mapper with suitable configuration and redact sensitive
snapshot fields before rendering. JSON serialization failures propagate.
