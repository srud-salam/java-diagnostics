# TimelineFormatter

**Module:** `diagnostics-core`  
**Package:** `dev.javadiagnostics.format`

## Responsibility

Render a compact elapsed-time execution timeline.

## Example

```java
new TimelineFormatter().format(trace.snapshot())
```

## Contract and limitations

A String with sequence, event, thread/span/parent, duration and label; requires a TraceSession.Snapshot.

See [detailed API](../api/tracing.md) for method signatures and usage.
