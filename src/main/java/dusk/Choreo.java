/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_1113$class_1114
 *  net.minecraft.class_1144
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3419
 *  net.minecraft.class_5819
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 */
package dusk;

import dev.sober.module.ModuleManager;
import dusk.Dance;
import dusk.StreamHud;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_1144;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_5819;
import net.minecraft.class_591;
import net.minecraft.class_630;

final class Choreo {
    static final Dance[] moves = new Dance[]{new Dance("Citrus Rush", "Quick knee drops, wide arm sweeps and a high double punch."), new Dance("Ribbon Swing", "Swing both hands past the hips and switch the leading shoulder."), new Dance("Neon Shuffle", "Heel switches with a double cross-step."), new Dance("Clockwork", "Sharp mechanical stops and alternating arm locks."), new Dance("Comet Hop", "Spring up with a star jump and alternate knee lifts."), new Dance("Velvet Roll", "Slow shoulder rolls over a shifting two-step."), new Dance("Laser Point", "Diagonal overhead points with a toe tap."), new Dance("Wave Rider", "Lean into a surf stance and carve to the rhythm."), new Dance("Box Beat", "Quick alternating jabs and a low duck."), new Dance("Windmill Pop", "Opposing arm circles and skipping feet.")};
    static final int[] bpm = new int[]{132, 116, 124, 108, 140, 98, 126, 120, 112, 134};
    static int wait;
    static long start;

    Choreo() {
    }

    static void register(ModuleManager moduleManager) {
        for (Dance dance : moves) {
            moduleManager.add(dance);
        }
    }

    static int index(Dance dance) {
        for (int i = 0; i < moves.length; ++i) {
            if (moves[i] != dance) continue;
            return i;
        }
        return -1;
    }

    static String song(Dance dance) {
        int n = Choreo.index(dance);
        if (n >= 0) {
            return "beat" + n;
        }
        return dance == Dance.kick ? "switch_step" : (dance == Dance.bounce ? "switch_up" : (dance == Dance.wave ? "side_by_side" : "duo_dance"));
    }

    static void tick(class_310 class_3102) {
        Dance dance = Dance.live;
        if (dance != null && class_3102.field_1724 == null) {
            dance.setEnabled(false);
            dance = null;
        }
        if (dance != null && !dance.isActive()) {
            dance = null;
        }
        if (dance == null && StreamHud.last == null && StreamHud.sound == null) {
            return;
        }
        class_1144 class_11442 = class_3102.method_1483();
        if (dance == StreamHud.last && dance != null && start == dance.start && StreamHud.sound != null && (wait-- > 0 || class_11442.method_4877((class_1113)StreamHud.sound))) {
            return;
        }
        if (StreamHud.sound != null) {
            class_11442.method_4870((class_1113)StreamHud.sound);
        }
        StreamHud.sound = null;
        StreamHud.last = dance;
        if (dance == null) {
            return;
        }
        start = dance.start;
        wait = 60;
        StreamHud.sound = new class_1109(class_2960.method_60655((String)"soberbeats", (String)Choreo.song(dance)), class_3419.field_15247, 0.68f, 1.0f, class_5819.method_43047(), true, 0, class_1113.class_1114.field_5478, 0.0, 0.0, 0.0, true);
        class_11442.method_4873((class_1113)StreamHud.sound);
    }

    static float s(double d) {
        return (float)Math.sin(d);
    }

    static float lock(double d) {
        return (float)Math.tanh(5.0 * Math.sin(d));
    }

    static void animate(class_591 class_5912, boolean bl, double d) {
        int n = Choreo.index(Dance.live);
        if (n < 0) {
            Dance.animate(class_5912, bl, d);
            return;
        }
        Choreo.perform(class_5912, n, d);
    }

    static void perform(class_591 class_5912, int n, double d) {
        double d2 = Math.PI * d * (double)bpm[n] / 60.0;
        float f = Dance.smooth(d * 6.0);
        float f2 = Choreo.s(d2);
        float f3 = Choreo.s(d2 + 1.5707963267948966);
        float f4 = Choreo.s(2.0 * d2);
        float f5 = 0.5f + 0.5f * Choreo.s(2.0 * d2 - 1.5707963267948966);
        float f6 = Choreo.s(0.5 * d2);
        float f7 = Math.max(0.0f, f2);
        float f8 = Math.max(0.0f, -f2);
        float f9 = Choreo.pow4(Math.max(0.0f, Choreo.s(d2 * 0.5 - 0.7853981633974483)));
        float f10 = f2 * 0.52f;
        float f11 = 0.0f;
        float f12 = 0.07f;
        float f13 = 0.2f * f3;
        float f14 = -0.075f * f2;
        float f15 = 0.1f * f4;
        float f16 = -0.3f;
        float f17 = -0.3f;
        float f18 = 0.2f;
        float f19 = -0.2f;
        float f20 = 0.0f;
        float f21 = 0.0f;
        float f22 = -0.28f * f7;
        float f23 = -0.28f * f8;
        float f24 = 0.1f;
        float f25 = -0.1f;
        switch (n) {
            case 0: {
                float f26 = Choreo.lock(d2 + 0.28);
                f10 = 1.04f * f2;
                f12 = 0.04f + 0.29f * f5;
                f13 = 0.34f * f26;
                f16 = -0.66f - 0.73f * f3 - 1.55f * f9;
                f17 = -0.66f + 0.73f * f3 - 1.55f * f9;
                f18 = 0.69f + 0.78f * f4;
                f19 = -f18;
                f24 = 0.22f + 0.27f * f5;
                f25 = -f24;
                f22 -= 0.31f * f5;
                f23 -= 0.31f * f5;
                break;
            }
            case 1: {
                float f26 = Choreo.s(d2 * 2.0 + 0.3);
                f10 = -1.18f * f26;
                f13 = 0.42f * f3;
                f14 = 0.14f * f26;
                f18 = 0.18f + 0.94f * f26;
                f19 = -0.18f + 0.94f * f26;
                f16 = -0.29f - 0.63f * f3;
                f17 = -0.29f + 0.63f * f3;
                f22 = -0.22f * f5;
                f23 = -0.22f * (1.0f - f5);
                f24 = 0.21f;
                f25 = -f24;
                break;
            }
            case 2: {
                f10 = 1.25f * f6;
                f13 = 0.36f * f4;
                f16 = -0.65f + 0.54f * f2;
                f17 = -0.65f - 0.54f * f2;
                f20 = 0.67f * f7;
                f21 = -0.67f * f8;
                f22 = -0.88f * f7 + 0.26f * f8;
                f23 = -0.88f * f8 + 0.26f * f7;
                f24 = 0.06f + 0.33f * f3;
                f25 = -0.06f + 0.33f * f3;
                f11 = -0.65f * Math.abs(f4);
                break;
            }
            case 3: {
                float f26 = Choreo.lock(d2);
                float f27 = Choreo.lock(d2 * 2.0);
                f10 = 0.72f * f26;
                f13 = 0.35f * f27;
                f14 = 0.16f * f26;
                f15 = 0.18f * Choreo.lock(0.5 * d2);
                f16 = -1.38f - 0.85f * f26;
                f17 = -1.38f + 0.85f * f26;
                f18 = 0.68f + 0.53f * f27;
                f19 = -0.68f + 0.53f * f27;
                f22 = -0.42f * Math.max(0.0f, f26);
                f23 = -0.42f * Math.max(0.0f, -f26);
                break;
            }
            case 4: {
                float f26 = Math.max(0.0f, (f5 - 0.18f) / 0.82f);
                f11 = -3.6f * f26;
                f10 = 0.38f * f2;
                f12 = 0.22f * (1.0f - f26);
                f18 = 0.34f + 2.08f * f26;
                f19 = -f18;
                f24 = 0.1f + 0.58f * f26;
                f25 = -f24;
                f22 = -0.64f * f7;
                f23 = -0.64f * f8;
                f15 = -0.22f * f26;
                break;
            }
            case 5: {
                f10 = 1.2f * f6;
                f14 = 0.26f * f2;
                f13 = 0.48f * f3;
                f12 = 0.14f + 0.16f * Choreo.s(d2 + 0.8);
                f16 = -0.94f - 0.86f * Choreo.s(d2 - 0.4);
                f17 = -0.94f - 0.86f * Choreo.s(d2 + 1.65);
                f18 = 0.83f + 0.6f * f3;
                f19 = -0.83f - 0.6f * f2;
                f20 = 0.4f * f6;
                f21 = -f20;
                break;
            }
            case 6: {
                float f26 = Choreo.lock(d2 * 0.5);
                float f27 = 0.5f + 0.5f * f26;
                f10 = 0.86f * f26;
                f14 = 0.21f * f26;
                f13 = 0.27f * f3;
                f16 = -0.48f - 1.98f * f27;
                f17 = -0.48f - 1.98f * (1.0f - f27);
                f18 = 0.38f + 0.48f * f27;
                f19 = -0.86f + 0.48f * f27;
                f24 += 0.42f * f8;
                f25 -= 0.42f * f7;
                f15 = -0.24f * f5;
                break;
            }
            case 7: {
                f10 = 1.46f * f6;
                f12 = 0.28f + 0.14f * f4;
                f13 = 0.55f + 0.23f * f2;
                f14 = 0.26f * f6;
                f18 = 1.35f + 0.41f * f6;
                f19 = -1.35f + 0.41f * f6;
                f16 = -0.33f - 0.29f * f3;
                f17 = 0.23f + 0.27f * f2;
                f24 = 0.41f;
                f25 = -0.41f;
                f22 = -0.23f - 0.24f * f5;
                f23 = 0.22f;
                f15 = 0.1f * f3;
                break;
            }
            case 8: {
                float f26 = Choreo.pow4(f7);
                float f27 = Choreo.pow4(f8);
                f10 = 0.87f * f3;
                f12 = 0.1f + 0.42f * f9;
                f13 = 0.59f * (f26 - f27);
                f16 = -1.05f - 0.64f * f26;
                f17 = -1.05f - 0.64f * f27;
                f20 = -0.42f + 0.33f * f26;
                f21 = 0.42f - 0.33f * f27;
                f18 = 0.12f;
                f19 = -0.12f;
                f22 = -0.35f;
                f23 = 0.25f;
                f14 = 0.17f * f3;
                break;
            }
            case 9: {
                float f26 = Choreo.s(d2 + 0.4);
                f18 = 1.5f + 1.29f * f26;
                f19 = -1.5f + 1.29f * f26;
                f16 = -0.6f - 0.9f * f3;
                f17 = -0.6f + 0.9f * f3;
                f13 = 0.35f * f2;
                f14 = 0.17f * f3;
                f11 = -1.48f * f5;
                f22 = -0.8f * f8;
                f23 = -0.8f * f7;
                f24 += f7 * 0.32f;
                f25 -= f8 * 0.32f;
            }
        }
        class_630 class_6302 = class_5912.field_3398;
        class_630 class_6303 = class_5912.field_3391;
        class_630 class_6304 = class_5912.field_3401;
        class_630 class_6305 = class_5912.field_27433;
        class_630 class_6306 = class_5912.field_3392;
        class_630 class_6307 = class_5912.field_3397;
        Dance.turn(class_6302, f15, -f13 * 0.55f, f14 * 0.6f, f);
        Dance.turn(class_6303, f12, f13, f14, f);
        Dance.turn(class_6304, f16, f20 + f13, f18, f);
        Dance.turn(class_6305, f17, f21 + f13, f19, f);
        Dance.turn(class_6306, f22, f13 * 0.26f, f24, f);
        Dance.turn(class_6307, f23, f13 * 0.26f, f25, f);
        float f28 = f11 - 0.54f * f5;
        class_6302.field_3657 += f10 * f;
        class_6302.field_3656 += f28 * f;
        class_6303.field_3657 += f10 * f;
        class_6303.field_3656 += f28 * f;
        float f29 = 5.0f * (1.0f - (float)Math.cos(f13));
        float f30 = 5.0f * Choreo.s(f13);
        class_6304.field_3657 += (f10 + f29) * f;
        class_6305.field_3657 += (f10 - f29) * f;
        class_6304.field_3655 += f30 * f;
        class_6305.field_3655 -= f30 * f;
        class_6304.field_3656 += (f28 - 5.0f * f14) * f;
        class_6305.field_3656 += (f28 + 5.0f * f14) * f;
        class_6306.field_3657 += f10 * f;
        class_6307.field_3657 += f10 * f;
        class_6306.field_3656 += f11 * f;
        class_6307.field_3656 += f11 * f;
    }

    static float pow4(float f) {
        return f * f * f * f;
    }
}

