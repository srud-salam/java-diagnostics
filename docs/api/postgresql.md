# PostgreSqlInspector

Module: `diagnostics-postgresql`. Package: `dev.javadiagnostics.postgresql`.
Targets PostgreSQL 14+ (container test uses PostgreSQL 16).

```java
var postgres = new PostgreSqlInspector(jdbcTemplate);
printer.print("SESSION", postgres.inspectSession());
printer.print("TABLE LOCKS", postgres.inspectTableLocks("orders.orders"));
printer.print("BLOCKING", postgres.inspectBlockingSessions());
```

| Method | Meaning |
|---|---|
| `inspectSession()` | backend PID, role, database/schema, assigned xid, isolation, read-only, timeouts, timestamps |
| `inspectLocks()` | locks held or requested by inspecting session |
| `inspectAllLocks()` | locks belonging to live sessions within current database |
| `inspectTransactionLocks(pid)` | locks for the given live backend in current database |
| `inspectTableLocks(qualifiedTable)` | relation-associated locks, including tuple entries when exposed |
| `inspectActivity()` | other sessions, SQL, state, wait event and blocking pids |
| `inspectTransactions()` | other active transactions, transaction age and xmin |
| `inspectBlockingSessions()` | blocked/backend-to-blocker pairs |
| `inspectRowLocks(qualifiedTable)` | visible locked tuple locations via pgrowlocks |
| `inspectRowLocksExtension()` | whether extension is available and installed |

All methods use parameterized SQL where inputs are needed. No dynamic
identifier interpolation. Table names are values resolved by PostgreSQL.
Rows return flexible maps; PostgreSQL arrays used by these queries are cast
to text. Prepared transactions without a live session are outside the live-session
lock list; blocker PID zero can represent a prepared transaction.

## Extension setup

Connect to your test database using a privileged role:

```sql
CREATE EXTENSION IF NOT EXISTS pgrowlocks;
SELECT extname FROM pg_extension WHERE extname = 'pgrowlocks';
```

The application role needs permission to inspect the table, and the extension
function must be on its search path. Extension installation is per database.
Do not grant production monitoring permissions indiscriminately. Some activity
fields are restricted to the same role, superusers, or roles with appropriate
statistics permissions such as pg_read_all_stats.

## Interpretation

- `granted=true` indicates a lock was granted, not necessarily a row write lock.
- `granted=false` and `pg_blocking_pids` diagnose contention.
- PostgreSQL row locks are stored in row headers; held row locks need not
  appear directly as tuple entries in pg_locks.
- An xid can be null even with an active transaction; this inspector deliberately
  uses pg_current_xact_id_if_assigned, not the function that assigns a new xid.
- pgrowlocks can scan a table, may block behind incompatible table locks, and
  cannot promise a consistent snapshot under concurrent updates. Join ctid to
  a visible row only as a diagnostic; ctid can change and is not an ID.
- An empty row-lock result does not prove the absence of every possible lock.
- Use a separate observer connection (and enough pool capacity) to monitor
  a blocked worker. Running on the worker's bound connection lets you inspect
  that worker's own session, but a blocked connection cannot run another query.
- Queries are read-only in intent but can influence timing and database state.
  Prefer short transactions and configure statement/lock timeouts.

Official references:
[pg_locks](https://www.postgresql.org/docs/current/view-pg-locks.html),
[pg_stat_activity](https://www.postgresql.org/docs/current/monitoring-stats.html),
[pgrowlocks](https://www.postgresql.org/docs/current/pgrowlocks.html),
[explicit locking](https://www.postgresql.org/docs/current/explicit-locking.html).
