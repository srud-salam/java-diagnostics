# TransactionInspector

Module: `diagnostics-spring`. Package: `dev.javadiagnostics.spring`.

## Inspection

| Method | Contract |
|---|---|
| `inspectTransaction()` | actual transaction active, synchronization active, name, read-only, isolation, current thread ID, resource count |
| `inspectTransactionResources()` | immutable resource type and identity list (no live references) |
| `inspectTransactionContext(Supplier<T>)` | compose a supplied database snapshot with Java thread, Spring state and resources |

```java
var snapshot = TransactionInspector.inspectTransactionContext(postgres::inspectSession);
printer.print("TRANSACTION", snapshot);
```

The database supplier runs first because lazy connection acquisition can bind a
resource. A null isolation means no explicit isolation level is available;
use the actual database session to verify the server's isolation. Inspection
must run inside the worker transaction on its owning thread. Outside that
transaction a supplier may use a fresh session.

See [test-support execution](test-support.md) for intentionally starting and coordinating test transactions.
