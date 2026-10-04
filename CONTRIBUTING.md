# Contributing to Safe Crystals

Base development and pull requests on `main`. Install JDKs 21 and 25, run Gradle
with Java 25, and follow [AGENTS.md](AGENTS.md) for source, versioning and build rules.

Keep changes focused. Edit shared source, add narrow compatibility guards where
needed, and keep dependency numbers in each target's properties file. Before
submitting, restore the VCS source state and validate every target:

```powershell
.\gradlew.bat "Reset active project"
.\gradlew.bat buildAll verifyReleaseJars
```

On Linux/macOS use `bash ./gradlew` instead of `.\gradlew.bat`.
In a pull request, explain the behavior change, affected Minecraft versions,
build results and any in-game tests performed. Report whether gameplay was
tested rather than inferring it from compilation. Do not include generated files.

For bug reports, include the Minecraft version, Fabric Loader and dependency
versions, reproduction steps, and relevant logs with personal information removed.

Project versions are custom strings such as `S1` or `S1.1A`, not SemVer.
Version changes and release tags require a maintainer's explicit instruction.
Historical release tags must remain unchanged.
