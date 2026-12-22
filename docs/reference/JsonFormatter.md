# JsonFormatter

**Module:** `diagnostics-json`  
**Package:** `dev.javadiagnostics.format`

## Responsibility

Render normalized snapshots using an injected Jackson 3 mapper.

## Usage

```java
var json = new JsonFormatter(JsonMapper.builder().build()).format(snapshot);
```

Examples assume relevant objects and ordinary Java imports are available in your application or test.

## Contract and limitations

Returns pretty-printed JSON; serialization errors propagate. Avoid sensitive data and raw ORM objects.

See the [detailed API guide](../api/json.md) for method coverage and practical examples.
