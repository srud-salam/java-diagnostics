package dev.javadiagnostics.jdbc;

import com.zaxxer.hikari.HikariDataSource;

/** Connection-pool diagnostics. Does not borrow a connection or start a lazy pool. */
public final class HikariInspector {
    private HikariInspector() {}
    public record Metrics(int activeConnections, int idleConnections, int totalConnections, int threadsAwaitingConnection) {}
    public record PoolSnapshot(JdbcInspector.DataSourceSnapshot dataSource, String poolName, boolean running,
            boolean closed, int maximumPoolSize, int minimumIdle, long connectionTimeout,
            long idleTimeout, long maxLifetime, Metrics metrics) {}
    public static PoolSnapshot inspectPool(HikariDataSource pool) {
        var bean = pool.getHikariPoolMXBean();
        var metrics = bean == null ? null : new Metrics(bean.getActiveConnections(), bean.getIdleConnections(),
                bean.getTotalConnections(), bean.getThreadsAwaitingConnection());
        return new PoolSnapshot(JdbcInspector.inspectDataSource(pool), pool.getPoolName(), pool.isRunning(),
                pool.isClosed(), pool.getMaximumPoolSize(), pool.getMinimumIdle(), pool.getConnectionTimeout(),
                pool.getIdleTimeout(), pool.getMaxLifetime(), metrics);
    }
}
