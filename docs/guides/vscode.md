# Using Java Diagnostics in VS Code

Add diagnostics-core as implementation to inspect an ordinary application, or
testImplementation when debugging tests only. Import inspector classes in your
application, or use a fully qualified name in the Debug Console. Select the stack
frame that contains the objects of interest.

| Debug Console expression | Observation |
|---|---|
| ClassInspector.inspectClass(orderService.getClass()) | Type and method structure |
| ObjectInspector.inspectFields(order, "status", "version") | Explicit private or public fields |
| ConcurrencyInspector.inspectCurrentThread() | Current thread |
| RuntimeInspector.inspectRuntime() | Heap, class loading, GC |
| TransactionInspector.inspectTransaction() | Current Spring transaction |
| SpringInspector.inspectProxy(orderService) | Spring proxy flags and target class |
| postgres.inspectBlockingSessions() | Database blocking |
| new TableFormatter().format(snapshot) | Readable returned String |
| new TimelineFormatter().format(trace.snapshot()) | Explicit trace timeline |

Set breakpoints in a normal service method, main program, worker thread or test.
A debugger cannot automatically evaluate all expressions; compiled inspector
methods can avoid generic/autoboxing expression-evaluator limitations. Select
the appropriate stack frame. Inspect from the transaction's owning thread; use
an independent observer for blocked database connections.

Avoid repeating actions to create debugging output: don't call update(), await(),
lock() or submit() again just to inspect them. Use the inspection method or
the snapshot you captured. Reading a private field is explicitly opt-in and
some JVM module boundaries prevent access. Watch expressions may re-evaluate
on each debugger stop and may change application timing; use them judiciously.
Pause-time can inflate elapsed tracing and lock-holding duration. Never infer
production timing from a suspended debugger.
