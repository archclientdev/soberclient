/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.SharpTexture;
import dev.sober.gui.Smooth;
import dev.sober.gui.Storm;
import net.minecraft.class_310;
import net.minecraft.class_332;

public class Silver {
    static final SharpTexture bg = new SharpTexture("textures/brand/eclipse.png");
    static final long start = System.nanoTime();
    static final SharpTexture mistA = new SharpTexture("textures/brand/veil0.png");
    static final SharpTexture mistB = new SharpTexture("textures/brand/veil1.png");
    static final SharpTexture stream = new SharpTexture("textures/brand/veil2.png");
    static final SharpTexture lake = new SharpTexture("textures/brand/valley.png");
    static final SharpTexture saturn = new SharpTexture("textures/brand/saturn.png");

    static double coord(double d, Object object, float f) {
        return object == null ? d / (double)f : d;
    }

    static int minutes() {
        return (int)((System.nanoTime() - start) / 60000000000L);
    }

    static String elapsed() {
        int n = Silver.minutes();
        return n > 59 ? n / 60 + "h " + n % 60 + "m" : n + "m";
    }

    static int fps() {
        return class_310.method_1551().method_47599();
    }

    static int align(int n, float f) {
        return Math.min(n, Math.round(0.136f * (float)n + 132.0f * f));
    }

    static float scale(int n, int n2) {
        return Math.min((float)n / 770.0f, (float)n2 / 358.0f);
    }

    static void launch(class_332 class_3322, int n, int n2) {
        float f = 1.7768332f;
        float f2 = Math.max((float)n, (float)n2 * f);
        float f3 = f2 / f;
        bg.draw(class_3322, ((float)n - f2) * 0.55f, ((float)n2 - f3) * 0.25f, f2, f3, -1);
        Silver.motion(class_3322, ((float)n - f2) * 0.55f, ((float)n2 - f3) * 0.25f, f2 / 1672.0f, (double)(System.nanoTime() - start) * 1.0E-9);
    }

    static int white(float f) {
        return Math.min(255, Math.max(0, (int)f)) << 24 | 0xFFFFFF;
    }

    static double cycle(double d) {
        return d - Math.floor(d);
    }

    static void motion(class_332 class_3322, float f, float f2, float f3, double d) {
        float f4;
        int n;
        for (n = 0; n < 5; ++n) {
            float f5 = (float)Silver.cycle(d * (0.009 + (double)n * 0.0017) + (double)n * 0.217);
            f4 = 360.0f + f5 * 1460.0f;
            float f6 = (float)(735 + 73 * (n % 3)) + 18.0f * (float)Math.sin(d * 0.25 + (double)n);
            (n % 2 == 0 ? mistA : mistB).draw(class_3322, f + (f4 - 310.0f) * f3, f2 + (f6 - 85.0f) * f3, 620.0f * f3, 182.0f * f3, Silver.white((float)(118.0 * Math.sin(Math.PI * (double)f5))));
        }
        mistB.draw(class_3322, f + (609.0f + 55.0f * (float)Math.sin(d * 0.13)) * f3, f2 + 522.0f * f3, 356.0f * f3, 121.0f * f3, 0x62FFFFFF);
        for (n = 0; n < 4; ++n) {
            double d2 = d * 0.235 + (double)n * Math.PI / 2.0;
            for (int i = 0; i < 12; ++i) {
                double d3 = d2 - (double)i * 0.009;
                double d4 = Math.cos(d3);
                double d5 = Math.sin(d3);
                float f7 = (float)(1196.0 + 429.0 * d4 + 19.0 * d5);
                float f8 = (float)(210.0 - 163.0 * d4 + 50.0 * d5);
                if (d5 < 0.0 && f7 > 951.0f && f7 < 1407.0f || f7 > 1200.0f && f7 < 1510.0f && f8 > 135.0f) continue;
                float f9 = f + f7 * f3;
                float f10 = f2 + f8 * f3;
                Smooth.softDot(class_3322, f9, f10, f3 * (float)(i == 0 ? 6 : 2), Silver.white(220 - i * 17));
                if (i != 0) continue;
                Smooth.softDot(class_3322, f9, f10, 16.0f * f3, 0x69FFFFFF);
            }
        }
        for (n = 0; n < 48; ++n) {
            double d6 = Silver.cycle((double)n * 0.61803399 + d * (0.59 + 0.039 * (double)(n % 7)));
            float f11 = (float)(0.32 * d6 + 0.68 * d6 * d6);
            float f12 = 565.0f + 313.0f * f11;
            float f13 = (float)(1252 + n * 23 % 57) - 12.0f * (float)(1.0 - Math.exp(-f11 * 15.0f)) + 2.0f * (float)Math.sin(d * 3.0 + (double)n);
            float f14 = (15.0f + 54.0f * f11) * (1.0f + (float)(n % 4) * 0.16f);
            stream.draw(class_3322, f + (f13 - 3.0f) * f3, f2 + (f12 - f14 * 0.5f) * f3, (float)(5 + n % 5) * f3, f14 * f3, Silver.white((float)(166.0 * Math.sin(Math.PI * d6))));
        }
        for (n = 0; n < 17; ++n) {
            float f15 = (float)Silver.cycle(d * 0.54 + (double)n * 0.371);
            Smooth.softDot(class_3322, f + (1267.0f + (float)((n % 2 == 0 ? 1 : -1) * (15 + n * 3)) * f15) * f3, f2 + (865.0f - 49.0f * f15 + 19.0f * f15 * f15) * f3, (6.0f + 20.0f * f15) * f3, Silver.white(97.0f * (1.0f - f15)));
        }
        for (n = 0; n < 64; ++n) {
            float f16 = (float)Silver.cycle(d * (0.012 + 0.002 * (double)(n % 6)) + (double)n * 0.75487766);
            f4 = f + f3 * (float)(1672.0 * Silver.cycle((double)n * 0.618034) + 19.0 * Math.sin(d * 0.29 + (double)n) + (double)(f16 * 23.0f));
            float f17 = f2 + 941.0f * f3 * (1.0f - f16);
            float f18 = (float)((85.0 + 56.0 * Math.sin(d * 0.71 + (double)n)) * Math.sin((double)f16 * Math.PI));
            Smooth.softDot(class_3322, f4, f17, f3 * (float)(2 + n % 4), Silver.white(f18));
        }
    }

    static void card(class_332 class_3322, float f, float f2, float f3, float f4, float f5, float f6) {
        int n = Math.round(f) + 3;
        int n2 = Math.round(f2) - 1;
        int n3 = Math.round(f3) - 6;
        float f7 = Math.max(f4, f5 * 0.55f);
        double d = (double)System.nanoTime() * 1.0E-9;
        Smooth.rect(class_3322, n, n2, n3, 26, 10, (int)(f6 * 82.0f) << 24 | 0x60608);
        Smooth.rect(class_3322, n + 1, n2 + 1, n3 - 2, 24, 9, Silver.white(f6 * (6.0f + f5 * 11.0f + f4 * 18.0f)));
        Smooth.outline(class_3322, n, n2, n3, 26, 10, Silver.white(f6 * (28.0f + 48.0f * f5 + f4 * 99.0f)));
        Smooth.softDot(class_3322, n + 14, n2 + 13, 12.0f, Silver.white(f6 * (19.0f + f5 * 35.0f + f4 * 42.0f)));
        if (f7 > 0.02f) {
            float f8 = (float)(n + 14) + (float)(n3 - 28) * (0.5f + 0.48f * (float)Math.sin(0.91 * d + (double)f * 0.01 + (double)f2 * 0.025));
            Smooth.softDot(class_3322, f8, n2 + 1, 8.0f, Silver.white(f6 * f7 * 78.0f));
            Smooth.rect(class_3322, (int)f8 - 7, n2, 14, 1, 0, Silver.white(f6 * f7 * 167.0f));
            Smooth.softDot(class_3322, n + n3 - 19, n2 + 13, 13.0f, 0x56FFFFFF);
        }
    }

    static void landscape(class_332 class_3322, int n, int n2, float f) {
        float f2 = Math.max((float)n / 1672.0f, (float)n2 / 941.0f);
        lake.draw(class_3322, ((float)n - 1672.0f * f2) / 2.0f, ((float)n2 - 941.0f * f2) * 0.28f, 1672.0f * f2, 941.0f * f2, Silver.white(f * 255.0f));
        Smooth.rect(class_3322, 0, 0, n, n2, 0, (int)(f * 91.0f) << 24 | 0x40810);
        double d = (double)System.nanoTime() * 1.0E-9;
        for (int i = 0; i < 36; ++i) {
            float f3 = (float)Silver.cycle((double)i * 0.618 + d * (0.016 + (double)(i % 4) * 0.004));
            float f4 = (float)(0.025 + 0.16 * Silver.cycle((double)i * 0.4142) + 0.012 * Math.sin(d * 0.3 + (double)i));
            Smooth.softDot(class_3322, (float)n * (i % 2 == 0 ? f4 : 1.0f - f4), (float)n2 * (1.0f - f3), Math.max(1.0f, f2 * (float)(3 + i % 4)), Silver.white((float)((double)(f * 159.0f) * Math.sin(Math.PI * (double)f3))));
        }
    }

    static void glass(class_332 class_3322, int n, int n2, int n3, int n4, float f) {
        if (n3 >= 100 && n4 >= 80 && f > 0.0f) {
            Silver.sky(class_3322, n, n2, n3, n4, f, (double)(System.nanoTime() - start) * 1.0E-9);
        }
    }

    static void sky(class_332 class_3322, int n, int n2, int n3, int n4, float f, double d) {
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        float f7 = Math.min((float)n3 / 672.0f, (float)n4 / 314.0f);
        for (int i = 0; i < 68; ++i) {
            f6 = (float)n + (float)n3 * (0.045f + 0.91f * (float)Silver.cycle((double)i * 0.618034));
            f5 = (float)n2 + (float)n4 * (0.05f + 0.9f * (float)Silver.cycle((double)i * 0.754878 + 0.15));
            float f8 = f * (float)(0.67 + 0.33 * Math.sin(d * (1.0 + (double)(i % 4) * 0.27) + (double)i * 7.8));
            if ((double)f6 > (double)n + (double)n3 * 0.29 && (double)f5 > (double)n2 + (double)n4 * 0.28 && (double)f5 < (double)n2 + (double)n4 * 0.92) {
                f8 *= 0.24f;
            }
            Smooth.softDot(class_3322, f6, f5, f7 * (i % 6 == 0 ? 3.0f : 1.4f), Silver.white(f8 * 214.0f));
            if (i % 9 != 0) continue;
            Smooth.softDot(class_3322, f6, f5, 6.0f * f7, Silver.white(f8 * 70.0f));
        }
        float f9 = 45.0f * f7;
        f6 = (float)n + (float)n3 * 0.175f;
        f5 = (float)n2 + (float)n4 * 0.126f + 3.0f * f7 * (float)Math.sin(d * 0.44);
        saturn.draw(class_3322, f6 - f9, f5 - f9 * 7.0f / 12.0f, f9 * 2.0f, f9 * 7.0f / 6.0f, Silver.white(218.0f * f));
        double d2 = d * 0.49;
        Smooth.softDot(class_3322, f6 + 36.0f * f7 * (float)Math.cos(d2), f5 + f7 * (float)(7.0 * Math.sin(d2) - 10.0 * Math.cos(d2)), 3.0f * f7, Silver.white(224.0f * f));
        for (int i = 0; i < 5; ++i) {
            f4 = (float)Silver.cycle(d * (0.019 + 0.004 * (double)i) + (double)i * 0.371 + 0.18);
            f3 = (float)n + (float)n3 * (0.032f + 0.55f * (i % 2 == 0 ? f4 : 1.0f - f4));
            f2 = (float)n2 + (float)n4 * ((i % 2 == 0 ? 0.71f : 0.018f) + 0.026f * (float)Math.sin(d * 0.34 + (double)i));
            (i % 2 == 0 ? mistA : mistB).draw(class_3322, f3, Math.max((float)n2 + 2.0f * f7, f2), (float)n3 * 0.385f, (float)n4 * 0.235f, Silver.white((float)((double)(f * (float)(i % 2 == 0 ? 166 : 113)) * Math.sin((double)f4 * Math.PI))));
        }
        float f10 = (float)(Silver.cycle((d + 0.28) / 4.6) * 3.6);
        if (f10 < 1.0f) {
            f4 = (float)n + (float)n3 * (0.835f - 0.36f * f10);
            f3 = (float)n2 + (float)n4 * (0.087f + 0.155f * f10);
            f2 = f * (float)Math.sin((double)f10 * Math.PI);
            Smooth.polygon(class_3322, new float[]{f4, f3 - f7 * 0.65f, f4 + 68.0f * f7, f3 - 14.0f * f7, f4, f3 + f7 * 0.65f}, Silver.white(164.0f * f2));
            Smooth.softDot(class_3322, f4, f3, 6.0f * f7, Silver.white(108.0f * f2));
            Smooth.softDot(class_3322, f4, f3, 2.0f * f7, Silver.white(255.0f * f2));
        }
        Storm.draw(class_3322, n, n2, n3, n4, f, d);
    }
}

