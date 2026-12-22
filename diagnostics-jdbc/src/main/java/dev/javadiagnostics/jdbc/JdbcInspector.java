package dev.javadiagnostics.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;

/** Inspect an existing connection; never obtains, commits, rolls back, or closes it. */
public final class JdbcInspector {
    private JdbcInspector() {}
    public record ConnectionSnapshot(String type, int identity, boolean closed, Boolean autoCommit,
            Boolean readOnly, String catalog, String schema, Integer isolationLevel, String isolationName,
            Integer networkTimeout) {}
    public record DataSourceSnapshot(String type, int identity) {}
    public static ConnectionSnapshot inspectConnection(Connection connection) throws SQLException {
        String type = connection.getClass().getName();
        int identity = System.identityHashCode(connection);
        if (connection.isClosed())
            return new ConnectionSnapshot(type, identity, true, null, null, null, null, null, null, null);
        int isolation = connection.getTransactionIsolation();
        return new ConnectionSnapshot(type, identity, false, connection.getAutoCommit(), connection.isReadOnly(),
                connection.getCatalog(), connection.getSchema(), isolation, isolationName(isolation),
                connection.getNetworkTimeout());
    }
    public static DataSourceSnapshot inspectDataSource(DataSource source) {
        return new DataSourceSnapshot(source.getClass().getName(), System.identityHashCode(source));
    }
    private static String isolationName(int isolation) {
        return switch (isolation) {
            case Connection.TRANSACTION_NONE -> "NONE";
            case Connection.TRANSACTION_READ_UNCOMMITTED -> "READ_UNCOMMITTED";
            case Connection.TRANSACTION_READ_COMMITTED -> "READ_COMMITTED";
            case Connection.TRANSACTION_REPEATABLE_READ -> "REPEATABLE_READ";
            case Connection.TRANSACTION_SERIALIZABLE -> "SERIALIZABLE";
            default -> "UNKNOWN (" + isolation + ")";
        };
    }
}
