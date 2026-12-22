# JvmInspector

Module: `diagnostics-core`. Package: `dev.javadiagnostics.jvm`.

| Method | Result |
|---|---|
| `inspectStackTrace(Thread)` | Immutable list of stack frame strings |
| `inspectAllThreads()` | Thread snapshots sorted by ID of live platform threads |
| `inspectJvmThreads()` | Live, daemon, peak and total-started platform-thread counts |
| `inspectDeadlocks()` | Detection flag, IDs and per-thread owner/lock/stack details |

```java
import dev.javadiagnostics.jvm.JvmInspector;
printer.print("JVM THREADS", JvmInspector.inspectJvmThreads());
printer.print("DEADLOCKS", JvmInspector.inspectDeadlocks());
```

ManagementFactory's ThreadMXBean detects supported JVM monitor and ownable
synchronizer deadlocks among platform threads. It is not a database lock
detector and does not guarantee detection of virtual-thread deadlocks.
A null MXBean result means no supported deadlock was detected at inspection
time. Stack collection incurs work and may reveal internal package names.
Use `ConcurrencyInspector.inspectThread(virtualThread)` for a known virtual
thread. See [Java Thread API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Thread.html)
and [ThreadMXBean](https://docs.oracle.com/en/java/javase/21/docs/api/java.management/java/lang/management/ThreadMXBean.html).
