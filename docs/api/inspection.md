# General code inspection

Module: diagnostics-core. Packages: dev.javadiagnostics.inspect and
dev.javadiagnostics.jvm. No framework or debugger required.

| Method | Observations |
|---|---|
| ClassInspector.inspectClass(Class<?>) | Declared fields, methods, constructors, superclass, interfaces, annotations, modifiers |
| ObjectInspector.inspectObject(Object) | Type, identity hash and array length; no recursive traversal |
| ObjectInspector.inspectFields(Object, String...) | Explicitly selected instance fields; type, read status, safe scalar/identity |
| ExceptionInspector.inspectException(Throwable) | Bounded cause chain, stack frames and suppressed count, no messages |
| ExceptionInspector.inspectException(Throwable, boolean) | Optional message capture |
| RuntimeInspector.inspectRuntime() | JVM version/name, uptime, processor count, heap/nonheap, classes and GC counters |

```java
var structure = ClassInspector.inspectClass(OrderService.class);
var before = ObjectInspector.inspectFields(order, "status", "version");
printer.print("BEFORE", before);
// Execute normal business operation.
var after = ObjectInspector.inspectFields(order, "status", "version");
printer.printFormatted("CHANGES",
    new ComparisonFormatter().format("BEFORE", before, "AFTER", after));
```

Private field reads are attempted only for selected fields with permitted JVM
access. Missing, static, inaccessible and sensitive-looking fields are marked
with statuses; getters and arbitrary toString methods are not invoked. Nested
unknown objects are represented by identity rather than traversal. Strings are
truncated at 256 characters, and at most 64 field names are accepted. Name-based
redaction is heuristic; do not select customer, payment or credential fields.
Fields in the runtime class take precedence over shadowed superclass fields.

Class metadata may require class resolution; it is not source-code parsing.
Identity hash codes are not unique globally. Heap stats are instantaneous;
GC counters may be -1 when unsupported. Exception inspection shows suppressed
counts, not a recursive suppressed chain; a maximum of 12 causes and 32 frames
per cause are recorded. Custom Throwable implementations may override getters;
capture only exceptions you trust.

## Structural differences

Use SnapshotDiff.compare(before, after) for up to 256 added, removed or changed field/index paths, and ComparisonFormatter for presentation. Compare captured snapshots rather than the same mutable object. See [SnapshotDiff](../reference/SnapshotDiff.md).
