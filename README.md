# SoberClient

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-green.svg)](https://minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric--Loader-0.18.4+-orange.svg)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21-yellow.svg)](https://openjdk.java.net/)

**SoberClient** is a Minecraft **1.21.11** Fabric utility client by **yepestein**
focused on DonutSMP base finding, raiding helpers, animated cosmetics and
client-side weather. This repository is a complete, fully de-obfuscated and
decompiled source reconstruction of the free release build
`SOBER CLIENT FREE (ACTIVITIY) YEPESTEIN.jar` (built 2026-12-19):

- all **498 source files** covering **767 compiled classes** (every class,
  including nested and anonymous ones) decompiled with CFR 0.152,
- **zero obfuscation**: every class carries a real, meaningful name — the 59
  short/minified classes of the original build were identified by function and
  renamed at the bytecode level before decompiling (see
  [docs/CLASS-MAPPING.md](docs/CLASS-MAPPING.md)),
- every original asset carried over byte-for-byte: shaders, sounds, skins,
  fonts, textures, the access widener and all 12 mixin configs,
- the release jar itself is published as a GitHub Release asset.

> The upstream project publishes under **GPL-3.0-only** (see the `LICENSE`
> inside the jar and `NOTICE.md`). This reconstruction keeps that license.

## What is inside

| Area | Packages | Highlights |
| --- | --- | --- |
| Core client | `dev.sober` | ModuleManager, Config/ConfigSlots, ClickGui keybind, chat bridge |
| Modules | `dev.sober.modules` | 60+ modules: AdvancedFinder, AuctionHouse, KillAura, ElytraFly, AutoCrystal (combat suite), PlayerESP, SusChunks, LightFinder, SpawnerBeam, NetheriteFinder, Freecam, Velocity ... |
| Combat suite | `dev.sober.combat` | AimAssist, AnchorMacro, AutoCrystal, AutoTotem, CrystalOptimizer, MaceBomber, ShieldBreaker, TriggerBot, HoverTotem, StaticHitBoxes ... |
| Event system | `dev.sober.event` | pooled event types, priority stages, lambda listener factory |
| GUI | `dev.sober.gui` | glass-style ClickGUI, dropdowns, panels, HUD widgets, theming |
| Settings | `dev.sober.setting` | booleans, sliders, modes, text, colors, keybinds (+ `lite` variants) |
| Dusk visuals | `dusk` | Wardrobe (wings, hats, glints, totems, skies, pearls, skins), Panorama, Plates, NowPlaying, Dance/Choreo |
| Atmosphere weather | `dusk.air` | client-side rain/snow/thunder: particle system, terrain wetness map, weather sounds, atmosphere pass |
| Wings | `dusk.feather` | animated elytra-style wings: 5 designs, spring rig, mesh builder, texture atlas |
| Item Glow | `dusk.light` | item/monster glow renderer with mask + coarse fields, hand glow |
| Shockwave | `dusk.wave` | landing/step/blast ground shockwaves with GPU pipeline |
| Festive | `dusk.festive` | animated Christmas hats: 5 designs with per-player motion |
| FieldKit | `dusk.cord` | base/block-entity finding, Activity Inspector, Cord Finder, Shaders, ClearView, FieldKit |
| NanoVG HUD | `org.lwjgl.nanovg` | bundled NanoVG bindings (upstream library, kept as-is) |

## Module catalogue

The full module list with categories and descriptions lives in
[docs/MODULES.md](docs/MODULES.md).

## Building

The tree is laid out as a standard Fabric/Gradle project:

```text
src/main/java/       de-obfuscated, decompiled sources (dev.sober.*, dusk.*)
src/main/resources/  assets, shaders, sounds, mixin configs, fabric.mod.json
```

A `build.gradle` is included for reference; it mirrors the metadata of the
original mod (id `soberclient`, Minecraft 1.21.11, Fabric Loader >= 0.18.4,
Java 21). Because the Minecraft and Fabric API dependencies are not published
through this repository, use the published release jar for installation:

1. grab `soberclient-2.0.0.jar` from [Releases](../../releases),
2. drop it into your `.minecraft/mods` folder together with Fabric Loader
   0.18.4+ and Fabric API for Minecraft 1.21.11.

## De-obfuscation notes

- The original free build minified 59 class names (single letters such as
  `dusk.feather.f`, `dusk.air.u`) plus their nested types. Each was analyzed
  (fields, references, string constants, usage) and given a functional name
  — e.g. `dusk.feather.f` is the wing-design enum, so it became `WingDesign`;
  `dusk.air.u` is the weather particle system, so it became `WeatherParticles`.
- Renames were applied **at the bytecode level** (ASM `ClassRemapper`), then
  the whole jar was decompiled in one pass, so every cross-reference in the
  sources you see here is consistent.
- Yarn intermediary names (`net.minecraft.class_310` etc.) are kept verbatim,
  exactly as the original author wrote them; a `build.gradle` with the yarn
  mapping would render them as friendly names at build time.
- No string encryption, invokedynamic obfuscation or dead-code traps were
  present in this build; 1147 `constantdynamic` entries are ordinary javac
  lambda/record machinery.

See [docs/CLASS-MAPPING.md](docs/CLASS-MAPPING.md) for the full 59-entry
mapping table and [docs/DECOMPILE-NOTES.md](docs/DECOMPILE-NOTES.md) for the
process.

## License

GPL-3.0-only — same license as the upstream jar (`LICENSE` file inside the
jar, `NOTICE.md`). Bundled third-party credits: `FONT-LICENSES.txt`,
`GLINT-CREDITS.txt`, `NANOVG-CREDITS.txt`, `PEARL-CREDITS.txt`,
`TOTEM-CREDITS.txt` in `src/main/resources`.
