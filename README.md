# TNT Marker Highlighter — Minecraft 1.21.11

Client-side Fabric prototype.

## Features
- Finds placed TNT blocks within 32 blocks of the local player.
- Tracks primed TNT entities within 32 blocks as moving markers.
- Adds all 26 neighbouring block positions around each marker.
- Draws red wireframe outlines around those block positions.
- Does not modify TNT entities or their behaviour.

## Build
Requires Java 21 and Gradle 8.14+ (or use the Gradle wrapper).

```bash
gradle wrapper --gradle-version 8.14.3
./gradlew build
```

Windows:

```powershell
gradle wrapper --gradle-version 8.14.3
.\gradlew.bat build
```

The JAR should appear in `build/libs/` if compilation succeeds.

## Note
This is a best-effort source project and has not been compiled or tested in this environment. If Fabric/Yarn changes an API signature for the exact 1.21.11 build, the compiler will identify the line to adjust.
