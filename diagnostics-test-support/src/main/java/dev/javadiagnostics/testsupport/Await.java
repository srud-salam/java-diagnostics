package dev.javadiagnostics.testsupport;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.*;

/** Bounded coordination. Each call is an operation, not an inspection. */
public final class Await {
    private Await() {}
    public static <T> T result(Future<T> future, Duration timeout)
            throws InterruptedException, ExecutionException, TimeoutException {
        return future.get(nanos(timeout), TimeUnit.NANOSECONDS);
    }
    public static int barrier(CyclicBarrier barrier, Duration timeout) {
        try {
            return barrier.await(nanos(timeout), TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted awaiting barrier", e);
        } catch (BrokenBarrierException | TimeoutException e) {
            throw new IllegalStateException("Barrier did not complete", e);
        }
    }
    public static void latch(CountDownLatch latch, Duration timeout) {
        try {
            if (!latch.await(nanos(timeout), TimeUnit.NANOSECONDS))
                throw new IllegalStateException("Latch did not open in " + timeout);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted awaiting latch", e);
        }
    }
    private static long nanos(Duration timeout) {
        Objects.requireNonNull(timeout, "timeout");
        if (timeout.isNegative() || timeout.isZero()) throw new IllegalArgumentException("Positive timeout required");
        return timeout.toNanos();
    }
}
