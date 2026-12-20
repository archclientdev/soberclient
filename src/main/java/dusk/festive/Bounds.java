/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_10192
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_238
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 *  net.minecraft.class_9334
 */
package dusk.festive;

import net.minecraft.class_10055;
import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_9334;

public final class Bounds {
    public static final int SIZE = 7;
    private static final float HAT = 0.5f;
    private static final float HELMET = 1.0f;
    static int sources;

    private Bounds() {
    }

    public static void bounds(class_591 class_5912, class_10055 class_100552, float[] fArray) {
        Object var5_5;
        Bounds.set(fArray, -4.0f, -8.0f, -4.0f, 4.0f, 0.0f, 4.0f);
        fArray[6] = 4.0f;
        int n = 0;
        class_630 cfr_ignored_0 = class_5912.field_3398;
        Object var4_4 = null;
        if (var4_4 != null) {
            var5_5 = null;
            if (var5_5 != null) {
                Bounds.set(fArray, (float)var5_5[0], (float)var5_5[1], (float)var5_5[2], (float)var5_5[3], (float)var5_5[4], (float)var5_5[5]);
                fArray[6] = var5_5[7];
                n |= 1;
            }
        }
        if (class_5912.field_3394.field_3665) {
            class_630 cfr_ignored_1 = class_5912.field_3394;
            var5_5 = null;
            if (var5_5 != null) {
                Object var6_6 = null;
                if (var6_6 != null) {
                    Bounds.union(fArray, (float)var6_6[0], (float)var6_6[1], (float)var6_6[2], (float)var6_6[3], (float)var6_6[4], (float)var6_6[5]);
                    fArray[6] = Math.max(fArray[6], (float)var6_6[7]);
                    n |= 2;
                }
            } else if (var4_4 == null) {
                Bounds.union(fArray, -4.5f, -8.5f, -4.5f, 4.5f, 0.5f, 4.5f);
                fArray[6] = 4.5f;
                n |= 4;
            }
        }
        if (Bounds.helmet(class_100552.field_55309)) {
            Bounds.union(fArray, -5.0f, -9.0f, -5.0f, 5.0f, 1.0f, 5.0f);
            n |= 8;
        }
        if (class_100552.field_55315 != null) {
            Bounds.union(fArray, -4.85f, -9.85f, -4.85f, 4.85f, 0.0f, 4.85f);
            n |= 0x10;
        }
        if (!class_100552.field_53467.method_65606()) {
            Bounds.item(class_100552.field_53467.method_72173(), fArray);
            n |= 0x20;
        }
        if (class_100552.field_62758) {
            Bounds.union(fArray, -9.0f, -14.0f, -1.0f, 9.0f, -5.0f, 1.0f);
            n |= 0x40;
        }
        sources = n;
    }

    private static boolean helmet(class_1799 class_17992) {
        if (class_17992.method_7960()) {
            return false;
        }
        class_10192 class_101922 = (class_10192)class_17992.method_58694(class_9334.field_54196);
        return class_101922 != null && class_101922.comp_3174() == class_1304.field_6169 && class_101922.comp_3176().isPresent();
    }

    private static void item(class_238 class_2383, float[] fArray) {
        if (class_2383 == null || class_2383.method_17939() <= 0.0 && class_2383.method_17940() <= 0.0) {
            Bounds.union(fArray, -5.0f, -9.0f, -5.0f, 5.0f, 1.0f, 5.0f);
            return;
        }
        float f = 10.0f;
        float f2 = (float)(-class_2383.field_1320) * f;
        float f3 = (float)(-class_2383.field_1323) * f;
        float f4 = -4.0f - (float)class_2383.field_1325 * f;
        float f5 = -4.0f - (float)class_2383.field_1322 * f;
        float f6 = (float)class_2383.field_1321 * f;
        float f7 = (float)class_2383.field_1324 * f;
        Bounds.union(fArray, f2, f4, f6, f3, f5, f7);
    }

    private static void set(float[] fArray, float f, float f2, float f3, float f4, float f5, float f6) {
        fArray[0] = f;
        fArray[1] = f2;
        fArray[2] = f3;
        fArray[3] = f4;
        fArray[4] = f5;
        fArray[5] = f6;
    }

    private static void union(float[] fArray, float f, float f2, float f3, float f4, float f5, float f6) {
        fArray[0] = Math.min(fArray[0], f);
        fArray[1] = Math.min(fArray[1], f2);
        fArray[2] = Math.min(fArray[2], f3);
        fArray[3] = Math.max(fArray[3], f4);
        fArray[4] = Math.max(fArray[4], f5);
        fArray[5] = Math.max(fArray[5], f6);
    }
}

