# TNJUG demo kit: compact object headers, Part 2

Seven files in `src/main/java/tnjug/`. Copy them into your existing Maven project (package `tnjug`).

## 1. Setup (once)

Add JOL to `pom.xml` (only `LayoutLab` needs it; check for the latest 0.x version):

```xml
<dependency>
  <groupId>org.openjdk.jol</groupId>
  <artifactId>jol-core</artifactId>
  <version>0.17</version>
</dependency>
```

Set the module language level to 17 or higher. Add two JDKs in IntelliJ (Project Structure > SDKs): Java 25 and Java 27. Use `Build > Rebuild Project` after switching the project SDK.

## 2. IntelliJ run configurations

| Demo | Main class | Program arguments | VM options | JDK |
|---|---|---|---|---|
| A1 layout, flag off | `tnjug.LayoutLab` | none | `-XX:-UseCompactObjectHeaders` | 25 |
| A2 layout, flag on | `tnjug.LayoutLab` | none | `-XX:+UseCompactObjectHeaders` | 25 |
| A3 layout, default | `tnjug.LayoutLab` | none | none | 27 |
| A backup | `tnjug.SizeProbe` | none | same three variants as above | 25 / 27 |
| B churn | `tnjug.BenchRunner` | `churn 5` | none | 25 (then 27) |
| C traversal | `tnjug.BenchRunner` | `traversal 5` | none | 25 (then 27) |
| D tooling | `tnjug.HeapHold` | none | `-Xms1g -Xmx1g -Xlog:gc -XX:+UseCompactObjectHeaders` | 25 |

Notes:
- `BenchRunner` starts a fresh JVM per run with the flag explicitly off and on (interleaved), then prints medians. It uses the JDK of its run configuration. B takes about 1 minute for 5 runs on a modest machine; C is shorter.
- Demo D: copy the `jcmd <pid> ...` lines the program prints into the IntelliJ terminal. `GC.run` then shows a "Pause Full" line in the console.
- Optional JFR for D: add `-XX:StartFlightRecording=duration=120s,filename=hold.jfr`, then open the file in IntelliJ.

## 3. What I tested

I compiled everything except `LayoutLab` (it needs the JOL jar, which I could not download) and ran it on JDK 25.

- `SizeProbe` printed exactly the expected sizes: Position 32 to 24, Pair 24 to 24, Trade 40 to 32, int[2] 24 to 24, int[3] 32 to 24, byte[10] 32 to 24, byte[13] 32 to 32.
- `BenchRunner` churn and traversal, and `HeapHold` with `jcmd`, all ran correctly.
- My sandbox has 1 CPU and a different JVM setup, so its benchmark numbers mean nothing for your talk. Run them on your own laptop and report your own medians.

## 4. Checklist by phase

**Now**
- [ ] Copy the files, add JOL, add the two JDKs
- [ ] Run LayoutLab on 25 off, 25 on, 27; compare with the slide table
- [ ] Run B and C on 25, then on 27; paste medians into the `[__]` cells on the deck

**Rehearsal**
- [ ] Run D end to end with `jcmd` in the IntelliJ terminal
- [ ] Switch windows (IntelliJ, slides, terminal) inside Restream
- [ ] Large IntelliJ font, console cleared before each demo

**Day of**
- [ ] Record a clean run of each demo as backup clips
- [ ] Close other heavy apps before B and C; plug in power; keep the same machine state for every run

**Things to say honestly on the recording**
- Results depend on hardware and workload; they are medians of 5 runs.
- If GC count or CPU time did not improve on your machine, show that too.
