package dev.javadiagnostics.spring;

import dev.javadiagnostics.concurrent.ConcurrencyInspector;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.TransactionDefinition;

/** Reads only the transaction context bound to the calling thread. */
public final class TransactionInspector {
    private TransactionInspector() {}
    public record TransactionSnapshot(boolean active, boolean synchronizationActive, String name,
            boolean readOnly, Integer isolationLevel, String isolationName, long threadId, int boundResources) {}
    public record ResourceSnapshot(String keyType, int keyIdentity, String resourceType, int resourceIdentity) {}
    public record TransactionContext<T>(ConcurrencyInspector.ThreadSnapshot thread, TransactionSnapshot spring,
            List<ResourceSnapshot> resources, T database) {
        public TransactionContext { resources = List.copyOf(resources); }
    }
    public static TransactionSnapshot inspectTransaction() {
        Integer isolation = TransactionSynchronizationManager.getCurrentTransactionIsolationLevel();
        return new TransactionSnapshot(TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.isSynchronizationActive(),
                TransactionSynchronizationManager.getCurrentTransactionName(),
                TransactionSynchronizationManager.isCurrentTransactionReadOnly(), isolation,
                isolationName(isolation), Thread.currentThread().threadId(),
                TransactionSynchronizationManager.getResourceMap().size());
    }
    public static List<ResourceSnapshot> inspectTransactionResources() {
        return TransactionSynchronizationManager.getResourceMap().entrySet().stream()
                .map(entry -> new ResourceSnapshot(entry.getKey().getClass().getName(),
                        System.identityHashCode(entry.getKey()), entry.getValue().getClass().getName(),
                        System.identityHashCode(entry.getValue()))).toList();
    }
    public static <T> TransactionContext<T> inspectTransactionContext(Supplier<T> databaseInspection) {
        // Capture SQL first because a lazy connection may be bound by that inspection.
        T database = databaseInspection.get();
        return new TransactionContext<>(ConcurrencyInspector.inspectCurrentThread(),
                inspectTransaction(), inspectTransactionResources(), database);
    }
    private static String isolationName(Integer level) {
        if (level == null || level == TransactionDefinition.ISOLATION_DEFAULT) return "DEFAULT / UNSPECIFIED";
        return switch (level) {
            case TransactionDefinition.ISOLATION_READ_UNCOMMITTED -> "READ_UNCOMMITTED";
            case TransactionDefinition.ISOLATION_READ_COMMITTED -> "READ_COMMITTED";
            case TransactionDefinition.ISOLATION_REPEATABLE_READ -> "REPEATABLE_READ";
            case TransactionDefinition.ISOLATION_SERIALIZABLE -> "SERIALIZABLE";
            default -> "UNKNOWN (" + level + ")";
        };
    }
}

