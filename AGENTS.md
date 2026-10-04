# Development rules

- Preserve Stonecutter 0.9.8, Fabric, the shared build scripts and all 15
  registered Minecraft targets. Do not replace this project with a template.
- Keep 26.3 active and `vcsVersion = '26.3'` unless explicitly instructed otherwise.
  Restore that source state with `Reset active project` before handing off changes.
- Edit shared `src/client/java` and `src/client/resources` first. Use small
  Stonecutter `//?` compatibility guards only where APIs differ; reuse adapters
  such as `ClientCompatibility`. Do not duplicate entire version-specific classes.
- Never manually edit generated files under `versions/*/build` or Gradle caches.
- Keep dependency versions in `versions/<minecraft>/gradle.properties` and the
  canonical project version only in root `gradle.properties`.
- Versions use `<STAGE><MAJOR>[.<SUBVERSION>][<REVISION>]`, not SemVer.
  `P` = Prototype, `B` = Beta, `S` = Stable. `S1` is a complete version string.
  Never pad missing components, normalize to SemVer or append Minecraft to the
  project/metadata version. Minecraft/loader suffixes belong only to jar names.
- Run Gradle on Java 25. Keep Java 21 toolchains and release compilation for
  1.21.x and Java 25 toolchains and release compilation for 26.x.
- Preserve remapping Loom and Mojang mappings for 1.21.x, unobfuscated Loom for
  26.x, and the existing Loom compatibility plugin.
- After compatibility or build changes, run `buildAll` and `verifyReleaseJars`.
  Use `.\gradlew.bat` on Windows or `bash ./gradlew` on Linux/macOS.
- Preserve the public name Safe Crystals, mod ID `nocrystalbreak`, Java package,
  configuration names and existing behavior unless a rename is requested.
- Never claim in-game compatibility without actual in-game tests. Report build
  and artifact verification separately from gameplay testing.
- Use repository line endings: LF for text and CRLF for Windows command scripts.
  Keep binaries intact, and do not commit build output, caches or local IDE files.
- Preserve release tags and published history. Never move `S1`, force-push, amend
  a published release or delete a branch with unique commits during cleanup.
- Do not commit, push or publish a release without an explicit instruction.
