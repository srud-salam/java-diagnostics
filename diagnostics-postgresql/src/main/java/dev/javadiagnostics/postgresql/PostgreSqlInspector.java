package dev.javadiagnostics.postgresql;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * SQL diagnostics for PostgreSQL 14+. JdbcTemplate uses the caller's Spring-bound connection
 * when configured with the transaction manager's DataSource. Use an independent connection to observe blocking.
 */
public final class PostgreSqlInspector {
    private final JdbcTemplate jdbc;
    public PostgreSqlInspector(JdbcTemplate jdbc) { this.jdbc = Objects.requireNonNull(jdbc); }

    public Map<String, Object> inspectSession() {
        return jdbc.queryForMap("""
                SELECT pg_backend_pid() AS backend_pid, current_database() AS database_name,
                       current_user AS database_user, session_user, current_schema() AS schema_name,
                       pg_current_xact_id_if_assigned()::text AS transaction_id,
                       current_setting('transaction_isolation') AS isolation_level,
                       current_setting('transaction_read_only') AS read_only,
                       current_setting('lock_timeout') AS lock_timeout,
                       current_setting('statement_timeout') AS statement_timeout,
                       transaction_timestamp(), statement_timestamp(), clock_timestamp()
                """);
    }
    private static final String LOCK_COLUMNS = """
            SELECT l.pid, l.locktype, l.mode, l.granted, l.relation::regclass::text AS relation,
                   l.transactionid::text AS transaction_id, l.virtualtransaction,
                   l.page, l.tuple, l.waitstart, pg_blocking_pids(l.pid)::text AS blocking_pids
            FROM pg_locks l
            """;
    public List<Map<String, Object>> inspectLocks() {
        return jdbc.queryForList(LOCK_COLUMNS + """
                WHERE l.pid = pg_backend_pid()
                ORDER BY l.granted, l.locktype, l.mode
                """);
    }
    public List<Map<String, Object>> inspectAllLocks() {
        return jdbc.queryForList(LOCK_COLUMNS + """
                JOIN pg_stat_activity a ON a.pid = l.pid
                WHERE a.datname = current_database()
                ORDER BY l.granted, l.pid, l.locktype
                """);
    }
    public List<Map<String, Object>> inspectTransactionLocks(int backendPid) {
        return jdbc.queryForList(LOCK_COLUMNS + """
                JOIN pg_stat_activity a ON a.pid = l.pid
                WHERE l.pid = ? AND a.datname = current_database()
                ORDER BY l.granted, l.locktype, l.mode
                """, backendPid);
    }
    public List<Map<String, Object>> inspectTableLocks(String qualifiedTable) {
        return jdbc.queryForList(LOCK_COLUMNS + """
                WHERE l.relation = to_regclass(?) AND l.database =
                    (SELECT oid FROM pg_database WHERE datname = current_database())
                ORDER BY l.granted, l.pid, l.locktype
                """, qualifiedTable);
    }
    public List<Map<String, Object>> inspectActivity() {
        return jdbc.queryForList("""
                SELECT pid, usename, application_name, state, wait_event_type, wait_event,
                       backend_xid::text AS transaction_id, xact_start, query_start, state_change,
                       pg_blocking_pids(pid)::text AS blocking_pids, query
                FROM pg_stat_activity
                WHERE datname = current_database() AND pid <> pg_backend_pid()
                ORDER BY xact_start NULLS LAST, pid
                """);
    }
    public List<Map<String, Object>> inspectTransactions() {
        return jdbc.queryForList("""
                SELECT pid, usename, application_name, state, backend_xid::text AS transaction_id,
                       backend_xmin::text AS transaction_xmin, xact_start,
                       (clock_timestamp() - xact_start)::text AS transaction_age,
                       wait_event_type, wait_event, pg_blocking_pids(pid)::text AS blocking_pids, query
                FROM pg_stat_activity
                WHERE datname = current_database() AND xact_start IS NOT NULL AND pid <> pg_backend_pid()
                ORDER BY xact_start
                """);
    }
    public List<Map<String, Object>> inspectBlockingSessions() {
        return jdbc.queryForList("""
                SELECT blocked.pid AS blocked_pid, blocked.usename AS blocked_user,
                       blocked.query AS blocked_query, blocked.wait_event_type, blocked.wait_event,
                       b.pid AS blocking_pid, blocker.usename AS blocking_user,
                       blocker.state AS blocking_state, blocker.query AS blocking_query,
                       blocker.xact_start AS blocking_transaction_start
                FROM pg_stat_activity blocked
                CROSS JOIN LATERAL unnest(pg_blocking_pids(blocked.pid)) AS b(pid)
                LEFT JOIN pg_stat_activity blocker ON blocker.pid = b.pid
                WHERE blocked.datname = current_database()
                ORDER BY blocked.pid, b.pid
                """);
    }
    public List<Map<String, Object>> inspectRowLocks(String qualifiedTable) {
        // Requires pgrowlocks installed and visible on search_path. Parameter is data, not interpolated SQL.
        return jdbc.queryForList("""
                SELECT locked_row::text AS locked_row, locker::text AS locker, multi,
                       xids::text AS transaction_ids, modes::text AS lock_modes, pids::text AS backend_pids
                FROM pgrowlocks(?)
                """, qualifiedTable);
    }
    public Map<String, Object> inspectRowLocksExtension() {
        return jdbc.queryForMap("""
                SELECT EXISTS(SELECT 1 FROM pg_available_extensions WHERE name = 'pgrowlocks') AS available,
                       EXISTS(SELECT 1 FROM pg_extension WHERE extname = 'pgrowlocks') AS installed
                """);
    }
}
