# Compact headers demo: IntelliJ + Maven (Windows)

[Presentation: Every Java Object Pays a Tax - BJUG Andersen](Every-Java-Object-Pays-a-Tax-BJUG-Andersen.pptx)

Everything runs from IntelliJ. No command prompt, no .sh files. Maven downloads the JOL library for you.

## One-time setup (about 5 minutes, do it a week before the talk)
1. **Install JDK 25 and JDK 27 from IntelliJ:** File > Project Structure > SDKs > "+" > Download JDK. Pick version 25, then repeat for 27. They land in `C:\Users\<you>\.jdks`, and the launcher finds them there on its own.
2. **Open the project:** File > Open > choose `pom.xml` > Open as Project. Set the Project SDK to JDK 25 or 27 (anything 21 or newer works). Wait for the Maven import: it downloads `jol-core` automatically.
3. **Run once with internet** so everything is cached. Before the talk, switch on Settings > Build > Build Tools > Maven > Work offline and run again, so you know it works without Wi-Fi.
4. **Make it readable:** Settings > Editor > Color Scheme > Console Font, size 20 or more.

If the launcher says it can't find a JDK, put the paths in `demo.properties` (forward slashes).

## Run configurations (top-right dropdown, Shift+F10 to run)
| Config | What it shows | Slide |
|---|---|---|
| A1 and A3 | Empty Object: Java 25 (16 bytes), then Java 27 (8 bytes), before the flags are introduced | 6 |
| A* | All four in a row: 25 off, 25 opt in, 27 default, 27 opt out | 9 |
| B1 to B4, B* | Sizes of Object, Integer, Shipment (two ints), String | 10 |
| C1 to C4, C* | Heap and GC with 10 million small objects | 12 |
| D | Backup without JOL: bytes per instance from the class histogram | any |

For live storytelling, run A1 then A3 on slide 6 (16 bytes, then 8 bytes). On slide 9, once the flags are introduced, run A* (all four).

## Results from my own runs (JDK 25.0.4 and 27.0.1)
- Object 16 to 8. Integer 16 to 16. Shipment 24 to 16. String 24 to 24.
- Heap demo, 10 million Position objects: 346 MB with the old layout, 269 MB with compact headers: 22% less, about 36 versus 28 bytes per object.
- GC count and time are about the same with the flag on or off. The program keeps every object alive, so the collector has nothing to free. The heap settings are now fixed (`-Xms2g -Xmx2g`) so Java 25 and 27 are comparable.

## If something goes wrong
- **JOL warnings:** the launcher hides JOL 0.17's harmless "Unable to get Instrumentation" and "Unable to attach Serviceability Agent" lines. The sizes are still correct.
- **JOL error or odd printout on JDK 27:** change `jol.version` in `pom.xml` to a newer version, then reload Maven. The launcher already passes `--sun-misc-unsafe-memory-access=allow` because JOL uses `sun.misc.Unsafe`.
- **Run D instead:** it needs no JOL and no Maven library.
- **Output is red:** IntelliJ shows stderr in red. Warnings are harmless, errors are not.
- **Last resort:** show the screenshot or text output you saved during rehearsal.

## How it works
`DemoLauncher` starts a separate JVM from the chosen JDK, with the flag you picked, and prints its output in the Run window. That is how one IntelliJ project can show Java 25 and Java 27 side by side.

Tested: the object, table and heap runs worked in IntelliJ on Windows with JDK 25.0.4 and 27.0.1 (JOL 0.17). The fixed heap flags (`-Xms2g`) and the warning filter were added after those runs, so run A*, B* and C* once more before the event.
