# Class reference

One Markdown page per class, with links to detailed API signatures, semantics and examples.

- [ConcurrencyInspector](ConcurrencyInspector.md) — Collect Java concurrency state without coordinating tasks.
- [Await](Await.md) — Provide bounded synchronization operations, separate from observation.
- [JvmInspector](JvmInspector.md) — Inspect JVM platform threads, stack traces and supported deadlocks.
- [DebugPrinter](DebugPrinter.md) — Render a supplied snapshot and write a timestamped block to a destination.
- [DebugFormatter](DebugFormatter.md) — Define the pluggable single-snapshot formatting strategy.
- [SnapshotValues](SnapshotValues.md) — Normalize public diagnostic records and known scalar/collection values.
- [TableFormatter](TableFormatter.md) — Create human-readable nested key/value output.
- [ComparisonFormatter](ComparisonFormatter.md) — Render two snapshots side by side.
- [JsonFormatter](JsonFormatter.md) — Render normalized snapshots using an injected Jackson 3 mapper.
- [TransactionInspector](TransactionInspector.md) — Inspect current-thread Spring transactional state and bound resources.
- [ConcurrentTransactionSupport](ConcurrentTransactionSupport.md) — Own virtual-thread executor and create independent Spring transactions.
- [JdbcInspector](JdbcInspector.md) — Inspect a JDBC connection or generic DataSource without taking ownership.
- [HikariInspector](HikariInspector.md) — Inspect Hikari configuration and pool counters.
- [JpaInspector](JpaInspector.md) — Inspect a persistence context and an entity identifier, version and lock mode.
- [PostgreSqlInspector](PostgreSqlInspector.md) — Inspect PostgreSQL sessions, transactions, blocking and row/table locks.
- [OrderInspector](OrderInspector.md) — Inspect application-specific order version and row lock.

- [ClassInspector](ClassInspector.md) — Inspect declared class metadata without calling business methods.

- [ObjectInspector](ObjectInspector.md) — Inspect object identity or selected instance fields.

- [ExceptionInspector](ExceptionInspector.md) — Capture the bounded cause chain and stack frames of a failure.

- [RuntimeInspector](RuntimeInspector.md) — Inspect memory, class-loading and garbage-collection counters.

- [TraceSession](TraceSession.md) — Record explicit execution scopes, checkpoints and failures.

- [TimelineFormatter](TimelineFormatter.md) — Render a compact elapsed-time execution timeline.

- [SpringInspector](SpringInspector.md) — Inspect runtime AOP proxy and Spring bean metadata.

- [SnapshotDiff](SnapshotDiff.md) — Compare two snapshots by field or index path.
