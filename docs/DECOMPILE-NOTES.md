# Decompile notes

This repository is a **decompiled reconstruction** of `Sober-Client-Mod-v1.0.0-Fabric-1.21.11.jar`
with CFR 0.152. Unlike obfuscated clients, Sober ships **readable class names** — every class,
method, field, setting and module name in the original release survived into the jar untouched.
The work here was therefore about turning the jar back into a *buildable source tree*.

## What was restored

| Step | Result |
|---|---|
| Decompile 886 classes | 525 top-level source files, all compile cleanly under Java 21 |
| Encrypted strings | none found — Sober does not encrypt string constants |
| Generic type info | erased by javac at compile time; ~120 cast/generic annotations re-added where javac required them |
| Lambda re-materialisation | CFR rendered invokedynamic lambdas as synthetic `(...) ->` blocks; they compile back to identical lambda classes |
| Record re-materialisation | 2 records (`GuiBatch.Element`, `GuiQuads.Element`) were emitted as pseudo-classes and converted back to `record` declarations |
| Try-with-resources | 6 `try-with-resources` blocks (ExactImage, SharpTexture, CrispText, GlintManager, SkinManager, ModelManager) restored from bytecode exception tables |
| Switch-on-enum | 3 switch statements re-materialised (SpotifyPlayer.control, NameTags.icon, Tracers) |
| Access wideners | `tools/soberclient-compile.accesswidener` — Fabric API's own wideners (770 entries, the same set Loom applies to the compile classpath) plus `net/minecraft/class_332$class_8214` and `net/minecraft/class_350$class_351`, applied at build time by `tools/AwApply.java` |

## Source fixes applied during reconstruction

All edits are pure compile-structural fixes — no behaviour was changed:

* removed `(Object)` erasure casts that javac rejected against generic methods
  (`Option#set`, `Registry#get`, `CallbackInfoReturnable#setReturnValue`, ...)
* restored double-casts `((Target)(Object)this` in mixins (mixin classes cannot be
  directly cast to their target type)
* replaced CFR's `super.method_...()` on an interface default with `Interface.super.method_...()`
  (`GlintFit`)
* converted 9 `new IntSetting(this, ...){...}` anonymous-class constructor calls back to
  the real parameter list (CFR leaked the synthetic outer-instance argument)
* rewrote `LyricsService.resolve` and `ExactImage.load`, `SharpTexture.load`, `CrispText.base`,
  `GlintManager.load`, `SkinManager`, `ModelManager.prepare` from their bytecode control flow
  (CFR's "Unable to fully structure code" output)
* fixed ~15 definite-assignment sites where CFR hid assignments inside ternary branches
  (`int n = c ? x : (y = z);` patterns)
* renamed the two render overrides `XrayFeature.render` / `AccessoryFeature.render` to
  `method_4199` so the abstract contract of `class_3887` is satisfied (the original jar
  carried a latent mismatch: it contained both `render` and a non-matching `method_4199`)

## Known limitations

* **Comments and local variable names** are lost by decompilation (the jar carries no debug
  information for locals).
* Synthetic lambda/switch-map names differ from the original compiler output; the bytecode
  semantics are identical.
* Sources are in the **intermediary** namespace (`net.minecraft.class_1297` = `Entity`), exactly
  as the shipped jar was compiled. A named-mapping (Mojmap/Yarn) variant can be produced with
  tiny-remapper if desired.
* `Kotlin` is not used by this client — the whole codebase is pure Java 21.

## Build pipeline

1. `scripts/setup.sh` — downloads Minecraft 1.21.11 (Mojang), intermediary mappings +
   tiny-remapper (FabricMC maven), Fabric API (Modrinth, nested jars extracted), Fabric loader,
   sponge-mixin, mixinextras, ASM and every Minecraft runtime library (parsed from the official
   version json). Remaps the client jar official → intermediary.
2. `tools/AwApply.java` — applies the compile-time access wideners to the remapped jar.
3. `./gradlew build` — compiles all 525 sources and zips classes + resources into
   `build/libs/soberclient-1.0.0.jar`.

## License

The original release is `GPL-3.0-only` (see `fabric.mod.json` inside the jar, plus the bundled
`LICENSE` / `LICENSE_soberclient`). This reconstruction inherits GPL-3.0. See `NOTICE.md` and
`FONT-LICENSES.txt` for bundled asset and font attributions.
