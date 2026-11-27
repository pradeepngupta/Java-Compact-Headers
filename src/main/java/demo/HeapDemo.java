package demo;

import com.sun.management.HotSpotDiagnosticMXBean;

import java.lang.management.*;

/** Holds many small objects; prints heap after GC, GC count and GC time. Arg: number of objects (default 10 million). */
public class HeapDemo {
    record Position(long id, int qty, int px) {}      // a small enterprise-style object

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 10_000_000;
        long t0 = System.nanoTime();
        Position[] book = new Position[n];
        for (int i = 0; i < n; i++) book[i] = new Position(i, i % 1000, i % 500);
        long buildMs = (System.nanoTime() - t0) / 1_000_000;
        System.gc();
        Runtime rt = Runtime.getRuntime();
        long usedBytes = rt.totalMemory() - rt.freeMemory();
        long gcCount = 0, gcMs = 0;
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
            gcCount += b.getCollectionCount(); gcMs += b.getCollectionTime();
        }
        System.out.printf("compact headers: %s | objects: %,d%n", flag(), n);
        System.out.printf("heap after GC: %d MB (about %.1f bytes per object) | GC count: %d | GC time: %d ms | build: %d ms%n",
                usedBytes >> 20, (double) usedBytes / n, gcCount, gcMs, buildMs);
        System.out.println(book[n - 1].id());          // keep the data alive
    }

    static String flag() {
        try { return ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class)
                .getVMOption("UseCompactObjectHeaders").getValue(); }
        catch (Exception ex) { return "not available (JDK < 24)"; }
    }
}
