/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_638
 */
package dusk.air;

import dusk.Atmosphere;
import dusk.air.WeatherParticles;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2902;
import net.minecraft.class_638;

public final class Powder {
    static final int N = 21;
    static final Cap[] caps = new Cap[441];
    static final Puff[] dust = new Puff[320];
    static final Random rng = new Random();
    static float now;
    static float scan;
    static int index;
    static class_638 world;
    static float variant;

    static void reset() {
        Arrays.fill(caps, null);
        Arrays.fill(dust, null);
        world = null;
        scan = -1.0f;
    }

    static float rand() {
        return rng.nextFloat();
    }

    static float clamp(float f) {
        return Math.min(1.0f, Math.max(0.0f, f));
    }

    static float growth(Cap cap, float f) {
        return Powder.clamp((now - cap.born) * (0.08f + 0.14f * f) * (0.75f + cap.seed * 0.55f));
    }

    static void burst(Cap cap, double d, double d2, boolean bl) {
        float f = (float)Math.atan2((double)cap.z + 0.5 - d2, (double)cap.x + 0.5 - d);
        for (int i = 0; i < (bl ? 8 : 23); ++i) {
            float f2 = bl ? f + (Powder.rand() - 0.5f) * 1.8f : Powder.rand() * 6.283f;
            boolean bl2 = i % 3 == 0;
            float f3 = (0.6f + Powder.rand() * 1.8f) * (bl ? 1.9f : 1.0f) * (bl2 ? 0.42f : 1.0f);
            Powder.dust[Powder.index++ % Powder.dust.length] = new Puff((double)cap.x + 0.18 + (double)Powder.rand() * 0.64, (double)cap.y + 0.06, (double)cap.z + 0.18 + (double)Powder.rand() * 0.64, (float)Math.cos(f2) * f3, bl2 ? 0.24f + Powder.rand() * 0.52f : 0.6f + Powder.rand() * 2.6f, (float)Math.sin(f2) * f3, now, bl2 ? 1.05f + Powder.rand() * 0.6f : 0.42f + Powder.rand() * 0.44f, bl2 ? 0.32f + Powder.rand() * 0.35f : 0.025f + Powder.rand() * 0.065f, bl2);
            index %= dust.length;
        }
    }

    public static void blast(double d, double d2, double d3, float f) {
        if (world == null) {
            return;
        }
        double d4 = Math.min(5.0, Math.max(2.4, (double)f * 0.8));
        for (Cap cap : caps) {
            double d5;
            double d6;
            double d7;
            if (cap == null || !(now - cap.born > 0.25f) || !((d7 = (double)cap.x + 0.5 - d) * d7 + (d6 = (double)cap.y - d2) * d6 + (d5 = (double)cap.z + 0.5 - d3) * d5 < d4 * d4)) continue;
            Powder.burst(cap, d, d3, true);
            cap.born = now + 0.55f;
        }
    }

    static int hash(int n, int n2) {
        int n3 = n * 73856093 + n2 * 19349663 + 931547;
        n3 = (n3 ^ n3 >>> 16) * 73244475;
        return n3 ^ n3 >>> 16;
    }

    static boolean peak(int n, int n2) {
        int n3 = Powder.hash(n, n2);
        for (int i = -2; i <= 2; ++i) {
            for (int j = -2; j <= 2; ++j) {
                if (i * i + j * j > 5 || Powder.hash(n + i, n2 + j) <= n3) continue;
                return false;
            }
        }
        return true;
    }

    static void sample(int n, int n2, float f) {
        float f2;
        int n3 = Math.floorMod(n, 21) * 21 + Math.floorMod(n2, 21);
        Cap cap = caps[n3];
        if (cap != null && (cap.x != n || cap.z != n2)) {
            cap = null;
            Powder.caps[n3] = null;
        }
        if (!world.method_33598(n, n2)) {
            Powder.caps[n3] = null;
            return;
        }
        int n4 = world.method_8624(class_2902.class_2903.field_13197, n, n2);
        class_2338 class_23382 = new class_2338(n, n4, n2);
        class_2680 class_26802 = world.method_8320(class_23382);
        if (class_26802.method_26204() != class_2246.field_10477) {
            class_23382 = new class_2338(n, --n4, n2);
            class_26802 = world.method_8320(class_23382);
        }
        boolean bl = class_26802.method_26204() == class_2246.field_10477;
        float f3 = f2 = bl ? (float)n4 + (float)((Integer)class_26802.method_11654((class_2769)class_2741.field_12536)).intValue() * 0.125f : (float)(n4 + 1);
        if (cap != null && (f2 != cap.y || bl != cap.real)) {
            if ((f2 < cap.y || cap.real && !bl) && now > cap.born + 0.18f) {
                Powder.burst(cap, 0.0, 0.0, false);
            }
            cap = null;
            Powder.caps[n3] = null;
        }
        int n5 = n * 73856093 ^ n2 * 19349663;
        n5 = (n5 ^ n5 >>> 16) * 73244475;
        n5 ^= n5 >>> 16;
        if (!(bl || !((float)(n5 & 0xFFFF) / 65536.0f >= f) && class_26802.method_26206((class_1922)world, class_23382, class_2350.field_11036))) {
            if (cap != null && class_26802.method_26215() && now > cap.born + 0.18f) {
                Powder.burst(cap, 0.0, 0.0, false);
            }
            Powder.caps[n3] = null;
            return;
        }
        if (cap == null) {
            Powder.caps[n3] = cap = new Cap();
            cap.x = n;
            cap.z = n2;
            cap.y = f2;
            cap.real = bl;
            cap.pile = Powder.peak(n, n2);
            cap.seed = (float)(n5 >>> 16) / 65536.0f;
            cap.born = now - (bl ? 1.8f : 0.0f);
        }
    }

    static void emit(float f, float f2, float f3, float f4, int n, float f5, float f6, float f7) {
        WeatherParticles.emit(f, f2, f3, f4, n, f5, n == 7 ? variant : 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.91f * f7, 0.965f * f7, f7, f6, 0.0f, 0.0f, 0.0f, 0.0f);
    }

    static void draw(class_638 class_6382, double d, double d2, double d3, float f, float f2) {
        float f3;
        float f4;
        float f5;
        Atmosphere atmosphere = Atmosphere.WEATHER;
        if (!(atmosphere.enabled() && atmosphere.ground.enabled() && "Snow".equals(atmosphere.mode.get()))) {
            if (world != null) {
                Powder.reset();
            }
            return;
        }
        if (world != class_6382 || f < now) {
            Powder.reset();
            world = class_6382;
        }
        now = f;
        float f6 = atmosphere.coverage.floatValue();
        float f7 = atmosphere.intensity.floatValue();
        if (f >= scan) {
            scan = f + 0.05f;
            for (int i = -10; i <= 10; ++i) {
                for (int j = -10; j <= 10; ++j) {
                    Powder.sample((int)Math.floor(d) + i, (int)Math.floor(d3) + j, f6);
                }
            }
        }
        for (Puff object : dust) {
            if (object == null || (f5 = (f4 = f - object.born) / object.life) >= 1.0f) continue;
            f3 = object.vy * f4 - (object.cloud ? 0.21f : 5.8f) * f4 * f4;
            Powder.emit((float)(object.x - d) + object.vx * f4, (float)(object.y - d2) + f3, (float)(object.z - d3) + object.vz * f4, object.radius * (object.cloud ? 0.34f + f5 : 1.0f - f5 * f5), object.cloud ? 8 : 9, 0.0f, (1.0f - f5) * (object.cloud ? 0.31f : 1.0f), f2);
        }
        for (Cap cap : caps) {
            float f8;
            float f9;
            if (cap == null || (f9 = Powder.clamp((100.0f - (f4 = (float)((double)cap.x + 0.5 - d)) * f4 - (f5 = (float)((double)cap.z + 0.5 - d3)) * f5 - (f3 = (float)((double)cap.y - d2) + 0.004f) * f3) / 32.0f)) == 0.0f || f3 > 0.12f || !cap.pile || (f8 = Powder.clamp((now - cap.born - 0.95f) * (0.055f + 0.075f * f7))) < 0.025f) continue;
            float f10 = (0.125f + 0.12f * cap.seed) * f8;
            float f11 = f9 * Powder.clamp(f8 * 4.0f);
            variant = cap.seed;
            Powder.emit(f4, f3, f5, 0.495f, 7, f10, f11, f2);
        }
    }

    static final class Cap {
        int x;
        int z;
        float y;
        float born;
        float seed;
        boolean real;
        boolean pile;

        Cap() {
        }
    }

    record Puff(double x, double y, double z, float vx, float vy, float vz, float born, float life, float radius, boolean cloud) {
    }
}

