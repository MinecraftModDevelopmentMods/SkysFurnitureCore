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

## Eclipse development

Import the project as an Existing Gradle Project with the wrapper. Add a
Java 8 JDK under **Java > Installed JREs** and select it for the
**JavaSE-1.8** execution environment. Gradle itself runs on Java 17 or newer.

Buildship import and **Gradle > Refresh Gradle Project** generate
`runClient` and `runServer` Java Application launches. To generate them
from a shell, run `gradlew.bat prepareEclipse` and refresh the Eclipse
project. The launches use the Core development JAR built during Gradle
sync, so refresh Gradle after editing sources or resources. The client and
server use separate directories under `run`. On first launch, review the
dedicated server EULA in `run/server/eula.txt` before starting it again.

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

For addon dry goods, call `BarrelBulkStorage.registerItem(item, capacity)` during init. Registration freezes at post-init.
This only makes the item eligible for upright bulk barrels; it does not enable fluid processing or add ingredient slots.
Provide a surface descriptor and client renderer for the item to reuse its 3D shape in furniture barrel piles. Opt into
`Descriptor.withProduceTray()` separately to allow portable trays to use the descriptor's shelf layout and quantity.

Use `BarrelBulkStorage.registerGranularItem(item, capacity, rgbColour)` for fine seeds or grain. Furniture renders these
as a continuous fill with kernels touching its surface, rather than widely spaced copies of a vegetable-sized display.
This display hint leaves the capacity, item data, insertion and extraction rules unchanged.
