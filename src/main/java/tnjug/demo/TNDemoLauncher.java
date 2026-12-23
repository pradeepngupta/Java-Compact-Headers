package tnjug.demo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Runs a demo on JDK 25 and/or JDK 27 with the compact-headers flag you choose, and shows the output
 * in the IntelliJ Run window. No command prompt needed.
 * <p>
 * Arguments:  <demo> <25|27|all> [mode]
 * demo : object (empty Object layout) | table (sizes of 4 shapes) | heap (heap + GC) | layout (backup, class histogram)
 * mode : default (no flag) | on (-XX:+UseCompactObjectHeaders) | off (-XX:-UseCompactObjectHeaders)
 * all  : runs  25 off, 25 on, 27 default, 27 off
 */
public class TNDemoLauncher {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: <layout|bench|heap> <25|27|all> [default|on|off] [churn|traversal]");
            return;
        }
        String demo = args[0];
        List<int[]> runs = new ArrayList<>();       // {jdk, mode} where mode 0=default 1=on 2=off
        String m = args.length > 2 ? args[2] : "default";
        if (args[1].equals("all")) {
            runs.add(new int[]{25, 0}); // 25 default
            runs.add(new int[]{25, 1}); // 25 opt in
            runs.add(new int[]{27, 0}); // 27 default
            runs.add(new int[]{27, 2}); // 27 opt out
        } else {
            runs.add(new int[]{Integer.parseInt(args[1]), m.equals("on") ? 1 : m.equals("off") ? 2 : 0});
        }
        for (int[] r : runs) run(demo, r[0], r[1], args);
    }

    static void run(String demo, int jdk, int mode, String[] args) throws Exception {
        Path home = findJdk(jdk);
        String flag = mode == 1 ? "-XX:+UseCompactObjectHeaders" : mode == 2 ? "-XX:-UseCompactObjectHeaders" : null;
        String label = switch (mode) {
            case 1 -> "compact headers ON (opt in)";
            case 2 ->
                    jdk >= 27 ? "compact headers OFF (opt out)" : "compact headers OFF (the Java " + jdk + " default)";
            default ->
                    jdk >= 27 ? "compact headers ON (the Java " + jdk + " default)" : "compact headers OFF (the Java " + jdk + " default)";
        };
        System.out.println();
        System.out.println("==================================================================");
        System.out.println("  Java " + jdk + "  |  " + label + (flag == null ? "" : "  |  " + flag));
        System.out.println("  " + home);
        System.out.println("==================================================================");

        List<String> cmd = new ArrayList<>();
        cmd.add(javaExe(home));
        if (flag != null) cmd.add(flag);
        if ((demo.equals("layout")) && jdk >= 23) cmd.add("--sun-misc-unsafe-memory-access=allow");   // JOL uses Unsafe
        if (demo.equals("bench") || demo.equals("heap")) {
            cmd.add("-Xms2g");
            cmd.add("-Xmx2g");
            cmd.add("-Xlog:gc:stdout");
        }                // same heap in every run
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        switch (demo) {
            case "layout" -> {
                cmd.add("tnjug.demo.LayoutLab");
            }
            case "bench" -> {
                cmd.add("tnjug.demo.BenchRunner");
                cmd.add(args[3]);   // churn or traversal
            }
            case "heap" -> {
                cmd.add("tnjug.demo.HeapHold");
            }
            default -> throw new IllegalArgumentException("Unknown demo: " + demo);
        }
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        try (BufferedReader out = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = out.readLine()) != null) {
                if (line.startsWith("# WARNING: Unable to"))
                    continue;      // JOL 0.17 noise: harmless, hidden to keep the demo clean
                System.out.println(line);
            }
        }
        int rc = p.waitFor();
        if (rc != 0) System.out.println("(exit code " + rc + ")");
    }

    // ---- locating JDKs -------------------------------------------------------------------------

    static Path findJdk(int version) throws IOException {
        Properties p = new Properties();
        Path pf = Paths.get("demo.properties");
        if (Files.exists(pf)) try (var in = Files.newInputStream(pf)) {
            p.load(in);
        }
        String configured = p.getProperty("jdk" + version + ".home", System.getenv("JDK" + version + "_HOME"));
        if (configured != null && !configured.isBlank()) return Paths.get(configured.trim());

        if (Runtime.version().feature() == version) return Paths.get(System.getProperty("java.home"));

        String home = System.getProperty("user.home");
        List<String> roots = List.of(home + "/.jdks", home + "/.sdkman/candidates/java", "C:/Program Files/Java",
                "C:/Program Files/Eclipse Adoptium", "C:/Program Files/Microsoft", "C:/Program Files/Amazon Corretto",
                "C:/Program Files/Zulu", "C:/Program Files/BellSoft", "/usr/lib/jvm");
        for (String root : roots) {
            Path r = Paths.get(root);
            if (!Files.isDirectory(r)) continue;
            try (var children = Files.list(r)) {
                for (Path c : (Iterable<Path>) children::iterator) {
                    if (featureVersion(c) == version) return c;
                }
            }
        }
        throw new IllegalStateException("Could not find JDK " + version + ". Install it (File > Project Structure > SDKs > Add SDK > Download JDK) "
                + "or set jdk" + version + ".home in demo.properties.");
    }

    static int featureVersion(Path jdkHome) {
        try {
            Path rel = jdkHome.resolve("release");
            if (!Files.exists(rel)) return -1;
            for (String line : Files.readAllLines(rel)) {
                if (line.startsWith("JAVA_VERSION=")) {
                    String v = line.substring(line.indexOf('"') + 1, line.lastIndexOf('"'));
                    return Integer.parseInt(v.split("[.\\-+]")[0]);
                }
            }
        } catch (Exception ignored) {
        }
        return -1;
    }

    static String javaExe(Path home) {
        Path exe = home.resolve("bin").resolve("java.exe");
        return Files.exists(exe) ? exe.toString() : home.resolve("bin").resolve("java").toString();
    }
}
