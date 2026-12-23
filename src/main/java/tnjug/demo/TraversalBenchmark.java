package tnjug.demo;

import tnjug.demo.SizeProbe;

import java.util.SplittableRandom;

/** Demo C: pointer-chasing over millions of small linked objects. Normally started by BenchRunner. */
public final class TraversalBenchmark {
    private static final int N = 4_000_000;
    private static final int WARMUP_PASSES = 3;
    private static final int MEASURED_PASSES = 5;

    static final class Node {
        int value; Node next;
        Node(int value) { this.value = value; }
    }

    public static void main(String[] args) {
        Node head = build();
        long checksum = 0;
        for (int i = 0; i < WARMUP_PASSES; i++) checksum += walk(head);

        double[] ns = new double[MEASURED_PASSES];
        for (int i = 0; i < MEASURED_PASSES; i++) {
            long t0 = System.nanoTime();
            checksum += walk(head);
            ns[i] = (double) (System.nanoTime() - t0) / N;
        }
        java.util.Arrays.sort(ns);
        System.out.println("flag=" + SizeProbe.flag() + " checksum=" + checksum);
        System.out.printf("RESULT nsPerNode=%.2f%n", ns[MEASURED_PASSES / 2]);
    }

    /** Nodes are linked in a random order, so the walk jumps around memory. */
    private static Node build() {
        Node[] nodes = new Node[N];
        for (int i = 0; i < N; i++) nodes[i] = new Node(i);
        int[] perm = new int[N];
        for (int i = 0; i < N; i++) perm[i] = i;
        SplittableRandom rnd = new SplittableRandom(42);
        for (int i = N - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int t = perm[i]; perm[i] = perm[j]; perm[j] = t;
        }
        for (int i = 0; i < N - 1; i++) nodes[perm[i]].next = nodes[perm[i + 1]];
        return nodes[perm[0]];
    }

    private static long walk(Node head) {
        long sum = 0;
        for (Node n = head; n != null; n = n.next) sum += n.value;
        return sum;
    }
}
