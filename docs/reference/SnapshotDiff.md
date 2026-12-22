# SnapshotDiff

**Module:** diagnostics-core  
**Package:** dev.javadiagnostics.inspect

Compare two detached snapshots recursively and report differences by field/index path.

```java
var before = ObjectInspector.inspectFields(order, "status", "version");
// Run a selected application operation.
var after = ObjectInspector.inspectFields(order, "status", "version");
printer.print("CHANGED FIELDS", SnapshotDiff.compare(before, after));
```

Returns up to 256 ADDED, REMOVED or CHANGED entries and a truncation flag.
The comparison operates on normalized diagnostic values, so original runtime
values omitted by normalization are not examined. Lists are compared by index,
not by domain ID. Capture before/after snapshots at their intended points;
do not retain a mutable object and compare it to itself after mutation.

See [general inspection](../api/inspection.md).
