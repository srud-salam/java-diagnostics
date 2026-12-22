package dev.javadiagnostics.concurrent;

import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** Read-only point-in-time diagnostics; estimates are not synchronization guarantees. */
public final class ConcurrencyInspector {
    private ConcurrencyInspector() {}
    public record ThreadSnapshot(String name, long id, Thread.State state, boolean alive,
            boolean virtual, boolean daemon, int priority, boolean interrupted, String group) {}
    public record FutureSnapshot(String type, Future.State state, boolean done, boolean cancelled) {}
    public record CompletableFutureSnapshot(FutureSnapshot future, boolean completedExceptionally,
            int numberOfDependents) {}
    public record PoolSnapshot(int poolSize, int activeCount, int corePoolSize, int maximumPoolSize,
            int largestPoolSize, long taskCount, long completedTasks, int queuedTasks, boolean terminating) {}
    public record ExecutorSnapshot(String type, boolean shutdown, boolean terminated, PoolSnapshot pool) {}
    public record BarrierSnapshot(int parties, int waiting, int remaining, boolean broken) {}
    public record LatchSnapshot(long count, boolean released) {}
    public record SemaphoreSnapshot(int availablePermits, boolean fair, boolean hasQueuedThreads, int queueLength) {}
    public record LockSnapshot(boolean locked, boolean fair, boolean heldByCurrentThread,
            int holdCount, boolean hasQueuedThreads, int queueLength) {}
    public record ReadWriteLockSnapshot(boolean fair, boolean writeLocked, boolean writeLockedByCurrentThread,
            int readLockCount, int readHoldCount, int writeHoldCount, boolean hasQueuedThreads, int queueLength) {}

    public static ThreadSnapshot inspectThread(Thread thread) {
        var group = thread.getThreadGroup();
        return new ThreadSnapshot(thread.getName(), thread.threadId(), thread.getState(),
                thread.isAlive(), thread.isVirtual(), thread.isDaemon(), thread.getPriority(),
                thread.isInterrupted(), group == null ? null : group.getName());
    }
    public static ThreadSnapshot inspectCurrentThread() {
        return inspectThread(Thread.currentThread());
    }
    public static FutureSnapshot inspectFuture(Future<?> future) {
        var state = future.state();
        return new FutureSnapshot(future.getClass().getName(), state,
                state != Future.State.RUNNING, state == Future.State.CANCELLED);
    }
    public static CompletableFutureSnapshot inspectCompletableFuture(CompletableFuture<?> future) {
        return new CompletableFutureSnapshot(inspectFuture(future),
                future.isCompletedExceptionally(), future.getNumberOfDependents());
    }
    public static ExecutorSnapshot inspectExecutor(ExecutorService executor) {
        PoolSnapshot pool = null;
        if (executor instanceof ThreadPoolExecutor p) {
            pool = new PoolSnapshot(p.getPoolSize(), p.getActiveCount(), p.getCorePoolSize(),
                    p.getMaximumPoolSize(), p.getLargestPoolSize(), p.getTaskCount(),
                    p.getCompletedTaskCount(), p.getQueue().size(), p.isTerminating());
        }
        return new ExecutorSnapshot(executor.getClass().getName(), executor.isShutdown(),
                executor.isTerminated(), pool);
    }
    public static BarrierSnapshot inspectBarrier(CyclicBarrier barrier) {
        int parties = barrier.getParties(), waiting = barrier.getNumberWaiting();
        return new BarrierSnapshot(parties, waiting, parties - waiting, barrier.isBroken());
    }
    public static LatchSnapshot inspectLatch(CountDownLatch latch) {
        long count = latch.getCount();
        return new LatchSnapshot(count, count == 0);
    }
    public static SemaphoreSnapshot inspectSemaphore(Semaphore semaphore) {
        return new SemaphoreSnapshot(semaphore.availablePermits(), semaphore.isFair(),
                semaphore.hasQueuedThreads(), semaphore.getQueueLength());
    }
    public static LockSnapshot inspectReentrantLock(ReentrantLock lock) {
        return new LockSnapshot(lock.isLocked(), lock.isFair(), lock.isHeldByCurrentThread(),
                lock.getHoldCount(), lock.hasQueuedThreads(), lock.getQueueLength());
    }
    public static ReadWriteLockSnapshot inspectReadWriteLock(ReentrantReadWriteLock lock) {
        return new ReadWriteLockSnapshot(lock.isFair(), lock.isWriteLocked(), lock.isWriteLockedByCurrentThread(),
                lock.getReadLockCount(), lock.getReadHoldCount(), lock.getWriteHoldCount(),
                lock.hasQueuedThreads(), lock.getQueueLength());
    }
}
