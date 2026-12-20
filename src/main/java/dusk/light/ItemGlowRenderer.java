/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.GpuQuery
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
 *  net.minecraft.class_10017
 *  net.minecraft.class_11659
 *  net.minecraft.class_11785
 *  net.minecraft.class_12137
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1531
 *  net.minecraft.class_1542
 *  net.minecraft.class_1569
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1921
 *  net.minecraft.class_243
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  net.minecraft.class_5636
 *  net.minecraft.class_630
 *  net.minecraft.class_630$class_628
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  net.minecraft.class_777
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.jspecify.annotations.Nullable
 *  org.lwjgl.system.MemoryUtil
 */
package dusk.light;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.GpuQuery;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import dusk.ItemGlow;
import dusk.Wave;
import dusk.light.GlowMeshBatcher;
import dusk.light.GlowModelWrapper;
import dusk.light.GlowTargets;
import dusk.light.Pipelines;
import dusk.lighthooks.M1605;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.class_10017;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_12137;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_5636;
import net.minecraft.class_630;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_777;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

public final class ItemGlowRenderer {
    static final int MAX_SLOTS = 128;
    private static final int MAX_RECTS = 16;
    private static final int SLOT_FLOATS = 16;
    private static final int UBO_SIZE = 352;
    private static final int SLOTS_SIZE = 8192;
    private static final int MAX_STEPS = 8;
    private static final int MAX_REACH = 126;
    private static final int ARM = 1;
    private static final int HELD = 2;
    private static final int FIRST_ENTITY = 3;
    private static final int MARKER = 0x3C000000;
    private static final float FADE_SECONDS = 0.35f;
    private static final float REVEAL_SECONDS = 0.6f;
    private static final float RIPPLE_SECONDS = 0.7f;
    private static final float HAND_GONE_SECONDS = 0.25f;
    private static final long FORGET_NANOS = 2000000000L;
    private static final int ROSE = 16740252;
    private static final int[] RARITY = new int[]{0, 16767354, 8840959, 16746220};
    private static final RenderStateDataKey<FrameSlot> MARK = RenderStateDataKey.create(() -> "sober:radiance");
    private static final GlowMeshBatcher WORLD = new GlowMeshBatcher("Sober world glow");
    private static final GlowMeshBatcher HAND = new GlowMeshBatcher("Sober hand glow");
    private static final Int2ObjectOpenHashMap<Spot> TRACKS = new Int2ObjectOpenHashMap();
    private static final Spot ARM_TRACK = new Spot(0.137f);
    private static final Spot HELD_TRACK = new Spot(0.571f);
    private static long lastNanos;
    private static long frame;
    private static float dt;
    private static float flow;
    private static float fadeLinear;
    private static float fade;
    private static boolean active;
    private static boolean inLevel;
    private static @Nullable class_638 lastLevel;
    private static final Matrix4f levelViewProjection;
    private static final Matrix4f hudProjection;
    private static final Matrix4f handMatrix;
    private static final Vector4f corner;
    private static int width;
    private static int height;
    private static float px;
    private static final float[] slots;
    private static int slotCount;
    private static boolean maskStarted;
    private static boolean handDrawn;
    private static long handSeen;
    private static final @Nullable class_1792[] heldNow;
    private static final @Nullable class_1792[] heldLast;
    private static boolean submittingItem;
    private static final float[] armBounds;
    private static final float[] heldBounds;
    private static float line;
    private static float halo;
    private static float wisps;
    private static float lineWidth;
    private static float glow;
    private static float fill;
    private static float sparkles;
    private static final float[] palette;
    private static final float[] paletteTarget;
    private static boolean settled;
    private static final GlowTargets TARGETS;
    private static GpuBuffer uniforms;
    private static GpuBuffer slotUniforms;
    private static GpuBuffer stepUniforms;
    private static ByteBuffer staging;
    private static ByteBuffer slotStaging;
    private static ByteBuffer stepStaging;
    private static int stepStride;
    private static final float[] rects;
    private static int rectCount;
    private static @Nullable String lastError;
    private static boolean timing;
    private static GpuQuery pendingQuery;
    private static double timingGpu;
    private static double timingCpu;
    private static int timingFrames;

    private ItemGlowRenderer() {
    }

    public static void beginFrame(Matrix4f matrix4f, Matrix4f matrix4f2) {
        if (false) {
            inLevel = false;
            return;
        }
        long l = System.nanoTime();
        boolean bl = lastNanos != 0L && l - lastNanos < 500000000L;
        dt = bl ? Math.min((float)(l - lastNanos) / 1.0E9f, 0.1f) : 0.0f;
        lastNanos = l;
        ++frame;
        class_310 class_3102 = class_310.method_1551();
        ItemGlow itemGlow = ItemGlow.RADIANCE;
        if (class_3102.field_1687 != lastLevel) {
            lastLevel = class_3102.field_1687;
            TRACKS.clear();
            ARM_TRACK.restart();
            HELD_TRACK.restart();
            settled = false;
        }
        fadeLinear = bl ? ItemGlowRenderer.approach(fadeLinear, itemGlow.enabled() ? 1.0f : 0.0f, dt / 0.35f) : (itemGlow.enabled() ? 1.0f : 0.0f);
        fade = fadeLinear * fadeLinear * (3.0f - 2.0f * fadeLinear);
        WORLD.reset();
        HAND.reset();
        slotCount = 3;
        maskStarted = false;
        handDrawn = false;
        boolean bl2 = active = fade > 0.0f && class_3102.field_1687 != null && class_3102.field_1724 != null && !class_3102.field_1773.method_35765() && ItemGlowRenderer.ready();
        if (!active) {
            settled = false;
            inLevel = false;
            return;
        }
        inLevel = true;
        ItemGlowRenderer.ease(itemGlow);
        flow += dt * itemGlow.speed.floatValue();
        if (flow > 3600.0f) {
            flow -= 3600.0f;
        }
        levelViewProjection.set((Matrix4fc)matrix4f2).mul((Matrix4fc)matrix4f);
        class_276 class_2762 = class_3102.method_1522();
        width = class_2762.field_1482;
        height = class_2762.field_1481;
        px = Math.max(0.75f, (float)height / 1080.0f);
        if (!TRACKS.isEmpty()) {
            TRACKS.values().removeIf(spot -> l - spot.seen > 2000000000L);
        }
    }

    public static void endLevel() {
        inLevel = false;
    }

    private static void ease(ItemGlow itemGlow) {
        Wave.Palette palette = Wave.Palette.resolve((String)itemGlow.palette.get(), itemGlow.color.argb());
        ItemGlowRenderer.set(paletteTarget, 0, palette.first);
        ItemGlowRenderer.set(paletteTarget, 3, palette.second);
        ItemGlowRenderer.set(paletteTarget, 6, palette.accent);
        float f = settled ? 1.0f - (float)Math.exp((double)(-dt) * 6.0) : 1.0f;
        for (int i = 0; i < ItemGlowRenderer.palette.length; ++i) {
            int n = i;
            ItemGlowRenderer.palette[n] = ItemGlowRenderer.palette[n] + (paletteTarget[i] - ItemGlowRenderer.palette[i]) * f;
        }
        String string = (String)itemGlow.style.get();
        boolean bl = string.equals("Aura");
        boolean bl2 = string.equals("Outline");
        line += ((bl ? 0.5f : 1.0f) - line) * f;
        halo += ((bl ? 0.3f : (bl2 ? 0.14f : 1.0f)) - halo) * f;
        wisps += ((bl ? 1.0f : 0.0f) - wisps) * f;
        lineWidth += (itemGlow.width.floatValue() - lineWidth) * f;
        glow += (itemGlow.glow.floatValue() - glow) * f;
        fill += (itemGlow.fill.floatValue() - fill) * f;
        sparkles += ((itemGlow.sparkles.enabled() ? 1.0f : 0.0f) - sparkles) * f;
        settled = true;
    }

    public static void extract(class_1297 class_12972, class_10017 class_100172) {
        if (!active || !inLevel || class_100172.field_53333) {
            return;
        }
        try {
            int n;
            class_1309 class_13092;
            class_1309 class_13093;
            float f;
            ItemGlow itemGlow = ItemGlow.RADIANCE;
            class_310 class_3102 = class_310.method_1551();
            if (!ItemGlowRenderer.radiates(class_12972, itemGlow, class_3102) || slotCount >= 128) {
                return;
            }
            double d = Math.sqrt(class_100172.field_53332);
            if (d > (double)(f = itemGlow.range.floatValue())) {
                return;
            }
            Spot spot = (Spot)TRACKS.get(class_12972.method_5628());
            long l = System.nanoTime();
            if (spot == null) {
                spot = new Spot(ItemGlowRenderer.hash(class_12972.method_5628()));
                TRACKS.put(class_12972.method_5628(), (Object)spot);
            }
            spot.seen = l;
            float f2 = 1.0f - ItemGlowRenderer.smoothstep(f * 0.8f, f, (float)d);
            f2 *= ItemGlowRenderer.visibility(class_3102, (float)d);
            if (class_12972 instanceof class_1309 && (class_13093 = (class_1309)class_12972).method_29504()) {
                f2 *= 1.0f - Math.min(1.0f, (float)class_13093.field_6213 / 10.0f);
            }
            int n2 = 0;
            float f3 = 0.0f;
            if (itemGlow.health.enabled() && class_12972 instanceof class_1309 && (class_13092 = (class_1309)class_12972).method_6063() > 0.0f) {
                float f4 = Math.clamp(class_13092.method_6032() / class_13092.method_6063(), 0.0f, 1.0f);
                n2 = 16740252;
                f3 = 0.9f * (1.0f - ItemGlowRenderer.smoothstep(0.3f, 0.95f, f4));
            }
            if (itemGlow.rarity.enabled() && class_12972 instanceof class_1542 && (n = RARITY[(class_13092 = (class_1542)class_12972).method_6983().method_7932().ordinal()]) != 0) {
                n2 = n;
                f3 = 0.8f;
            }
            ItemGlowRenderer.step(spot, f2, class_12972 == class_3102.field_1692, n2, f3);
            int n3 = slotCount++;
            int n4 = n3 * 16;
            float f5 = Math.max(0.6f, 0.35f * Math.max(class_100172.field_53329, class_100172.field_53330));
            float f6 = class_100172.field_53329 * 0.5f + f5;
            class_243 class_2432 = class_3102.field_1773.method_19418().method_71156();
            ItemGlowRenderer.project(levelViewProjection, (float)(class_100172.field_53325 - class_2432.field_1352), (float)(class_100172.field_53326 - class_2432.field_1351), (float)(class_100172.field_53327 - class_2432.field_1350), f6, -f5, class_100172.field_53330 + f5, n4);
            float f7 = slots[n4 + 3] - slots[n4 + 1];
            float f8 = Math.clamp(f7 / (150.0f * px), class_12972 instanceof class_1542 ? 0.6f : 0.5f, 1.0f);
            ItemGlowRenderer.clampToScreen(n4);
            ItemGlowRenderer.fillSlot(n4, spot, f8, (float)d);
            class_100172.setData(MARK, (Object)new FrameSlot(frame, n3));
        }
        catch (Throwable throwable) {
            ItemGlowRenderer.fail(throwable);
        }
    }

    private static boolean radiates(class_1297 class_12972, ItemGlow itemGlow, class_310 class_3102) {
        if (class_12972 instanceof class_1657) {
            return itemGlow.players.enabled() && (class_12972 != class_3102.field_1724 || !class_3102.field_1690.method_31044().method_31034());
        }
        if (class_12972 instanceof class_1542) {
            return itemGlow.drops.enabled();
        }
        if (class_12972 instanceof class_1531 || !(class_12972 instanceof class_1309)) {
            return false;
        }
        return switch ((String)itemGlow.mobs.get()) {
            case "Monsters" -> class_12972 instanceof class_1569;
            case "All" -> true;
            default -> false;
        };
    }

    public static class_11659 collector(class_10017 class_100172, class_11659 class_116592) {
        FrameSlot frameSlot;
        block5: {
            block4: {
                if (false) {
                    return class_116592;
                }
                frameSlot = (FrameSlot)class_100172.getData(MARK);
                if (frameSlot == null || frameSlot.frame != frame || !active) break block4;
                if (!false) break block5;
            }
            return class_116592;
        }
        int n = 0x3C000000 | frameSlot.slot;
        return new GlowModelWrapper(class_116592, (class_11785)class_116592, () -> n);
    }

    public static void onDamage(@Nullable class_1297 class_12972, int n, int n2) {
        Spot spot;
        if (class_12972 == null || n < 0 && n2 < 0 || !ItemGlow.RADIANCE.enabled() || !ItemGlow.RADIANCE.hits.enabled()) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        if (class_12972 == class_3102.field_1724) {
            ItemGlowRenderer.hit(ARM_TRACK);
            ItemGlowRenderer.hit(HELD_TRACK);
        }
        if ((spot = (Spot)TRACKS.get(class_12972.method_5628())) != null) {
            ItemGlowRenderer.hit(spot);
        }
    }

    private static void hit(Spot spot) {
        spot.flash = 1.0f;
        spot.ripple = 0.0f;
    }

    public static @Nullable class_4588 maskBuffer(int n, class_1921 class_19212) {
        class_1921 class_19213;
        if ((n & 0xFF000000) != 0x3C000000) {
            return null;
        }
        int n2 = n & 0xFF;
        class_1921 class_19214 = class_19213 = class_19212.method_24295() ? class_19212 : (class_1921)class_19212.method_23289().orElse(null);
        if (!active || class_19213 == null || n2 <= 0 || n2 >= 128) {
            return IdleFog.INSTANCE;
        }
        return (n2 < 3 ? HAND : WORLD).consumer(n2, class_19213);
    }

    public static void drawWorldMask() {
        if (false) {
            return;
        }
        if (!active) {
            return;
        }
        try {
            if (WORLD.isEmpty()) {
                return;
            }
            class_276 class_2762 = class_310.method_1551().method_1522();
            GpuTextureView gpuTextureView = class_2762.method_71640();
            if (gpuTextureView == null) {
                WORLD.reset();
                return;
            }
            TARGETS.ensure(class_2762.field_1482, class_2762.field_1481);
            WORLD.draw(ItemGlowRenderer.TARGETS.maskView, gpuTextureView, !maskStarted);
            maskStarted = true;
        }
        catch (Throwable throwable) {
            WORLD.reset();
            ItemGlowRenderer.fail(throwable);
        }
    }

    public static void hudProjection(int n, int n2, float f) {
        hudProjection.setPerspective(f * ((float)Math.PI / 180), (float)n / (float)n2, 0.05f, 100.0f);
    }

    public static float handLight(float[] fArray) {
        System.arraycopy(palette, 0, fArray, 0, palette.length);
        ItemGlow itemGlow = ItemGlow.RADIANCE;
        return active && (itemGlow.hand.enabled() || itemGlow.items.enabled()) ? fade : 0.0f;
    }

    public static class_11659 handCollector(class_11659 class_116592) {
        if (!active) {
            return class_116592;
        }
        ItemGlow itemGlow = ItemGlow.RADIANCE;
        boolean bl = itemGlow.hand.enabled();
        boolean bl2 = itemGlow.items.enabled();
        if (!bl && !bl2) {
            return class_116592;
        }
        handMatrix.set((Matrix4fc)hudProjection).mul((Matrix4fc)RenderSystem.getModelViewMatrix());
        ItemGlowRenderer.reset(armBounds);
        ItemGlowRenderer.reset(heldBounds);
        submittingItem = false;
        ItemGlowRenderer.heldNow[1] = null;
        ItemGlowRenderer.heldNow[0] = null;
        return new GlowModelWrapper(class_116592, (class_11785)class_116592, new Hand(bl, bl2));
    }

    public static void submittingItem(@Nullable class_1799 class_17992) {
        boolean bl = submittingItem = class_17992 != null;
        if (class_17992 != null && !class_17992.method_7960()) {
            ItemGlowRenderer.heldNow[ItemGlowRenderer.heldNow[0] == null ? 0 : 1] = class_17992.method_7909();
        }
    }

    public static void drawHandMask() {
        if (!active) {
            return;
        }
        try {
            int n;
            if (HAND.isEmpty()) {
                return;
            }
            class_310 class_3102 = class_310.method_1551();
            class_746 class_7462 = class_3102.field_1724;
            long l = System.nanoTime();
            if ((float)(l - handSeen) > 2.5E8f) {
                ARM_TRACK.restart();
                HELD_TRACK.restart();
            }
            handSeen = l;
            if (heldNow[0] != heldLast[0] || heldNow[1] != heldLast[1]) {
                ItemGlowRenderer.HELD_TRACK.reveal = 0.0f;
            }
            ItemGlowRenderer.heldLast[0] = heldNow[0];
            ItemGlowRenderer.heldLast[1] = heldNow[1];
            ItemGlow itemGlow = ItemGlow.RADIANCE;
            float f = class_7462 == null ? 1.0f : Math.clamp(class_7462.method_6032() / Math.max(class_7462.method_6063(), 1.0f), 0.0f, 1.0f);
            int n2 = itemGlow.health.enabled() ? 16740252 : 0;
            float f2 = itemGlow.health.enabled() ? 0.9f * (1.0f - ItemGlowRenderer.smoothstep(0.3f, 0.95f, f)) : 0.0f;
            ItemGlowRenderer.step(ARM_TRACK, 1.0f, false, n2, f2);
            int n3 = n2;
            float f3 = f2;
            if (itemGlow.rarity.enabled() && class_7462 != null && (n = RARITY[Math.max(class_7462.method_6047().method_7932().ordinal(), class_7462.method_6079().method_7932().ordinal())]) != 0 && f3 < 0.5f) {
                n3 = n;
                f3 = 0.8f;
            }
            ItemGlowRenderer.step(HELD_TRACK, 1.0f, false, n3, f3);
            ItemGlowRenderer.handSlot(1, ARM_TRACK, armBounds);
            ItemGlowRenderer.handSlot(2, HELD_TRACK, heldBounds);
            class_276 class_2762 = class_3102.method_1522();
            GpuTextureView gpuTextureView = class_2762.method_71640();
            if (gpuTextureView == null) {
                HAND.reset();
                return;
            }
            TARGETS.ensure(class_2762.field_1482, class_2762.field_1481);
            HAND.draw(ItemGlowRenderer.TARGETS.maskView, gpuTextureView, !maskStarted);
            maskStarted = true;
            handDrawn = true;
        }
        catch (Throwable throwable) {
            HAND.reset();
            ItemGlowRenderer.fail(throwable);
        }
    }

    private static void handSlot(int n, Spot spot, float[] fArray) {
        int n2 = n * 16;
        System.arraycopy(fArray, 0, slots, n2, 4);
        ItemGlowRenderer.clampToScreen(n2);
        if (slots[n2] >= slots[n2 + 2] || slots[n2 + 1] >= slots[n2 + 3]) {
            ItemGlowRenderer.slots[n2 + 1] = 0.0f;
            ItemGlowRenderer.slots[n2] = 0.0f;
            ItemGlowRenderer.slots[n2 + 3] = -1.0f;
            ItemGlowRenderer.slots[n2 + 2] = -1.0f;
        }
        ItemGlowRenderer.fillSlot(n2, spot, 1.0f, 0.0f);
    }

    private static void measure(class_630 class_6302, class_4587 class_45872, float[] fArray) {
        M1605 m1605 = (M1605)class_6302;
        if (!class_6302.field_3665) {
            return;
        }
        class_45872.method_22903();
        class_6302.method_22703(class_45872);
        if (!class_6302.field_38456) {
            Matrix4f matrix4f = class_45872.method_23760().method_23761();
            for (class_630.class_628 class_6282 : m1605.soberGlow$cubes()) {
                for (int i = 0; i < 8; ++i) {
                    ItemGlowRenderer.include(matrix4f, ((i & 1) == 0 ? class_6282.field_3645 : class_6282.field_3648) / 16.0f, ((i & 2) == 0 ? class_6282.field_3644 : class_6282.field_3647) / 16.0f, ((i & 4) == 0 ? class_6282.field_3643 : class_6282.field_3646) / 16.0f, fArray);
                }
            }
        }
        for (class_630 class_6303 : m1605.soberGlow$children().values()) {
            ItemGlowRenderer.measure(class_6303, class_45872, fArray);
        }
        class_45872.method_22909();
    }

    private static void include(Matrix4f matrix4f, float f, float f2, float f3, float[] fArray) {
        matrix4f.transform(corner.set(f, f2, f3, 1.0f));
        handMatrix.transform(corner);
        if (ItemGlowRenderer.corner.w <= 1.0E-4f) {
            return;
        }
        float f4 = (ItemGlowRenderer.corner.x / ItemGlowRenderer.corner.w * 0.5f + 0.5f) * (float)width;
        float f5 = (ItemGlowRenderer.corner.y / ItemGlowRenderer.corner.w * 0.5f + 0.5f) * (float)height;
        fArray[0] = Math.min(fArray[0], f4);
        fArray[1] = Math.min(fArray[1], f5);
        fArray[2] = Math.max(fArray[2], f4);
        fArray[3] = Math.max(fArray[3], f5);
    }

    private static void step(Spot spot, float f, boolean bl, int n, float f2) {
        float f3;
        float f4 = 1.0f - (float)Math.exp((double)(-dt) * 9.0);
        spot.presence += (f - spot.presence) * f4;
        spot.focus = spot.focus + ((bl ? 1.0f : 0.0f) - spot.focus) * (1.0f - (float)Math.exp((double)(-dt) * 8.0));
        spot.reveal = Math.min(1.0f, spot.reveal + dt / 0.6f);
        spot.flash *= (float)Math.exp((double)(-dt) * 5.0);
        spot.ripple = Math.min(1.0f, spot.ripple + dt / 0.7f);
        float f5 = f3 = spot.tint <= 0.001f && f2 > 0.0f ? 1.0f : 1.0f - (float)Math.exp((double)(-dt) * 4.0);
        if (f2 > 0.0f) {
            spot.tintR += ((float)(n >> 16 & 0xFF) / 255.0f - spot.tintR) * f3;
            spot.tintG += ((float)(n >> 8 & 0xFF) / 255.0f - spot.tintG) * f3;
            spot.tintB += ((float)(n & 0xFF) / 255.0f - spot.tintB) * f3;
        }
        spot.tint += (f2 - spot.tint) * (1.0f - (float)Math.exp((double)(-dt) * 4.0));
    }

    private static void fillSlot(int n, Spot spot, float f, float f2) {
        ItemGlowRenderer.slots[n + 4] = spot.tintR;
        ItemGlowRenderer.slots[n + 5] = spot.tintG;
        ItemGlowRenderer.slots[n + 6] = spot.tintB;
        ItemGlowRenderer.slots[n + 7] = spot.tint;
        ItemGlowRenderer.slots[n + 8] = spot.presence;
        ItemGlowRenderer.slots[n + 9] = spot.focus;
        ItemGlowRenderer.slots[n + 10] = spot.flash;
        ItemGlowRenderer.slots[n + 11] = spot.ripple;
        ItemGlowRenderer.slots[n + 12] = ItemGlowRenderer.smoothstep(0.0f, 1.0f, spot.reveal);
        ItemGlowRenderer.slots[n + 13] = f;
        ItemGlowRenderer.slots[n + 14] = spot.seed;
        ItemGlowRenderer.slots[n + 15] = f2;
    }

    private static void project(Matrix4f matrix4f, float f, float f2, float f3, float f4, float f5, float f6, int n) {
        float f7 = Float.POSITIVE_INFINITY;
        float f8 = Float.POSITIVE_INFINITY;
        float f9 = Float.NEGATIVE_INFINITY;
        float f10 = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 8; ++i) {
            matrix4f.transform(corner.set(f + ((i & 1) == 0 ? -f4 : f4), f2 + ((i & 2) == 0 ? f5 : f6), f3 + ((i & 4) == 0 ? -f4 : f4), 1.0f));
            if (ItemGlowRenderer.corner.w <= 0.05f) {
                f8 = 0.0f;
                f7 = 0.0f;
                f9 = width;
                f10 = height;
                break;
            }
            float f11 = (ItemGlowRenderer.corner.x / ItemGlowRenderer.corner.w * 0.5f + 0.5f) * (float)width;
            float f12 = (ItemGlowRenderer.corner.y / ItemGlowRenderer.corner.w * 0.5f + 0.5f) * (float)height;
            f7 = Math.min(f7, f11);
            f8 = Math.min(f8, f12);
            f9 = Math.max(f9, f11);
            f10 = Math.max(f10, f12);
        }
        ItemGlowRenderer.slots[n] = f7;
        ItemGlowRenderer.slots[n + 1] = f8;
        ItemGlowRenderer.slots[n + 2] = f9;
        ItemGlowRenderer.slots[n + 3] = f10;
    }

    private static void clampToScreen(int n) {
        ItemGlowRenderer.slots[n] = Math.max(0.0f, slots[n]);
        ItemGlowRenderer.slots[n + 1] = Math.max(0.0f, slots[n + 1]);
        ItemGlowRenderer.slots[n + 2] = Math.min((float)width, slots[n + 2]);
        ItemGlowRenderer.slots[n + 3] = Math.min((float)height, slots[n + 3]);
    }

    private static float visibility(class_310 class_3102, float f) {
        class_5636 class_56362 = class_3102.field_1773.method_19418().method_19334();
        float f2 = switch (class_56362) {
            case class_5636.field_27886 -> 30.0f;
            case class_5636.field_27885, class_5636.field_27887 -> 3.0f;
            default -> Float.MAX_VALUE;
        };
        class_746 class_7462 = class_3102.field_1724;
        if (class_7462 != null && (class_7462.method_6059(class_1294.field_5919) || class_7462.method_6059(class_1294.field_38092))) {
            f2 = Math.min(f2, 8.0f);
        }
        return f2 == Float.MAX_VALUE ? 1.0f : 1.0f - ItemGlowRenderer.smoothstep(f2 * 0.45f, f2, f);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void composite() {
        boolean bl = maskStarted;
        maskStarted = false;
        if (!active || !bl) {
            return;
        }
        long l = System.nanoTime();
        try {
            class_310 class_3102 = class_310.method_1551();
            class_276 class_2762 = class_3102.method_1522();
            GpuTextureView gpuTextureView = class_2762.method_71639();
            if (gpuTextureView == null || !TARGETS.fits(class_2762.field_1482, class_2762.field_1481)) {
                return;
            }
            int n = ItemGlowRenderer.reach();
            if (!ItemGlowRenderer.rects(n)) {
                return;
            }
            GpuDevice gpuDevice = RenderSystem.getDevice();
            CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            ItemGlowRenderer.ensureUniforms(gpuDevice);
            ItemGlowRenderer.writeUniforms(commandEncoder, n);
            int n2 = ItemGlowRenderer.writeSteps(commandEncoder, n);
            class_12137 class_121372 = RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST);
            GpuQuery gpuQuery = timing ? ItemGlowRenderer.beginTiming(commandEncoder) : null;
            try {
                int n3 = rectCount * 6;
                ItemGlowRenderer.pass(commandEncoder, "coarse field", ItemGlowRenderer.TARGETS.coarseAView, true, Pipelines.RADIANCE_SEED, n3, renderPass -> renderPass.bindTexture("MaskSampler", ItemGlowRenderer.TARGETS.maskView, class_121372));
                GpuTextureView gpuTextureView2 = ItemGlowRenderer.TARGETS.coarseAView;
                GpuTextureView gpuTextureView3 = ItemGlowRenderer.TARGETS.coarseBView;
                for (int i = 0; i < n2; ++i) {
                    GpuTextureView gpuTextureView4 = gpuTextureView2;
                    long l2 = (long)i * (long)stepStride;
                    ItemGlowRenderer.pass(commandEncoder, "flood " + i, gpuTextureView3, i == 0, Pipelines.RADIANCE_FLOOD, n3, renderPass -> {
                        renderPass.setUniform("RadianceStep", stepUniforms.slice(l2, 16L));
                        renderPass.bindTexture("FloodSampler", gpuTextureView4, class_121372);
                    });
                    gpuTextureView2 = gpuTextureView3;
                    gpuTextureView3 = gpuTextureView4;
                }
                GpuTextureView gpuTextureView5 = gpuTextureView2;
                ItemGlowRenderer.pass(commandEncoder, "field", ItemGlowRenderer.TARGETS.fieldView, true, Pipelines.RADIANCE_REFINE, n3, renderPass -> {
                    renderPass.bindTexture("MaskSampler", ItemGlowRenderer.TARGETS.maskView, class_121372);
                    renderPass.bindTexture("FloodSampler", gpuTextureView5, class_121372);
                });
                ItemGlowRenderer.pass(commandEncoder, "light", gpuTextureView, false, Pipelines.RADIANCE, n3, renderPass -> {
                    renderPass.bindTexture("MaskSampler", ItemGlowRenderer.TARGETS.maskView, class_121372);
                    renderPass.bindTexture("FieldSampler", ItemGlowRenderer.TARGETS.fieldView, class_121372);
                });
            }
            finally {
                if (gpuQuery != null) {
                    commandEncoder.timerQueryEnd(gpuQuery);
                    pendingQuery = gpuQuery;
                }
            }
            if (timing) {
                timingCpu += (double)(System.nanoTime() - l) / 1000000.0;
            }
        }
        catch (Throwable throwable) {
            ItemGlowRenderer.fail(throwable);
        }
    }

    private static void pass(CommandEncoder commandEncoder, String string, GpuTextureView gpuTextureView, boolean bl, RenderPipeline renderPipeline, int n, Consumer<RenderPass> consumer) {
        try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Sober Item Glow " + string, gpuTextureView, bl ? OptionalInt.of(0) : OptionalInt.empty());){
            renderPass.setPipeline(renderPipeline);
            renderPass.setUniform("SoberRadiance", uniforms);
            renderPass.setUniform("SoberRadianceSlots", slotUniforms);
            consumer.accept(renderPass);
            renderPass.draw(0, n);
        }
    }

    private static int reach() {
        float f = ItemGlowRenderer.haloReach() * halo;
        float f2 = ItemGlowRenderer.auraReach() * 2.05f * wisps;
        float f3 = Math.max(f, f2);
        for (int i = 1; i < slotCount; ++i) {
            if (!(slots[i * 16 + 11] < 1.0f)) continue;
            f3 = Math.max(f3, 52.0f);
            break;
        }
        if (sparkles > 0.01f) {
            f3 = Math.max(f3, 12.0f);
        }
        return Math.min(126, (int)Math.ceil((lineWidth + f3) * px + 3.0f));
    }

    private static boolean rects(int n) {
        int n2;
        int n3;
        rectCount = 0;
        float[] fArray = new float[slotCount * 4];
        int n4 = 0;
        for (n3 = 1; n3 < slotCount; ++n3) {
            n2 = n3 * 16;
            if (slots[n2 + 2] < slots[n2] || slots[n2 + 8] <= 0.002f || n3 < 3 && !handDrawn) continue;
            float f = Math.max(0.0f, slots[n2] - (float)n);
            float f2 = Math.max(0.0f, slots[n2 + 1] - (float)n);
            float f3 = Math.min((float)width, slots[n2 + 2] + (float)n);
            float f4 = Math.min((float)height, slots[n2 + 3] + (float)n);
            if (f >= f3 || f2 >= f4) continue;
            fArray[n4 * 4] = f;
            fArray[n4 * 4 + 1] = f2;
            fArray[n4 * 4 + 2] = f3;
            fArray[n4 * 4 + 3] = f4;
            ++n4;
        }
        if (n4 == 0) {
            return false;
        }
        n3 = 1;
        while (n3 != 0) {
            n3 = 0;
            block2: for (n2 = 0; n2 < n4 && n3 == 0; ++n2) {
                for (int i = n2 + 1; i < n4; ++i) {
                    if (!(fArray[n2 * 4] <= fArray[i * 4 + 2]) || !(fArray[i * 4] <= fArray[n2 * 4 + 2]) || !(fArray[n2 * 4 + 1] <= fArray[i * 4 + 3]) || !(fArray[i * 4 + 1] <= fArray[n2 * 4 + 3])) continue;
                    fArray[n2 * 4] = Math.min(fArray[n2 * 4], fArray[i * 4]);
                    fArray[n2 * 4 + 1] = Math.min(fArray[n2 * 4 + 1], fArray[i * 4 + 1]);
                    fArray[n2 * 4 + 2] = Math.max(fArray[n2 * 4 + 2], fArray[i * 4 + 2]);
                    fArray[n2 * 4 + 3] = Math.max(fArray[n2 * 4 + 3], fArray[i * 4 + 3]);
                    System.arraycopy(fArray, --n4 * 4, fArray, i * 4, 4);
                    n3 = 1;
                    continue block2;
                }
            }
        }
        if (n4 > 16) {
            for (n2 = 1; n2 < n4; ++n2) {
                fArray[0] = Math.min(fArray[0], fArray[n2 * 4]);
                fArray[1] = Math.min(fArray[1], fArray[n2 * 4 + 1]);
                fArray[2] = Math.max(fArray[2], fArray[n2 * 4 + 2]);
                fArray[3] = Math.max(fArray[3], fArray[n2 * 4 + 3]);
            }
            n4 = 1;
        }
        for (n2 = 0; n2 < n4; ++n2) {
            ItemGlowRenderer.rects[n2 * 4] = (float)Math.floor(fArray[n2 * 4]) / (float)width * 2.0f - 1.0f;
            ItemGlowRenderer.rects[n2 * 4 + 1] = (float)Math.floor(fArray[n2 * 4 + 1]) / (float)height * 2.0f - 1.0f;
            ItemGlowRenderer.rects[n2 * 4 + 2] = (float)Math.ceil(fArray[n2 * 4 + 2]) / (float)width * 2.0f - 1.0f;
            ItemGlowRenderer.rects[n2 * 4 + 3] = (float)Math.ceil(fArray[n2 * 4 + 3]) / (float)height * 2.0f - 1.0f;
        }
        rectCount = n4;
        return true;
    }

    private static void writeUniforms(CommandEncoder commandEncoder, int n) {
        float f = ItemGlowRenderer.haloReach() * px;
        float f2 = ItemGlowRenderer.auraReach() * px;
        Std140Builder std140Builder = Std140Builder.intoBuffer((ByteBuffer)staging.clear()).putVec4((float)width, (float)height, px, flow).putVec4(lineWidth * px, line, halo, wisps).putVec4(f, f2, 0.4f + 0.8f * glow, fill).putVec4(palette[0], palette[1], palette[2], fade).putVec4(palette[3], palette[4], palette[5], (float)n).putVec4(palette[6], palette[7], palette[8], sparkles);
        for (int i = 0; i < 16; ++i) {
            std140Builder.putVec4(rects[i * 4], rects[i * 4 + 1], rects[i * 4 + 2], rects[i * 4 + 3]);
        }
        commandEncoder.writeToBuffer(uniforms.slice(), std140Builder.get());
        Std140Builder std140Builder2 = Std140Builder.intoBuffer((ByteBuffer)slotStaging.clear());
        for (int i = 0; i < slotCount * 16; i += 4) {
            std140Builder2.putVec4(slots[i], slots[i + 1], slots[i + 2], slots[i + 3]);
        }
        commandEncoder.writeToBuffer(slotUniforms.slice(0L, (long)slotCount * 16L * 4L), std140Builder2.get());
    }

    private static float haloReach() {
        return 12.0f + 36.0f * glow;
    }

    private static float auraReach() {
        return 14.0f + 34.0f * glow;
    }

    private static int writeSteps(CommandEncoder commandEncoder, int n) {
        int n2 = Integer.highestOneBit(Math.max(1, (n + 1) / 2));
        int n3 = 0;
        stepStaging.clear();
        for (int i = n2; i >= 1 && n3 < 8; i >>= 1) {
            stepStaging.putFloat(n3++ * stepStride, i);
        }
        stepStaging.limit(n3 * stepStride);
        commandEncoder.writeToBuffer(stepUniforms.slice(0L, (long)n3 * (long)stepStride), stepStaging);
        return n3;
    }

    private static boolean ready() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        return !false && ItemGlowRenderer.valid(gpuDevice, Pipelines.RADIANCE_MASK) && ItemGlowRenderer.valid(gpuDevice, Pipelines.RADIANCE_SEED) && ItemGlowRenderer.valid(gpuDevice, Pipelines.RADIANCE_FLOOD) && ItemGlowRenderer.valid(gpuDevice, Pipelines.RADIANCE_REFINE) && ItemGlowRenderer.valid(gpuDevice, Pipelines.RADIANCE);
    }

    private static boolean valid(GpuDevice gpuDevice, RenderPipeline renderPipeline) {
        return gpuDevice.precompilePipeline(renderPipeline).isValid();
    }

    private static void ensureUniforms(GpuDevice gpuDevice) {
        if (uniforms != null) {
            return;
        }
        uniforms = gpuDevice.createBuffer(() -> "Sober Item Glow uniforms", 136, 352L);
        staging = MemoryUtil.memAlloc((int)352);
        slotUniforms = gpuDevice.createBuffer(() -> "Sober Item Glow slots", 136, 8192L);
        slotStaging = MemoryUtil.memAlloc((int)8192);
        stepStride = Math.max(16, gpuDevice.getUniformOffsetAlignment());
        stepUniforms = gpuDevice.createBuffer(() -> "Sober Item Glow flood steps", 136, (long)stepStride * 8L);
        stepStaging = MemoryUtil.memCalloc((int)(stepStride * 8));
    }

    private static void fail(Throwable throwable) {
        String string = throwable.toString();
        if (!string.equals(lastError)) {
            lastError = string;
            Wave.LOGGER.error("Sober Item Glow failed", throwable);
        }
    }

    public static void setTiming(boolean bl) {
        timing = bl;
        timingGpu = 0.0;
        timingCpu = 0.0;
        timingFrames = 0;
    }

    private static @Nullable GpuQuery beginTiming(CommandEncoder commandEncoder) {
        if (pendingQuery != null) {
            OptionalLong optionalLong = pendingQuery.getValue();
            if (optionalLong.isEmpty()) {
                return null;
            }
            pendingQuery.close();
            pendingQuery = null;
            timingGpu += (double)optionalLong.getAsLong() / 1000000.0;
            if (++timingFrames == 240) {
                Wave.LOGGER.info("Sober Item Glow: {} ms CPU, {} ms GPU per frame ({} slots, {} rects, {}x{}, {})", new Object[]{String.format(Locale.ROOT, "%.3f", timingCpu / (double)timingFrames), String.format(Locale.ROOT, "%.3f", timingGpu / (double)timingFrames), slotCount - 3 + (handDrawn ? 2 : 0), rectCount, width, height, ItemGlow.RADIANCE.style.get()});
                timingGpu = 0.0;
                timingCpu = 0.0;
                timingFrames = 0;
            }
        }
        return commandEncoder.timerQueryBegin();
    }

    private static void reset(float[] fArray) {
        fArray[1] = Float.POSITIVE_INFINITY;
        fArray[0] = Float.POSITIVE_INFINITY;
        fArray[3] = Float.NEGATIVE_INFINITY;
        fArray[2] = Float.NEGATIVE_INFINITY;
    }

    private static float hash(int n) {
        int n2 = n * -1640531527;
        n2 ^= n2 >>> 15;
        n2 *= -2048144789;
        n2 ^= n2 >>> 13;
        return (float)(n2 & 0xFFFF) / 65536.0f;
    }

    private static float smoothstep(float f, float f2, float f3) {
        float f4 = Math.clamp((f3 - f) / (f2 - f), 0.0f, 1.0f);
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    private static float approach(float f, float f2, float f3) {
        return f < f2 ? Math.min(f2, f + f3) : Math.max(f2, f - f3);
    }

    private static void set(float[] fArray, int n, int n2) {
        fArray[n] = (float)(n2 >> 16 & 0xFF) / 255.0f;
        fArray[n + 1] = (float)(n2 >> 8 & 0xFF) / 255.0f;
        fArray[n + 2] = (float)(n2 & 0xFF) / 255.0f;
    }

    static {
        levelViewProjection = new Matrix4f();
        hudProjection = new Matrix4f();
        handMatrix = new Matrix4f();
        corner = new Vector4f();
        width = 1;
        height = 1;
        px = 1.0f;
        slots = new float[2048];
        slotCount = 3;
        heldNow = new class_1792[2];
        heldLast = new class_1792[2];
        armBounds = new float[4];
        heldBounds = new float[4];
        palette = new float[9];
        paletteTarget = new float[9];
        TARGETS = new GlowTargets();
        rects = new float[64];
    }

    private static final class Spot {
        final float seed;
        float presence;
        float focus;
        float flash;
        float ripple = 1.0f;
        float reveal;
        float tintR;
        float tintG;
        float tintB;
        float tint;
        long seen;

        Spot(float f) {
            this.seed = f;
        }

        void restart() {
            this.presence = 0.0f;
            this.reveal = 0.0f;
            this.flash = 0.0f;
            this.ripple = 1.0f;
        }
    }

    private record FrameSlot(long frame, int slot) {
    }

    private static final class IdleFog
    implements class_4588 {
        static final IdleFog INSTANCE = new IdleFog();

        private IdleFog() {
        }

        public class_4588 method_22912(float f, float f2, float f3) {
            return this;
        }

        public class_4588 method_1336(int n, int n2, int n3, int n4) {
            return this;
        }

        public class_4588 method_39415(int n) {
            return this;
        }

        public class_4588 method_22913(float f, float f2) {
            return this;
        }

        public class_4588 method_60796(int n, int n2) {
            return this;
        }

        public class_4588 method_22921(int n, int n2) {
            return this;
        }

        public class_4588 method_22914(float f, float f2, float f3) {
            return this;
        }

        public class_4588 method_75298(float f) {
            return this;
        }
    }

    private record Hand(boolean arm, boolean held) implements GlowModelWrapper.Marker
    {
        @Override
        public int marker() {
            if (submittingItem) {
                return this.held ? 1006632962 : 0;
            }
            return this.arm ? 1006632961 : 0;
        }

        private float[] bounds() {
            return submittingItem ? heldBounds : armBounds;
        }

        @Override
        public void model(class_3879<?> class_38792, class_4587 class_45872) {
            ItemGlowRenderer.measure(class_38792.method_63512(), class_45872, this.bounds());
        }

        @Override
        public void part(class_630 class_6302, class_4587 class_45872) {
            ItemGlowRenderer.measure(class_6302, class_45872, this.bounds());
        }

        @Override
        public void quads(List<class_777> list, class_4587 class_45872) {
            Matrix4f matrix4f = class_45872.method_23760().method_23761();
            float[] fArray = this.bounds();
            for (class_777 class_7772 : list) {
                for (int i = 0; i < 4; ++i) {
                    Vector3fc vector3fc = class_7772.method_76648(i);
                    ItemGlowRenderer.include(matrix4f, vector3fc.x(), vector3fc.y(), vector3fc.z(), fArray);
                }
            }
        }

        @Override
        public void block(class_4587 class_45872) {
            Matrix4f matrix4f = class_45872.method_23760().method_23761();
            float[] fArray = this.bounds();
            for (int i = 0; i < 8; ++i) {
                ItemGlowRenderer.include(matrix4f, i & 1, i >> 1 & 1, i >> 2 & 1, fArray);
            }
        }
    }
}

