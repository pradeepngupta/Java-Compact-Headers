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
| A1 to A4 | Empty Object: Java 25 off, 25 opt in, 27 default, 27 opt out | 5 and 8 |
| A* | All four in a row | 5 |
| B1 to B4, B* | Sizes of Object, Integer, Shipment (two ints), String | 10 |
| C1 to C4, C* | Heap and GC with 10 million small objects | 12 |
| D | Backup without JOL: bytes per instance from the class histogram | any |

For live storytelling, use A1 then A3 (16 bytes, then 8 bytes). Then A2 (opt in on 25) and A4 (opt out on 27).

## Expected results (confirm on your machine and update the slides)
- Object 16 to 8. Integer 16 to 16. Shipment 24 to 16. String 24 to 24.
- Heap demo, 10 million Position objects: about 345 MB with the old layout (I measured 348 MB on Java 21) and roughly 270 MB with compact headers (my estimate: 28 bytes per object instead of 36).

## If something goes wrong
- **JOL error or odd printout on JDK 27:** change `jol.version` in `pom.xml` to a newer version, then reload Maven. The launcher already passes `--sun-misc-unsafe-memory-access=allow` because JOL uses `sun.misc.Unsafe`.
- **Run D instead:** it needs no JOL and no Maven library.
- **Output is red:** IntelliJ shows stderr in red. Warnings are harmless, errors are not.
- **Last resort:** show the screenshot or text output you saved during rehearsal.

## How it works
`DemoLauncher` starts a separate JVM from the chosen JDK, with the flag you picked, and prints its output in the Run window. That is how one IntelliJ project can show Java 25 and Java 27 side by side.

Tested here: the project compiles, and the launcher starts child JVMs and passes the arguments correctly (with a stand-in for JOL). Not tested here: JOL on Java 25 and 27, and the IntelliJ run configurations. Try them once before the event.
