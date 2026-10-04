# Safe Crystals

**Current release: S1.** A client-side Fabric mod that prevents punching obsidian
while holding an End Crystal. Toggle protection with B, change the key in the
config screen, and configure actionbar feedback through Mod Menu.

Safe Crystals is the public name. `nocrystalbreak` is the stable mod ID, archive
base name and repository name; `com.mrkoszos.nocrystalbreak` is the Java package.
These technical names are intentionally preserved for compatibility.

## Supported versions

Minecraft Java Edition **1.21, 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6,
1.21.7, 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.2 and 26.3**.
Fabric is the only loader. Install the matching Fabric API and Cloth Config;
Mod Menu provides access to the configuration screen. Each jar declares its
exact Minecraft target. Dependencies are recorded per target in
`versions/<minecraft>/gradle.properties`.

## Build and run

Install **JDK 21 and JDK 25**, run Gradle with Java 25, and configure your IDE's
Gradle JVM accordingly. The bundled Gradle wrapper supplies Gradle itself.

| Minecraft targets | Compilation toolchain | Mappings and packaging |
| --- | --- | --- |
| 1.21 through 1.21.11 | Java 21 | Mojang mappings; remapped Fabric release jars |
| 26.1, 26.2, 26.3 | Java 25 | Unobfuscated Minecraft; Fabric release jars |

The full matrix uses a 4 GB maximum Gradle heap and two workers. Java 25 runs
Gradle while each Minecraft target selects its own compilation toolchain.

From the repository root on Windows:

```powershell
# Set this to your installed JDK 25 directory if the shell uses another Java.
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
.\gradlew.bat buildActive
.\gradlew.bat :1.21.1:build
.\gradlew.bat buildAll
.\gradlew.bat collectJars
.\gradlew.bat verifyReleaseJars
```

On Linux/macOS replace `.\gradlew.bat` with `bash ./gradlew`. This also works
when a Windows checkout has not retained executable permissions on the wrapper.
Short aliases such as `.\gradlew.bat :1.21.8` or `:26.3` build that target.
`clean` clears target build outputs; `buildAll` builds every registered target.

Examples for a development client (requires a graphical environment):

```powershell
.\gradlew.bat :26.3:runClient
.\gradlew.bat :1.21.1:runClient
```

`collectJars` builds all targets and synchronizes **only distributable jars** into
`build/libs`, removing stale files there. Sources and development jars stay in
individual target build directories. Names follow:

```text
nocrystalbreak-S1+mc1.21.1-fabric.jar
nocrystalbreak-S1+mc26.3-fabric.jar
```

`verifyReleaseJars` checks filenames, per-target metadata, entrypoints, shared
resources, licenses, Java bytecode and mapping namespaces. Build verification
is separate from in-game testing; no in-game testing is claimed here.

## Stonecutter development

Stonecutter **0.9.8** maintains one shared `src/client` tree. `settings.gradle`
registers the 15 targets; `stonecutter.gradle` defines the active target and build
helpers; `build.gradle` is the shared build. The Loom compatibility plugin keeps
remapped 1.21.x builds separate from unobfuscated 26.x builds.

**26.3 is the active/VCS version.** Build another target without switching it, or
switch the shared source state for development:

```powershell
.\gradlew.bat "Set active project to 1.21.8"
.\gradlew.bat buildActive
.\gradlew.bat "Reset active project"
```

Use small `//?` preprocessing guards and reusable adapters rather than copies
of whole classes. For example, in the active 26.3 state:

```java
//? >=26.3 {
return InputConstants.Type.KEYBOARD;
//?} else {
/*return InputConstants.Type.KEYSYM;
*///?}
```

The shared adapter handles key categories (1.21.9), `Identifier` naming
(1.21.11), Fabric's helper rename (26.1), and SDL keyboard input (26.3).
Compatibility code is identical within 1.21–1.21.8, 1.21.9/1.21.10, and
26.1/26.2. Edit shared source, never generated files under `versions/*/build`.

To add a future Minecraft version:

1. Register it in `settings.gradle`, keeping 26.3 as VCS unless changing the
   repository default intentionally.
2. Copy the nearest target's properties into `versions/<release>/gradle.properties`.
   Update Minecraft, Java, `loomx.loom_version`, Loader, Fabric API, Mod Menu and
   Cloth Config to compatible releases; keep `loader=fabric`.
3. Build `:<release>:build`, add narrow guards for real API differences, then run
   `buildAll verifyReleaseJars`. Do not assume future mappings or Java requirements.
4. Test affected targets in-game and restore the VCS source state before committing.

## Custom project versioning

The project does **not** use Semantic Versioning:

```text
<STAGE><MAJOR>[.<SUBVERSION>][<REVISION>]
```

`P` = Prototype, `B` = Beta, `S` = Stable. Examples: `S1`, `S1.1`, `S1.1A`,
`P2`, `B2.1B`. Omit optional components when they do not exist; `S1` is the complete
version, never `S1.0` or `S1.0.0`. Root `gradle.properties` is the canonical source.
The project/metadata version and Minecraft version remain separate; Minecraft
and loader suffixes are added only to archive filenames.

## Contributing and CI

Use `main` for development and pull requests. See [CONTRIBUTING.md](CONTRIBUTING.md)
and [AGENTS.md](AGENTS.md). Text uses LF; Windows command scripts use CRLF.
Builds, generated sources, local IDE files and Minecraft run directories are ignored.

CI runs the full matrix and jar verification on pushes and pull requests to
`main`, using Java 21/25 on Linux. It stores distributable jars as CI artifacts.
It does not create releases, modify versions or run on release-tag pushes.
Future release automation should validate the full custom tag format, require
it to match `mod_version`, reuse `verifyReleaseJars`, and attach only collected
jars. Preserve existing tags, especially `S1`, and published release history.

[Project page](https://modrinth.com/mod/safecrystal) ·
[Issues](https://github.com/mrkoszos/nocrystalbreak/issues) ·
[Stonecutter](https://plugins.gradle.org/plugin/dev.kikugie.stonecutter)
