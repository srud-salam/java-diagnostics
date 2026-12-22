package dev.javadiagnostics.testsupport;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.function.Supplier;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/** Owns a virtual-thread executor. Each transactional invocation uses REQUIRES_NEW. */
public final class ConcurrentTransactionSupport implements AutoCloseable {
    private final PlatformTransactionManager manager;
    private final ExecutorService executor;
    private final Duration closeTimeout;
    public ConcurrentTransactionSupport(PlatformTransactionManager manager) {
        this(manager, Duration.ofSeconds(10));
    }
    public ConcurrentTransactionSupport(PlatformTransactionManager manager, Duration closeTimeout) {
        this.manager = Objects.requireNonNull(manager);
        this.closeTimeout = Objects.requireNonNull(closeTimeout);
        if (closeTimeout.isZero() || closeTimeout.isNegative())
            throw new IllegalArgumentException("Positive close timeout required");
        executor = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("diagnostics-tx-", 0).factory());
    }
    public <T> Future<T> submit(Callable<T> action) {
        return executor.submit(action);
    }
    public <T> Future<T> submitInTransaction(Supplier<T> action) {
        return submitInTransaction(TransactionDefinition.ISOLATION_DEFAULT, action);
    }
    public <T> Future<T> submitInTransaction(int isolation, Supplier<T> action) {
        return submit(() -> executeInTransaction(isolation, action));
    }
    public <T> T executeInTransaction(int isolation, Supplier<T> action) {
        var template = new TransactionTemplate(manager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setIsolationLevel(isolation);
        return template.execute(status -> action.get());
    }
    @Override public void close() {
        // Test teardown cancels outstanding tasks; callers should await successful tasks first.
        for (Runnable pending : executor.shutdownNow()) {
            if (pending instanceof Future<?> future) future.cancel(false);
        }
        try {
            if (!executor.awaitTermination(closeTimeout.toNanos(), TimeUnit.NANOSECONDS))
                throw new IllegalStateException("Transaction executor did not terminate within " + closeTimeout);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted closing transaction executor", e);
        }
    }
}
