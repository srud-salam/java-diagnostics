# Diagnosing bugs by evidence

| Problem | First inspection | Next step |
|---|---|---|
| Wrong value | ObjectInspector selected fields; SnapshotDiff or before/after comparison | Checkpoint inputs and outputs around the suspected operation |
| Unexpected path | TraceSession nested spans | Compare the timeline for success and failure cases |
| Runtime error | ExceptionInspector | Inspect cause chain and stack; reproduce with controlled input |
| Slow operation | TraceSession elapsed time | Compare several runs; use JFR or JMH for rigorous analysis |
| Blocked thread | ConcurrencyInspector and JvmInspector | Identify lock owner and waiting threads |
| Transaction not started | TransactionInspector and SpringInspector | Inspect within the actual service invocation and verify proxy traversal |
| Database update blocked | PostgreSqlInspector | Use independent monitoring session and inspect blocking PIDs |
| Pool exhausted | HikariInspector | Compare waiting borrowers with active/idle connections |
| Entity changed unexpectedly | JpaInspector + selective object fields | Verify loaded state, version, transaction and flush |
| Suspected memory leak | RuntimeInspector | Observe trends and use JFR/heap analysis; one heap sample cannot establish a leak |

## Debugging process

1. Reproduce the behaviour with safe, known inputs.
2. Place checkpoints near the suspected decision or state transition.
3. Capture only selected state and explicit diagnostic context.
4. Compare expected and actual values and execution ordering.
5. Investigate using the relevant domain inspector.
6. Add a regression test only after identifying the defect.

For example, a wrong total may come from a wrong quantity, a bad pricing rule or
an unexpected branch. Capture quantity and price at the input, and total after
the calculation. The timeline identifies ordering and duration; it does not
automatically diagnose the correct business rule.
