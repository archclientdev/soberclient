/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.Silver;
import dev.sober.gui.Smooth;
import net.minecraft.class_332;

final class Storm {
    Storm() {
    }

    static void draw(class_332 class_3322, int n, int n2, int n3, int n4, float f, double d) {
        double d2;
        float f2;
        float f3;
        float f4 = Math.min((float)n3 / 672.0f, (float)n4 / 314.0f);
        double d3 = d % 3.7;
        if (d3 < 1.45) {
            float f5 = (float)(d3 / 1.45);
            float f6 = f * (float)Math.sin((double)f5 * Math.PI);
            f3 = (float)n + (float)n3 * (0.86f - 0.42f * f5);
            float f7 = (float)n2 + (float)n4 * (0.105f + 0.18f * f5);
            for (int i = 0; i < 14; ++i) {
                f2 = (float)i / 14.0f;
                Smooth.polygon(class_3322, new float[]{f3 + (float)(i * 4) * f4, f7 - (float)i * 1.6f * f4, f3 + (float)((i + 1) * 4) * f4, f7 - (float)(i + 1) * 1.6f * f4, f3 + (float)((i + 1) * 4) * f4, f7 - (float)(i + 1) * 1.6f * f4 + f4 * (1.0f - f2), f3 + (float)(i * 4) * f4, f7 - (float)i * 1.6f * f4 + f4 * (1.0f - f2)}, Silver.white(180.0f * f6 * (1.0f - f2) * (1.0f - f2)));
            }
            Smooth.softDot(class_3322, f3, f7, 5.0f * f4, Silver.white(100.0f * f6));
            Smooth.softDot(class_3322, f3, f7, 1.7f * f4, Silver.white(245.0f * f6));
        }
        if ((d2 = (d + 4.8) % 7.6) > 0.85) {
            return;
        }
        f3 = f * (float)(Math.min(1.0, d2 * 22.0) * Math.pow(1.0 - d2 / 0.85, 2.0));
        int n5 = (int)((d + 4.8) / 7.6);
        float f8 = (float)n + (float)n3 * (n5 % 2 == 0 ? 0.822f : 0.54f);
        f2 = (float)n2 + (float)n4 * 0.055f;
        Smooth.softDot(class_3322, f8, f2, 15.0f * f4, Silver.white(38.0f * f3));
        Storm.bolt(class_3322, f8, f2, f4, f3, n5, 16, -1.2f);
    }

    static void bolt(class_332 class_3322, float f, float f2, float f3, float f4, int n, int n2, float f5) {
        for (int i = 0; i < n2; ++i) {
            float f6 = f + f3 * (f5 + 3.6f * (float)Math.sin((double)i * 14.65 + (double)n * 5.1));
            float f7 = f2 + f3 * 3.2f;
            float f8 = 1.0f - (float)i / (float)n2;
            for (int j = 1; j <= 2; ++j) {
                float f9 = f3 * (0.22f + 0.38f * f8) * (float)j * (float)j;
                Smooth.polygon(class_3322, new float[]{f - f9, f2, f + f9, f2, f6 + f9, f7, f6 - f9, f7}, Silver.white(f4 * f8 * (float)(j == 1 ? 160 : 24)));
            }
            if (n2 == 16 && (i == 3 || i == 8)) {
                Storm.bolt(class_3322, f6, f7, f3, f4 * 0.65f, n + i, 6, 3.0f);
            }
            f = f6;
            f2 = f7;
        }
    }
}

