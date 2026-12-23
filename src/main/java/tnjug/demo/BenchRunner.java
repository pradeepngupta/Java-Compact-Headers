package tnjug.demo;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.*;

/**
 * Starts a fresh JVM per run, flag off and on, interleaved, and prints medians.
 * Program arguments: churn|traversal [runs=5] [extra JVM options...]
 * It uses the JDK that IntelliJ runs it with, so switch the project SDK to compare Java 25 and 27.
 */
public final class BenchRunner {
    public static void main(String[] args) throws Exception {
        String bench = args.length > 0 ? args[0] : "traversal";
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 5;
        List<String> extra = args.length > 2 ? Arrays.asList(args).subList(2, args.length) : List.of();

        String mainClass; List<String> heap;
        switch (bench) {
            case "churn" -> { mainClass = "tnjug.demo.ChurnBenchmark"; heap = List.of("-Xms256m", "-Xmx256m"); }
            case "traversal" -> { mainClass = "tnjug.demo.TraversalBenchmark"; heap = List.of("-Xms1g", "-Xmx1g"); }
            default -> throw new IllegalArgumentException("Use churn or traversal");
        }

        Map<String, String> configs = new LinkedHashMap<>();
        configs.put("off", "-XX:-UseCompactObjectHeaders");
        configs.put("on", "-XX:+UseCompactObjectHeaders");
        Map<String, Map<String, List<Double>>> results = new LinkedHashMap<>();
        configs.keySet().forEach(c -> results.put(c, new LinkedHashMap<>()));

        System.out.println("JDK: " + System.getProperty("java.version") + ", benchmark: " + bench + ", runs: " + runs);
        for (int r = 1; r <= runs; r++) {
            for (var cfg : configs.entrySet()) {
                Map<String, Double> res = runOnce(mainClass, heap, cfg.getValue(), extra);
                System.out.printf("run %d flag %-3s %s%n", r, cfg.getKey(), res);
                res.forEach((k, v) -> results.get(cfg.getKey()).computeIfAbsent(k, x -> new ArrayList<>()).add(v));
            }
        }

        System.out.printf("%n%-14s %12s %12s %9s%n", "metric (median)", "flag off", "flag on", "change");
        for (String metric : results.get("off").keySet()) {
            double off = median(results.get("off").get(metric)), on = median(results.get("on").get(metric));
            String change = off == 0 ? "n/a" : String.format("%+.1f%%", (on - off) / off * 100);
            System.out.printf("%-14s %12.2f %12.2f %9s%n", metric, off, on, change);
        }
        System.out.println("Results depend on hardware and workload.");
    }

    private static Map<String, Double> runOnce(String mainClass, List<String> heap, String flag, List<String> extra) throws Exception {
        List<String> cmd = new ArrayList<>();
        cmd.add(System.getProperty("java.home") + File.separator + "bin" + File.separator + "java");
        cmd.addAll(heap);
        cmd.add("-XX:+UseG1GC");
        cmd.add(flag);
        cmd.addAll(extra);
        cmd.add("-cp"); cmd.add(System.getProperty("java.class.path"));
        cmd.add(mainClass);
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        Map<String, Double> out = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            for (String line; (line = br.readLine()) != null; ) {
                if (line.startsWith("RESULT ")) {
                    for (String kv : line.substring(7).trim().split("\\s+")) {
                        String[] parts = kv.split("=");
                        out.put(parts[0], Double.parseDouble(parts[1]));
                    }
                } else {
                    System.out.println("  child: " + line);
                }
            }
        }
        if (p.waitFor() != 0 || out.isEmpty()) throw new IllegalStateException("Benchmark JVM failed: " + cmd);
        return out;
    }

    private static double median(List<Double> v) {
        List<Double> s = new ArrayList<>(v);
        Collections.sort(s);
        int n = s.size();
        return n % 2 == 1 ? s.get(n / 2) : (s.get(n / 2 - 1) + s.get(n / 2)) / 2;
    }
}
