package demo;

import com.sun.management.HotSpotDiagnosticMXBean;
import org.openjdk.jol.info.ClassLayout;

import java.lang.management.ManagementFactory;

/** JOL demos. Args: object (full layout of an empty Object) or table (sizes of four shapes). */
public class JolDemo {
    static class Shipment { int quantity; int weight; }

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "object";
        System.out.println("JDK " + Runtime.version().feature() + " | compact headers: " + flag());
        if (mode.equals("object")) {
            System.out.println(ClassLayout.parseInstance(new Object()).toPrintable());
            return;
        }
        Object[] samples = { new Object(), Integer.valueOf(1000), new Shipment(), "hello" };
        System.out.printf("%-12s %s%n", "Class", "Instance size (bytes)");
        for (Object o : samples) {
            System.out.printf("%-12s %d%n", o.getClass().getSimpleName(), ClassLayout.parseInstance(o).instanceSize());
        }
    }

    static String flag() {
        try { return ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class)
                .getVMOption("UseCompactObjectHeaders").getValue(); }
        catch (Exception ex) { return "not available (JDK < 24)"; }
    }
}
