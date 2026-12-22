package com.example.orders.support;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

public final class OrderInspector {
    private final JdbcTemplate jdbc;

    public OrderInspector(JdbcTemplate jdbc) {
        this.jdbc = java.util.Objects.requireNonNull(jdbc);
    }

    public Optional<Map<String, Object>> inspectVersion(UUID id) {
        return jdbc.queryForList("""
            SELECT id, version, xmin::text AS xmin, xmax::text AS xmax,
                   ctid::text AS row_location
            FROM orders.orders WHERE id = ?
            """, id).stream().findFirst();
    }

    // Requires pgrowlocks. No row means the order is not visible to this session.
    public Optional<Map<String, Object>> inspectLock(UUID id) {
        return jdbc.queryForList("""
            SELECT o.id, o.version, o.ctid::text AS row_location,
                   r.locked_row IS NOT NULL AS is_locked,
                   r.locker::text AS locker,
                   r.multi,
                   r.xids::text AS transaction_ids,
                   r.modes::text AS lock_modes,
                   r.pids::text AS backend_pids,
                   pg_backend_pid() AS inspecting_backend_pid,
                   COALESCE(pg_backend_pid() = ANY(r.pids), false) AS locked_by_me
            FROM orders.orders o
            LEFT JOIN pgrowlocks('orders.orders') r ON o.ctid = r.locked_row
            WHERE o.id = ?
            """, id).stream().findFirst();
    }
}
