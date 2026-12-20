/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4184
 */
package dev.sober.render;

import dev.sober.gui.Smooth;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4184;

public final class TracerHud {
    private static final List<double[]> TARGETS = new ArrayList<double[]>();

    private TracerHud() {
    }

    public static synchronized void add(double d, double d2, double d3, int n, float f) {
        if (TARGETS.size() < 512) {
            TARGETS.add(new double[]{d, d2, d3, n, f});
        }
    }

    public static synchronized void render(class_332 class_3322) {
        class_310 class_3102 = class_310.method_1551();
        if (TARGETS.isEmpty() || class_3102.field_1724 == null) {
            TARGETS.clear();
            return;
        }
        class_4184 class_41842 = class_3102.field_1773.method_19418();
        class_243 class_2432 = class_41842.method_71156();
        class_243 class_2433 = class_243.method_1030((float)class_41842.method_19329(), (float)class_41842.method_19330());
        float f = class_3322.method_51421();
        float f2 = class_3322.method_51443();
        float f3 = f / 2.0f;
        float f4 = f2 / 2.0f;
        for (double[] dArray : TARGETS) {
            float f5;
            float f6;
            float f7;
            boolean bl;
            class_243 class_2434 = new class_243(dArray[0], dArray[1], dArray[2]);
            class_243 class_2435 = class_2434.method_1020(class_2432);
            double d = class_2435.method_1033();
            boolean bl2 = bl = class_2435.method_1026(class_2433) <= 0.05;
            if (!bl) {
                var18_18 = class_3102.field_1773.method_70778(class_2434);
                f7 = (float)(var18_18.field_1352 + 1.0) * 0.5f * f;
                f6 = (float)(1.0 - var18_18.field_1351) * 0.5f * f2;
            } else {
                var18_18 = class_3102.field_1773.method_70778(class_2432.method_1020(class_2435));
                f7 = f - (float)(var18_18.field_1352 + 1.0) * 0.5f * f;
                f6 = f2 - (float)(1.0 - var18_18.field_1351) * 0.5f * f2;
            }
            int n = (int)dArray[3];
            int n2 = n >>> 24;
            int n3 = n & 0xFFFFFF;
            float f8 = f7 - f3;
            float f9 = f6 - f4;
            float f10 = (float)Math.sqrt(f8 * f8 + f9 * f9);
            if (f10 < 2.0f) continue;
            if (bl || f7 < 6.0f || f6 < 6.0f || f7 > f - 6.0f || f6 > f2 - 6.0f) {
                f5 = Math.min(Math.abs((f8 > 0.0f ? f - 10.0f - f3 : f3 - 10.0f) / f8), Math.abs((f9 > 0.0f ? f2 - 10.0f - f4 : f4 - 10.0f) / f9));
                f7 = f3 + f8 * f5;
                f6 = f4 + f9 * f5;
                f8 = f7 - f3;
                f9 = f6 - f4;
                f10 = (float)Math.sqrt(f8 * f8 + f9 * f9);
            }
            f5 = 1.0f / (float)class_3102.method_22683().method_4495() * Math.max(1.0f, (float)dArray[4]);
            int n4 = 10;
            float[] fArray = new float[n4];
            float[] fArray2 = new float[n4];
            float[] fArray3 = new float[n4];
            int[] nArray = new int[n4];
            for (int i = 0; i < n4; ++i) {
                float f11 = (float)i / (float)(n4 - 1);
                float f12 = 2.0f / f10 + (1.0f - 2.0f / f10) * f11;
                fArray[i] = f3 + f8 * f12;
                fArray2[i] = f4 + f9 * f12;
                fArray3[i] = f5;
                nArray[i] = n2 << 24 | n3;
            }
            Smooth.polyline(class_3322, fArray, fArray2, fArray3, nArray, n4);
        }
        TARGETS.clear();
    }
}

