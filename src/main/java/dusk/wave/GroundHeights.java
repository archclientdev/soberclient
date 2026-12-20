/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap
 *  net.minecraft.class_1922
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_3532
 */
package dusk.wave;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import net.minecraft.class_1922;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3532;

final class GroundHeights {
    private static final int ABOVE = 2;
    private static final int BELOW = 3;
    private static final long KEEP_NANOS = 400000000L;
    private static final float NONE = Float.NaN;
    private final Long2FloatOpenHashMap known = new Long2FloatOpenHashMap();
    private final class_2338.class_2339 pos = new class_2338.class_2339();
    private long since;

    GroundHeights() {
        this.known.defaultReturnValue(-3.4028235E38f);
    }

    void clear() {
        this.known.clear();
    }

    void tick(long l) {
        if (l - this.since > 400000000L) {
            this.since = l;
            this.known.clear();
        }
    }

    float top(class_1922 class_19222, int n, int n2, double d) {
        int n3 = class_3532.method_15357((double)d);
        long l = (long)(n & 0x3FFFFF) << 42 | (long)(n2 & 0x3FFFFF) << 20 | (long)(n3 & 0xFFFFF);
        float f = this.known.get(l);
        if (f != -3.4028235E38f) {
            return f;
        }
        float f2 = this.scan(class_19222, n, n2, n3);
        this.known.put(l, f2);
        return f2;
    }

    private float scan(class_1922 class_19222, int n, int n2, int n3) {
        boolean bl = false;
        for (int i = n3 + 2; i >= n3 - 3; --i) {
            boolean bl2;
            class_2680 class_26802 = class_19222.method_8320((class_2338)this.pos.method_10103(n, i, n2));
            if (class_26802.method_26215()) {
                bl = true;
                continue;
            }
            if (!class_26802.method_26227().method_15769()) {
                return Float.NaN;
            }
            class_265 class_2652 = class_26802.method_26218(class_19222, (class_2338)this.pos);
            boolean bl3 = bl2 = !class_2652.method_1110() && class_26802.method_26225() && class_2248.method_9501((class_265)class_2652.method_20538(class_2350.field_11036), (class_2350)class_2350.field_11036);
            if (bl2) {
                return bl ? (float)((double)i + class_2652.method_1105(class_2350.class_2351.field_11052)) : Float.NaN;
            }
            if (class_26802.method_26220(class_19222, (class_2338)this.pos).method_1110()) {
                bl = true;
                continue;
            }
            return Float.NaN;
        }
        return Float.NaN;
    }
}

