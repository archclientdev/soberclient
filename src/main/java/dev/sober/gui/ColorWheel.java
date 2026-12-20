/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.Smooth;
import dev.sober.render.Color;
import net.minecraft.class_1011;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class ColorWheel {
    private static final class_2960 TEXTURE = class_2960.method_60655((String)"sober", (String)"dynamic/color_wheel");
    private static final int SIZE = 256;
    private static boolean created;

    private ColorWheel() {
    }

    private static void ensureCreated() {
        if (!created) {
            created = true;
            class_1011 class_10112 = new class_1011(256, 256, false);
            float f = 128.0f;
            float f2 = 126.0f;
            for (int i = 0; i < 256; ++i) {
                for (int j = 0; j < 256; ++j) {
                    float f3 = (float)i + 0.5f - f;
                    float f4 = (float)j + 0.5f - f;
                    float f5 = (float)Math.sqrt(f3 * f3 + f4 * f4);
                    if (f5 > f2 + 1.5f) {
                        class_10112.method_61941(i, j, 0);
                        continue;
                    }
                    float f6 = (float)((Math.atan2(f4, f3) / (Math.PI * 2) + 1.0) % 1.0);
                    float f7 = Math.min(1.0f, f5 / f2);
                    float f8 = Math.max(0.0f, Math.min(1.0f, (f2 + 1.5f - f5) / 2.0f));
                    Color color = Color.fromHsv(f6, f7, 1.0f, Math.round(255.0f * f8));
                    class_10112.method_61941(i, j, color.packed());
                }
            }
            Smooth.register(TEXTURE, class_10112);
        }
    }

    public static void draw(class_332 class_3322, int n, int n2, int n3, float f, float f2) {
        ColorWheel.ensureCreated();
        int n4 = Math.round(255.0f * Math.max(0.15f, f));
        int n5 = Math.round(255.0f * f2) << 24 | n4 << 16 | n4 << 8 | n4;
        class_3322.method_25293(class_10799.field_56883, TEXTURE, n, n2, 0.0f, 0.0f, n3, n3, 256, 256, 256, 256, n5);
    }

    public static float[] pick(double d, double d2, int n, int n2, int n3) {
        double d3 = (double)n3 / 2.0;
        double d4 = d - ((double)n + d3);
        double d5 = d2 - ((double)n2 + d3);
        double d6 = Math.min(d3, Math.sqrt(d4 * d4 + d5 * d5));
        float f = (float)((Math.atan2(d5, d4) / (Math.PI * 2) + 1.0) % 1.0);
        float f2 = (float)(d6 / d3);
        return new float[]{f, f2};
    }
}

