/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_7532
 *  net.minecraft.class_8685
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.Smooth;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_7532;
import net.minecraft.class_8685;

public final class Avatars {
    private static final int SIZE = 64;
    private static final Map<class_2960, class_2960> CACHE = new HashMap<class_2960, class_2960>();

    private Avatars() {
    }

    public static void draw(class_332 class_3322, class_8685 class_86852, int n, int n2, int n3) {
        class_2960 class_29602 = Avatars.face(class_86852.comp_1626().comp_3627());
        if (class_29602 == null) {
            class_7532.method_52722((class_332)class_3322, (class_8685)class_86852, (int)n, (int)n2, (int)n3);
        } else {
            class_3322.method_25293(class_10799.field_56883, class_29602, n, n2, 0.0f, 0.0f, n3, n3, 64, 64, 64, 64, -1);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static class_2960 face(class_2960 class_29602) {
        if (CACHE.containsKey(class_29602)) {
            return CACHE.get(class_29602);
        }
        class_2960 class_29603 = null;
        class_1011 class_10112 = null;
        boolean bl = false;
        try {
            Object object;
            class_310 class_3102 = class_310.method_1551();
            Object object2 = class_3102.method_1531().method_4619(class_29602);
            if (object2 instanceof class_1043) {
                object = (class_1043)object2;
                class_10112 = object.method_4525();
            }
            if (class_10112 == null) {
                object = class_3102.method_1478().open(class_29602);
                try {
                    class_10112 = class_1011.method_4309((InputStream)object);
                    bl = true;
                }
                finally {
                    if (object != null) {
                        ((InputStream)object).close();
                    }
                }
            }
            if (class_10112 != null && class_10112.method_4307() >= 64) {
                int n;
                int n2;
                int n3;
                int n4 = class_10112.method_4307() / 64;
                object2 = new int[64];
                for (int i = 0; i < 8; ++i) {
                    for (n3 = 0; n3 < 8; ++n3) {
                        n2 = class_10112.method_61940((8 + n3) * n4, (8 + i) * n4) | 0xFF000000;
                        n = class_10112.method_61940((40 + n3) * n4, (8 + i) * n4);
                        object2[i * 8 + n3] = (class_1044)Avatars.blend(n2, n);
                    }
                }
                Object object3 = object2;
                for (n3 = 8; n3 < 64; n3 *= 2) {
                    object3 = Avatars.scale2x((int[])object3, n3);
                }
                class_1011 class_10113 = new class_1011(64, 64, false);
                for (n2 = 0; n2 < 64; ++n2) {
                    for (n = 0; n < 64; ++n) {
                        class_10113.method_61941(n, n2, (int)object3[n2 * 64 + n]);
                    }
                }
                class_29603 = class_2960.method_60655((String)"sober", (String)("dynamic/avatar_" + Integer.toHexString(class_29602.hashCode())));
                Smooth.register(class_29603, class_10113);
            }
        }
        catch (Exception exception) {
            SoberClient.LOG.debug("Could not build avatar for {}", (Object)class_29602, (Object)exception);
        }
        finally {
            if (bl && class_10112 != null) {
                class_10112.close();
            }
        }
        CACHE.put(class_29602, class_29603);
        return class_29603;
    }

    private static int blend(int n, int n2) {
        int n3 = n2 >>> 24;
        if (n3 == 0) {
            return n;
        }
        if (n3 == 255) {
            return n2;
        }
        int n4 = ((n2 >> 16 & 0xFF) * n3 + (n >> 16 & 0xFF) * (255 - n3)) / 255;
        int n5 = ((n2 >> 8 & 0xFF) * n3 + (n >> 8 & 0xFF) * (255 - n3)) / 255;
        int n6 = ((n2 & 0xFF) * n3 + (n & 0xFF) * (255 - n3)) / 255;
        return 0xFF000000 | n4 << 16 | n5 << 8 | n6;
    }

    private static int[] scale2x(int[] nArray, int n) {
        int n2 = n * 2;
        int[] nArray2 = new int[n2 * n2];
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < n; ++j) {
                int n3 = nArray[i * n + j];
                int n4 = nArray[Math.max(0, i - 1) * n + j];
                int n5 = nArray[i * n + Math.min(n - 1, j + 1)];
                int n6 = nArray[i * n + Math.max(0, j - 1)];
                int n7 = nArray[Math.min(n - 1, i + 1) * n + j];
                nArray2[i * 2 * n2 + j * 2] = n6 == n4 && n6 != n7 && n4 != n5 ? n4 : n3;
                nArray2[i * 2 * n2 + j * 2 + 1] = n4 == n5 && n4 != n6 && n5 != n7 ? n5 : n3;
                nArray2[(i * 2 + 1) * n2 + j * 2] = n7 == n6 && n7 != n5 && n6 != n4 ? n6 : n3;
                nArray2[(i * 2 + 1) * n2 + j * 2 + 1] = n5 == n7 && n5 != n4 && n7 != n6 ? n7 : n3;
            }
        }
        return nArray2;
    }
}

