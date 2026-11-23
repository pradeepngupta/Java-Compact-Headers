package demo;

import com.sun.management.HotSpotDiagnosticMXBean;

import java.io.*;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.Set;

/** Backup for JolDemo (no JOL needed): bytes per instance from the JVM class histogram. Needs a full JDK (jcmd). */
public class LayoutDemo {
    static class Shipment { int quantity; int weight; }

    public static void main(String[] args) throws Exception {
        int n = 1_000_000;
        Object[] o = new Object[n];
        Integer[] i = new Integer[n];
        Shipment[] s = new Shipment[n];
        String[] t = new String[n];

        for (int k = 0; k < n; k++) { o[k] = new Object(); i[k] = Integer.valueOf(k + 1000); s[k] = new Shipment(); t[k] = new String("item-" + k); }

        System.out.println("JDK " + Runtime.version().feature() + " | compact headers: " + flag());
        Path bin = Paths.get(System.getProperty("java.home"), "bin");
        Path exe = Files.exists(bin.resolve("jcmd.exe")) ? bin.resolve("jcmd.exe") : bin.resolve("jcmd");
        Process p;
        try {
            p = new ProcessBuilder(exe.toString(), String.valueOf(ProcessHandle.current().pid()), "GC.class_histogram")
                    .redirectErrorStream(true).start();
        } catch (IOException ex) {
            System.out.println("jcmd not found: run this with a full JDK, not a JRE.");
            return;
        }
        Set<String> want = Set.of("java.lang.Object", "java.lang.Integer", "demo.LayoutDemo$Shipment", "java.lang.String");
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] f = line.trim().split("\\s+");                 // num: instances bytes class
                if (f.length < 4 || !want.contains(f[3])) continue;
                System.out.printf("%-26s %5.1f bytes per instance%n", f[3].replace("demo.LayoutDemo$", ""),
                        Double.parseDouble(f[2]) / Double.parseDouble(f[1]));
            }
        }
        System.out.println(o.length + i.length + s.length + t.length);  // keep everything alive
    }

    static String flag() {
        try { return ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class)
                .getVMOption("UseCompactObjectHeaders").getValue(); }
        catch (Exception ex) { return "not available (JDK < 24)"; }
    }
}
