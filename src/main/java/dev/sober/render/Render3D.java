/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  net.minecraft.class_1011
 *  net.minecraft.class_10799
 *  net.minecraft.class_12245
 *  net.minecraft.class_12247
 *  net.minecraft.class_1921
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4588
 *  net.minecraft.class_4597
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_9799
 */
package dev.sober.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import dev.sober.SoberClient;
import dev.sober.gui.Smooth;
import dev.sober.render.Color;
import dev.sober.render.Glow;
import dev.sober.render.ShapeMode;
import dev.sober.render.TracerHud;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.class_1011;
import net.minecraft.class_10799;
import net.minecraft.class_12245;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_9799;

public class Render3D {
    private static final RenderPipeline QUADS_PIPELINE;
    private static final RenderPipeline DEPTH_QUADS_PIPELINE;
    private static final RenderPipeline LOGO_PIPELINE;
    private static final RenderPipeline DECAL_PIPELINE;
    private static final RenderPipeline GLOW_PIPELINE;
    private static final RenderPipeline GLOW_XRAY_PIPELINE;
    public static final String[] GLOW_KINDS;
    private static final RenderPipeline TINT_PIPELINE;
    private static final RenderPipeline TINT_XRAY_PIPELINE;
    private static final class_1921[] GLOW;
    private static boolean glowTextures;
    private final class_4588[] glowBuffers = new class_4588[GLOW_KINDS.length * 4];
    private static final int[] LOGO_SIZES;
    private static final int[] DECAL_SIZES;
    private static final class_1921[] LOGOS;
    private static final Map<String, class_1921[]> DECALS;
    private static final class_1921 DEPTH_QUADS;
    private static final class_1921 QUADS;
    private static final class_1921 LINE_QUADS;
    private static final class_1921 DEPTH_LINE_QUADS;
    private static boolean logosCreated;
    private final class_4597.class_4598 immediate;
    private double camX;
    private double camY;
    private double camZ;
    private double lookX;
    private double lookY;
    private double lookZ;
    private double pixelScale = 0.001;
    private double viewHalfAngle = Math.PI;
    private boolean depthTest;
    private class_4588 quads;
    private class_4588 depthQuads;
    private class_4588 lineQuads;
    private class_4588 depthLineQuads;
    private float lineWidth = 2.0f;
    private float alpha = 1.0f;
    private final double[] axes = new double[6];
    private static volatile long lastTracer;

    public Render3D() {
        int n;
        LinkedHashMap<class_1921, class_9799> linkedHashMap = new LinkedHashMap<class_1921, class_9799>();
        linkedHashMap.put(DEPTH_QUADS, new class_9799(0x100000));
        linkedHashMap.put(QUADS, new class_9799(0x100000));
        for (class_1921 class_19212 : LOGOS) {
            linkedHashMap.put(class_19212, new class_9799(4096));
        }
        for (n = 1; n < GLOW.length; n += 2) {
            linkedHashMap.put(GLOW[n], new class_9799(262144));
        }
        for (n = 0; n < GLOW.length; n += 2) {
            linkedHashMap.put(GLOW[n], new class_9799(262144));
        }
        linkedHashMap.put(LINE_QUADS, new class_9799(0x200000));
        linkedHashMap.put(DEPTH_LINE_QUADS, new class_9799(524288));
        this.immediate = class_4597.method_22992(linkedHashMap, (class_9799)new class_9799(65536));
    }

    private static void createLogos() {
        if (!logosCreated) {
            logosCreated = true;
            try (InputStream inputStream = class_310.method_1551().method_1478().open(class_2960.method_60655((String)"sober", (String)"textures/logo_mask.png"));){
                class_1011 class_10112 = class_1011.method_4309((InputStream)inputStream);
                for (int i = 0; i < LOGO_SIZES.length; ++i) {
                    int n = LOGO_SIZES[i];
                    class_1011 class_10113 = new class_1011(n, n, false);
                    int n2 = class_10112.method_4307() / n;
                    for (int j = 0; j < n; ++j) {
                        for (int k = 0; k < n; ++k) {
                            int n3;
                            int n4;
                            int n5;
                            int n6;
                            long l = 0L;
                            long l2 = 0L;
                            long l3 = 0L;
                            long l4 = 0L;
                            for (n6 = 0; n6 < n2; ++n6) {
                                for (n5 = 0; n5 < n2; ++n5) {
                                    n4 = class_10112.method_61940(j * n2 + n6, k * n2 + n5);
                                    n3 = n4 >>> 24;
                                    l += (long)n3;
                                    l2 += (long)(n4 >> 16 & 0xFF) * (long)n3;
                                    l3 += (long)(n4 >> 8 & 0xFF) * (long)n3;
                                    l4 += (long)(n4 & 0xFF) * (long)n3;
                                }
                            }
                            n6 = n2 * n2;
                            n5 = (int)(l / (long)n6);
                            n4 = l == 0L ? 255 : (int)(l2 / l);
                            n3 = l == 0L ? 255 : (int)(l3 / l);
                            int n7 = l == 0L ? 255 : (int)(l4 / l);
                            class_10113.method_61941(j, k, n5 << 24 | n4 << 16 | n3 << 8 | n7);
                        }
                    }
                    Smooth.register(class_2960.method_60655((String)"sober", (String)("dynamic/logo_mask_" + n)), class_10113);
                }
                class_10112.close();
            }
            catch (Exception exception) {
                SoberClient.LOG.error("Could not load logo mask", (Throwable)exception);
            }
        }
    }

    private static class_1921[] decalLayers(String string) {
        if (DECALS.containsKey(string)) {
            return DECALS.get(string);
        }
        class_1921[] class_1921Array = null;
        try (InputStream inputStream = class_310.method_1551().method_1478().open(class_2960.method_60655((String)"sober", (String)("textures/" + string + ".png")));){
            class_1011 class_10112 = class_1011.method_4309((InputStream)inputStream);
            String string2 = string.replace('/', '_');
            class_1921Array = new class_1921[DECAL_SIZES.length];
            for (int i = 0; i < DECAL_SIZES.length; ++i) {
                int n = DECAL_SIZES[i];
                while (class_10112.method_4307() > n) {
                    class_10112 = Render3D.half(class_10112);
                }
                class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("dynamic/decal_" + string2 + "_" + n));
                class_1011 class_10113 = new class_1011(class_10112.method_4307(), class_10112.method_4323(), false);
                class_10113.method_4317(class_10112);
                Smooth.register(class_29602, class_10113);
                class_1921Array[i] = class_1921.method_75940((String)("sober_decal_" + string2 + "_" + n), (class_12247)class_12247.method_75927((RenderPipeline)DECAL_PIPELINE).method_76560("Sampler0", class_29602, () -> RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)).method_75937().method_75938());
            }
            class_10112.close();
        }
        catch (Exception exception) {
            SoberClient.LOG.error("Could not load decal {}", (Object)string, (Object)exception);
        }
        DECALS.put(string, class_1921Array);
        return class_1921Array;
    }

    private static class_1011 half(class_1011 class_10112) {
        int n = Math.max(1, class_10112.method_4307() / 2);
        int n2 = Math.max(1, class_10112.method_4323() / 2);
        class_1011 class_10113 = new class_1011(n, n2, false);
        for (int i = 0; i < n2; ++i) {
            for (int j = 0; j < n; ++j) {
                int n3;
                int n4;
                int n5;
                long l = 0L;
                long l2 = 0L;
                long l3 = 0L;
                long l4 = 0L;
                for (n5 = 0; n5 < 4; ++n5) {
                    n4 = class_10112.method_61940(Math.min(class_10112.method_4307() - 1, j * 2 + (n5 & 1)), Math.min(class_10112.method_4323() - 1, i * 2 + (n5 >> 1)));
                    n3 = n4 >>> 24;
                    l += (long)n3;
                    l2 += (long)(n4 >> 16 & 0xFF) * (long)n3;
                    l3 += (long)(n4 >> 8 & 0xFF) * (long)n3;
                    l4 += (long)(n4 & 0xFF) * (long)n3;
                }
                n5 = l == 0L ? 0 : (int)(l2 / l);
                n4 = l == 0L ? 0 : (int)(l3 / l);
                n3 = l == 0L ? 0 : (int)(l4 / l);
                class_10113.method_61941(j, i, (int)(l / 4L) << 24 | n5 << 16 | n4 << 8 | n3);
            }
        }
        class_10112.close();
        return class_10113;
    }

    public void decal(String string, double d, double d2, double d3, double d4, double d5, Color color) {
        class_1921[] class_1921Array;
        if ((color = this.apply(color)).a() > 0 && !(d4 <= 0.0) && (class_1921Array = Render3D.decalLayers(string)) != null) {
            double d6 = d4 / this.pixel(d, d2, d3);
            int n = 0;
            for (int i = DECAL_SIZES.length - 1; i >= 0; --i) {
                if (!((double)DECAL_SIZES[i] >= d6)) continue;
                n = i;
                break;
            }
            class_4588 class_45882 = this.immediate.method_73477(class_1921Array[n]);
            int n2 = color.packed();
            double d7 = d4 / 2.0;
            double[][] dArrayArray = new double[][]{{-d7, -d7, 0.0, 0.0}, {-d7, d7, 0.0, 1.0}, {d7, d7, 1.0, 1.0}, {d7, -d7, 1.0, 0.0}};
            double d8 = Math.cos(d5);
            double d9 = Math.sin(d5);
            for (double[] dArray : dArrayArray) {
                double d10 = d + dArray[0] * d8 - dArray[1] * d9;
                double d11 = d3 + dArray[0] * d9 + dArray[1] * d8;
                class_45882.method_22912((float)(d10 - this.camX), (float)(d2 - this.camY), (float)(d11 - this.camZ)).method_22913((float)dArray[2], (float)dArray[3]).method_39415(n2);
            }
        }
    }

    public void begin(class_243 class_2432, float f, float f2) {
        this.camX = class_2432.field_1352;
        this.camY = class_2432.field_1351;
        this.camZ = class_2432.field_1350;
        class_243 class_2433 = class_243.method_1030((float)f, (float)f2);
        this.lookX = class_2433.field_1352;
        this.lookY = class_2433.field_1351;
        this.lookZ = class_2433.field_1350;
        this.computeAxes();
        class_310 class_3102 = class_310.method_1551();
        double d = Math.toRadians(((Integer)class_3102.field_1690.method_41808().method_41753()).intValue());
        this.pixelScale = 2.0 * Math.tan(d / 2.0) / (double)Math.max(1, class_3102.method_22683().method_4506());
        double d2 = (double)class_3102.method_22683().method_4489() / (double)Math.max(1, class_3102.method_22683().method_4506());
        double d3 = Math.min(Math.toRadians(170.0), d * 1.5);
        this.viewHalfAngle = Math.atan(Math.tan(d3 / 2.0) * Math.sqrt(1.0 + d2 * d2)) + Math.toRadians(4.0);
        this.quads = null;
        this.depthQuads = null;
        this.lineQuads = null;
        this.depthLineQuads = null;
        this.depthTest = false;
        Arrays.fill(this.glowBuffers, null);
        Render3D.createLogos();
        Render3D.createGlowTextures();
    }

    public class_4588 glow(int n, boolean bl) {
        return this.glow(n, bl, false);
    }

    public class_4588 glow(int n, boolean bl, boolean bl2) {
        int n2 = (n * 2 + (bl ? 1 : 0)) * 2 + (bl2 ? 1 : 0);
        if (this.glowBuffers[n2] == null) {
            this.glowBuffers[n2] = this.immediate.method_73477(GLOW[n2]);
        }
        return this.glowBuffers[n2];
    }

    public double camX() {
        return this.camX;
    }

    public double camY() {
        return this.camY;
    }

    public double camZ() {
        return this.camZ;
    }

    public double pixelAt(double d, double d2, double d3) {
        return this.pixel(d, d2, d3);
    }

    public float alpha() {
        return this.alpha;
    }

    private static void createGlowTextures() {
        if (!glowTextures) {
            glowTextures = true;
            for (String string : GLOW_KINDS) {
                Smooth.register(class_2960.method_60655((String)"sober", (String)("dynamic/glow_" + string)), Glow.texture(string));
            }
        }
    }

    public void end() {
        this.immediate.method_22993();
        Arrays.fill(this.glowBuffers, null);
        this.quads = null;
        this.depthQuads = null;
        this.lineQuads = null;
        this.depthLineQuads = null;
    }

    public void setDepthTest(boolean bl) {
        this.depthTest = bl;
    }

    public class_243 cameraPos() {
        return new class_243(this.camX, this.camY, this.camZ);
    }

    public void setLineWidth(float f) {
        this.lineWidth = f;
    }

    private double depth(double d, double d2, double d3) {
        return Math.max(0.05, (d - this.camX) * this.lookX + (d2 - this.camY) * this.lookY + (d3 - this.camZ) * this.lookZ);
    }

    private double pixel(double d, double d2, double d3) {
        return this.depth(d, d2, d3) * this.pixelScale;
    }

    private class_4588 lineQuads() {
        if (this.depthTest) {
            if (this.depthLineQuads == null) {
                this.depthLineQuads = this.immediate.method_73477(DEPTH_LINE_QUADS);
            }
            return this.depthLineQuads;
        }
        if (this.lineQuads == null) {
            this.lineQuads = this.immediate.method_73477(LINE_QUADS);
        }
        return this.lineQuads;
    }

    private static void vertex(class_4588 class_45882, double d, double d2, double d3, int n) {
        class_45882.method_22912((float)d, (float)d2, (float)d3).method_39415(n);
    }

    private void strip(double d, double d2, double d3, double d4, double d5, double d6, int n, int n2) {
        double d7 = d4 - this.camX;
        double d8 = d - this.camX;
        double d9 = d7 - d8;
        double d10 = d5 - this.camY;
        double d11 = d2 - this.camY;
        double d12 = d10 - d11;
        double d13 = d6 - this.camZ;
        double d14 = d3 - this.camZ;
        double d15 = d13 - d14;
        if (!(d9 * d9 + d12 * d12 + d15 * d15 < 1.0E-12)) {
            double d16 = d12 * d14 - d15 * d11;
            double d17 = d15 * d8 - d9 * d14;
            double d18 = d9 * d11 - d12 * d8;
            double d19 = Math.sqrt(d16 * d16 + d17 * d17 + d18 * d18);
            if (d19 < 1.0E-9) {
                d16 = -d15;
                d17 = 0.0;
                d18 = d9;
                d19 = Math.sqrt(d16 * d16 + d18 * d18);
                if (d19 < 1.0E-9) {
                    d16 = 1.0;
                    d18 = 0.0;
                    d19 = 1.0;
                }
            }
            Render3D.band(this.lineQuads(), d8, d11, d14, d7, d10, d13, d16 /= d19, d17 /= d19, d18 /= d19, this.pixel(d, d2, d3), this.pixel(d4, d5, d6), this.lineWidth, n, n2);
        }
    }

    public static class_1921 outlineLayer() {
        return DEPTH_LINE_QUADS;
    }

    public static double pixelScale() {
        class_310 class_3102 = class_310.method_1551();
        return 2.0 * Math.tan(Math.toRadians(((Integer)class_3102.field_1690.method_41808().method_41753()).intValue()) / 2.0) / (double)Math.max(1, class_3102.method_22683().method_4506());
    }

    public static void edge(class_4588 class_45882, double d, double d2, double d3, double d4, double d5, double d6, class_243 class_2432, float f, int n) {
        Render3D.edge(class_45882, d, d2, d3, d4, d5, d6, class_2432, f, n, n);
    }

    public static void edge(class_4588 class_45882, double d, double d2, double d3, double d4, double d5, double d6, class_243 class_2432, float f, int n, int n2) {
        double d7 = d5 - d2;
        double d8 = d6 - d3;
        double d9 = d7 * d3 - d8 * d2;
        double d10 = d4 - d;
        double d11 = d8 * d - d10 * d3;
        double d12 = d10 * d2 - d7 * d;
        double d13 = Math.sqrt(d9 * d9 + d11 * d11 + d12 * d12);
        if (!(d13 < 1.0E-9)) {
            double d14 = Render3D.pixelScale();
            double d15 = Math.max(0.05, d * class_2432.field_1352 + d2 * class_2432.field_1351 + d3 * class_2432.field_1350) * d14;
            double d16 = Math.max(0.05, d4 * class_2432.field_1352 + d5 * class_2432.field_1351 + d6 * class_2432.field_1350) * d14;
            Render3D.band(class_45882, d, d2, d3, d4, d5, d6, d9 / d13, d11 / d13, d12 / d13, d15, d16, f, n, n2);
        }
    }

    private static void band(class_4588 class_45882, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11, float f, int n, int n2) {
        double d12 = Math.max(0.25, (double)f / 2.0);
        double d13 = d12 * d10;
        double d14 = d12 * d11;
        double d15 = (d12 + 1.0) * d10;
        double d16 = (d12 + 1.0) * d11;
        int n3 = n & 0xFFFFFF;
        int n4 = n2 & 0xFFFFFF;
        Render3D.vertex(class_45882, d - d7 * d13, d2 - d8 * d13, d3 - d9 * d13, n);
        Render3D.vertex(class_45882, d4 - d7 * d14, d5 - d8 * d14, d6 - d9 * d14, n2);
        Render3D.vertex(class_45882, d4 + d7 * d14, d5 + d8 * d14, d6 + d9 * d14, n2);
        Render3D.vertex(class_45882, d + d7 * d13, d2 + d8 * d13, d3 + d9 * d13, n);
        Render3D.vertex(class_45882, d - d7 * d15, d2 - d8 * d15, d3 - d9 * d15, n3);
        Render3D.vertex(class_45882, d4 - d7 * d16, d5 - d8 * d16, d6 - d9 * d16, n4);
        Render3D.vertex(class_45882, d4 - d7 * d14, d5 - d8 * d14, d6 - d9 * d14, n2);
        Render3D.vertex(class_45882, d - d7 * d13, d2 - d8 * d13, d3 - d9 * d13, n);
        Render3D.vertex(class_45882, d + d7 * d13, d2 + d8 * d13, d3 + d9 * d13, n);
        Render3D.vertex(class_45882, d4 + d7 * d14, d5 + d8 * d14, d6 + d9 * d14, n2);
        Render3D.vertex(class_45882, d4 + d7 * d16, d5 + d8 * d16, d6 + d9 * d16, n4);
        Render3D.vertex(class_45882, d + d7 * d15, d2 + d8 * d15, d3 + d9 * d15, n3);
    }

    public void lineGradient(double d, double d2, double d3, double d4, double d5, double d6, Color color, Color color2) {
        color = this.apply(color);
        color2 = this.apply(color2);
        if (color.a() > 0 || color2.a() > 0) {
            this.strip(d, d2, d3, d4, d5, d6, color.packed(), color2.packed());
        }
    }

    public void line(double d, double d2, double d3, double d4, double d5, double d6, Color color) {
        if ((color = this.apply(color)).a() > 0) {
            this.strip(d, d2, d3, d4, d5, d6, color.packed(), color.packed());
        }
    }

    public void quadGradient(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11, double d12, Color color, Color color2, Color color3, Color color4) {
        class_4588 class_45882 = this.quads();
        class_45882.method_22912((float)(d - this.camX), (float)(d2 - this.camY), (float)(d3 - this.camZ)).method_39415(this.apply(color).packed());
        class_45882.method_22912((float)(d4 - this.camX), (float)(d5 - this.camY), (float)(d6 - this.camZ)).method_39415(this.apply(color2).packed());
        class_45882.method_22912((float)(d7 - this.camX), (float)(d8 - this.camY), (float)(d9 - this.camZ)).method_39415(this.apply(color3).packed());
        class_45882.method_22912((float)(d10 - this.camX), (float)(d11 - this.camY), (float)(d12 - this.camZ)).method_39415(this.apply(color4).packed());
    }

    public void logo(double d, double d2, double d3, double d4, double d5, Color color) {
        if ((color = this.apply(color)).a() > 0 && !(d4 <= 0.0)) {
            double d6 = d4 / this.pixel(d, d2, d3);
            int n = 0;
            for (int i = LOGO_SIZES.length - 1; i >= 0; --i) {
                if (!((double)LOGO_SIZES[i] >= d6)) continue;
                n = i;
                break;
            }
            class_4588 class_45882 = this.immediate.method_73477(LOGOS[n]);
            int n2 = color.packed();
            double d7 = d4 / 2.0;
            double[][] dArrayArray = new double[][]{{-d7, -d7, 0.0, 0.0}, {-d7, d7, 0.0, 1.0}, {d7, d7, 1.0, 1.0}, {d7, -d7, 1.0, 0.0}};
            double d8 = Math.cos(d5);
            double d9 = Math.sin(d5);
            for (double[] dArray : dArrayArray) {
                double d10 = d + dArray[0] * d8 - dArray[1] * d9;
                double d11 = d3 + dArray[0] * d9 + dArray[1] * d8;
                class_45882.method_22912((float)(d10 - this.camX), (float)(d2 - this.camY), (float)(d11 - this.camZ)).method_22913((float)dArray[2], (float)dArray[3]).method_39415(n2);
            }
        }
    }

    public void cylinder(double d, double d2, double d3, double d4, double d5, Color color, Color color2, int n) {
        double d6 = Math.PI * 2 / (double)n;
        for (int i = 0; i < n; ++i) {
            double d7 = (double)i * d6;
            double d8 = d7 + d6;
            double d9 = d + Math.cos(d7) * d5;
            double d10 = d2 + Math.sin(d7) * d5;
            double d11 = d + Math.cos(d8) * d5;
            double d12 = d2 + Math.sin(d8) * d5;
            this.quadGradient(d9, d3, d10, d11, d3, d12, d11, d4, d12, d9, d4, d10, color, color, color2, color2);
        }
    }

    private int smoothSegments(double d, double d2, double d3, double d4, int n) {
        double d5 = d4 / this.pixel(d, d2, d3);
        return (int)Math.max((long)n, Math.min(256L, Math.round(Math.PI * 2 * d5 / 5.0)));
    }

    private void annulus(double d, double d2, double d3, double d4, double d5, Color color, Color color2, int n) {
        double d6 = Math.PI * 2 / (double)n;
        for (int i = 0; i < n; ++i) {
            double d7 = (double)i * d6;
            double d8 = d7 + d6;
            double d9 = Math.cos(d7);
            double d10 = Math.sin(d7);
            double d11 = Math.cos(d8);
            double d12 = Math.sin(d8);
            this.quadGradient(d + d9 * d4, d2, d3 + d10 * d4, d + d11 * d4, d2, d3 + d12 * d4, d + d11 * d5, d2, d3 + d12 * d5, d + d9 * d5, d2, d3 + d10 * d5, color, color, color2, color2);
        }
    }

    public void disc(double d, double d2, double d3, double d4, double d5, Color color, Color color2, int n) {
        int n2 = this.smoothSegments(d, d2, d3, d5, n);
        this.annulus(d, d2, d3, d4, d5, color, color2, n2);
        double d6 = this.pixel(d, d2, d3) * 1.2;
        if (this.apply(color2).a() > 0) {
            this.annulus(d, d2, d3, d5, d5 + d6, color2, color2.withAlpha(0), n2);
        }
        if (d4 > d6 && this.apply(color).a() > 0) {
            this.annulus(d, d2, d3, d4 - d6, d4, color.withAlpha(0), color, n2);
        }
    }

    public void ring(double d, double d2, double d3, double d4, Color color, int n) {
        int n2 = this.smoothSegments(d, d2, d3, d4, n);
        double d5 = Math.PI * 2 / (double)n2;
        for (int i = 0; i < n2; ++i) {
            double d6 = (double)i * d5;
            double d7 = d6 + d5;
            this.line(d + Math.cos(d6) * d4, d2, d3 + Math.sin(d6) * d4, d + Math.cos(d7) * d4, d2, d3 + Math.sin(d7) * d4, color);
        }
    }

    public class_4588 relativeQuads() {
        return this.quads();
    }

    public int tint(int n) {
        return this.apply(Color.fromPacked(n)).packed();
    }

    public double[] billboardBasis() {
        return this.billboardAxes();
    }

    private double[] billboardAxes() {
        return this.axes;
    }

    private void computeAxes() {
        double d = -this.lookZ;
        double d2 = this.lookX;
        double d3 = Math.sqrt(d * d + d2 * d2);
        if (d3 < 1.0E-6) {
            d = 1.0;
            d2 = 0.0;
            d3 = 1.0;
        }
        double d4 = -(d2 /= d3) * this.lookY;
        double d5 = d2 * this.lookX - (d /= d3) * this.lookZ;
        double d6 = d * this.lookY;
        double d7 = Math.sqrt(d4 * d4 + d5 * d5 + d6 * d6);
        this.axes[0] = d;
        this.axes[1] = 0.0;
        this.axes[2] = d2;
        this.axes[3] = d4 / d7;
        this.axes[4] = d5 / d7;
        this.axes[5] = d6 / d7;
    }

    public void billboardGlow(double d, double d2, double d3, double d4, Color color, Color color2, int n) {
        double d5 = d4 / this.pixel(d, d2, d3);
        if (!(d5 < 0.4)) {
            Color color3 = this.apply(color);
            Color color4 = this.apply(color2);
            if (color3.a() > 0 || color4.a() > 0) {
                n = (int)Math.max(6L, Math.min((long)n, Math.round(Math.PI * 2 * d5 / 5.0)));
                double[] dArray = this.billboardAxes();
                class_4588 class_45882 = this.quads();
                double d6 = Math.PI * 2 / (double)n;
                float f = (float)(d - this.camX);
                float f2 = (float)(d2 - this.camY);
                float f3 = (float)(d3 - this.camZ);
                for (int i = 0; i < n; ++i) {
                    double d7 = (double)i * d6;
                    double d8 = d7 + d6;
                    double d9 = Math.cos(d7) * d4;
                    double d10 = Math.sin(d7) * d4;
                    double d11 = Math.cos(d8) * d4;
                    double d12 = Math.sin(d8) * d4;
                    class_45882.method_22912(f, f2, f3).method_39415(color3.packed());
                    class_45882.method_22912(f, f2, f3).method_39415(color3.packed());
                    class_45882.method_22912((float)((double)f + dArray[0] * d11 + dArray[3] * d12), (float)((double)f2 + dArray[1] * d11 + dArray[4] * d12), (float)((double)f3 + dArray[2] * d11 + dArray[5] * d12)).method_39415(color4.packed());
                    class_45882.method_22912((float)((double)f + dArray[0] * d9 + dArray[3] * d10), (float)((double)f2 + dArray[1] * d9 + dArray[4] * d10), (float)((double)f3 + dArray[2] * d9 + dArray[5] * d10)).method_39415(color4.packed());
                }
            }
        }
    }

    public void billboardHalo(double d, double d2, double d3, double d4, int n, float f, int n2) {
        double d5 = d4 / this.pixel(d, d2, d3);
        if (!(d5 < 0.6) && !(f <= 0.003f)) {
            int n3;
            double d6;
            double d7;
            int n4 = (int)Math.max(3L, Math.min(9L, Math.round(d5 / 5.0)));
            n2 = (int)Math.max(8L, Math.min((long)n2, Math.round(Math.PI * 2 * d5 / 6.0)));
            double[] dArray = this.billboardAxes();
            class_4588 class_45882 = this.quads();
            float f2 = (float)this.apply(Color.WHITE).a() / 255.0f;
            float f3 = (float)(d - this.camX);
            float f4 = (float)(d2 - this.camY);
            float f5 = (float)(d3 - this.camZ);
            int[] nArray = new int[n4 + 1];
            for (int i = 0; i <= n4; ++i) {
                double d8 = (double)i / (double)n4;
                d7 = (double)(f * f2) * Math.exp(-4.0 * d8 * d8) * (1.0 - d8 * d8);
                d6 = Math.max(0.0, 1.0 - d8 * 4.0) * 0.55;
                n3 = (int)Math.round((double)(n >> 16 & 0xFF) + (double)(255 - (n >> 16 & 0xFF)) * d6);
                int n5 = (int)Math.round((double)(n >> 8 & 0xFF) + (double)(255 - (n >> 8 & 0xFF)) * d6);
                int n6 = (int)Math.round((double)(n & 0xFF) + (double)(255 - (n & 0xFF)) * d6);
                nArray[i] = (int)Math.round(Math.max(0.0, Math.min(1.0, d7)) * 255.0) << 24 | n3 << 16 | n5 << 8 | n6;
            }
            double d9 = Math.PI * 2 / (double)n2;
            for (int i = 0; i < n4; ++i) {
                d7 = d4 * (double)i / (double)n4;
                d6 = d4 * (double)(i + 1) / (double)n4;
                for (n3 = 0; n3 < n2; ++n3) {
                    double d10 = Math.cos((double)n3 * d9);
                    double d11 = Math.sin((double)n3 * d9);
                    double d12 = Math.cos((double)(n3 + 1) * d9);
                    double d13 = Math.sin((double)(n3 + 1) * d9);
                    class_45882.method_22912((float)((double)f3 + (dArray[0] * d10 + dArray[3] * d11) * d7), (float)((double)f4 + (dArray[1] * d10 + dArray[4] * d11) * d7), (float)((double)f5 + (dArray[2] * d10 + dArray[5] * d11) * d7)).method_39415(nArray[i]);
                    class_45882.method_22912((float)((double)f3 + (dArray[0] * d10 + dArray[3] * d11) * d6), (float)((double)f4 + (dArray[1] * d10 + dArray[4] * d11) * d6), (float)((double)f5 + (dArray[2] * d10 + dArray[5] * d11) * d6)).method_39415(nArray[i + 1]);
                    class_45882.method_22912((float)((double)f3 + (dArray[0] * d12 + dArray[3] * d13) * d6), (float)((double)f4 + (dArray[1] * d12 + dArray[4] * d13) * d6), (float)((double)f5 + (dArray[2] * d12 + dArray[5] * d13) * d6)).method_39415(nArray[i + 1]);
                    class_45882.method_22912((float)((double)f3 + (dArray[0] * d12 + dArray[3] * d13) * d7), (float)((double)f4 + (dArray[1] * d12 + dArray[4] * d13) * d7), (float)((double)f5 + (dArray[2] * d12 + dArray[5] * d13) * d7)).method_39415(nArray[i]);
                }
            }
        }
    }

    public void billboardRing(double d, double d2, double d3, double d4, Color color, int n) {
        double[] dArray = this.billboardAxes();
        double d5 = Math.PI * 2 / (double)n;
        for (int i = 0; i < n; ++i) {
            double d6 = (double)i * d5;
            double d7 = d6 + d5;
            double d8 = Math.cos(d6) * d4;
            double d9 = Math.sin(d6) * d4;
            double d10 = Math.cos(d7) * d4;
            double d11 = Math.sin(d7) * d4;
            this.line(d + dArray[0] * d8 + dArray[3] * d9, d2 + dArray[1] * d8 + dArray[4] * d9, d3 + dArray[2] * d8 + dArray[5] * d9, d + dArray[0] * d10 + dArray[3] * d11, d2 + dArray[1] * d10 + dArray[4] * d11, d3 + dArray[2] * d10 + dArray[5] * d11, color);
        }
    }

    public void beam(double d, double d2, double d3, double d4, double d5, Color color, double d6) {
        if (!(d4 - d3 <= 0.0)) {
            double d7 = d3 + (d4 - d3) * 0.55;
            Color color2 = color.withAlpha(0);
            Color color3 = new Color(255, 255, 255, color.a());
            this.cylinder(d, d2, d3, d7, d5 * 4.5, color.scaleAlpha(0.07 * d6), color.scaleAlpha(0.04 * d6), 24);
            this.cylinder(d, d2, d7, d4, d5 * 4.5, color.scaleAlpha(0.04 * d6), color2, 24);
            this.cylinder(d, d2, d3, d7, d5 * 2.2, color.scaleAlpha(0.2 * d6), color.scaleAlpha(0.12 * d6), 20);
            this.cylinder(d, d2, d7, d4, d5 * 2.2, color.scaleAlpha(0.12 * d6), color2, 20);
            this.cylinder(d, d2, d3, d7, d5, color.scaleAlpha(0.7), color.scaleAlpha(0.45), 16);
            this.cylinder(d, d2, d7, d4, d5, color.scaleAlpha(0.45), color2, 16);
            this.cylinder(d, d2, d3, d7, d5 * 0.35, color3.scaleAlpha(0.5), color3.scaleAlpha(0.25), 10);
            this.cylinder(d, d2, d7, d4, d5 * 0.35, color3.scaleAlpha(0.25), color3.withAlpha(0), 10);
            this.disc(d, d3 + 0.02, d2, 0.0, d5 * 6.0, color.scaleAlpha(0.3 * d6), color2, 32);
        }
    }

    private class_4588 quads() {
        if (this.depthTest) {
            if (this.depthQuads == null) {
                this.depthQuads = this.immediate.method_73477(DEPTH_QUADS);
            }
            return this.depthQuads;
        }
        if (this.quads == null) {
            this.quads = this.immediate.method_73477(QUADS);
        }
        return this.quads;
    }

    public void setAlpha(float f) {
        this.alpha = Math.max(0.0f, Math.min(1.0f, f));
    }

    private Color apply(Color color) {
        return this.alpha >= 1.0f ? color : color.scaleAlpha(this.alpha);
    }

    public void quad(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11, double d12, Color color) {
        if ((color = this.apply(color)).a() > 0) {
            class_4588 class_45882 = this.quads();
            int n = color.packed();
            class_45882.method_22912((float)(d - this.camX), (float)(d2 - this.camY), (float)(d3 - this.camZ)).method_39415(n);
            class_45882.method_22912((float)(d4 - this.camX), (float)(d5 - this.camY), (float)(d6 - this.camZ)).method_39415(n);
            class_45882.method_22912((float)(d7 - this.camX), (float)(d8 - this.camY), (float)(d9 - this.camZ)).method_39415(n);
            class_45882.method_22912((float)(d10 - this.camX), (float)(d11 - this.camY), (float)(d12 - this.camZ)).method_39415(n);
        }
    }

    public boolean inView(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7;
        double d8 = (d + d4) / 2.0 - this.camX;
        double d9 = (d2 + d5) / 2.0 - this.camY;
        double d10 = (d3 + d6) / 2.0 - this.camZ;
        double d11 = Math.abs(d4 - d) / 2.0;
        double d12 = Math.abs(d5 - d2) / 2.0;
        double d13 = Math.abs(d6 - d3) / 2.0;
        double d14 = Math.sqrt(d11 * d11 + d12 * d12 + d13 * d13);
        double d15 = Math.sqrt(d8 * d8 + d9 * d9 + d10 * d10);
        if (d15 <= d14 + 1.0) {
            return true;
        }
        if (this.viewHalfAngle >= 1.5607963267948965) {
            return d8 * this.lookX + d9 * this.lookY + d10 * this.lookZ > -d14;
        }
        double d16 = (d8 * this.lookX + d9 * this.lookY + d10 * this.lookZ) / d15;
        double d17 = Math.acos(Math.max(-1.0, Math.min(1.0, d16)));
        return d17 - (d7 = Math.asin(Math.min(1.0, d14 / d15))) <= this.viewHalfAngle;
    }

    public void box(double d, double d2, double d3, double d4, double d5, double d6, Color color, Color color2, ShapeMode shapeMode) {
        if (this.inView(d, d2, d3, d4, d5, d6)) {
            if (shapeMode.sides()) {
                this.boxSides(d, d2, d3, d4, d5, d6, color.scaleAlpha(0.28));
            }
            if (shapeMode.lines()) {
                this.boxLines(d, d2, d3, d4, d5, d6, color2);
            }
        }
    }

    public void box(class_238 class_2382, Color color, Color color2, ShapeMode shapeMode) {
        this.box(class_2382.field_1323, class_2382.field_1322, class_2382.field_1321, class_2382.field_1320, class_2382.field_1325, class_2382.field_1324, color, color2, shapeMode);
    }

    public void box(class_2338 class_23382, Color color, Color color2, ShapeMode shapeMode) {
        this.box(class_23382.method_10263(), class_23382.method_10264(), class_23382.method_10260(), class_23382.method_10263() + 1, class_23382.method_10264() + 1, class_23382.method_10260() + 1, color, color2, shapeMode);
    }

    public void boxLines(double d, double d2, double d3, double d4, double d5, double d6, Color color) {
        this.line(d, d2, d3, d4, d2, d3, color);
        this.line(d4, d2, d3, d4, d2, d6, color);
        this.line(d4, d2, d6, d, d2, d6, color);
        this.line(d, d2, d6, d, d2, d3, color);
        if (!(d5 - d2 < 0.001)) {
            this.line(d, d5, d3, d4, d5, d3, color);
            this.line(d4, d5, d3, d4, d5, d6, color);
            this.line(d4, d5, d6, d, d5, d6, color);
            this.line(d, d5, d6, d, d5, d3, color);
            this.line(d, d2, d3, d, d5, d3, color);
            this.line(d4, d2, d3, d4, d5, d3, color);
            this.line(d4, d2, d6, d4, d5, d6, color);
            this.line(d, d2, d6, d, d5, d6, color);
        }
    }

    public void boxSides(double d, double d2, double d3, double d4, double d5, double d6, Color color) {
        this.quad(d, d2, d3, d4, d2, d3, d4, d2, d6, d, d2, d6, color);
        if (!(d5 - d2 < 0.001)) {
            this.quad(d, d5, d3, d, d5, d6, d4, d5, d6, d4, d5, d3, color);
            this.quad(d, d2, d3, d, d5, d3, d4, d5, d3, d4, d2, d3, color);
            this.quad(d, d2, d6, d4, d2, d6, d4, d5, d6, d, d5, d6, color);
            this.quad(d, d2, d3, d, d2, d6, d, d5, d6, d, d5, d3, color);
            this.quad(d4, d2, d3, d4, d5, d3, d4, d5, d6, d4, d2, d6, color);
        }
    }

    public void tracer(double d, double d2, double d3, Color color) {
        this.tracer(d, d2, d3, color, 1.4f, true);
    }

    public void niceBox(double d, double d2, double d3, double d4, double d5, double d6, int n, float f) {
        if (!this.inView(d, d2, d3, d4, d5, d6)) {
            return;
        }
        double d7 = (d + d4) / 2.0 - this.camX;
        double d8 = (d2 + d5) / 2.0 - this.camY;
        double d9 = (d3 + d6) / 2.0 - this.camZ;
        double d10 = Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
        float f2 = (float)Math.max(0.35, 1.0 - d10 / 200.0) * f;
        Color color = Color.fromPacked(0xFF000000 | n);
        this.boxSides(d, d2, d3, d4, d5, d6, color.withAlpha(Math.round(42.0f * f2)));
        float f3 = this.lineWidth;
        this.lineWidth = 4.5f;
        this.boxLines(d, d2, d3, d4, d5, d6, color.withAlpha(Math.round(40.0f * f2)));
        this.lineWidth = 1.6f;
        this.boxLines(d, d2, d3, d4, d5, d6, color.lerp(Color.WHITE, 0.15).withAlpha(Math.round(235.0f * f2)));
        this.lineWidth = f3;
    }

    public static boolean tracersActive() {
        return System.currentTimeMillis() - lastTracer < 300L;
    }

    public void tracer(double d, double d2, double d3, Color color, float f, boolean bl) {
        lastTracer = System.currentTimeMillis();
        TracerHud.add(d, d2, d3, this.apply(color).packed(), Math.max(1.0f, f));
    }

    static {
        int n;
        QUADS_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56860}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/esp_quads")).withCull(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).build();
        DEPTH_QUADS_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56860}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/depth_quads")).withCull(false).withDepthWrite(false).build();
        LOGO_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/esp_logo")).withCull(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).build();
        DECAL_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/decal")).withCull(false).withDepthWrite(false).build();
        GLOW_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/glow_add")).withCull(false).withDepthWrite(false).withBlend(BlendFunction.LIGHTNING).build();
        GLOW_XRAY_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/glow_add_xray")).withCull(false).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withBlend(BlendFunction.LIGHTNING).build();
        GLOW_KINDS = new String[]{"dot", "spark", "ribbon", "ring", "puff", "flake"};
        TINT_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/glow_tint")).withCull(false).withDepthWrite(false).withBlend(BlendFunction.TRANSLUCENT).build();
        TINT_XRAY_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/glow_tint_xray")).withCull(false).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withBlend(BlendFunction.TRANSLUCENT).build();
        GLOW = new class_1921[GLOW_KINDS.length * 4];
        LOGO_SIZES = new int[]{256, 128, 64, 32, 16};
        DECAL_SIZES = new int[]{512, 256, 128, 64, 32};
        LOGOS = new class_1921[LOGO_SIZES.length];
        DECALS = new HashMap<String, class_1921[]>();
        for (n = 0; n < GLOW_KINDS.length; ++n) {
            for (int i = 0; i < 4; ++i) {
                class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("dynamic/glow_" + GLOW_KINDS[n]));
                boolean bl = (i & 2) != 0;
                boolean bl2 = (i & 1) != 0;
                Render3D.GLOW[n * 4 + i] = class_1921.method_75940((String)("sober_glow_" + GLOW_KINDS[n] + (bl ? "_xray" : "") + (bl2 ? "_tint" : "")), (class_12247)class_12247.method_75927((RenderPipeline)(bl2 ? (bl ? TINT_XRAY_PIPELINE : TINT_PIPELINE) : (bl ? GLOW_XRAY_PIPELINE : GLOW_PIPELINE))).method_76560("Sampler0", class_29602, () -> RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)).method_75937().method_75938());
            }
        }
        for (n = 0; n < LOGO_SIZES.length; ++n) {
            class_2960 class_29603 = class_2960.method_60655((String)"sober", (String)("dynamic/logo_mask_" + LOGO_SIZES[n]));
            Render3D.LOGOS[n] = class_1921.method_75940((String)("sober_logo_" + LOGO_SIZES[n]), (class_12247)class_12247.method_75927((RenderPipeline)LOGO_PIPELINE).method_76560("Sampler0", class_29603, () -> RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)).method_75937().method_75938());
        }
        DEPTH_QUADS = class_1921.method_75940((String)"sober_depth_quads", (class_12247)class_12247.method_75927((RenderPipeline)DEPTH_QUADS_PIPELINE).method_75938());
        QUADS = class_1921.method_75940((String)"sober_quads", (class_12247)class_12247.method_75927((RenderPipeline)QUADS_PIPELINE).method_75937().method_75938());
        LINE_QUADS = class_1921.method_75940((String)"sober_line_quads", (class_12247)class_12247.method_75927((RenderPipeline)QUADS_PIPELINE).method_75937().method_75938());
        DEPTH_LINE_QUADS = class_1921.method_75940((String)"sober_depth_line_quads", (class_12247)class_12247.method_75927((RenderPipeline)DEPTH_QUADS_PIPELINE).method_75930(class_12245.field_63976).method_75937().method_75938());
    }
}

