# Skys Furniture Core

Skys Furniture Core is a library mod for Minecraft 1.10.2 and Forge
12.18.3.2511. It provides shared seating, drawer inventories, item surfaces,
lamp behaviour and barrel processing for other mods.

| | |
| --- | --- |
| Mod ID | `skysfurniturecore` |
| Maven | `zone.moddev.mc:skys-furniture-core:0.1.0.110021` |
| Java package | `zone.moddev.mc.skysfurniturecore` |
| License | [LGPL-2.1](LICENSE.md) |

## Build

Use Java 17 for Gradle and an Adoptium Java 8 toolchain to compile.

```powershell
.\gradlew.bat check build
```

The runtime JAR to upload to CurseForge is
`build/libs/skys-furniture-core-0.1.0.110021.jar`. Declare Minecraft 1.10.2,
Forge, and support for both clients and dedicated servers. The CurseForge
project ID in `gradle.properties` is unassigned until the project is created.

The Maven publication includes the runtime, sources, Javadocs and the
`deobf` development classifier. Use `publishToMavenLocal` for development
without a sibling checkout. If a release repository is available, supply
`MAVEN_UPLOAD_URL`, `MAVEN_UPLOAD_USERNAME`, and `MAVEN_UPLOAD_PASSWORD`
to enable `publishCorePublicationToReleaseRepository`.

## Use from another mod

Develop against the `deobf` classifier or the local
`build/libs-dev/skys-furniture-core-0.1.0.110021-deobf.jar`. Declare a Forge
dependency on `skysfurniturecore` and install the runtime JAR on the client
and server. Register your own blocks, items, recipes and models under your
own namespace.

The [standalone examples](src/probe/java/fixture/furniture) show a furniture
mod using the API and a separate mod adding barrel recipes. Build the probe
with `gradlew.bat renameProbeJar` and run
`build/probe/furniture-core-probe.jar` and the Core runtime JAR on a
disposable stock Forge server. The probe reports
`SKYS FURNITURE CORE STANDALONE PROBE PASSED`.
