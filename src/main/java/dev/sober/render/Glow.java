/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_4588
 */
package dev.sober.render;

import dev.sober.render.Render3D;
import net.minecraft.class_1011;
import net.minecraft.class_4588;

public final class Glow {
    public static final int DOT = 0;
    public static final int SPARK = 1;
    public static final int RIBBON = 2;
    public static final int RING = 3;
    public static final int PUFF = 4;
    public static final int FLAKE = 5;
    private static final int SIZE = 128;
    public static float body;
    public static float lightScale;
    private static float pass;
    private static boolean tintPass;

    private Glow() {
    }

    static class_1011 texture(String string) {
        class_1011 class_10112 = new class_1011(128, 128, false);
        for (int i = 0; i < 128; ++i) {
            for (int j = 0; j < 128; ++j) {
                double d;
                double d2 = ((double)j + 0.5) / 128.0 * 2.0 - 1.0;
                double d3 = ((double)i + 0.5) / 128.0 * 2.0 - 1.0;
                double d4 = Math.sqrt(d2 * d2 + d3 * d3);
                switch (string) {
                    case "dot": {
                        d = (Math.exp(-d4 * d4 * 9.0) * 0.75 + Math.exp(-d4 * d4 * 40.0) * 0.6 + Math.exp(-d4 * d4 * 3.2) * 0.22) * Glow.edge(d4);
                        break;
                    }
                    case "spark": {
                        double d5 = Math.abs(d2);
                        double d6 = Math.abs(d3);
                        double d7 = Math.exp(-d5 * 26.0) * Math.exp(-d6 * 3.2) + Math.exp(-d6 * 26.0) * Math.exp(-d5 * 3.2);
                        d = (d7 * 0.9 + Math.exp(-d4 * d4 * 60.0) * 0.9 + Math.exp(-d4 * d4 * 9.0) * 0.3) * Glow.edge(d4);
                        break;
                    }
                    case "ribbon": {
                        double d5 = Math.abs(d3);
                        d = Math.exp(-d5 * d5 * 7.0) * 0.55 + Math.exp(-d5 * d5 * 60.0) * 0.6;
                        d *= Math.min(1.0, (1.0 - d5) * 6.0);
                        break;
                    }
                    case "ring": {
                        double d5 = d4 - 0.78;
                        d = (Math.exp(-d5 * d5 * 900.0) * 0.95 + Math.exp(-d5 * d5 * 90.0) * 0.4 + (d4 < 0.78 ? 0.06 * d4 : 0.0)) * Glow.edge(d4);
                        break;
                    }
                    case "flake": {
                        double d5 = 9.0;
                        for (int k = 0; k < 6; ++k) {
                            double d8 = (double)k * Math.PI / 3.0;
                            double d9 = Math.cos(d8);
                            double d10 = Math.sin(d8);
                            d5 = Math.min(d5, Glow.segment(d2, d3, 0.0, 0.0, d9 * 0.86, d10 * 0.86));
                            for (double d11 : new double[]{0.42, 0.64}) {
                                double d12 = d9 * d11;
                                double d13 = d10 * d11;
                                double d14 = d11 < 0.5 ? 0.24 : 0.16;
                                for (int i2 = -1; i2 <= 1; i2 += 2) {
                                    double d15 = d8 + (double)i2 * Math.PI / 4.0;
                                    d5 = Math.min(d5, Glow.segment(d2, d3, d12, d13, d12 + Math.cos(d15) * d14, d13 + Math.sin(d15) * d14));
                                }
                            }
                        }
                        d = (Math.exp(-d5 * d5 / 0.0012) * 0.95 + Math.exp(-d5 * d5 / 0.012) * 0.35 + Math.exp(-d4 * d4 * 12.0) * 0.25) * Glow.edge(d4);
                        break;
                    }
                    default: {
                        double d5 = 0.5 + 0.25 * Math.sin(d2 * 7.1 + d3 * 3.3) * Math.sin(d3 * 5.7 - d2 * 2.1) + 0.12 * Math.sin(d2 * 17.0 + d3 * 13.0);
                        d = Math.exp(-d4 * d4 * 3.5) * (0.55 + 0.45 * d5) * Glow.edge(d4);
                    }
                }
                int n = (int)Math.round(Math.max(0.0, Math.min(1.0, d)) * 255.0);
                class_10112.method_61941(j, i, n << 24 | 0xFFFFFF);
            }
        }
        return class_10112;
    }

    private static double segment(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7 = d5 - d3;
        double d8 = d6 - d4;
        double d9 = Math.max(0.0, Math.min(1.0, ((d - d3) * d7 + (d2 - d4) * d8) / (d7 * d7 + d8 * d8)));
        double d10 = d - d3 - d7 * d9;
        double d11 = d2 - d4 - d8 * d9;
        return Math.sqrt(d10 * d10 + d11 * d11);
    }

    private static double edge(double d) {
        return d >= 1.0 ? 0.0 : Math.min(1.0, (1.0 - d) * 8.0);
    }

    public static int argb(int n, float f) {
        int n2 = Math.round(Math.max(0.0f, Math.min(1.0f, f)) * 255.0f);
        return n2 << 24 | n & 0xFFFFFF;
    }

    public static int mix(int n, int n2, float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        int n3 = Math.round((float)(n >> 16 & 0xFF) + (float)((n2 >> 16 & 0xFF) - (n >> 16 & 0xFF)) * f);
        int n4 = Math.round((float)(n >> 8 & 0xFF) + (float)((n2 >> 8 & 0xFF) - (n >> 8 & 0xFF)) * f);
        int n5 = Math.round((float)(n & 0xFF) + (float)((n2 & 0xFF) - (n & 0xFF)) * f);
        int n6 = Math.round((float)(n >>> 24) + (float)((n2 >>> 24) - (n >>> 24)) * f);
        return n6 << 24 | n3 << 16 | n4 << 8 | n5;
    }

    private static int fade(Render3D render3D, int n) {
        float f = render3D.alpha() * pass;
        return f >= 1.0f ? n : Math.round((float)(n >>> 24) * f) << 24 | n & 0xFFFFFF;
    }

    private static class_4588 buf(Render3D render3D, int n, boolean bl) {
        return render3D.glow(n, bl, tintPass);
    }

    private static void twice(Draw draw) {
        if (body > 0.0f) {
            tintPass = true;
            pass = body;
            try {
                draw.run();
            }
            finally {
                tintPass = false;
                pass = 1.0f;
            }
        }
        pass = lightScale;
        try {
            draw.run();
        }
        finally {
            pass = 1.0f;
        }
    }

    public static void sprite(Render3D render3D, int n, double d, double d2, double d3, double d4, double d5, int n2, boolean bl) {
        Glow.twice(() -> Glow.sprite0(render3D, n, d, d2, d3, d4, d5, n2, bl));
    }

    private static void sprite0(Render3D render3D, int n, double d, double d2, double d3, double d4, double d5, int n2, boolean bl) {
        if ((n2 = Glow.fade(render3D, n2)) >>> 24 == 0 || d4 <= 0.0) {
            return;
        }
        double[] dArray = render3D.billboardBasis();
        double d6 = d4 / 2.0;
        double d7 = Math.cos(d5) * d6;
        double d8 = Math.sin(d5) * d6;
        class_4588 class_45882 = Glow.buf(render3D, n, bl);
        float f = (float)(d - render3D.camX());
        float f2 = (float)(d2 - render3D.camY());
        float f3 = (float)(d3 - render3D.camZ());
        Glow.corner(class_45882, dArray, f, f2, f3, -d7 + d8, -d8 - d7, 0.0f, 1.0f, n2);
        Glow.corner(class_45882, dArray, f, f2, f3, -d7 - d8, -d8 + d7, 0.0f, 0.0f, n2);
        Glow.corner(class_45882, dArray, f, f2, f3, d7 - d8, d8 + d7, 1.0f, 0.0f, n2);
        Glow.corner(class_45882, dArray, f, f2, f3, d7 + d8, d8 - d7, 1.0f, 1.0f, n2);
    }

    private static void corner(class_4588 class_45882, double[] dArray, float f, float f2, float f3, double d, double d2, float f4, float f5, int n) {
        class_45882.method_22912((float)((double)f + dArray[0] * d + dArray[3] * d2), (float)((double)f2 + dArray[1] * d + dArray[4] * d2), (float)((double)f3 + dArray[2] * d + dArray[5] * d2)).method_22913(f4, f5).method_39415(n);
    }

    public static void dot(Render3D render3D, double d, double d2, double d3, double d4, int n) {
        Glow.sprite(render3D, 0, d, d2, d3, d4, 0.0, n, false);
    }

    public static void flat(Render3D render3D, int n, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, int n2, boolean bl) {
        Glow.twice(() -> Glow.flat0(render3D, n, d, d2, d3, d4, d5, d6, d7, d8, d9, d10, n2, bl));
    }

    private static void flat0(Render3D render3D, int n, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, int n2, boolean bl) {
        if ((n2 = Glow.fade(render3D, n2)) >>> 24 == 0 || d4 <= 0.0) {
            return;
        }
        double d11 = d4 / 2.0;
        class_4588 class_45882 = Glow.buf(render3D, n, bl);
        float f = (float)(d - render3D.camX());
        float f2 = (float)(d2 - render3D.camY());
        float f3 = (float)(d3 - render3D.camZ());
        class_45882.method_22912((float)((double)f + (-d5 - d8) * d11), (float)((double)f2 + (-d6 - d9) * d11), (float)((double)f3 + (-d7 - d10) * d11)).method_22913(0.0f, 0.0f).method_39415(n2);
        class_45882.method_22912((float)((double)f + (-d5 + d8) * d11), (float)((double)f2 + (-d6 + d9) * d11), (float)((double)f3 + (-d7 + d10) * d11)).method_22913(0.0f, 1.0f).method_39415(n2);
        class_45882.method_22912((float)((double)f + (d5 + d8) * d11), (float)((double)f2 + (d6 + d9) * d11), (float)((double)f3 + (d7 + d10) * d11)).method_22913(1.0f, 1.0f).method_39415(n2);
        class_45882.method_22912((float)((double)f + (d5 - d8) * d11), (float)((double)f2 + (d6 - d9) * d11), (float)((double)f3 + (d7 - d10) * d11)).method_22913(1.0f, 0.0f).method_39415(n2);
    }

    public static void floor(Render3D render3D, int n, double d, double d2, double d3, double d4, double d5, int n2) {
        double d6 = Math.cos(d5);
        double d7 = Math.sin(d5);
        Glow.flat(render3D, n, d, d2, d3, d4, d6, 0.0, d7, -d7, 0.0, d6, n2, false);
    }

    public static void mesh(Render3D render3D, float[] fArray, int[] nArray, int n, int[] nArray2, boolean bl) {
        Glow.twice(() -> Glow.mesh0(render3D, fArray, nArray, n, nArray2, bl));
    }

    private static void mesh0(Render3D render3D, float[] fArray, int[] nArray, int n, int[] nArray2, boolean bl) {
        if (n <= 0) {
            return;
        }
        class_4588 class_45882 = Glow.buf(render3D, 2, bl);
        float f = (float)render3D.camX();
        float f2 = (float)render3D.camY();
        float f3 = (float)render3D.camZ();
        for (int i = 0; i < n; ++i) {
            int n2 = i * 4;
            int n3 = nArray[n2];
            int n4 = nArray2[n3];
            int n5 = nArray[n2 + 1];
            int n6 = nArray2[n5];
            int n7 = nArray[n2 + 2];
            int n8 = nArray2[n7];
            int n9 = nArray[n2 + 3];
            int n10 = nArray2[n9];
            if ((n4 | n6 | n8 | n10) >>> 24 == 0) continue;
            class_45882.method_22912(fArray[n3 * 3] - f, fArray[n3 * 3 + 1] - f2, fArray[n3 * 3 + 2] - f3).method_22913(0.5f, 0.5f).method_39415(Glow.fade(render3D, n4));
            class_45882.method_22912(fArray[n5 * 3] - f, fArray[n5 * 3 + 1] - f2, fArray[n5 * 3 + 2] - f3).method_22913(0.5f, 0.5f).method_39415(Glow.fade(render3D, n6));
            class_45882.method_22912(fArray[n7 * 3] - f, fArray[n7 * 3 + 1] - f2, fArray[n7 * 3 + 2] - f3).method_22913(0.5f, 0.5f).method_39415(Glow.fade(render3D, n8));
            class_45882.method_22912(fArray[n9 * 3] - f, fArray[n9 * 3 + 1] - f2, fArray[n9 * 3 + 2] - f3).method_22913(0.5f, 0.5f).method_39415(Glow.fade(render3D, n10));
        }
    }

    public static void segments(Render3D render3D, float[] fArray, float[] fArray2, int n, int n2, float f, float f2, boolean bl) {
        Glow.twice(() -> Glow.segments0(render3D, fArray, fArray2, n, n2, f, f2, bl, null, 1.0f));
    }

    public static void segments(Render3D render3D, float[] fArray, float[] fArray2, int n, int n2, float[] fArray3, float f, float f2, boolean bl) {
        Glow.twice(() -> Glow.segments0(render3D, fArray, fArray2, n, n2, 0.0f, f2, bl, fArray3, f));
    }

    private static void segments0(Render3D render3D, float[] fArray, float[] fArray2, int n, int n2, float f, float f2, boolean bl, float[] fArray3, float f3) {
        if (n <= 0) {
            return;
        }
        class_4588 class_45882 = Glow.buf(render3D, 2, bl);
        double d = render3D.camX();
        double d2 = render3D.camY();
        double d3 = render3D.camZ();
        for (int i = 0; i < n; ++i) {
            float f4;
            float f5;
            float f6;
            float f7;
            float f8;
            float f9;
            float f10;
            float f11;
            float f12;
            float f13;
            float f14;
            float f15;
            int n3;
            float f16;
            float f17;
            float f18;
            float f19;
            float f20 = fArray2[i];
            if (f20 <= 0.004f || (f19 = (float)Math.sqrt((f18 = (f17 = (f16 = (float)((double)fArray[(n3 = i * 6) + 4] - d2)) - (f15 = (float)((double)fArray[n3 + 1] - d2))) * (f14 = ((f13 = (float)((double)fArray[n3 + 2] - d3)) + (f12 = (float)((double)fArray[n3 + 5] - d3))) * 0.5f) - (f11 = f12 - f13) * (f10 = (f15 + f16) * 0.5f)) * f18 + (f9 = f11 * (f8 = ((f7 = (float)((double)fArray[n3] - d)) + (f6 = (float)((double)fArray[n3 + 3] - d))) * 0.5f) - (f5 = f6 - f7) * f14) * f9 + (f4 = f5 * f10 - f17 * f8) * f4)) < 1.0E-6f) continue;
            float f21 = (float)Math.sqrt(f8 * f8 + f10 * f10 + f14 * f14);
            float f22 = ((fArray3 != null ? fArray3[i] * f3 : f) + f2 * f21) / 2.0f / f19;
            int n4 = Glow.fade(render3D, Math.round(Math.max(0.0f, Math.min(1.0f, f20)) * 255.0f) << 24 | n2 & 0xFFFFFF);
            class_45882.method_22912(f7 - (f18 *= f22), f15 - (f9 *= f22), f13 - (f4 *= f22)).method_22913(0.5f, 0.0f).method_39415(n4);
            class_45882.method_22912(f7 + f18, f15 + f9, f13 + f4).method_22913(0.5f, 1.0f).method_39415(n4);
            class_45882.method_22912(f6 + f18, f16 + f9, f12 + f4).method_22913(0.5f, 1.0f).method_39415(n4);
            class_45882.method_22912(f6 - f18, f16 - f9, f12 - f4).method_22913(0.5f, 0.0f).method_39415(n4);
        }
    }

    public static void ribbon(Render3D render3D, double[] dArray, int n, float[] fArray, int[] nArray, boolean bl) {
        Glow.twice(() -> Glow.ribbon0(render3D, dArray, n, fArray, nArray, bl));
    }

    private static void ribbon0(Render3D render3D, double[] dArray, int n, float[] fArray, int[] nArray, boolean bl) {
        int n2;
        int n3;
        int n4;
        if (n < 2) {
            return;
        }
        class_4588 class_45882 = Glow.buf(render3D, 2, bl);
        double d = render3D.camX();
        double d2 = render3D.camY();
        double d3 = render3D.camZ();
        float[] fArray2 = new float[n * 3];
        for (n4 = 0; n4 < n; ++n4) {
            double d4;
            double d5;
            double d6;
            double d7;
            double d8;
            double d9;
            double d10;
            n3 = Math.max(0, n4 - 1);
            n2 = Math.min(n - 1, n4 + 1);
            double d11 = dArray[n2 * 3 + 1] - dArray[n3 * 3 + 1];
            double d12 = d11 * (d10 = dArray[n4 * 3 + 2] - d3) - (d9 = dArray[n2 * 3 + 2] - dArray[n3 * 3 + 2]) * (d8 = dArray[n4 * 3 + 1] - d2);
            double d13 = Math.sqrt(d12 * d12 + (d7 = d9 * (d6 = dArray[n4 * 3] - d) - (d5 = dArray[n2 * 3] - dArray[n3 * 3]) * d10) * d7 + (d4 = d5 * d8 - d11 * d6) * d4);
            if (d13 < 1.0E-9) {
                d12 = 0.0;
                d7 = 1.0;
                d4 = 0.0;
                d13 = 1.0;
            }
            double d14 = (double)fArray[n4] / 2.0 / d13;
            fArray2[n4 * 3] = (float)(d12 * d14);
            fArray2[n4 * 3 + 1] = (float)(d7 * d14);
            fArray2[n4 * 3 + 2] = (float)(d4 * d14);
        }
        for (n4 = 0; n4 < n - 1; ++n4) {
            n3 = Glow.fade(render3D, nArray[n4]);
            n2 = Glow.fade(render3D, nArray[n4 + 1]);
            if (n3 >>> 24 == 0 && n2 >>> 24 == 0) continue;
            float f = (float)(dArray[n4 * 3] - d);
            float f2 = (float)(dArray[n4 * 3 + 1] - d2);
            float f3 = (float)(dArray[n4 * 3 + 2] - d3);
            float f4 = (float)(dArray[n4 * 3 + 3] - d);
            float f5 = (float)(dArray[n4 * 3 + 4] - d2);
            float f6 = (float)(dArray[n4 * 3 + 5] - d3);
            int n5 = n4 + 1;
            class_45882.method_22912(f - fArray2[n4 * 3], f2 - fArray2[n4 * 3 + 1], f3 - fArray2[n4 * 3 + 2]).method_22913(0.5f, 0.0f).method_39415(n3);
            class_45882.method_22912(f + fArray2[n4 * 3], f2 + fArray2[n4 * 3 + 1], f3 + fArray2[n4 * 3 + 2]).method_22913(0.5f, 1.0f).method_39415(n3);
            class_45882.method_22912(f4 + fArray2[n5 * 3], f5 + fArray2[n5 * 3 + 1], f6 + fArray2[n5 * 3 + 2]).method_22913(0.5f, 1.0f).method_39415(n2);
            class_45882.method_22912(f4 - fArray2[n5 * 3], f5 - fArray2[n5 * 3 + 1], f6 - fArray2[n5 * 3 + 2]).method_22913(0.5f, 0.0f).method_39415(n2);
        }
    }

    public static void band(Render3D render3D, double[] dArray, int n, double d, double d2, double d3, float[] fArray, int[] nArray, boolean bl) {
        Glow.twice(() -> Glow.band0(render3D, dArray, n, d, d2, d3, fArray, nArray, bl));
    }

    private static void band0(Render3D render3D, double[] dArray, int n, double d, double d2, double d3, float[] fArray, int[] nArray, boolean bl) {
        if (n < 2) {
            return;
        }
        class_4588 class_45882 = Glow.buf(render3D, 2, bl);
        double d4 = render3D.camX();
        double d5 = render3D.camY();
        double d6 = render3D.camZ();
        for (int i = 0; i < n - 1; ++i) {
            int n2 = Glow.fade(render3D, nArray[i]);
            int n3 = Glow.fade(render3D, nArray[i + 1]);
            if (n2 >>> 24 == 0 && n3 >>> 24 == 0) continue;
            float f = fArray[i] / 2.0f;
            float f2 = fArray[i + 1] / 2.0f;
            float f3 = (float)(dArray[i * 3] - d4);
            float f4 = (float)(dArray[i * 3 + 1] - d5);
            float f5 = (float)(dArray[i * 3 + 2] - d6);
            float f6 = (float)(dArray[i * 3 + 3] - d4);
            float f7 = (float)(dArray[i * 3 + 4] - d5);
            float f8 = (float)(dArray[i * 3 + 5] - d6);
            class_45882.method_22912((float)((double)f3 - d * (double)f), (float)((double)f4 - d2 * (double)f), (float)((double)f5 - d3 * (double)f)).method_22913(0.5f, 0.0f).method_39415(n2);
            class_45882.method_22912((float)((double)f3 + d * (double)f), (float)((double)f4 + d2 * (double)f), (float)((double)f5 + d3 * (double)f)).method_22913(0.5f, 1.0f).method_39415(n2);
            class_45882.method_22912((float)((double)f6 + d * (double)f2), (float)((double)f7 + d2 * (double)f2), (float)((double)f8 + d3 * (double)f2)).method_22913(0.5f, 1.0f).method_39415(n3);
            class_45882.method_22912((float)((double)f6 - d * (double)f2), (float)((double)f7 - d2 * (double)f2), (float)((double)f8 - d3 * (double)f2)).method_22913(0.5f, 0.0f).method_39415(n3);
        }
    }

    public static void cube(Render3D render3D, double d, double d2, double d3, double d4, double d5, int n, boolean bl) {
        double[][] dArray = new double[8][3];
        double d6 = Math.cos(d5);
        double d7 = Math.sin(d5);
        double d8 = Math.cos(d5 * 0.7 + 0.6);
        double d9 = Math.sin(d5 * 0.7 + 0.6);
        for (int i = 0; i < 8; ++i) {
            double d10 = (i & 1) == 0 ? -d4 : d4;
            double d11 = (i & 2) == 0 ? -d4 : d4;
            double d12 = (i & 4) == 0 ? -d4 : d4;
            double d13 = d10 * d6 - d12 * d7;
            double d14 = d10 * d7 + d12 * d6;
            double d15 = d11 * d8 - d14 * d9;
            double d16 = d11 * d9 + d14 * d8;
            dArray[i][0] = d + d13;
            dArray[i][1] = d2 + d15;
            dArray[i][2] = d3 + d16;
        }
        int[][] nArrayArray = new int[][]{{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        float[] fArray = new float[]{0.035f, 0.035f};
        int[] nArray = new int[]{n, n};
        double[] dArray2 = new double[6];
        for (int[] nArray2 : nArrayArray) {
            System.arraycopy(dArray[nArray2[0]], 0, dArray2, 0, 3);
            System.arraycopy(dArray[nArray2[1]], 0, dArray2, 3, 3);
            Glow.ribbon(render3D, dArray2, 2, fArray, nArray, bl);
        }
        Glow.sprite(render3D, 0, d, d2, d3, d4 * 5.0, 0.0, Glow.argb(n, (float)(n >>> 24) / 255.0f * 0.35f), bl);
    }

    static {
        lightScale = 1.0f;
        pass = 1.0f;
    }

    @FunctionalInterface
    private static interface Draw {
        public void run();
    }
}

