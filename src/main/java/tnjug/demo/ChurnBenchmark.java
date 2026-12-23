package tnjug.demo;

import tnjug.demo.Shapes;
import tnjug.demo.SizeProbe;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

/** Demo B: short-lived small objects in a fixed small heap. Normally started by BenchRunner. */
public final class ChurnBenchmark {
    private static final int WINDOW = 4096;           // objects die as the window is overwritten
    private static final long WARMUP = 30_000_000L;
    private static final long ITERATIONS = 300_000_000L;

    public static void main(String[] args) {
        Shapes.Position[] window = new Shapes.Position[WINDOW];
        run(window, WARMUP);

        long gc0 = gcCount(), gcMs0 = gcTimeMs();
        long t0 = System.nanoTime();
        long checksum = run(window, ITERATIONS);
        double elapsedMs = (System.nanoTime() - t0) / 1e6;
        long gcs = gcCount() - gc0, gcMs = gcTimeMs() - gcMs0;

        System.out.println("flag=" + SizeProbe.flag() + " checksum=" + checksum);
        System.out.printf("RESULT elapsedMs=%.0f gcCount=%d gcTimeMs=%d%n", elapsedMs, gcs, gcMs);
    }

    private static long run(Shapes.Position[] window, long n) {
        for (long i = 0; i < n; i++) {
            window[(int) (i & (WINDOW - 1))] = new Shapes.Position(i, (int) i, 7);
        }
        long sum = 0;
        for (Shapes.Position p : window) sum += p.id;
        return sum;
    }

    private static long gcCount() {
        long c = 0;
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) c += Math.max(0, b.getCollectionCount());
        return c;
    }

    private static long gcTimeMs() {
        long t = 0;
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) t += Math.max(0, b.getCollectionTime());
        return t;
    }
}
