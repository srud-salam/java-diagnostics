# ConcurrencyInspector

Module: `diagnostics-core`. Package: `dev.javadiagnostics.concurrent`.

Inspectors are static and return typed records. They do not call `get()`,
`await()`, `lock()`, `release()` or `countDown()` on the supplied object.

| Method | Snapshot / key fields |
|---|---|
| `inspectThread(Thread)` | ThreadSnapshot: name, id, state, alive, virtual, daemon, priority, interrupted, group |
| `inspectCurrentThread()` | ThreadSnapshot of calling thread |
| `inspectFuture(Future<?>)` | FutureSnapshot: type, state, done, cancelled |
| `inspectCompletableFuture(CompletableFuture<?>)` | Base future, exceptional completion, dependent count |
| `inspectExecutor(ExecutorService)` | type, shutdown, terminated, optional PoolSnapshot |
| `inspectBarrier(CyclicBarrier)` | parties, waiting, remaining, broken |
| `inspectLatch(CountDownLatch)` | remaining count and released flag |
| `inspectSemaphore(Semaphore)` | available permits, fairness, queue estimates |
| `inspectReentrantLock(ReentrantLock)` | locked, fairness, current-thread ownership and hold count, queue estimates |
| `inspectReadWriteLock(ReentrantReadWriteLock)` | global reader count; writer state, current-thread holds, queue estimates |

```java
import static dev.javadiagnostics.concurrent.ConcurrencyInspector.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.CyclicBarrier;

var barrier = new CyclicBarrier(2);
var before = inspectBarrier(barrier);
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    var future = executor.submit(() -> {
        barrier.await(5, TimeUnit.SECONDS);
        return inspectCurrentThread();
    });
    barrier.await(5, TimeUnit.SECONDS); // exactly one arrival per participant
    var worker = future.get(5, TimeUnit.SECONDS);
    assert worker.virtual();
}
```

## Interpretation

A Future can be RUNNING before the task has started; state is a snapshot. An
unstarted executor may have zero workers. Wrapped executors and virtual-thread
per-task executors do not expose ThreadPoolExecutor metrics, so `pool=null` is
expected. Barrier waiting normally goes from one to zero when the second party
trips a two-party barrier. Lock hold count and ownership concern the inspector's
calling thread. Queue sizes are estimates; use explicit coordination, not polling
these snapshots, for correctness. A debugger may suspend other threads and
affect the observed states.

For optional test coordination, see [test-support](test-support.md).
