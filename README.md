# SoberClient

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-green.svg)](https://minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-Loader-orange.svg)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21-yellow.svg)](https://openjdk.java.net/)

**SoberClient** is a Minecraft **1.21.11** Fabric utility client focused on DonutSMP base
finding, raiding helpers and animated cosmetics. This repository is a complete
reconstructed source tree of the release jar `Sober-Client-Mod-v1.0.0-Fabric-1.21.11.jar`:

- all **525 source files** (886 compiled classes) decompiled with CFR, repaired and
  reorganized under their original `dev.sober.*` package names,
- every original asset, shader (GLSL), sound (`.ogg` / `.pcm`), skin model (`.glb`) and
  license file carried over byte-for-byte,
- the build pipeline produces an installable Fabric mod jar that is functionally
  identical to the official release (same entrypoint `dev.sober.SoberClient`,
  same 119 mixins, same resources).

> The upstream project publishes under **GPL-3.0-only** (see `LICENSE` /
> `LICENSE_soberclient` in the jar). This reconstruction keeps that license.

```text
scripts/setup.sh   →  one-time dependency download (Minecraft jar, mappings, libraries)
./gradlew build    →  build/libs/soberclient-1.0.0.jar  (installable Fabric mod)
```

## Features

- **Base finding toolkit** — AdvancedFinder, ChunkScanner, OreSim seed prediction,
  NetheriteFinder, AmethystBypass, LightEsp and 14 more modules in the
  `BASE_FINDING` / `BASE_RAID` categories
- **DonutSMP integration** — AuctionHouse, AuctionSniper, Product, PanicPay, FakePay,
  StaffList, ActivityInspector, AutoReconnect and friends
- **Combat & movement** — KillAura, AimAssist, TriggerBot, ElytraFly with 6 flight
  modes, Speed, Jesus, Boatfly, EntityControl
- **Rendering extras** — animated skies (30+ GLSL sky shaders), item glint effects,
  custom totems/models, knife rendering with trails, ESP systems
- **Utility** — ClickGUI with settings panes, HUD widgets, Spotify integration with
  synced lyrics, Discord RPC, crash/antivanish trackers
- **119 mixins** (85 core + 34 feature) wired through `soberclient.mixins.json` and
  `soberclient.features.mixins.json`
- Kotlin-free: plain Java 21, no external dependencies beyond Fabric API, JNA and LWJGL

The full module catalogue lives in [docs/MODULES.md](docs/MODULES.md).

## Repository layout

```text
src/main/java/       full reconstructed sources (dev.sober.*)
src/main/resources/  fabric.mod.json, mixin configs, assets, shaders, sounds
docs/MODULES.md          module reference generated from the sources
docs/MIXINS.md           the 119 mixin/accessor hooks with real names
docs/DECOMPILE-NOTES.md  how this tree was reconstructed from the jar
NOTICE.md            third-party credits and licenses (SkyFX, Anubis, Odin, fonts)
FONT-LICENSES.txt    full license texts of the bundled typefaces
tools/AwApply.java   minimal access-widener applier used by the build
scripts/setup.sh     downloads Minecraft 1.21.11 + intermediary + libraries,
                     applies Fabric API access wideners to the Minecraft jar
scripts/build.sh     compiles the tree and packages the mod jar (same as gradlew build)
```

## Building

Requires **JDK 21** and internet access for the one-time setup.

```bash
./gradlew build            # gradle build (runs setup automatically if needed)
# or, without gradle:
scripts/setup.sh           # once
scripts/build.sh           # compile + package → build/libs/soberclient-1.0.0.jar
```

The build remaps the official Minecraft 1.21.11 client jar to the Fabric
**intermediary** namespace (the same namespace the official release was compiled
against), applies the access wideners declared by Fabric API, and compiles this tree
against the result. The produced jar drops into the `mods` folder of a Fabric 1.21.11
instance next to Fabric API.

## Reconstruction notes

- `com.mojang.blaze3d` render pipeline types (GuiBatch / GuiQuads element records) were
  restored as Java records after CFR flattened them,
- the CFR-generated artifacts (`(Object)` casts, duplicated variable declarations,
  split ternaries, broken try-with-resources) were repaired so the tree compiles
  cleanly with `javac 21`,
- no behavior was changed intentionally; if you spot a deviation from the official
  jar, please open an issue.

## License

GPL-3.0-only, same as the upstream jar. See [LICENSE](LICENSE) and
[LICENSE_soberclient](LICENSE_soberclient).
