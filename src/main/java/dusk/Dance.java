/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_310
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 *  net.minecraft.class_746
 */
package dusk;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dusk.Choreo;
import net.minecraft.class_10055;
import net.minecraft.class_310;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_746;

public final class Dance
extends Module {
    static final Dance kick = new Dance("L-Step", "Side kicks with a raised arm and a shoulder swing.");
    static final Dance bounce = new Dance("Billy Bounce Remix", "Double bounce with heel lifts and swinging arms.");
    static final Dance wave = new Dance("Sky Wave", "Reach overhead with alternating arm waves.");
    static final Dance slide = new Dance("Side Glide", "Glide sideways with a heel sweep.");
    static Dance live;
    long start;

    Dance(String string, String string2) {
        super(string, string2, Category.EMODES);
    }

    @Override
    public void onEnable() {
        if (live != null && live != this) {
            live.setEnabled(false);
        }
        live = this;
        this.start = System.nanoTime();
    }

    @Override
    public void onDisable() {
        if (live == this) {
            live = null;
        }
    }

    @Override
    public void onGameLeft() {
        this.setEnabled(false);
    }

    public static void pose(class_591 class_5912, class_10055 class_100552) {
        Dance dance = live;
        if (dance == null || !dance.isActive()) {
            return;
        }
        class_746 class_7462 = class_310.method_1551().field_1724;
        if (class_7462 == null || class_100552.field_53528 != class_7462.method_5628() || class_7462.method_5765() || class_7462.method_5854() != null || !class_7462.method_5805()) {
            return;
        }
        Choreo.animate(class_5912, dance == kick, (double)(System.nanoTime() - dance.start) * 1.0E-9);
    }

    static float smooth(double d) {
        float f = (float)Math.max(0.0, Math.min(1.0, d));
        return f * f * (3.0f - 2.0f * f);
    }

    static void turn(class_630 class_6302, float f, float f2, float f3, float f4) {
        class_6302.field_3654 += (f - class_6302.field_3654) * f4;
        class_6302.field_3675 += (f2 - class_6302.field_3675) * f4;
        class_6302.field_3674 += (f3 - class_6302.field_3674) * f4;
    }

    static void lStep(class_591 class_5912, double d) {
        double d2 = d * 2.35;
        double d3 = d2 - Math.floor(d2);
        int n = ((long)d2 & 1L) == 0L ? -1 : 1;
        float f = Dance.smooth(d / 0.19);
        float f2 = Dance.smooth((d3 - 0.09) / 0.34) * (1.0f - Dance.smooth((d3 - 0.53) / 0.41));
        float f3 = (float)Math.max(0.0, 1.0 - Math.pow((d3 - 0.48) / 0.42, 2.0));
        float f4 = (float)Math.sin(d2 * Math.PI);
        float f5 = (float)Math.cos(Math.PI * 2 * d3);
        float f6 = 1.36f * f4;
        float f7 = -1.52f * f3;
        for (class_630 class_6302 : new class_630[]{class_5912.field_3398, class_5912.field_3391, class_5912.field_3401, class_5912.field_27433, class_5912.field_3392, class_5912.field_3397}) {
            class_6302.field_3657 += f6 * f;
            class_6302.field_3656 += f7 * f;
        }
        Dance.turn(class_5912.field_3398, 0.05f + 0.085f * f5, 0.09f * f4, -0.082f * f4, f);
        Dance.turn(class_5912.field_3391, -0.055f * f3, 0.16f * f4, 0.052f * f4, f);
        class_630 class_6303 = class_5912.field_3401;
        class_6303.field_3657 -= 1.1f * f;
        class_6303.field_3655 -= 1.7f * f;
        Dance.turn(class_6303, -2.39f + 0.045f * f5, -0.13f + 0.065f * f4, 0.56f - 0.052f * f4, f);
        Dance.turn(class_5912.field_27433, -0.21f + 0.26f * f4, 0.12f, -0.27f - 0.24f * f3 + 0.09f * f4, f);
        for (int i = -1; i <= 1; i += 2) {
            class_630 class_6304 = i < 0 ? class_5912.field_3392 : class_5912.field_3397;
            float f8 = i == n ? f2 : 0.0f;
            Dance.turn(class_6304, 0.11f * f3 - 1.31f * f8, (float)(-i) * 0.78f * f8, (float)(-i) * (0.07f + 0.36f * f8) + 0.085f * f4, f);
        }
    }

    static void animate(class_591 class_5912, boolean bl, double d) {
        if (bl) {
            Dance.lStep(class_5912, d);
            return;
        }
        double d2 = d * Math.PI * 2.08;
        float f = (float)Math.sin(d2);
        float f2 = (float)Math.cos(d2);
        float f3 = f * f;
        boolean bl2 = live == wave;
        boolean bl3 = live == slide;
        float f4 = Math.min(1.0f, (float)d * 6.0f);
        float f5 = 1.55f * (1.0f - f3) - 0.26f * f3;
        if (bl3) {
            f5 = 0.7f * f3;
        }
        for (class_630 class_6303 : new class_630[]{class_5912.field_3398, class_5912.field_3391, class_5912.field_3401, class_5912.field_27433, class_5912.field_3392, class_5912.field_3397}) {
            class_6303.field_3656 += f5 * f4;
            class_6303.field_3657 = class_6303.field_3657 + f * f4 * (bl3 ? 3.0f : 1.3f);
        }
        class_5912.field_3398.field_3654 += f4 * (0.23f * (1.0f - f3));
        class_5912.field_3398.field_3674 += f4 * 0.15f * f;
        class_5912.field_3391.field_3675 += f4 * f * 0.23f;
        for (int n : new int[]{-1, 1}) {
            class_630 class_6302 = n < 0 ? class_5912.field_3392 : class_5912.field_3397;
            class_630 class_6303 = n < 0 ? class_5912.field_3401 : class_5912.field_27433;
            float f6 = Math.max(0.0f, (float)n * f);
            f6 *= f6;
            class_6302.field_3654 += f4 * (0.46f * f6 - 0.31f * (float)n * f2 - class_6302.field_3654);
            class_6302.field_3674 += f4 * ((float)(-n) * (0.06f + 0.24f * f6) - class_6302.field_3674);
            class_6302.field_3656 -= f4 * (1.35f * f6);
            float f7 = -0.45f + 0.83f * f2 * (float)n;
            float f8 = (float)(-n) * (0.22f + 0.45f * f3);
            if (bl2) {
                f7 = -2.77f + 0.32f * (float)n * f2;
                f8 = 0.69f * f - (float)n * 0.34f;
            }
            if (bl3) {
                f8 = (float)(-n) * 1.16f + 0.23f * f;
                f7 = -0.21f;
                class_6302.field_3674 = f4 * (f * 0.46f - (float)n * 0.13f);
                class_6302.field_3654 = f4 * (float)n * 0.17f * f2;
            }
            class_6303.field_3654 += f4 * (f7 - class_6303.field_3654);
            class_6303.field_3674 += f4 * (f8 - class_6303.field_3674);
            class_6303.field_3675 += f4 * (0.38f * f);
        }
    }
}

