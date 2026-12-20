# Class Mapping — original minified name → reconstructed name

The free release build minified 59 class names (single/double letters in the
`dusk.*` packages) plus their nested types. Every class was analyzed — fields,
method set, referenced Minecraft classes, string constants, call sites — and
renamed **at the bytecode level** with ASM `ClassRemapper` before decompiling,
so all references in the reconstructed sources are consistent.

| Original (obfuscated) | Reconstructed | Why |
| --- | --- | --- |
| `dusk.air.d` | `dusk.air.WeatherPipelines` | weather particle RenderPipelines (plain + masked) |
| `dusk.air.g` | `dusk.air.WeatherSurface` | weather surface + sky dome pipelines, terrain wetness |
| `dusk.air.l` | `dusk.air.TerrainMap` | 1024x1024 terrain sampling map with 64-slot paging |
| `dusk.air.o` | `dusk.air.WeatherSounds` | weather sound loops: RAIN/SNOW/FIRE/WIND/THUNDER + one-shots |
| `dusk.air.o.m` | `dusk.air.WeatherSounds.PendingThunder` | record due/distance for pending thunder |
| `dusk.air.o.r` | `dusk.air.WeatherSounds.Loop` | weather sound loop instance (volume/pitch fades) |
| `dusk.air.t` | `dusk.air.WeatherAtmosphere` | atmosphere pass pipeline + storminess |
| `dusk.air.u` | `dusk.air.WeatherParticles` | weather particle system: rain/snow/fire/ring/snowRest/spark/bolt |
| `dusk.air.u.l` | `dusk.air.WeatherParticles.Impact` | impact: x/y/z/age/life/seed/kind |
| `dusk.air.u.o` | `dusk.air.WeatherParticles.TerrainCache` | terrain height cache: keys/heights/expires |
| `dusk.air.u.r` | `dusk.air.WeatherParticles.Particle` | particle: x/y/z/v*/radius/age/kind/alive/cellX/cellZ |
| `dusk.feather.d` | `dusk.feather.WingsFeatureRenderer` | extends `class_3887` (feature renderer) and submits wing geometry |
| `dusk.feather.e` | `dusk.feather.Wings` | top-level controller: `module()`, `wears()`, `tryOn()`, `rig()`, `preview()` |
| `dusk.feather.f` | `dusk.feather.WingDesign` | enum SERAPH/RAVEN/PHOENIX/DRAGON/BUTTERFLY with label/family/description/accent |
| `dusk.feather.f.b` | `dusk.feather.WingDesign.Kind` | enum FEATHERS/MEMBRANE/BUTTERFLY |
| `dusk.feather.i` | `dusk.feather.IrisCompat` | detects the Iris shadow pass via `MethodHandle` on `IrisApi` |
| `dusk.feather.l` | `dusk.feather.WingGeometry` | builds wing meshes: pos/uv/normal arrays, finger lengths, claw shape |
| `dusk.feather.l.c` | `dusk.feather.WingGeometry.1` | javac `$SwitchMap` holder for WingDesign$Kind |
| `dusk.feather.l.r` | `dusk.feather.WingGeometry.Outline` | outline record: primaries/secondaries/tertials + widths + shapes + sheen/glow |
| `dusk.feather.m` | `dusk.feather.WingAtlas` | 2048x1024 atlas: sprite rects (`SERAPH_PRIMARY`...) and per-feather shape records |
| `dusk.feather.m.v` | `dusk.feather.WingAtlas.FeatherShape` | record: shaft/outer/inner/base/rise/taper/cap/round/notch/... feather shape |
| `dusk.feather.m.w` | `dusk.feather.WingAtlas.Sprite` | atlas sprite rect: x/y/w/h + u0/v0/u1/v1 |
| `dusk.feather.n` | `dusk.feather.WingPose` | pose parameters: raise/stroke/twist/sweep/fold/fan/curl/ruffle/flutter/billow |
| `dusk.feather.t` | `dusk.feather.WingRig` | spring rig with TAKE_OFF/HOVER/CLIMB/LAZY/FLUTTER presets and input flags |
| `dusk.feather.t.b` | `dusk.feather.WingRig.Mode` | enum SPREAD/FLAP/GLIDE/FOLD |
| `dusk.feather.t.p` | `dusk.feather.WingRig.Spring` | critically-damped spring parameter |
| `dusk.feather.t.u` | `dusk.feather.WingRig.Input` | per-tick input: ground/elytra/water/flying/crouch/seated/hurt/sprint |
| `dusk.feather.t.v` | `dusk.feather.WingRig.Preset` | preset record: hz/raise/stroke/fold/fan/twist/curl/down |
| `dusk.feather.w` | `dusk.feather.WingTextures` | prepares `wings/feathers` + `wings/glow` GPU textures |
| `dusk.feather.w.a` | `dusk.feather.WingTextures.WingTextureArray` | GPU texture array holder (extends `class_1044`) |
| `dusk.feather.w.n` | `dusk.feather.WingTextures.OwnedMips` | record albedo[]/glow[] with `close()` |
| `dusk.feather.y` | `dusk.feather.WingPalette` | colour palette per design: root/middle/tip/covert/sheen/glow/bone/claw/spots |
| `dusk.feather.y.j` | `dusk.feather.WingPalette.1` | javac `$SwitchMap` holder for WingDesign |
| `dusk.festive.b` | `dusk.festive.HatCraft` | mesh craft tables: SANTA/ELF/REINDEER colours, lengths, widths |
| `dusk.festive.b.g` | `dusk.festive.HatCraft.1` | javac `$SwitchMap` holder for HatDesign |
| `dusk.festive.b.r` | `dusk.festive.HatCraft.Mesh` | mesh buffer: position/normal/uv/colour/glow arrays |
| `dusk.festive.i` | `dusk.festive.HatDesign` | enum SANTA/FROST/ELF/REINDEER/BEANIE |
| `dusk.festive.r` | `dusk.festive.HatRenderer` | hat renderer rig: RIG/MESH/HEAD arrays, `wears()`, `preview()` |
| `dusk.festive.r.w` | `dusk.festive.HatRenderer.1` | javac `$SwitchMap` holder for HatDesign |
| `dusk.festive.w` | `dusk.festive.HatMotion` | per-player hat motion: lean/droop/bob/turn/nod physics |
| `dusk.festive.w.b` | `dusk.festive.HatMotion.1` | javac `$SwitchMap` holder for HatDesign |
| `dusk.festive.x` | `dusk.festive.HatFeatureRenderer` | feature renderer using `textures/block/white_wool.png` |
| `dusk.light.j` | `dusk.light.GlowTargets` | per-frame GPU textures: mask/coarseA/coarseB/field |
| `dusk.light.q` | `dusk.light.GlowMeshBatcher` | named mesh batcher: vertex buffer + run list |
| `dusk.light.q.e` | `dusk.light.GlowMeshBatcher.Run` | run record: slot/outline/firstVertex/vertexCount/mesh |
| `dusk.light.s` | `dusk.light.ItemGlowRenderer` | item-glow core renderer: beginFrame/extract/onDamage/composite |
| `dusk.light.s.h` | `dusk.light.ItemGlowRenderer.Spot` | glow spot: seed/presence/focus/flash/ripple/reveal/tint |
| `dusk.light.s.i` | `dusk.light.ItemGlowRenderer.Hand` | hand glow bounds: arm/held flags + measure()/include() |
| `dusk.light.s.k` | `dusk.light.ItemGlowRenderer.FrameSlot` | record (frame, slot) |
| `dusk.light.s.n` | `dusk.light.ItemGlowRenderer.IdleFog` | idle fog singleton (`class_4588`) |
| `dusk.light.s.o` | `dusk.light.ItemGlowRenderer.1` | javac `$SwitchMap` holder for FogType |
| `dusk.light.w` | `dusk.light.GlowModelWrapper` | model wrapper that delegates rendering to a marker |
| `dusk.light.w.a` | `dusk.light.GlowModelWrapper.Marker` | static Marker interface (int marker() + no-op defaults) |
| `dusk.wave.d` | `dusk.wave.ShockwaveMath` | shockwave math: level/sink/shine/turn + LANDING/STEP/BLAST |
| `dusk.wave.d.h` | `dusk.wave.ShockwaveMath.Ring` | ring record: x/z/floor/born/reach/depth/hue/kind/travel |
| `dusk.wave.f` | `dusk.wave.ShockwaveGpu` | shockwave GPU pipeline + ground/scene textures |
| `dusk.wave.i` | `dusk.wave.Shockwaves` | public entry: onLand/onStep/onBlast/preview*/beginFrame/render |
| `dusk.wave.i.f` | `dusk.wave.Shockwaves.Footing` | per-entity footing: x/z/peak/walked/grounded/tick |
| `dusk.wave.v` | `dusk.wave.GroundHeights` | ground-height cache (Long2FloatOpenHashMap with expiry) |
