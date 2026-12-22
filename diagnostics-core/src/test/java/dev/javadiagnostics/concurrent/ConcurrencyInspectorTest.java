package dev.javadiagnostics.concurrent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class ConcurrencyInspectorTest {
    @Test void inspectsVirtualThreadAndCompletedFuture() throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var future = executor.submit(ConcurrencyInspector::inspectCurrentThread);
            var thread = future.get(3, TimeUnit.SECONDS);
            assertTrue(thread.virtual());
            assertNotEquals(Thread.currentThread().threadId(), thread.id());
            assertEquals(Future.State.SUCCESS, ConcurrencyInspector.inspectFuture(future).state());
        }
    }
    @Test void inspectsPendingAndCancelledFutureWithoutWaiting() {
        var future = new CompletableFuture<String>();
        assertFalse(ConcurrencyInspector.inspectFuture(future).done());
        future.cancel(false);
        assertTrue(ConcurrencyInspector.inspectCompletableFuture(future).future().cancelled());
    }
    @Test void barrierAndLatchSnapshotsDoNotChangeSynchronization() {
        var barrier = new CyclicBarrier(2);
        var latch = new CountDownLatch(2);
        assertEquals(2, ConcurrencyInspector.inspectBarrier(barrier).remaining());
        assertEquals(0, barrier.getNumberWaiting());
        assertEquals(2, ConcurrencyInspector.inspectLatch(latch).count());
        assertEquals(2, latch.getCount());
        latch.countDown();
        latch.countDown();
        assertTrue(ConcurrencyInspector.inspectLatch(latch).released());
    }
    @Test void inspectsLocksAndSemaphoreWithoutAcquiringThem() {
        var lock = new ReentrantLock(true);
        var rw = new ReentrantReadWriteLock();
        var semaphore = new Semaphore(2);
        assertFalse(ConcurrencyInspector.inspectReentrantLock(lock).locked());
        lock.lock();
        rw.readLock().lock();
        try {
            assertTrue(ConcurrencyInspector.inspectReentrantLock(lock).heldByCurrentThread());
            assertEquals(1, ConcurrencyInspector.inspectReadWriteLock(rw).readHoldCount());
            assertEquals(2, ConcurrencyInspector.inspectSemaphore(semaphore).availablePermits());
        } finally {
            rw.readLock().unlock();
            lock.unlock();
        }
    }
    @Test void executorInspectionShowsPoolWhenPubliclyAvailable() {
        var executor = Executors.newFixedThreadPool(2);
        try {
            assertEquals(2, ConcurrencyInspector.inspectExecutor(executor).pool().maximumPoolSize());
        } finally { executor.shutdownNow(); }
    }
}
