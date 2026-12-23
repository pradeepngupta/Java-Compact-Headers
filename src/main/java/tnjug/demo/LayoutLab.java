package tnjug.demo;

import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.vm.VM;
import tnjug.demo.Shapes;

/**
 * Demo A: object sizes with JOL. Run three times and compare:
 *   1) Java 25, VM options: -XX:-UseCompactObjectHeaders
 *   2) Java 25, VM options: -XX:+UseCompactObjectHeaders
 *   3) Java 27, no VM options (compact headers are the default there)
 * If JOL prints Unsafe warnings on your JDK, they are harmless for this demo.
 */
public final class LayoutLab {
    public static void main(String[] args) {
        System.out.println(VM.current().details());
        System.out.printf("%-26s %s%n", "Shape", "instance size (bytes)");
        row("Position(long,int,int)", new Shapes.Position(1, 2, 3));
        row("Pair(long,int)", new Shapes.Pair(1, 2));
        row("Trade(long,long,int,int)", new Shapes.Trade(1, 2, 3, 4));
        row("int[2]", new int[2]);
        row("int[3]", new int[3]);
        row("byte[10]", new byte[10]);
        row("byte[13]", new byte[13]);

        System.out.println();
        System.out.println(ClassLayout.parseInstance(new Shapes.Pair(1, 2)).toPrintable());
        System.out.println(ClassLayout.parseInstance(new Shapes.Position(1, 2, 3)).toPrintable());
    }

    private static void row(String name, Object o) {
        System.out.printf("%-26s %d%n", name, ClassLayout.parseInstance(o).instanceSize());
    }
}
