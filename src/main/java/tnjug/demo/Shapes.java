package tnjug.demo;

/** Small classes shared by the demos. Field order in the source does not matter: the JVM lays fields out itself. */
public final class Shapes {
    private Shapes() {}

    public static final class Position {
        long id; int qty; int lot;
        public Position(long id, int qty, int lot) { this.id = id; this.qty = qty; this.lot = lot; }
    }

    public static final class Pair {
        long a; int b;
        public Pair(long a, int b) { this.a = a; this.b = b; }
    }

    public static final class Trade {
        long id; long ts; int qty; int side;
        public Trade(long id, long ts, int qty, int side) { this.id = id; this.ts = ts; this.qty = qty; this.side = side; }
    }
}
