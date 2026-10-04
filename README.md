# Safe Crystals

Client-side Fabric mod using **Stonecutter 0.9.8**, one shared source tree, and
Fabric as its only loader. The shared mod version is **S1** in root
`gradle.properties`.

## Supported Minecraft targets

1.21, 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8,
1.21.9, 1.21.10, 1.21.11, 26.1, 26.2, and 26.3.

The final active development and VCS version is **26.3**. Minecraft 26.2 remains
an independent supported target. Each jar declares exactly its own Minecraft
version; a successful build does not imply compatibility with adjacent releases.

## Java and mappings

| Minecraft targets | Java toolchain / bytecode | Minecraft names in development | Release jar |
| --- | --- | --- | --- |
| 1.21 through 1.21.11 | Java 21 / class version 65 | Official Mojang mappings | Remapped to Fabric intermediary |
| 26.1, 26.2, 26.3 | Java 25 / class version 69 | Unobfuscated Mojang names | Unobfuscated Fabric jar |

Run Gradle itself on **Java 25** and install both Java 21 and Java 25 JDKs.
Gradle selects the compilation toolchain from each version's `java_version`.
The full matrix uses a 4 GB maximum Gradle heap and two workers to keep
concurrent Minecraft remapping within a predictable memory budget.
Configure the IDE's Gradle JVM to Java 25 and reload the root project.
This computer's shell defaults to Java 8; a PowerShell example is:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
```

`dev.kikugie.loom-back-compat` 0.4.2 selects the correct Loom plugin variant,
applies official Mojang mappings only to obfuscated targets, and adapts
`modImplementation` / `modApi` for unobfuscated targets. Do not replace this
with one Loom variant or one mappings configuration for every release.

## Layout

- `settings.gradle`: Stonecutter, Loom compatibility plugin, registered targets,
  and `vcsVersion`.
- `stonecutter.gradle`: active version, build aliases, collection and verification.
- `build.gradle`: shared dependencies, toolchains, resource expansion and packaging.
- Root `gradle.properties`: shared mod identity/version and Gradle options.
- `versions/<minecraft-version>/gradle.properties`: every version-specific
  Minecraft, Fabric Loader, Loom, Fabric API, Mod Menu, Cloth Config and Java value.
- `src/client/java` and `src/client/resources`: the shared client source tree.
  The existing Loom split environment setup is retained; `src/main` is available
  for common code if needed later.
- `ClientCompatibility.java`: small preprocessing guards for changed APIs.

Version folders contain configuration, not hand-maintained copies of classes.
Stonecutter's generated sources, version builds, Gradle caches and run folders
are covered by the existing `.gitignore`.

## Build and collect

Run from the repository root; use `./gradlew` instead on Linux/macOS.

| PowerShell command | Result |
| --- | --- |
| `.\gradlew.bat buildActive` | Build the current active target (26.3 by default) |
| `.\gradlew.bat :1.21.1:build` | Build 1.21.1 without changing the active source state |
| `.\gradlew.bat :1.21.8:build` | Build 1.21.8 |
| `.\gradlew.bat :26.1:build` | Build 26.1 |
| `.\gradlew.bat :26.2:build` | Build the original working target |
| `.\gradlew.bat :26.3:build` | Build 26.3 |
| `.\gradlew.bat :1.21.1` | Short alias for the specific-version build; every target has one |
| `.\gradlew.bat buildAll` | Build every registered target, including checks and remapping |
| `.\gradlew.bat collectJars` | Build all targets and synchronize only distributable jars into `build/libs` |
| `.\gradlew.bat verifyReleaseJars` | Build, collect and verify every release jar |
| `.\gradlew.bat tasks` | List available tasks and version-switch tasks |

The collection directory contains only final Fabric release jars. Sources and
intermediate development jars remain in the individual version build folders.
`collectJars` synchronizes the collection, removing stale files from `build/libs`.
Do not use that directory to store unrelated artifacts.

Names follow `nocrystalbreak-<modVersion>+mc<minecraftVersion>-fabric.jar`, for
example `nocrystalbreak-S1+mc1.21.1-fabric.jar` and
`nocrystalbreak-S1+mc26.3-fabric.jar`. The version inside `fabric.mod.json`
and the Gradle project version remain the shared mod version `S1`. Minecraft
and loader qualifiers are applied only to archive filenames. This is a custom version string, not
Semantic Versioning; do not normalize it or append numeric version components.

## Stonecutter preprocessing

Use small conditional sections at API boundaries, with shared behavior outside
the condition. Reuse facade methods when registration, default values or other
API differences occur in multiple callers. Do not duplicate entire classes.
For example, in the active 26.3 source state:

```java
//? >=26.3 {
return InputConstants.Type.KEYBOARD;
//?} else {
/*return InputConstants.Type.KEYSYM;
*///?}
```

Stonecutter comments/uncomments branches when switching the active version and
processes generated sources for inactive target builds. Edit the shared `src`
files, never `versions/<version>/build/generated`.

Switch for development using the generated task:

```powershell
.\gradlew.bat "Set active project to 1.21.8"
.\gradlew.bat buildActive
.\gradlew.bat "Reset active project"
```

`Reset active project` restores the VCS source state (26.3). Run it before
committing if you developed against another target.

## Add a future target

1. Add the Minecraft release to `versions(...)` in `settings.gradle`. Leave
   `vcsVersion = '26.3'` unless deliberately changing the repository default.
2. Create `versions/<release>/gradle.properties` from the nearest working target.
   Set `minecraft_version`, `loader=fabric`, `loader_version`,
   `loomx.loom_version`, `fabric_api_version`, `modmenu_version`, `cloth_version`
   and `java_version` to compatible published values. Keep the mod version central.
3. Reload Gradle and run `.\gradlew.bat :<release>:build`. Check whether the
   Minecraft release is obfuscated and whether the Loom compatibility plugin
   needs updating. Do not assume a future version uses the same names or Java.
4. Switch the active version if needed and add narrow preprocessing guards in
   the shared adapter or the affected call site. Preserve the existing behavior.
5. Run `.\gradlew.bat buildAll verifyReleaseJars`. Test the new target and the
   affected old targets in-game: obsidian attack protection while holding an End
   Crystal, B-key toggling, actionbar feedback, key rebinding, saved settings,
   and the Mod Menu screen. Restore the VCS source state before committing.

## Compatibility boundaries

The shared adapter isolates four API boundaries: string versus registered key
categories (1.21.9), `ResourceLocation` versus `Identifier` (1.21.11), Fabric's
key-binding helper rename (26.1), and GLFW keysym versus SDL keyboard input (26.3).
The default B key comes from Minecraft's `InputConstants.KEY_B` on every target.

| Targets sharing compatibility code | Category / identifier | Fabric helper | Keyboard type |
| --- | --- | --- | --- |
| 1.21 through 1.21.8 | String category | `KeyBindingHelper` | `KEYSYM` |
| 1.21.9, 1.21.10 | Registered category / `ResourceLocation` | `KeyBindingHelper` | `KEYSYM` |
| 1.21.11 | Registered category / `Identifier` | `KeyBindingHelper` | `KEYSYM` |
| 26.1, 26.2 | Registered category / `Identifier` | `KeyMappingHelper` | `KEYSYM` |
| 26.3 | Registered category / `Identifier` | `KeyMappingHelper` | `KEYBOARD` |

Protection, toggling, actionbar feedback, configuration persistence, developer
logging and Mod Menu integration stay in the shared mod code.

## Artifact verification

All fifteen targets were added and built progressively, with `buildAll` rerun
at each stage. After switching the active/VCS version to 26.3, a clean build of
the full matrix, collection and release verification passed again. `buildActive`
and the short aliases `:1.21.1`, `:1.21.8`, `:26.1` and `:26.3` were also checked.
No in-game launch was performed, and the project has no automated gameplay tests.

`verifyReleaseJars` checks the collection against every registered target,
including filenames, exactly one target-specific `fabric.mod.json`, mod and
loader versions, Minecraft and Java constraints, entrypoint classes, every
shared resource, the license, Java bytecode versions, and intermediary versus
unobfuscated Minecraft references. There are currently no mod mixins or access
wideners to port or validate. No in-game compatibility claim is made by these
build and artifact checks.

References: [Stonecutter](https://plugins.gradle.org/plugin/dev.kikugie.stonecutter),
[official Fabric template](https://github.com/stonecutter-versioning/stonecutter-template-fabric),
[Fabric API](https://modrinth.com/mod/fabric-api/versions),
[Mod Menu](https://modrinth.com/mod/modmenu/versions), and
[Cloth Config](https://modrinth.com/mod/cloth-config/versions).
