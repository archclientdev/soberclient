/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  net.minecraft.class_1011
 *  net.minecraft.class_1041
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_12137
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  org.joml.Matrix3x2fStack
 *  org.joml.Vector2f
 */
package dev.sober.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import dev.sober.SoberClient;
import dev.sober.gui.Backdrop;
import dev.sober.gui.GuiBatch;
import dev.sober.gui.GuiQuads;
import dev.sober.gui.Theme;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.class_1011;
import net.minecraft.class_1041;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

public final class Smooth {
    private static final int CIRCLE_SIZE = 128;
    private static final class_2960 CIRCLE = class_2960.method_60655((String)"sober", (String)"dynamic/circle");
    private static final class_2960 GLOW = class_2960.method_60655((String)"sober", (String)"dynamic/glow");
    private static final int[] LOGO_SIZES = new int[]{512, 256, 128, 64, 32, 16};
    private static final class_2960[] LOGOS = new class_2960[LOGO_SIZES.length];
    private static final class_2960 WAVE;
    private static final int WAVE_SIZE = 256;
    private static final class_2960 TRIANGLE;
    private static final int TRIANGLE_SIZE = 128;
    private static final Map<Integer, class_2960> RINGS;
    private static final Map<Integer, class_2960> DISCS;
    private static final Map<Integer, class_2960> LENSES;
    private static final Map<Integer, class_2960> BRANDS;
    private static class_1011 brandSource;
    private static boolean brandFailed;
    private static boolean created;
    public static final int TOP_LEFT = 1;
    public static final int TOP_RIGHT = 2;
    public static final int BOTTOM_LEFT = 4;
    public static final int BOTTOM_RIGHT = 8;
    public static final int ALL = 15;
    private static final GuiBatch BATCH;
    private static final RenderPipeline SDF;
    private static final GuiBatch SDF_BATCH;
    private static int sdfState;
    private static final GuiQuads LINES;
    private static final float[] CENTER_UV;
    private static final int[] BRAND_STEPS;
    private static final Map<Integer, class_2960> BRAND_WHITE;
    private static final Map<Integer, class_2960> BRAND_STEP;

    private Smooth() {
    }

    public static void register(class_2960 class_29602, class_1011 class_10112) {
        class_310.method_1551().method_1531().method_4616(class_29602, (class_1044)new LinearTexture(() -> ((class_2960)class_29602).toString(), class_10112));
    }

    static float pixelScale() {
        return class_310.method_1551().method_22683().method_4495();
    }

    private static void ensureCreated() {
        if (!created) {
            int n;
            float f;
            float f2;
            float f3;
            float f4;
            float f5;
            created = true;
            class_1011 class_10112 = new class_1011(128, 128, false);
            class_1011 class_10113 = new class_1011(128, 128, false);
            float f6 = 64.0f;
            for (int i = 0; i < 128; ++i) {
                for (int j = 0; j < 128; ++j) {
                    float f7 = (float)i + 0.5f - f6;
                    float f8 = (float)j + 0.5f - f6;
                    f5 = (float)Math.sqrt(f7 * f7 + f8 * f8);
                    f4 = Math.max(0.0f, Math.min(1.0f, f6 - f5));
                    class_10112.method_61941(i, j, Math.round(f4 * 255.0f) << 24 | 0xFFFFFF);
                    f3 = Math.max(0.0f, 1.0f - f5 / f6);
                    class_10113.method_61941(i, j, Math.round(f3 * f3 * f3 * 255.0f) << 24 | 0xFFFFFF);
                }
            }
            Smooth.register(CIRCLE, class_10112);
            Smooth.register(GLOW, class_10113);
            class_1011 class_10114 = new class_1011(256, 256, false);
            float f9 = 128.0f;
            for (int i = 0; i < 256; ++i) {
                for (int j = 0; j < 256; ++j) {
                    f5 = (float)i + 0.5f - f9;
                    f4 = (float)j + 0.5f - f9;
                    f3 = (float)Math.sqrt(f5 * f5 + f4 * f4) / f9;
                    f2 = (f3 - 0.9f) / 0.05f;
                    f = f3 > 1.0f ? 0.0f : (float)Math.exp(-f2 * f2);
                    class_10114.method_61941(i, j, Math.round(f * 255.0f) << 24 | 0xFFFFFF);
                }
            }
            Smooth.register(WAVE, class_10114);
            class_1011 class_10115 = new class_1011(128, 128, false);
            float f10 = 7.68f;
            f5 = 64.0f;
            f4 = f10;
            f3 = 128.0f - f10;
            f2 = 128.0f - f10;
            f = f10;
            float f11 = 128.0f - f10;
            for (n = 0; n < 128; ++n) {
                for (int i = 0; i < 128; ++i) {
                    int n2 = 0;
                    for (int j = 0; j < 4; ++j) {
                        for (int k = 0; k < 4; ++k) {
                            float f12 = (float)n + ((float)j + 0.5f) / 4.0f;
                            float f13 = (float)i + ((float)k + 0.5f) / 4.0f;
                            float f14 = (f3 - f5) * (f13 - f4) - (f2 - f4) * (f12 - f5);
                            float f15 = (f - f3) * (f13 - f2) - (f11 - f2) * (f12 - f3);
                            float f16 = (f5 - f) * (f13 - f11) - (f4 - f11) * (f12 - f);
                            if (!(f14 >= 0.0f) || !(f15 >= 0.0f) || !(f16 >= 0.0f)) continue;
                            ++n2;
                        }
                    }
                    class_10115.method_61941(n, i, Math.round((float)n2 * 255.0f / 16.0f) << 24 | 0xFFFFFF);
                }
            }
            Smooth.register(TRIANGLE, class_10115);
            for (n = 0; n < LOGO_SIZES.length; ++n) {
                try (InputStream inputStream = class_310.method_1551().method_1478().open(class_2960.method_60655((String)"sober", (String)("textures/gui/logo_" + LOGO_SIZES[n] + ".png")));){
                    Smooth.register(LOGOS[n], class_1011.method_4309((InputStream)inputStream));
                    continue;
                }
                catch (Exception exception) {
                    SoberClient.LOG.error("Could not load logo", (Throwable)exception);
                }
            }
        }
    }

    private static int logoIndex(int n) {
        int n2 = (int)Math.ceil(n * class_310.method_1551().method_22683().method_4495());
        for (int i = LOGO_SIZES.length - 1; i >= 0; --i) {
            if (LOGO_SIZES[i] < n2) continue;
            return i;
        }
        return 0;
    }

    private static int scale(class_332 class_3322) {
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        double d = Math.max(Math.sqrt(matrix3x2fStack.m00() * matrix3x2fStack.m00() + matrix3x2fStack.m01() * matrix3x2fStack.m01()), Math.sqrt(matrix3x2fStack.m10() * matrix3x2fStack.m10() + matrix3x2fStack.m11() * matrix3x2fStack.m11()));
        if (!(d > 0.01)) {
            d = 1.0;
        }
        class_1041 class_10412 = class_310.method_1551().method_22683();
        double d2 = (double)class_10412.method_4506() / (double)Math.max(1, class_10412.method_4502());
        return Math.max(2, Math.min(24, (int)Math.ceil(d2 * d * 3.0)));
    }

    private static class_2960 disc(int n, int n2, boolean bl) {
        int n4 = Math.max(1, Math.min(n2, 1024 / Math.max(1, n * 2)));
        int n5 = n * 1000 + n4 * 2 + (bl ? 1 : 0);
        return (bl ? RINGS : DISCS).computeIfAbsent(n5, n3 -> {
            int n4 = n * 2 * n4;
            class_1011 class_10112 = new class_1011(n4, n4, false);
            float f = (float)n4 / 2.0f;
            float f2 = f - (float)n4;
            for (int i = 0; i < n4; ++i) {
                for (int j = 0; j < n4; ++j) {
                    float f3 = (float)i + 0.5f - f;
                    float f4 = (float)j + 0.5f - f;
                    float f5 = (float)Math.sqrt(f3 * f3 + f4 * f4);
                    float f6 = Math.max(0.0f, Math.min(1.0f, f - f5 + 0.5f));
                    if (bl) {
                        f6 = Math.min(f6, Math.max(0.0f, Math.min(1.0f, f5 - f2 + 0.5f)));
                    }
                    class_10112.method_61941(i, j, Math.round(f6 * 255.0f) << 24 | 0xFFFFFF);
                }
            }
            class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("dynamic/" + (bl ? "ring_" : "disc_") + n + "_" + n4));
            Smooth.register(class_29602, class_10112);
            return class_29602;
        });
    }

    private static void solid(GuiBatch guiBatch, int n, int n2, int n3, int n4) {
        guiBatch.quad(n, n2, n3, n4, 0.5f, 0.5f, 0.5f, 0.5f);
    }

    private static void corners(GuiBatch guiBatch, int n, int n2, int n3, int n4, int n5, int n6) {
        if ((n6 & 1) != 0) {
            guiBatch.quad(n, n2, n + n5, n2 + n5, 0.0f, 0.0f, 0.5f, 0.5f);
        }
        if ((n6 & 2) != 0) {
            guiBatch.quad(n + n3 - n5, n2, n + n3, n2 + n5, 0.5f, 0.0f, 1.0f, 0.5f);
        }
        if ((n6 & 4) != 0) {
            guiBatch.quad(n, n2 + n4 - n5, n + n5, n2 + n4, 0.0f, 0.5f, 0.5f, 1.0f);
        }
        if ((n6 & 8) != 0) {
            guiBatch.quad(n + n3 - n5, n2 + n4 - n5, n + n3, n2 + n4, 0.5f, 0.5f, 1.0f, 1.0f);
        }
    }

    public static void rect(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        if (n6 >>> 24 != 0 && n3 > 0 && n4 > 0) {
            Smooth.ensureCreated();
            boolean bl = (n7 & 1) != 0 && (n7 & 4) != 0 || (n7 & 2) != 0 && (n7 & 8) != 0;
            n5 = Math.max(0, Math.min(n5, Math.min(n3 / 2, bl ? n4 / 2 : n4)));
            if (n5 != 0 && n7 != 0) {
                int n8;
                GuiBatch guiBatch = BATCH.reset();
                Smooth.solid(guiBatch, n + n5, n2, n + n3 - n5, n2 + n4);
                int n9 = (n7 & 1) != 0 ? n2 + n5 : n2;
                int n10 = (n7 & 4) != 0 ? n2 + n4 - n5 : n2 + n4;
                int n11 = (n7 & 2) != 0 ? n2 + n5 : n2;
                int n12 = n8 = (n7 & 8) != 0 ? n2 + n4 - n5 : n2 + n4;
                if (n10 > n9) {
                    Smooth.solid(guiBatch, n, n9, n + n5, n10);
                }
                if (n8 > n11) {
                    Smooth.solid(guiBatch, n + n3 - n5, n11, n + n3, n8);
                }
                Smooth.corners(guiBatch, n, n2, n3, n4, n5, n7);
                guiBatch.submitTextured(class_3322, class_10799.field_56883, Smooth.disc(n5, Smooth.scale(class_3322), false), n6);
            } else {
                class_3322.method_25294(n, n2, n + n3, n2 + n4, n6);
            }
        }
    }

    public static void circle(class_332 class_3322, int n, int n2, int n3, int n4) {
        Smooth.rect(class_3322, n - n3, n2 - n3, n3 * 2, n3 * 2, n3, n4);
    }

    public static void ring(class_332 class_3322, int n, int n2, int n3, int n4) {
        Smooth.outline(class_3322, n - n3, n2 - n3, n3 * 2, n3 * 2, n3, n4);
    }

    public static void orb(class_332 class_3322, int n, int n2, int n3, int n4) {
        Smooth.circle(class_3322, n, n2 + 1, n3 + 1, 0x30000000);
        Smooth.circle(class_3322, n, n2 + 2, n3 + 2, 0x14000000);
        Smooth.circle(class_3322, n, n2, n3, n4);
        Smooth.glow(class_3322, n, n2 - Math.round((float)n3 * 0.45f), Math.round((float)n3 * 0.72f), 0x1CFFFFFF);
        Smooth.ring(class_3322, n, n2, n3, 0x22FFFFFF);
    }

    public static void triangle(class_332 class_3322, float f, float f2, float f3, int n) {
        if (n >>> 24 != 0 && !(f3 <= 0.0f)) {
            Smooth.ensureCreated();
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate(f, f2);
            float f4 = f3 / 16.0f;
            matrix3x2fStack.scale(f4, f4);
            class_3322.method_25293(class_10799.field_56883, TRIANGLE, -8, -8, 0.0f, 0.0f, 16, 16, 128, 128, 128, 128, n);
            matrix3x2fStack.popMatrix();
        }
    }

    private static boolean sdfReady() {
        if (sdfState == 0) {
            try {
                sdfState = RenderSystem.getDevice().precompilePipeline(SDF).isValid() ? 1 : -1;
            }
            catch (RuntimeException runtimeException) {
                sdfState = -1;
            }
            if (sdfState < 0) {
                SoberClient.LOG.warn("SDF GUI shader is not available, using texture shapes");
            }
        }
        return sdfState > 0;
    }

    private static boolean sdf(class_332 class_3322, int n, int n2, int n3, int n4, float f, int n5, float f2, int n6) {
        if (n3 <= 0 || n4 <= 0 || n6 >>> 24 == 0 || !Smooth.sdfReady()) {
            return n3 > 0 && n4 > 0 && n6 >>> 24 == 0 && sdfState > 0;
        }
        Smooth.ensureCreated();
        float f3 = Math.max(0.25f, Smooth.pixelsPerUnit(class_3322));
        int n7 = Math.max(0, Math.round(f * f3));
        int n8 = Math.max(n5 == 0 ? 0 : 1, Math.round(f2 * f3));
        float f4 = (float)n7 * 4.0f + 1.5f;
        float f5 = ((float)n5 + 4.0f * (float)n8) * 4.0f + 1.5f;
        GuiBatch guiBatch = SDF_BATCH.reset();
        guiBatch.quad(n, n2, n + n3, n2 + n4, f4, f5, f4 + 1.0f, f5 + 1.0f);
        guiBatch.submitTextured(class_3322, SDF, CIRCLE, n6);
        return true;
    }

    public static void shadow(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8) {
        if (!Smooth.sdf(class_3322, n - n6, n2 - n6 + n7, n3 + n6 * 2, n4 + n6 * 2, (float)n5 + (float)n6 * 0.4f, 2, n6, n8) && n8 >>> 24 != 0) {
            Smooth.rect(class_3322, n, n2 + n7, n3, n4, n5, Smooth.alphaOf(n8, 0.6f));
        }
    }

    public static void rect(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n6 >>> 24 != 0 && n3 > 0 && n4 > 0) {
            if (n5 > 0 && Smooth.sdf(class_3322, n, n2, n3, n4, Math.min((float)n5, (float)Math.min(n3, n4) / 2.0f), 0, 0.0f, n6)) {
                return;
            }
            Smooth.ensureCreated();
            n5 = Math.max(0, Math.min(n5, Math.min(n3, n4) / 2));
            if (n5 == 0) {
                class_3322.method_25294(n, n2, n + n3, n2 + n4, n6);
            } else {
                GuiBatch guiBatch = BATCH.reset();
                Smooth.solid(guiBatch, n + n5, n2 + n5, n + n3 - n5, n2 + n4 - n5);
                Smooth.edges(guiBatch, n, n2, n3, n4, n5);
                Smooth.corners(guiBatch, n, n2, n3, n4, n5, 15);
                guiBatch.submitTextured(class_3322, class_10799.field_56883, Smooth.disc(n5, Smooth.scale(class_3322), false), n6);
            }
        }
    }

    private static void edges(GuiBatch guiBatch, int n, int n2, int n3, int n4, int n5) {
        guiBatch.quad(n + n5, n2, n + n3 - n5, n2 + n5, 0.5f, 0.0f, 0.5f, 0.5f);
        guiBatch.quad(n + n5, n2 + n4 - n5, n + n3 - n5, n2 + n4, 0.5f, 0.5f, 0.5f, 1.0f);
        guiBatch.quad(n, n2 + n5, n + n5, n2 + n4 - n5, 0.0f, 0.5f, 0.5f, 0.5f);
        guiBatch.quad(n + n3 - n5, n2 + n5, n + n3, n2 + n4 - n5, 0.5f, 0.5f, 1.0f, 0.5f);
    }

    public static void outline(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n6 >>> 24 != 0 && n3 > 0 && n4 > 0) {
            if (n5 > 0 && Smooth.sdf(class_3322, n, n2, n3, n4, Math.min((float)n5, (float)Math.min(n3, n4) / 2.0f), 1, 0.75f, n6)) {
                return;
            }
            Smooth.ensureCreated();
            n5 = Math.max(1, Math.min(n5, Math.min(n3, n4) / 2));
            GuiBatch guiBatch = BATCH.reset();
            Smooth.edges(guiBatch, n, n2, n3, n4, n5);
            Smooth.corners(guiBatch, n, n2, n3, n4, n5, 15);
            guiBatch.submitTextured(class_3322, class_10799.field_56883, Smooth.disc(n5, Smooth.scale(class_3322), true), n6);
        }
    }

    public static void glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        Smooth.glass(class_3322, n, n2, n3, n4, n5, n6, 1.0f);
    }

    public static void glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6, float f) {
        if (n3 > 0 && n4 > 0 && !(f <= 0.01f)) {
            n5 = Math.max(0, Math.min(n5, Math.min(n3, n4) / 2));
            Smooth.rect(class_3322, n, n2 + 1, n3, n4 + 1, n5, Smooth.alphaOf(0x2A000000, f));
            Smooth.rect(class_3322, n + 1, n2 + 2, n3 - 2, n4 + 2, n5, Smooth.alphaOf(0x14000000, f));
            Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(n6, f));
            Smooth.sheen(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0x14FFFFFF, f));
            Smooth.outline(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0x1EFFFFFF, f));
        }
    }

    private static class_2960 lens(int n, int n2, int n3) {
        int n5 = Math.max(1, Math.min(n2, 1024 / Math.max(1, n * 2)));
        int n6 = (n * 100 + n5) * 4 + n3;
        return LENSES.computeIfAbsent(n6, n4 -> {
            int n5 = n * 2 * n5;
            class_1011 class_10112 = new class_1011(n5, n5, false);
            float f = (float)n5 / 2.0f;
            float f2 = n5;
            for (int i = 0; i < n5; ++i) {
                for (int j = 0; j < n5; ++j) {
                    float f3 = (float)i + 0.5f - f;
                    float f4 = (float)j + 0.5f - f;
                    float f5 = (float)Math.sqrt(f3 * f3 + f4 * f4);
                    float f6 = Smooth.clamp(f - f5 + 0.5f);
                    float f7 = 0.0f;
                    if (f6 > 0.0f) {
                        float f8 = Math.min(f6, Smooth.clamp(f5 - (f - f2) + 0.5f));
                        float f9 = Math.min(Smooth.clamp(f - f2 - f5 + 0.5f), Smooth.clamp(f5 - (f - f2 * 2.0f) + 0.5f));
                        float f10 = f5 > 0.001f ? (-f3 - f4) / (f5 * 1.4142135f) : 0.0f;
                        float f11 = f4 / f;
                        if (n3 == 0) {
                            float f12 = f8 * (0.16f + 0.62f * (float)Math.pow(Math.max(0.0f, f10), 2.2));
                            float f13 = f9 * (0.04f + 0.1f * Math.max(0.0f, f10));
                            float f14 = f6 * 0.085f * (float)Math.pow(Smooth.clamp((0.3f - f11) / 1.3f), 1.7);
                            f7 = 1.0f - (1.0f - f12) * (1.0f - f13) * (1.0f - f14);
                        } else {
                            f7 = n3 == 1 ? f8 * 0.55f * (float)Math.pow(Math.max(0.0f, -f10), 2.0) : f6 * 0.11f * (float)Math.pow(Smooth.clamp((f11 - 0.1f) / 0.9f), 2.0);
                        }
                    }
                    class_10112.method_61941(i, j, Math.round(Smooth.clamp(f7) * 255.0f) << 24 | 0xFFFFFF);
                }
            }
            class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("dynamic/lens_" + n3 + "_" + n + "_" + n5));
            Smooth.register(class_29602, class_10112);
            return class_29602;
        });
    }

    private static float clamp(float f) {
        return Math.max(0.0f, Math.min(1.0f, f));
    }

    private static void lens(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n6 >>> 24 != 0) {
            int n7 = Math.max(1, Math.min(n3, n4) / 2);
            GuiBatch guiBatch = BATCH.reset();
            if (n3 >= n4) {
                guiBatch.quad(n, n2, n + n7, n2 + n4, 0.0f, 0.0f, 0.5f, 1.0f);
                guiBatch.quad(n + n7, n2, n + n3 - n7, n2 + n4, 0.5f, 0.0f, 0.5f, 1.0f);
                guiBatch.quad(n + n3 - n7, n2, n + n3, n2 + n4, 0.5f, 0.0f, 1.0f, 1.0f);
            } else {
                guiBatch.quad(n, n2, n + n3, n2 + n7, 0.0f, 0.0f, 1.0f, 0.5f);
                guiBatch.quad(n, n2 + n7, n + n3, n2 + n4 - n7, 0.0f, 0.5f, 1.0f, 0.5f);
                guiBatch.quad(n, n2 + n4 - n7, n + n3, n2 + n4, 0.0f, 0.5f, 1.0f, 1.0f);
            }
            guiBatch.submitTextured(class_3322, class_10799.field_56883, Smooth.lens(n7, Smooth.scale(class_3322), n5), n6);
        }
    }

    private static float bend(int n, int n2) {
        return Math.max(2.0f, Math.min(13.0f, (float)Math.min(n, n2) * 0.13f));
    }

    private static void liquidRound(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, boolean bl) {
        Backdrop.draw(class_3322, n, n2, n3, n4, n5, f, Smooth.bend(n3, n4));
        Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf((bl ? 0x5C000000 : 0x64000000) | Theme.glassTint(), f));
        Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0x8FFFFFF, f));
        Smooth.lens(class_3322, n, n2, n3, n4, 2, Smooth.alphaOf(-16777216, f));
        Smooth.lens(class_3322, n, n2, n3, n4, 0, Smooth.alphaOf(-1, f));
        Smooth.lens(class_3322, n, n2, n3, n4, 1, Smooth.alphaOf(0xFF000000 | Theme.glassRim(), f));
    }

    public static void frost(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, int n6) {
        if (n3 > 0 && n4 > 0 && !(f <= 0.01f)) {
            n5 = Math.max(0, Math.min(n5, Math.min(n3, n4) / 2));
            boolean bl = Backdrop.draw(class_3322, n, n2, n3, n4, n5, f);
            int n7 = n6 >>> 24;
            if (!bl) {
                n7 = Math.min(255, Math.round((float)n7 * 1.35f + 30.0f));
            }
            Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(n7 << 24 | n6 & 0xFFFFFF, f));
        }
    }

    public static void rim(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        if (n3 > 2 && n4 > 2 && !(f <= 0.01f)) {
            if (Smooth.sdf(class_3322, n, n2, n3, n4, n5 = Math.max(1, Math.min(n5, Math.min(n3, n4) / 2)), 3, 0.85f, Smooth.alphaOf(-1627389953, f))) {
                return;
            }
            Smooth.outline(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0x30FFFFFF, f));
            int n6 = n + n3 / 2;
            int n7 = Math.max(2, n5);
            if (n3 > n7 * 2 + 4) {
                Smooth.horizontalGradient(class_3322, n + n7, n2, n6, n2 + 1, Smooth.alphaOf(0xFFFFFF, f), Smooth.alphaOf(0x6BFFFFFF, f));
                Smooth.horizontalGradient(class_3322, n6, n2, n + n3 - n7, n2 + 1, Smooth.alphaOf(0x6BFFFFFF, f), Smooth.alphaOf(0xFFFFFF, f));
            }
        }
    }

    public static void frostHeavy(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, int n6) {
        if (n3 > 0 && n4 > 0 && !(f <= 0.01f)) {
            n5 = Math.max(0, Math.min(n5, Math.min(n3, n4) / 2));
            boolean bl = Backdrop.drawHeavy(class_3322, n, n2, n3, n4, n5, f);
            int n7 = n6 >>> 24;
            if (!bl) {
                n7 = Math.min(255, Math.round((float)n7 * 1.35f + 30.0f));
            }
            Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(n7 << 24 | n6 & 0xFFFFFF, f));
        }
    }

    public static void liquid(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, boolean bl) {
        Smooth.liquid(class_3322, n, n2, n3, n4, n5, f, bl, true);
    }

    public static void liquid(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, boolean bl, boolean bl2) {
        if (n3 > 0 && n4 > 0 && !(f <= 0.01f)) {
            n5 = Math.max(0, Math.min(n5, Math.min(n3, n4) / 2));
            Smooth.liquidBody(class_3322, n, n2, n3, n4, n5, f, bl);
            if (bl2 && Theme.shimmer()) {
                Smooth.shimmer(class_3322, n, n2, n3, n4, f);
            }
        }
    }

    public static void shimmer(class_332 class_3322, int n, int n2, int n3, int n4, float f) {
        float f2;
        float f3;
        double d;
        float f4;
        if (n3 > 6 && n4 > 6 && !(f <= 0.01f) && !((f4 = (float)(((d = (double)System.nanoTime() / 1.0E9) + (double)n * 0.003 + (double)n2 * 0.0015) % (double)(f3 = 4.6f))) > (f2 = 1.5f))) {
            float f5 = f4 / f2;
            float f6 = f5 * f5 * (3.0f - 2.0f * f5);
            float f7 = (float)n4 * 0.6f;
            float f8 = (float)n3 + f7 * 2.0f + 24.0f;
            float f9 = (float)n - f7 - 12.0f + f8 * f6;
            float f10 = f * (float)Math.sin((double)f5 * Math.PI);
            int n5 = Smooth.alphaOf(0x22FFFFFF, f10);
            int n6 = Smooth.alphaOf(0x46FFFFFF, f10);
            float f11 = Math.max(6.0f, Math.min((float)n4 * 0.5f, 22.0f));
            class_3322.method_44379(n + 1, n2 + 1, n + n3 - 1, n2 + n4 - 1);
            Smooth.polyline(class_3322, new float[]{f9 - f7 / 2.0f, f9 + f7 / 2.0f}, new float[]{(float)(n2 + n4) + 2.0f, (float)n2 - 2.0f}, new float[]{f11, f11}, new int[]{n5, n5}, 2);
            Smooth.polyline(class_3322, new float[]{f9 - f7 / 2.0f + f11 * 0.7f, f9 + f7 / 2.0f + f11 * 0.7f}, new float[]{(float)(n2 + n4) + 2.0f, (float)n2 - 2.0f}, new float[]{1.4f, 1.4f}, new int[]{n6, n6}, 2);
            class_3322.method_44380();
        }
    }

    private static void liquidBody(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, boolean bl) {
        if (!Backdrop.glass(class_3322, n, n2, n3, n4, n5, f, Smooth.bend(n3, n4), Theme.glassTint())) {
            if (n5 > 2 && n5 * 2 >= Math.min(n3, n4) - 1) {
                Smooth.liquidRound(class_3322, n, n2, n3, n4, n5, f, bl);
            } else {
                int n6;
                int n7;
                float f2 = Smooth.bend(n3, n4);
                Backdrop.draw(class_3322, n, n2, n3, n4, n5, f, f2);
                Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf((bl ? 0x5C000000 : 0x64000000) | Theme.glassTint(), f));
                Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0x6FFFFFF, f));
                Smooth.sheen(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0xEFFFFFF, f));
                int n8 = Math.max(2, n4 * 2 / 5);
                int n9 = Math.max(1, n5 / 2);
                if (n4 > n5 * 2 + 2 && n3 > n9 * 2) {
                    class_3322.method_25296(n + n9, n2 + n4 - n8, n + n3 - n9, n2 + n4 - Math.max(1, n5 / 2), Smooth.alphaOf(0, f), Smooth.alphaOf(0x16000000, f));
                }
                int n10 = Math.max(1, Math.round(f2 / 2.5f));
                for (n7 = 0; n7 < n10 && n3 > (n6 = 3 + n7 * 2) * 2 + 2 && n4 > n6 * 2 + 2; ++n7) {
                    float f3 = 1.0f - (float)n7 / (float)n10;
                    Smooth.outline(class_3322, n + n6, n2 + n6, n3 - n6 * 2, n4 - n6 * 2, Math.max(1, n5 - n6), Smooth.alphaOf(Math.round(12.0f * f3 * f3) << 24 | 0xFFFFFF, f));
                }
                Smooth.outline(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0x40FFFFFF, f));
                if (n3 > 4 && n4 > 4) {
                    Smooth.outline(class_3322, n + 1, n2 + 1, n3 - 2, n4 - 2, Math.max(1, n5 - 1), Smooth.alphaOf(0x2A000000, f));
                }
                if (n3 > 6 && n4 > 6) {
                    Smooth.outline(class_3322, n + 2, n2 + 2, n3 - 4, n4 - 4, Math.max(1, n5 - 2), Smooth.alphaOf(0x14FFFFFF, f));
                }
                n7 = Smooth.alphaOf(-1090519041, f);
                n6 = Smooth.alphaOf(0x7A000000 | Theme.glassRim(), f);
                int n11 = Smooth.alphaOf(0xFFFFFF, f);
                Smooth.arcs(class_3322, n, n2, n3, n4, n5, n7, 1);
                Smooth.arcs(class_3322, n, n2, n3, n4, n5, n6, 8);
                int n12 = n3 - n5 * 2;
                int n13 = n4 - n5 * 2;
                if (n12 > 2) {
                    Smooth.horizontalGradient(class_3322, n + n5, n2, n + n3 - n5, n2 + 1, n7, n11);
                    Smooth.horizontalGradient(class_3322, n + n5, n2 + n4 - 1, n + n3 - n5, n2 + n4, n11, n6);
                }
                if (n12 > 8 && n4 > 6) {
                    int n14 = n + n5 + n12 / 2;
                    int n15 = Smooth.alphaOf(0x2EFFFFFF, f);
                    Smooth.horizontalGradient(class_3322, n + n5, n2 + 1, n14, n2 + 2, n11, n15);
                    Smooth.horizontalGradient(class_3322, n14, n2 + 1, n + n3 - n5, n2 + 2, n15, n11);
                }
                if (n13 > 2) {
                    class_3322.method_25296(n, n2 + n5, n + 1, n2 + n4 - n5, n7, n11);
                    class_3322.method_25296(n + n3 - 1, n2 + n5, n + n3, n2 + n4 - n5, n11, n6);
                }
            }
        }
    }

    public static void chip(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, float f2) {
        if (n3 > 0 && n4 > 0 && !(f2 <= 0.01f)) {
            int n6;
            int n7;
            n5 = Math.max(1, Math.min(n5, Math.min(n3, n4) / 2));
            Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(0x34000000, f2));
            if (f > 0.01f) {
                Smooth.rect(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(Math.round(14.0f * f) << 24 | 0xFFFFFF, f2));
            }
            if ((n7 = n3 - n5 * 2) > 4 && n4 > 8) {
                n6 = Math.max(2, Math.min(6, n4 / 5));
                class_3322.method_25296(n + n5 / 2, n2 + 1, n + n3 - n5 / 2, n2 + 1 + n6, Smooth.alphaOf(0x2C000000, f2), Smooth.alphaOf(0, f2));
            }
            Smooth.outline(class_3322, n, n2, n3, n4, n5, Smooth.alphaOf(Math.round(22.0f + 38.0f * f) << 24 | 0xFFFFFF, f2));
            if (n7 > 4 && n4 > 6) {
                n6 = n + n5 + n7 / 2;
                int n8 = Smooth.alphaOf(0xFFFFFF, f2);
                int n9 = Smooth.alphaOf(Math.round(38.0f + 42.0f * f) << 24 | 0xFFFFFF, f2);
                Smooth.horizontalGradient(class_3322, n + n5, n2 + n4 - 1, n6, n2 + n4, n8, n9);
                Smooth.horizontalGradient(class_3322, n6, n2 + n4 - 1, n + n3 - n5, n2 + n4, n9, n8);
            }
        }
    }

    private static void arcs(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        if (n6 >>> 24 != 0 && n3 > 0 && n4 > 0) {
            Smooth.ensureCreated();
            n5 = Math.max(1, Math.min(n5, Math.min(n3, n4) / 2));
            GuiBatch guiBatch = BATCH.reset();
            Smooth.corners(guiBatch, n, n2, n3, n4, n5, n7);
            guiBatch.submitTextured(class_3322, class_10799.field_56883, Smooth.disc(n5, Smooth.scale(class_3322), true), n6);
        }
    }

    public static void sheen(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n6 >>> 24 != 0 && n3 > 0 && n4 > 0) {
            int n7 = Math.max(1, n5);
            Smooth.rect(class_3322, n, n2, n3, n7, n7, n6, 3);
            int n8 = Math.min(n4 - n5, Math.max(n7 + 2, n4 * 3 / 5));
            if (n8 > n7) {
                class_3322.method_25296(n, n2 + n7, n + n3, n2 + n8, n6, n6 & 0xFFFFFF);
            }
        }
    }

    private static int alphaOf(int n, float f) {
        int n2 = Math.round((float)(n >>> 24) * Math.max(0.0f, Math.min(1.0f, f)));
        return n2 << 24 | n & 0xFFFFFF;
    }

    public static void polygon(class_332 class_3322, float[] fArray, int n) {
        if (n >>> 24 != 0) {
            Smooth.polygon(class_3322, fArray, new int[]{n, n, n, n});
        }
    }

    public static void polygon(class_332 class_3322, float[] fArray, int[] nArray) {
        if (fArray.length >= 8 && nArray.length >= 4) {
            Smooth.ensureCreated();
            GuiQuads guiQuads = LINES.reset();
            guiQuads.quad(fArray, CENTER_UV, nArray);
            guiQuads.submit(class_3322, class_10799.field_56883, CIRCLE);
        }
    }

    public static void fan(class_332 class_3322, float f, float f2, float[] fArray, float[] fArray2, int n, int n2, int n3) {
        if (n >= 3 && (n2 >>> 24 != 0 || n3 >>> 24 != 0)) {
            Smooth.ensureCreated();
            float f3 = 1.1f / Math.max(0.5f, Smooth.pixelsPerUnit(class_3322));
            int n4 = n3 & 0xFFFFFF;
            GuiQuads guiQuads = LINES.reset();
            for (int i = 0; i < n; ++i) {
                int n5 = (i + 1) % n;
                float f4 = fArray[i];
                float f5 = fArray2[i];
                float f6 = fArray[n5];
                float f7 = fArray2[n5];
                guiQuads.quad(new float[]{f, f2, f, f2, f6, f7, f4, f5}, CENTER_UV, new int[]{n2, n2, n3, n3});
                float f8 = f4 - f;
                float f9 = f5 - f2;
                float f10 = Math.max(1.0E-4f, (float)Math.sqrt(f8 * f8 + f9 * f9));
                float f11 = f6 - f;
                float f12 = f7 - f2;
                float f13 = Math.max(1.0E-4f, (float)Math.sqrt(f11 * f11 + f12 * f12));
                guiQuads.quad(new float[]{f4, f5, f6, f7, f6 + f11 / f13 * f3, f7 + f12 / f13 * f3, f4 + f8 / f10 * f3, f5 + f9 / f10 * f3}, CENTER_UV, new int[]{n3, n3, n4, n4});
            }
            guiQuads.submit(class_3322, class_10799.field_56883, CIRCLE);
        }
    }

    public static void polyline(class_332 class_3322, float[] fArray, float[] fArray2, float[] fArray3, int[] nArray, int n) {
        if (n >= 2) {
            Smooth.ensureCreated();
            float f = 1.1f / Math.max(0.5f, Smooth.pixelsPerUnit(class_3322));
            GuiQuads guiQuads = LINES.reset();
            int n2 = 0;
            while (n2 + 1 < n) {
                float f2 = fArray[n2 + 1];
                float f3 = fArray[n2];
                float f4 = f2 - f3;
                float f5 = fArray2[n2 + 1];
                float f6 = fArray2[n2];
                float f7 = f5 - f6;
                float f8 = (float)Math.sqrt(f4 * f4 + f7 * f7);
                if (!(f8 < 1.0E-4f)) {
                    float f9 = -f7 / f8;
                    float f10 = f4 / f8;
                    float f11 = fArray3[n2] / 2.0f;
                    float f12 = fArray3[n2 + 1] / 2.0f;
                    int n3 = nArray[n2];
                    int n4 = nArray[n2 + 1];
                    int n5 = n3 & 0xFFFFFF;
                    int n6 = n4 & 0xFFFFFF;
                    if (n3 >>> 24 != 0 || n4 >>> 24 != 0) {
                        guiQuads.quad(new float[]{f3 + f9 * f11, f6 + f10 * f11, f2 + f9 * f12, f5 + f10 * f12, f2 - f9 * f12, f5 - f10 * f12, f3 - f9 * f11, f6 - f10 * f11}, CENTER_UV, new int[]{n3, n4, n4, n3});
                        float f13 = f11 + f;
                        float f14 = f12 + f;
                        guiQuads.quad(new float[]{f3 + f9 * f13, f6 + f10 * f13, f2 + f9 * f14, f5 + f10 * f14, f2 + f9 * f12, f5 + f10 * f12, f3 + f9 * f11, f6 + f10 * f11}, CENTER_UV, new int[]{n5, n6, n4, n3});
                        guiQuads.quad(new float[]{f3 - f9 * f11, f6 - f10 * f11, f2 - f9 * f12, f5 - f10 * f12, f2 - f9 * f14, f5 - f10 * f14, f3 - f9 * f13, f6 - f10 * f13}, CENTER_UV, new int[]{n3, n4, n6, n5});
                    }
                }
                ++n2;
            }
            guiQuads.submit(class_3322, class_10799.field_56883, CIRCLE);
        }
    }

    public static void glow(class_332 class_3322, int n, int n2, int n3, int n4) {
        if (n4 >>> 24 != 0 && n3 > 0) {
            Smooth.ensureCreated();
            class_3322.method_25293(class_10799.field_56883, GLOW, n - n3, n2 - n3, 0.0f, 0.0f, n3 * 2, n3 * 2, 128, 128, 128, 128, n4);
        }
    }

    public static void softDot(class_332 class_3322, float f, float f2, float f3, int n) {
        if (n >>> 24 != 0 && !(f3 <= 0.0f)) {
            Smooth.ensureCreated();
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate(f, f2);
            float f4 = f3 / 16.0f;
            matrix3x2fStack.scale(f4, f4);
            class_3322.method_25293(class_10799.field_56883, GLOW, -16, -16, 0.0f, 0.0f, 32, 32, 128, 128, 128, 128, n);
            matrix3x2fStack.popMatrix();
        }
    }

    public static void horizontalGradient(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n3 > n && n4 > n2) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate((float)n, (float)n4);
            matrix3x2fStack.rotate(-1.5707964f);
            class_3322.method_25296(0, 0, n4 - n2, n3 - n, n5, n6);
            matrix3x2fStack.popMatrix();
        }
    }

    public static void wave(class_332 class_3322, int n, int n2, int n3, int n4) {
        if (n4 >>> 24 != 0 && n3 > 0) {
            Smooth.ensureCreated();
            class_3322.method_25293(class_10799.field_56883, WAVE, n - n3, n2 - n3, 0.0f, 0.0f, n3 * 2, n3 * 2, 256, 256, 256, 256, n4);
        }
    }

    public static void logo(class_332 class_3322, int n, int n2, int n3, int n4) {
        if (n4 >>> 24 != 0) {
            Smooth.ensureCreated();
            int n5 = Smooth.logoIndex(n3);
            int n6 = LOGO_SIZES[n5];
            class_3322.method_25293(class_10799.field_56883, LOGOS[n5], n, n2, 0.0f, 0.0f, n3, n3, n6, n6, n6, n6, n4);
        }
    }

    public static void brand(class_332 class_3322, int n, int n2, int n3, float f, int n4) {
        int n5;
        class_2960 class_29602;
        if (n4 >>> 24 != 0 && (class_29602 = Smooth.brandTexture(n5 = Math.max(8, Math.min(384, Math.round((float)n3 * f * Smooth.pixelScale()))))) != null) {
            class_3322.method_25293(class_10799.field_56883, class_29602, n, n2, 0.0f, 0.0f, n3, n3, n5, n5, n5, n5, n4);
        }
    }

    private static class_2960 brandTexture(int n) {
        Object object;
        class_2960 class_29602 = BRANDS.get(n);
        if (class_29602 != null) {
            return class_29602;
        }
        if (brandSource == null) {
            if (brandFailed) {
                return null;
            }
            try {
                object = class_310.method_1551().method_1478().open(class_2960.method_60655((String)"sober", (String)"textures/gui/brand.png"));
                try {
                    brandSource = class_1011.method_4309((InputStream)object);
                }
                finally {
                    if (object != null) {
                        ((InputStream)object).close();
                    }
                }
            }
            catch (Exception exception) {
                brandFailed = true;
                SoberClient.LOG.error("Could not load brand logo", (Throwable)exception);
                return null;
            }
        }
        if (BRANDS.size() >= 12) {
            object = BRANDS.entrySet().iterator();
            class_310.method_1551().method_1531().method_4615((class_2960)((Map.Entry)object.next()).getValue());
            object.remove();
        }
        object = class_2960.method_60655((String)"sober", (String)("dynamic/brand_" + n));
        Smooth.register((class_2960)object, Smooth.downscale(brandSource, n, 1.7f));
        BRANDS.put(n, (class_2960)object);
        return object;
    }

    public static void brandCrisp(class_332 class_3322, float f, float f2, float f3, int n) {
        int n2;
        class_2960 class_29602;
        if (n >>> 24 != 0 && !(f3 <= 0.0f) && (class_29602 = Smooth.brandTexture(n2 = Math.max(8, Math.min(384, Math.round(f3 * Smooth.pixelsPerUnit(class_3322)))))) != null) {
            class_1041 class_10412 = class_310.method_1551().method_22683();
            float f4 = (float)class_10412.method_4506() / (float)Math.max(1, class_10412.method_4502());
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            Vector2f vector2f = matrix3x2fStack.transformPosition(f, f2, new Vector2f());
            int n3 = Math.round(vector2f.x * f4);
            int n4 = Math.round(vector2f.y * f4);
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.identity();
            matrix3x2fStack.scale(1.0f / f4, 1.0f / f4);
            class_3322.method_25293(class_10799.field_56883, class_29602, n3, n4, 0.0f, 0.0f, n2, n2, n2, n2, n2, n2, n);
            matrix3x2fStack.popMatrix();
        }
    }

    static float pixelsPerUnit(class_332 class_3322) {
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        double d = Math.max(Math.sqrt(matrix3x2fStack.m00() * matrix3x2fStack.m00() + matrix3x2fStack.m01() * matrix3x2fStack.m01()), Math.sqrt(matrix3x2fStack.m10() * matrix3x2fStack.m10() + matrix3x2fStack.m11() * matrix3x2fStack.m11()));
        if (!(d > 0.01)) {
            d = 1.0;
        }
        class_1041 class_10412 = class_310.method_1551().method_22683();
        return (float)(d * (double)class_10412.method_4506() / (double)Math.max(1, class_10412.method_4502()));
    }

    static class_2960 brandStep(float f, boolean bl) {
        int n = BRAND_STEPS[BRAND_STEPS.length - 1];
        for (int n3 : BRAND_STEPS) {
            if (!((float)n3 >= f)) continue;
            n = n3;
            break;
        }
        if (brandSource == null && Smooth.brandTexture(n) == null) {
            return null;
        }
        int n4 = n;
        return (bl ? BRAND_WHITE : BRAND_STEP).computeIfAbsent(n4, n2 -> {
            class_1011 class_10112 = Smooth.downscale(brandSource, n4, 1.7f);
            if (bl) {
                for (int i = 0; i < n4; ++i) {
                    for (int j = 0; j < n4; ++j) {
                        class_10112.method_61941(j, i, class_10112.method_61940(j, i) & 0xFF000000 | 0xFFFFFF);
                    }
                }
            }
            class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("dynamic/brand_" + (bl ? "white_" : "step_") + n4));
            Smooth.register(class_29602, class_10112);
            return class_29602;
        });
    }

    private static class_1011 downscale(class_1011 class_10112, int n, float f) {
        int n2 = class_10112.method_4307();
        int n3 = class_10112.method_4323();
        float f2 = (float)n2 / (float)n;
        float f3 = (float)n3 / (float)n;
        class_1011 class_10113 = new class_1011(n, n, false);
        for (int i = 0; i < n; ++i) {
            float f4 = (float)i * f3;
            float f5 = f4 + f3;
            for (int j = 0; j < n; ++j) {
                int n4;
                float f6 = (float)j * f2;
                float f7 = f6 + f2;
                double d = 0.0;
                double d2 = 0.0;
                double d3 = 0.0;
                double d4 = 0.0;
                double d5 = 0.0;
                for (n4 = (int)f4; n4 < Math.min(n3, (int)Math.ceil(f5)); ++n4) {
                    float f8 = Math.min(f5, (float)(n4 + 1)) - Math.max(f4, (float)n4);
                    for (int k = (int)f6; k < Math.min(n2, (int)Math.ceil(f7)); ++k) {
                        float f9 = f8 * (Math.min(f7, (float)(k + 1)) - Math.max(f6, (float)k));
                        int n5 = class_10112.method_61940(k, n4);
                        double d6 = (double)(n5 >>> 24) / 255.0 * (double)f9;
                        d += d6;
                        d2 += (double)(n5 >> 16 & 0xFF) * d6;
                        d3 += (double)(n5 >> 8 & 0xFF) * d6;
                        d4 += (double)(n5 & 0xFF) * d6;
                        d5 += (double)f9;
                    }
                }
                if (!(d <= 0.0) && !(d5 <= 0.0)) {
                    n4 = (int)Math.round(Math.min(1.0, d / d5 * (double)f) * 255.0);
                    class_10113.method_61941(j, i, n4 << 24 | (int)Math.round(d2 / d) << 16 | (int)Math.round(d3 / d) << 8 | (int)Math.round(d4 / d));
                    continue;
                }
                class_10113.method_61941(j, i, 0);
            }
        }
        return class_10113;
    }

    static {
        SDF = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/sdf_shape")).withFragmentShader(class_2960.method_60655((String)"sober", (String)"core/sdf_shape")).build();
        SDF_BATCH = new GuiBatch();
        for (int i = 0; i < LOGO_SIZES.length; ++i) {
            Smooth.LOGOS[i] = class_2960.method_60655((String)"sober", (String)("dynamic/logo_" + LOGO_SIZES[i]));
        }
        WAVE = class_2960.method_60655((String)"sober", (String)"dynamic/wave");
        TRIANGLE = class_2960.method_60655((String)"sober", (String)"dynamic/triangle");
        RINGS = new HashMap<Integer, class_2960>();
        DISCS = new HashMap<Integer, class_2960>();
        LENSES = new HashMap<Integer, class_2960>();
        BRANDS = new LinkedHashMap<Integer, class_2960>();
        BATCH = new GuiBatch();
        LINES = new GuiQuads();
        CENTER_UV = new float[]{0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f};
        BRAND_STEPS = new int[]{32, 48, 64, 96, 128, 192, 256, 384};
        BRAND_WHITE = new HashMap<Integer, class_2960>();
        BRAND_STEP = new HashMap<Integer, class_2960>();
    }

    private static final class LinearTexture
    extends class_1043 {
        LinearTexture(Supplier<String> supplier, class_1011 class_10112) {
            super(supplier, class_10112);
        }

        public class_12137 method_75484() {
            return RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false);
        }
    }
}

