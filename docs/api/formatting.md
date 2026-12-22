# Formatting and output

Module: `diagnostics-core`. Packages: `dev.javadiagnostics` and
`dev.javadiagnostics.format`.

| Class | Contract |
|---|---|
| DebugFormatter | Functional strategy: format(snapshot) returns String |
| TableFormatter | Nested maps, public records, arrays and iterables |
| ComparisonFormatter | Side-by-side comparison of two public records/maps; missing fields distinct from null |
| SnapshotValues | Controlled normalization into scalar, list and map values; circular/deep references marked |
| DebugPrinter | Add context and write the rendered block to injected PrintStream |

```java
var printer = new DebugPrinter(new TableFormatter(), System.out);
var first = ConcurrencyInspector.inspectBarrier(barrier);
printer.print("BARRIER", first);
var second = ConcurrencyInspector.inspectBarrier(barrier);
printer.printFormatted("BEFORE/AFTER",
    new ComparisonFormatter().format("BEFORE", first, "AFTER", second));
```

A single print call per block reduces concurrency interleaving among callers
using the same PrintStream. The output includes timestamp, current thread name,
ID and virtual-thread status. Inject an alternative PrintStream / Clock for
deterministic tests. For debugger inspection return the snapshot or formatted
String; print methods return void.

Do not pass raw entities, unbounded streams, secrets, arbitrary live objects or
lazy collections. SnapshotValues does not walk arbitrary bean properties or call
unknown objects' toString methods. Public records are read through their public
accessors, so use simple data-only record implementations. Normalization caps depth at 16, container items at 128, total nodes at 2048, and ordinary strings at 1024 characters. Truncated data and cycles are marked.
