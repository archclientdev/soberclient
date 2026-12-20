# De-compile & De-obfuscation Notes

This document describes how the reconstructed source tree in this repository
was produced from the release jar `SOBER CLIENT FREE (ACTIVITIY) YEPESTEIN.jar`
(build date 2026-12-19, sha256 `3ad57be758c625c456193471c839e361f7135729cde3636dbf823edb1653bf4c`).

## 1. Starting point

- Fabric mod jar, 767 classes, Minecraft **1.21.11**, Fabric Loader >= 0.18.4, Java 21.
- Entrypoints: `dev.sober.SoberClient` plus 10 more `client` entrypoints in
  `fabric.mod.json`; 12 mixin configs; 1 access widener.
- Most of the codebase already carried readable names (`dev.sober.*`, `dusk.*`):
  this free build only minified names inside five `dusk` sub-packages
  (`feather`, `festive`, `light`, `wave`, `air`) — 29 top-level classes with
  1–2 character names plus their nested types.

## 2. Verification passes (before renaming)

- **constant pool scan** (custom parser): 0 `invokedynamic`, 0 obfuscation
  `constantdynamic` — the 1147 condy entries are standard javac output
  (`makeConcatWithConstants` 389, `getAsBoolean` 104, `accept` 102, `get` 87,
  record `toString/hashCode/equals` 78+78+78, ...).
- **string encryption scan**: no long base64/hex blobs, no AES/DES machinery
  classes, no junk getter calls. Strings are plaintext in the pool.
- **member name scan**: single-letter fields such as `x/y/z/w/h/mc/uv` are the
  author's own idioms (coordinates, sizes, `mc` = MinecraftClient), not
  obfuscation; they were kept.

## 3. Renaming

Each of the 59 minified classes (top-level + nested + javac `$SwitchMap`
holders) was analyzed:

- class hierarchy (superclass, interfaces, e.g. `extends class_3887` ⇒ feature renderer),
- field set and method set (e.g. `dusk.feather.u` has 2600-particle arrays and
  RAIN/SNOW/FIRE/RING kind constants ⇒ `WeatherParticles`),
- referenced Minecraft classes and asset ids (`pipeline/drops`,
  `core/weather_particles` ⇒ Atmosphere weather),
- literal strings ("Seraph", "Raven", ... ⇒ wing designs).

Renames were applied **at the bytecode level** using ASM `ClassRemapper`
(`scripts/sober/SoberRename.java`), so `InnerClasses`/`NestMembers`
attributes, signatures, descriptors and every cross-class reference were
rewritten atomically. The mapping table lives in
[CLASS-MAPPING.md](CLASS-MAPPING.md).

## 4. Decompilation

The whole renamed jar was decompiled in a single CFR 0.152 pass:

```text
java -jar cfr.jar sober-renamed.jar --outputdir src-final
```

- 498 `.java` files = all 767 classes (nested and anonymous classes are merged
  into their outer file by CFR, verified 0 missing top-level classes).
- `net.minecraft.class_*` / `method_*` / `field_*` intermediary names are kept
  exactly as authored — resolving them needs the yarn mappings at build time.

## 5. Post-decompile checks

- `grep` scans for 1–2 character class/enum/interface/record declarations: **0 hits**.
- `invokedynamic` in sources: **0 hits**.
- encrypted-string patterns (40+ base64 chars): **0 hits**.
- All 59 renamed classes verified present under their new names; spot-checked
  cross-package references (`SoberClient` → `WeatherSounds.tick`, `Wave` →
  `Shockwaves.clear`) resolve.
