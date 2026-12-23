package tnjug.demo;

import tnjug.demo.Shapes;
import tnjug.demo.SizeProbe;

/**
 * Demo D: keeps a large live set so you can inspect it with jcmd from the IntelliJ terminal.
 * VM options: -Xms1g -Xmx1g -Xlog:gc -XX:+UseCompactObjectHeaders
 * Optional JFR: -XX:StartFlightRecording=duration=120s,filename=hold.jfr
 */
public final class HeapHold {
    static volatile Object sink;

    public static void main(String[] args) throws Exception {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 8_000_000;
        Shapes.Trade[] held = new Shapes.Trade[n];
        for (int i = 0; i < n; i++) held[i] = new Shapes.Trade(i, i, 100, i & 1);

        Thread garbage = new Thread(() -> {
            try{
                while (true) {
                    for (int i = 0; i < 200; i++) {
                        sink = new byte[512];   // 512 bytes, so 16kB per 32 objects
                        Thread.sleep(1);
                    }
                }
            } catch (InterruptedException ignored) {
            }
        });
        garbage.setDaemon(true);
        garbage.start();

        long pid = ProcessHandle.current().pid();
        System.out.println("Holding " + n + " Trade objects. PID = " + pid + ", compact headers = " + SizeProbe.flag());
        System.out.println("Tools for Live Set Inspection:");
        System.out.println("In the IntelliJ terminal run:");
        System.out.println("  jcmd " + pid + " GC.heap_info");
        System.out.println("  jcmd " + pid + " GC.class_histogram | Select-Object -First 10");
        System.out.println("  jcmd " + pid + " GC.run   (then read the last full GC line in this console)");

        System.out.println("Tools for Allocation Rate:");
        System.out.println("In the IntelliJ terminal run:");
        System.out.println("  jstat -gcutil " + pid + " 1000");
        System.out.println("  jstat -gc " + pid);
        System.out.println("  jcmd " + pid + " JFR.start name=alloc settings=profile filename=alloc.jfr");
        System.out.println("  jcmd " + pid + " JFR.stop name=alloc");
        System.out.println("  jcmd " + pid + " JFR.dump name=alloc filename=alloc.jfr");
        System.out.println("  jcmd " + pid + " JFR.check name=alloc");
        System.out.println("  jfr summary <path-to-alloc.jfr>");

        for (int i = 0; i < 120; i++) Thread.sleep(10_000);   // keeps `held` reachable for 20 minutes
        System.out.println(held[n - 1].id);
    }
}
