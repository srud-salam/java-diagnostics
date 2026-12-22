package dev.javadiagnostics.jvm;

import dev.javadiagnostics.concurrent.ConcurrencyInspector;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** JVM management APIs enumerate platform threads, not all virtual threads. */
public final class JvmInspector {
    private JvmInspector() {}
    public record JvmThreads(int threadCount, int daemonThreadCount, int peakThreadCount, long totalStartedThreadCount) {}
    public record DeadlockedThread(long id, String name, Thread.State state, String lockName,
            long lockOwnerId, String lockOwnerName, List<String> stackTrace) {
        public DeadlockedThread { stackTrace = List.copyOf(stackTrace); }
    }
    public record Deadlocks(boolean detected, List<Long> threadIds, List<DeadlockedThread> threads) {
        public Deadlocks { threadIds = List.copyOf(threadIds); threads = List.copyOf(threads); }
    }
    public static List<String> inspectStackTrace(Thread thread) {
        return Arrays.stream(thread.getStackTrace()).map(StackTraceElement::toString).toList();
    }
    public static List<ConcurrencyInspector.ThreadSnapshot> inspectAllThreads() {
        return Thread.getAllStackTraces().keySet().stream()
                .sorted(Comparator.comparingLong(Thread::threadId))
                .map(ConcurrencyInspector::inspectThread).toList();
    }
    public static JvmThreads inspectJvmThreads() {
        var bean = ManagementFactory.getThreadMXBean();
        return new JvmThreads(bean.getThreadCount(), bean.getDaemonThreadCount(),
                bean.getPeakThreadCount(), bean.getTotalStartedThreadCount());
    }
    public static Deadlocks inspectDeadlocks() {
        var bean = ManagementFactory.getThreadMXBean();
        var ids = bean.isSynchronizerUsageSupported()
                ? bean.findDeadlockedThreads() : bean.findMonitorDeadlockedThreads();
        if (ids == null) return new Deadlocks(false, List.of(), List.of());
        var infos = Arrays.stream(bean.getThreadInfo(ids, 50)).filter(Objects::nonNull)
                .map(JvmInspector::toSnapshot).toList();
        return new Deadlocks(true, Arrays.stream(ids).boxed().toList(), infos);
    }
    private static DeadlockedThread toSnapshot(ThreadInfo info) {
        return new DeadlockedThread(info.getThreadId(), info.getThreadName(), info.getThreadState(),
                info.getLockName(), info.getLockOwnerId(), info.getLockOwnerName(),
                Arrays.stream(info.getStackTrace()).map(StackTraceElement::toString).toList());
    }
}
