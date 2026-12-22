# Optional test-support

Module: diagnostics-test-support. Package: dev.javadiagnostics.testsupport.

Only use these helpers when explicitly executing or coordinating test scenarios. Runtime inspection requires none of them. They are not a background monitoring mechanism.

## Await operations (not inspection)

| Method | Contract |
|---|---|
| `Await.result(future, timeout)` | Bounded Future.get; checked interrupt/execution/timeout exceptions |
| `Await.barrier(barrier, timeout)` | One bounded arrival; returns arrival index; wraps timeout, break or interruption in IllegalStateException |
| `Await.latch(latch, timeout)` | Bounded latch wait; IllegalStateException on timeout or interruption |

Barrier/latch interruption restores the interrupted flag. Always set a real test
timeout too. Future failures are propagated and never swallowed.


## Concurrent transaction execution

Construct `ConcurrentTransactionSupport(PlatformTransactionManager)` (optionally
with close timeout). It owns a named virtual-thread-per-task executor, not a
shared global pool.

| Method | Contract |
|---|---|
| `submit(Callable<T>)` | Submit without starting a Spring transaction |
| `submitInTransaction(Supplier<T>)` | Execute in an independent REQUIRES_NEW transaction |
| `submitInTransaction(int isolation, Supplier<T>)` | As above with explicit isolation |
| `executeInTransaction(int isolation, Supplier<T>)` | Synchronous REQUIRES_NEW on calling thread |
| `close()` | Interrupt outstanding tasks and wait a bounded time for termination |

```java
import static dev.javadiagnostics.testsupport.Await.result;
import dev.javadiagnostics.testsupport.ConcurrentTransactionSupport;
import java.time.Duration;
import org.springframework.transaction.TransactionDefinition;

try (var support = new ConcurrentTransactionSupport(transactionManager)) {
    var future = support.submitInTransaction(
        TransactionDefinition.ISOLATION_REPEATABLE_READ,
        () -> TransactionInspector.inspectTransaction()
    );
    var state = result(future, Duration.ofSeconds(5));
    assert state.active(); // captured while transaction was active
}
```

Unchecked exceptions in the callback cause rollback; Future retrieval exposes
the underlying failure as an ExecutionException. Successful tasks should be
awaited before closing the support. Interruption is cooperative: a stuck
database call may not terminate until server/client timeouts expire.
The connection pool must have enough capacity for simultaneous independent
transactions. Spring's imperative transaction context is thread-bound; virtual
threads do not automatically inherit the caller's transaction.

Reference: [Spring transaction management](https://docs.spring.io/spring-framework/reference/data-access/transaction.html).
