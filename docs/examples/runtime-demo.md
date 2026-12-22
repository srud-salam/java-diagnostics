# Runtime learning example

An ordinary Java main program, no Spring or JUnit. Run from the project root:

```bash
./gradlew :diagnostics-core:jar
java --class-path diagnostics-core/build/libs/diagnostics-core-0.1.0-SNAPSHOT.jar examples/runtime-demo/RuntimeDemo.java
```

The sample creates a simple Counter, inspects its declared structure and private
state, increments its value and then intentionally attempts an invalid increment.
The exception is handled by the example. Compare the before/after value,
inspect the cause and stack frames, and view the trace in both concise and detailed
format. Change the example quantity and observe exactly which outcomes change.

See [source](../../examples/runtime-demo/RuntimeDemo.java),
[general inspection](../api/inspection.md) and [tracing](../api/tracing.md).
