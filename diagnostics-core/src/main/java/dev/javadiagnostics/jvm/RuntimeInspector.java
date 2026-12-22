package dev.javadiagnostics.jvm;

import java.lang.management.ManagementFactory;
import java.util.List;

/** On-demand runtime, memory, class loading and garbage collection counters. */
public final class RuntimeInspector {
    private RuntimeInspector() {}
    public record Memory(long usedBytes, long committedBytes, long maxBytes) {}
    public record CollectionStats(String name, long collectionCount, long collectionTimeMillis) {}
    public record RuntimeSnapshot(String javaVersion, String vmName, long uptimeMillis,
            int availableProcessors, Memory heap, Memory nonHeap, int loadedClasses,
            long totalLoadedClasses, long unloadedClasses, List<CollectionStats> garbageCollectors) {
        public RuntimeSnapshot { garbageCollectors = List.copyOf(garbageCollectors); }
    }
    public static RuntimeSnapshot inspectRuntime() {
        var runtime = ManagementFactory.getRuntimeMXBean();
        var memory = ManagementFactory.getMemoryMXBean();
        var classes = ManagementFactory.getClassLoadingMXBean();
        return new RuntimeSnapshot(System.getProperty("java.version"), runtime.getVmName(), runtime.getUptime(),
                Runtime.getRuntime().availableProcessors(), memory(memory.getHeapMemoryUsage()),
                memory(memory.getNonHeapMemoryUsage()), classes.getLoadedClassCount(), classes.getTotalLoadedClassCount(),
                classes.getUnloadedClassCount(), ManagementFactory.getGarbageCollectorMXBeans().stream()
                        .map(gc -> new CollectionStats(gc.getName(), gc.getCollectionCount(), gc.getCollectionTime())).toList());
    }
    private static Memory memory(java.lang.management.MemoryUsage m) {
        return new Memory(m.getUsed(), m.getCommitted(), m.getMax());
    }
}
