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
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1011;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class Icons {
    private static final int SAMPLES = 5;
    private static final float UNITS = 12.0f;
    private static final Map<Integer, class_2960> CACHE = new HashMap<Integer, class_2960>();

    private Icons() {
    }

    public static void draw(class_332 class_3322, Icon icon, int n, int n3, int n4, int n5) {
        if (n5 >>> 24 != 0 && n4 > 0) {
            int n6 = Math.max(8, Math.min(256, (int)Math.ceil((float)n4 * Smooth.pixelScale())));
            class_2960 class_29602 = CACHE.computeIfAbsent(icon.ordinal() * 1000 + n6, n2 -> Icons.build(icon, n6));
            class_3322.method_25293(class_10799.field_56883, class_29602, n, n3, 0.0f, 0.0f, n4, n4, n6, n6, n6, n6, n5);
        }
    }

    private static class_2960 build(Icon icon, int n) {
        class_1011 class_10112 = new class_1011(n, n, false);
        float f = 12.0f / (float)n;
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < n; ++j) {
                int n2 = 0;
                for (int k = 0; k < 5; ++k) {
                    for (int i2 = 0; i2 < 5; ++i2) {
                        float f2 = ((float)i + ((float)k + 0.5f) / 5.0f) * f;
                        float f3 = ((float)j + ((float)i2 + 0.5f) / 5.0f) * f;
                        if (!(Icons.distance(icon, f2, f3) <= 0.0f)) continue;
                        ++n2;
                    }
                }
                class_10112.method_61941(i, j, Math.round((float)n2 * 255.0f / 25.0f) << 24 | 0xFFFFFF);
            }
        }
        class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("dynamic/icon_" + icon.name().toLowerCase() + "_" + n));
        Smooth.register(class_29602, class_10112);
        return class_29602;
    }

    private static float length(float f, float f2) {
        return (float)Math.sqrt(f * f + f2 * f2);
    }

    private static float circle(float f, float f2, float f3, float f4, float f5) {
        return Icons.length(f - f3, f2 - f4) - f5;
    }

    private static float ring(float f, float f2, float f3, float f4, float f5, float f6) {
        return Math.abs(Icons.length(f - f3, f2 - f4) - f5) - f6 / 2.0f;
    }

    private static float segment(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        float f8 = f5 - f3;
        float f9 = f6 - f4;
        float f10 = f - f3;
        float f11 = f2 - f4;
        float f12 = Math.max(0.0f, Math.min(1.0f, (f10 * f8 + f11 * f9) / (f8 * f8 + f9 * f9)));
        return Icons.length(f10 - f8 * f12, f11 - f9 * f12) - f7 / 2.0f;
    }

    private static float box(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        float f8 = (f3 + f5) / 2.0f;
        float f9 = (f4 + f6) / 2.0f;
        float f10 = (f5 - f3) / 2.0f;
        float f11 = (f6 - f4) / 2.0f;
        float f12 = Math.abs(f - f8) - f10 + f7;
        float f13 = Math.abs(f2 - f9) - f11 + f7;
        return Icons.length(Math.max(f12, 0.0f), Math.max(f13, 0.0f)) + Math.min(Math.max(f12, f13), 0.0f) - f7;
    }

    private static float polyline(float f, float f2, float f3, float ... fArray) {
        float f4 = Float.MAX_VALUE;
        int n = 0;
        while (n + 3 < fArray.length) {
            f4 = Math.min(f4, Icons.segment(f, f2, fArray[n], fArray[n + 1], fArray[n + 2], fArray[n + 3], f3));
            n += 2;
        }
        return f4;
    }

    private static float shape(float f, float f2, float ... fArray) {
        int n = fArray.length / 2;
        boolean bl = false;
        float f3 = Float.MAX_VALUE;
        int n2 = 0;
        int n3 = n - 1;
        while (n2 < n) {
            float f4;
            float f5 = fArray[n2 * 2];
            float f6 = fArray[n2 * 2 + 1];
            float f7 = fArray[n3 * 2];
            if (f6 > f2 != (f4 = fArray[n3 * 2 + 1]) > f2 && f < (f7 - f5) * (f2 - f6) / (f4 - f6) + f5) {
                bl = !bl;
            }
            f3 = Math.min(f3, Icons.segment(f, f2, f7, f4, f5, f6, 0.0f));
            n3 = n2++;
        }
        return bl ? -f3 : f3;
    }

    private static float heart(float f, float f2) {
        return Math.min(Math.min(Icons.circle(f, f2, 4.1f, 4.7f, 2.7f), Icons.circle(f, f2, 7.9f, 4.7f, 2.7f)), Icons.shape(f, f2, 1.55f, 5.6f, 10.45f, 5.6f, 6.0f, 10.6f));
    }

    private static float distance(Icon icon, float f, float f2) {
        return switch (icon.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> Math.min(Icons.ring(f, f2, 5.1f, 5.1f, 3.5f, 1.5f), Icons.segment(f, f2, 7.8f, 7.8f, 10.7f, 10.7f, 1.8f));
            case 1 -> Icons.ring(f, f2, 6.0f, 6.0f, 3.7f, 2.6f);
            case 2 -> {
                float var3_3 = Math.max(Icons.circle(f, f2, 6.0f, 10.6f, 7.4f), Icons.circle(f, f2, 6.0f, 1.4f, 7.4f));
                yield Math.min(Math.abs(var3_3) - 0.65f, Icons.circle(f, f2, 6.0f, 6.0f, 1.75f));
            }
            case 3 -> {
                float var3_4 = Math.abs(f - 5.4f);
                float var4_12 = Math.abs(f2 - 6.4f);
                float var5_18 = (float)(Math.sqrt(var3_4) + Math.sqrt(var4_12) - Math.sqrt(5.2));
                float var6_23 = Math.abs(f - 10.0f);
                float var7_27 = Math.abs(f2 - 2.2f);
                float var8_32 = (float)(Math.sqrt(var6_23) + Math.sqrt(var7_27) - Math.sqrt(1.9));
                yield Math.min(var5_18, var8_32);
            }
            case 4 -> Math.min(Icons.polyline(f, f2, 1.25f, 6.0f, 1.0f, 10.6f, 3.6f, 10.6f, 8.4f, 6.0f, 11.0f, 1.4f, 8.4f, 1.4f, 3.6f, 6.0f, 1.0f), Math.min(Icons.segment(f, f2, 1.4f, 3.6f, 6.0f, 6.2f, 1.25f), Math.min(Icons.segment(f, f2, 10.6f, 3.6f, 6.0f, 6.2f, 1.25f), Icons.segment(f, f2, 6.0f, 6.2f, 6.0f, 11.0f, 1.25f))));
            case 5 -> Math.min(Math.abs(Icons.box(f, f2, 1.2f, 2.4f, 10.8f, 10.4f, 1.8f)) - 0.65f, Math.min(Icons.segment(f, f2, 1.4f, 5.6f, 10.6f, 5.6f, 1.2f), Icons.box(f, f2, 4.9f, 4.4f, 7.1f, 7.6f, 0.7f)));
            case 6 -> {
                float var13_40;
                float var3_5 = Icons.segment(f, f2, 1.6f, 10.6f, 8.2f, 4.0f, 1.6f);
                float var4_13 = 2.5f;
                float var5_19 = 9.5f;
                float var6_24 = 8.25f;
                double var7_28 = Math.atan2(f2 - var5_19, f - var4_13);
                double var9_35 = Math.atan2(-8.0, 2.0);
                double var11_37 = Math.atan2(-2.0, 8.0);
                if (var7_28 >= var9_35 && var7_28 <= var11_37) {
                    float var14_38 = (float)((var7_28 - var9_35) / (var11_37 - var9_35));
                    float var15_39 = 1.0f - Math.abs(var14_38 - 0.5f) * 2.0f;
                    var13_40 = Math.abs(Icons.length(f - var4_13, f2 - var5_19) - var6_24) - (0.35f + 1.05f * (float)Math.pow(var15_39, 0.6));
                } else {
                    var13_40 = Math.min(Icons.circle(f, f2, var4_13 + var6_24 * (float)Math.cos(var9_35), var5_19 + var6_24 * (float)Math.sin(var9_35), 0.35f), Icons.circle(f, f2, var4_13 + var6_24 * (float)Math.cos(var11_37), var5_19 + var6_24 * (float)Math.sin(var11_37), 0.35f));
                }
                yield Math.min(var3_5, var13_40);
            }
            case 7 -> Icons.polyline(f, f2, 1.35f, 0.9f, 6.6f, 3.2f, 6.6f, 4.6f, 2.6f, 6.8f, 10.2f, 8.4f, 4.8f, 9.3f, 6.6f, 11.1f, 6.6f);
            case 8 -> Math.min(Icons.box(f, f2, 1.0f, 1.6f, 3.6f, 10.4f, 0.9f), Math.min(Icons.box(f, f2, 4.7f, 1.6f, 7.3f, 10.4f, 0.9f), Icons.box(f, f2, 8.4f, 1.6f, 11.0f, 10.4f, 0.9f)));
            case 9 -> Math.min(Math.abs(Icons.box(f, f2, 1.2f, 1.8f, 10.8f, 10.2f, 1.8f)) - 0.6f, Icons.segment(f, f2, 4.5f, 2.0f, 4.5f, 10.0f, 1.2f));
            case 10 -> Math.min(Math.min(Icons.box(f, f2, 1.0f, 1.0f, 5.4f, 5.4f, 1.3f), Icons.box(f, f2, 6.6f, 1.0f, 11.0f, 5.4f, 1.3f)), Math.min(Icons.box(f, f2, 1.0f, 6.6f, 5.4f, 11.0f, 1.3f), Icons.box(f, f2, 6.6f, 6.6f, 11.0f, 11.0f, 1.3f)));
            case 11 -> Math.min(Icons.polyline(f, f2, 1.6f, 2.0f, 6.4f, 6.0f, 2.4f, 10.0f, 6.4f), Icons.polyline(f, f2, 1.6f, 2.0f, 10.4f, 6.0f, 6.4f, 10.0f, 10.4f));
            case 12 -> Math.min(Icons.segment(f, f2, 2.6f, 2.6f, 9.4f, 9.4f, 1.6f), Icons.segment(f, f2, 9.4f, 2.6f, 2.6f, 9.4f, 1.6f));
            case 13 -> Math.max(Icons.circle(f, f2, 5.6f, 6.4f, 4.6f), -Icons.circle(f, f2, 8.6f, 4.0f, 3.9f));
            case 14 -> Icons.polyline(f, f2, 1.3f, 1.4f, 9.6f, 1.4f, 3.6f, 4.0f, 6.4f, 6.0f, 2.4f, 8.0f, 6.4f, 10.6f, 3.6f, 10.6f, 9.6f, 1.4f, 9.6f);
            case 15 -> Math.min(Icons.segment(f, f2, 1.5f, 3.4f, 8.0f, 3.4f, 1.4f), Math.min(Icons.segment(f, f2, 3.6f, 6.0f, 10.5f, 6.0f, 1.4f), Icons.segment(f, f2, 1.5f, 8.6f, 7.0f, 8.6f, 1.4f)));
            case 16 -> Math.min(Math.abs(Icons.box(f, f2, 1.2f, 3.4f, 10.8f, 10.2f, 1.6f)) - 0.6f, Math.min(Icons.ring(f, f2, 6.0f, 6.8f, 1.9f, 1.2f), Icons.segment(f, f2, 4.0f, 2.2f, 7.4f, 2.2f, 1.3f)));
            case 17 -> {
                float var3_6 = (Icons.length((f - 6.0f) / 5.0f, (f2 - 6.6f) / 2.4f) - 1.0f) * 2.4f;
                float var4_14 = (Icons.length((f - 6.0f) / 2.5f, (f2 - 6.6f) / 1.1f) - 1.0f) * 1.1f;
                yield Math.min(Math.abs(var3_6) - 0.6f, Math.abs(var4_14) - 0.55f);
            }
            case 18 -> Math.min(Icons.polyline(f, f2, 1.3f, 1.4f, 3.4f, 7.4f, 3.4f, 10.6f, 6.0f, 7.4f, 8.6f, 1.4f, 8.6f, 1.4f, 3.4f), Icons.circle(f, f2, 7.1f, 6.0f, 0.9f));
            case 19 -> Math.min(Icons.ring(f, f2, 6.0f, 6.0f, 3.3f, 1.2f), Math.min(Math.min(Icons.segment(f, f2, 6.0f, 0.8f, 6.0f, 3.2f, 1.3f), Icons.segment(f, f2, 6.0f, 8.8f, 6.0f, 11.2f, 1.3f)), Math.min(Icons.segment(f, f2, 0.8f, 6.0f, 3.2f, 6.0f, 1.3f), Icons.segment(f, f2, 8.8f, 6.0f, 11.2f, 6.0f, 1.3f))));
            case 20 -> Math.min(Icons.circle(f, f2, 6.0f, 3.6f, 2.2f), Math.max(Icons.circle(f, f2, 6.0f, 11.8f, 4.8f), f2 - 11.2f));
            case 21 -> Math.min(Icons.polyline(f, f2, 1.3f, 1.8f, 7.0f, 2.36f, 4.9f, 3.9f, 3.36f, 6.0f, 2.8f, 8.1f, 3.36f, 9.64f, 4.9f, 10.2f, 7.2f), Math.min(Icons.segment(f, f2, 10.2f, 7.4f, 8.5f, 5.9f, 1.3f), Icons.segment(f, f2, 10.2f, 7.4f, 11.3f, 5.6f, 1.3f)));
            case 22 -> {
                float var3_7 = Math.min(Math.min(Icons.circle(f, f2, 4.2f, 7.0f, 2.6f), Icons.circle(f, f2, 6.6f, 5.2f, 3.1f)), Math.min(Icons.circle(f, f2, 8.8f, 7.3f, 2.3f), Icons.box(f, f2, 2.2f, 7.2f, 10.2f, 9.6f, 1.2f)));
                yield Math.abs(var3_7) - 0.6f;
            }
            case 23 -> Math.min(Icons.ring(f, f2, 3.8f, 6.0f, 2.3f, 1.3f), Math.min(Icons.segment(f, f2, 6.1f, 6.0f, 11.0f, 6.0f, 1.3f), Math.min(Icons.segment(f, f2, 9.2f, 6.0f, 9.2f, 8.4f, 1.3f), Icons.segment(f, f2, 10.8f, 6.0f, 10.8f, 7.8f, 1.3f))));
            case 24 -> Math.min(Icons.segment(f, f2, 3.4f, 8.6f, 10.6f, 1.4f, 1.5f), Math.min(Icons.segment(f, f2, 2.0f, 6.4f, 5.6f, 10.0f, 1.3f), Icons.segment(f, f2, 1.2f, 10.8f, 3.6f, 8.4f, 1.6f)));
            case 25 -> {
                float var3_8 = Float.MAX_VALUE;
                for (int var4_15 = 0; var4_15 < 6; ++var4_15) {
                    double var5_20 = (double)var4_15 * Math.PI / 3.0;
                    float var7_29 = (float)Math.cos(var5_20);
                    float var8_33 = (float)Math.sin(var5_20);
                    var3_8 = Math.min(var3_8, Icons.segment(f, f2, 6.0f + var7_29 * 3.4f, 6.0f + var8_33 * 3.4f, 6.0f + var7_29 * 5.0f, 6.0f + var8_33 * 5.0f, 1.7f));
                }
                yield Math.min(Icons.ring(f, f2, 6.0f, 6.0f, 2.8f, 1.5f), var3_8);
            }
            case 26 -> Icons.polyline(f, f2, 1.7f, 4.4f, 2.0f, 8.4f, 6.0f, 4.4f, 10.0f);
            case 27 -> Math.min(Icons.segment(f, f2, 6.0f, 1.8f, 6.0f, 10.2f, 1.6f), Icons.segment(f, f2, 1.8f, 6.0f, 10.2f, 6.0f, 1.6f));
            case 28 -> Icons.segment(f, f2, 1.8f, 6.0f, 10.2f, 6.0f, 1.6f);
            case 29 -> {
                float var7_30;
                int var4_16;
                float[] var3_9 = new float[20];
                for (var4_16 = 0; var4_16 < 10; ++var4_16) {
                    double var5_21 = -1.5707963267948966 + (double)var4_16 * Math.PI / 5.0;
                    var7_30 = var4_16 % 2 == 0 ? 5.4f : 2.3f;
                    var3_9[var4_16 * 2] = 6.0f + (float)Math.cos(var5_21) * var7_30;
                    var3_9[var4_16 * 2 + 1] = 6.4f + (float)Math.sin(var5_21) * var7_30;
                }
                var4_16 = 0;
                int var5_22 = 0;
                int var6_25 = 9;
                while (var5_22 < 10) {
                    float var10_41;
                    var7_30 = var3_9[var5_22 * 2];
                    float var8_34 = var3_9[var5_22 * 2 + 1];
                    float var9_36 = var3_9[var6_25 * 2];
                    if (var8_34 > f2 != (var10_41 = var3_9[var6_25 * 2 + 1]) > f2 && f < (var9_36 - var7_30) * (f2 - var8_34) / (var10_41 - var8_34) + var7_30) {
                        var4_16 = var4_16 == 0 ? 1 : 0;
                    }
                    var6_25 = var5_22++;
                }
                float var6_26 = Float.MAX_VALUE;
                var5_22 = 0;
                int var7_31 = 9;
                while (var5_22 < 10) {
                    var6_26 = Math.min(var6_26, Icons.segment(f, f2, var3_9[var7_31 * 2], var3_9[var7_31 * 2 + 1], var3_9[var5_22 * 2], var3_9[var5_22 * 2 + 1], 0.0f));
                    var7_31 = var5_22++;
                }
                yield (var4_16 != 0 ? -var6_26 : var6_26) - 0.3f;
            }
            case 30 -> Math.abs(Icons.heart(f, f2)) - 0.6f;
            case 31 -> {
                float var3_10 = Math.min(Icons.circle(f, f2, 6.0f, 7.7f, 3.3f), Icons.shape(f, f2, 2.75f, 7.4f, 9.25f, 7.4f, 7.1f, 3.6f, 6.4f, 0.9f, 4.6f, 3.4f));
                yield Math.max(var3_10, -Icons.circle(f, f2, 6.2f, 8.4f, 1.3f));
            }
            case 32 -> Math.min(Math.min(Icons.segment(f, f2, 2.4f, 9.6f, 10.0f, 2.0f, 1.3f), Icons.segment(f, f2, 9.6f, 9.6f, 2.0f, 2.0f, 1.3f)), Math.min(Icons.segment(f, f2, 1.6f, 7.4f, 4.6f, 10.4f, 1.3f), Icons.segment(f, f2, 7.4f, 10.4f, 10.4f, 7.4f, 1.3f)));
            case 33 -> Math.min(Icons.polyline(f, f2, 1.35f, 1.3f, 9.4f, 4.6f, 6.1f, 6.9f, 8.2f, 10.5f, 3.6f), Icons.polyline(f, f2, 1.35f, 7.3f, 3.3f, 10.7f, 3.3f, 10.7f, 6.7f));
            case 34 -> Math.min(Icons.polyline(f, f2, 1.35f, 1.3f, 2.6f, 4.6f, 5.9f, 6.9f, 3.8f, 10.5f, 8.4f), Icons.polyline(f, f2, 1.35f, 7.3f, 8.7f, 10.7f, 8.7f, 10.7f, 5.3f));
            case 35 -> {
                float var3_11 = Math.min(Icons.circle(f, f2, 6.0f, 5.3f, 4.3f), Icons.box(f, f2, 3.5f, 7.2f, 8.5f, 10.8f, 1.1f));
                float var4_17 = Math.min(Icons.circle(f, f2, 4.4f, 5.7f, 1.2f), Icons.circle(f, f2, 7.6f, 5.7f, 1.2f));
                yield Math.max(Math.max(var3_11, -var4_17), -Icons.shape(f, f2, 5.3f, 8.6f, 6.7f, 8.6f, 6.0f, 7.3f));
            }
            case 36 -> Math.min(Math.abs(Icons.shape(f, f2, 2.3f, 2.4f, 9.7f, 2.4f, 9.7f, 6.1f, 6.0f, 10.5f, 2.3f, 6.1f)) - 0.6f, Icons.segment(f, f2, 1.6f, 1.6f, 10.4f, 10.4f, 1.3f));
        };
    }

    public static enum Icon {
        SEARCH,
        DONUT,
        EYE,
        SPARKLE,
        CUBE,
        CHEST,
        PICKAXE,
        PULSE,
        COLUMNS,
        WINDOW,
        GRID,
        CHEVRONS,
        CLOSE,
        MOON,
        CROWN,
        SPEED,
        CAMERA,
        RINGS,
        TAG,
        CROSSHAIR,
        PERSON,
        SWING,
        CLOUD,
        KEY,
        SWORD,
        GEAR,
        CHEVRON,
        PLUS,
        MINUS,
        STAR,
        HEART,
        FLAME,
        SWORDS,
        TREND_UP,
        TREND_DOWN,
        SKULL,
        SHIELD_OFF;

    }
}

