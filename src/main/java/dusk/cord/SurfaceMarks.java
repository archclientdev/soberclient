/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package dusk.cord;

import net.minecraft.class_2338;
import net.minecraft.class_2902;
import net.minecraft.class_310;
import net.minecraft.class_638;

public final class SurfaceMarks {
    private SurfaceMarks() {
    }

    public static int y(int n, class_2338 class_23382) {
        class_638 class_6382 = class_310.method_1551().field_1687;
        if (class_6382 == null) {
            return n;
        }
        int n2 = class_23382.method_10263();
        int n3 = class_23382.method_10260();
        int n4 = Integer.MIN_VALUE;
        for (int i = 1; i < 16; i += 4) {
            for (int j = 1; j < 16; j += 4) {
                n4 = Math.max(n4, class_6382.method_8624(class_2902.class_2903.field_13203, n2 + i, n3 + j));
            }
        }
        return n4 <= -63 ? n : n4;
    }
}

