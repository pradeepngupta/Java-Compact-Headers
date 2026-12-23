package tnjug.demo;

import java.lang.management.ManagementFactory;

/**
 * Backup for demo A with no dependencies: measures real per-object allocation, so it
 * works even if JOL misbehaves on a new JDK. Same VM options as LayoutLab.
 */
public final class SizeProbe {
    private static final com.sun.management.ThreadMXBean TMX =
            (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    private static final long TID = Thread.currentThread().threadId();
    private static final int N = 200_000;

    interface Factory { Object make(int i); }

    public static void main(String[] args) {
        System.out.println("UseCompactObjectHeaders = " + flag());
        System.out.printf("%-26s %s%n", "Shape", "bytes per object");
        row("Position(long,int,int)", i -> new Shapes.Position(i, i, i));
        row("Pair(long,int)", i -> new Shapes.Pair(i, i));
        row("Trade(long,long,int,int)", i -> new Shapes.Trade(i, i, i, i));
        row("int[2]", i -> new int[2]);
        row("int[3]", i -> new int[3]);
        row("byte[10]", i -> new byte[10]);
        row("byte[13]", i -> new byte[13]);
    }

    private static void row(String name, Factory f) {
        probe(f);                       // warm up
        System.out.printf("%-26s %d%n", name, probe(f));
    }

    private static long probe(Factory f) {
        long a0 = TMX.getThreadAllocatedBytes(TID);
        Object[] sink = new Object[N];
        long a1 = TMX.getThreadAllocatedBytes(TID);
        for (int i = 0; i < N; i++) sink[i] = f.make(i);
        long a2 = TMX.getThreadAllocatedBytes(TID);
        if (sink[N - 1] == null) throw new IllegalStateException();
        return Math.round((double) ((a2 - a1)) / N);
    }

    static String flag() {
        try {
            return ManagementFactory.getPlatformMXBean(com.sun.management.HotSpotDiagnosticMXBean.class)
                    .getVMOption("UseCompactObjectHeaders").getValue();
        } catch (Exception e) {
            return "n/a";
        }
    }
}
