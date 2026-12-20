/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_638
 */
package dusk.air;

import dusk.Atmosphere;
import dusk.air.Powder;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.class_243;
import net.minecraft.class_638;

public final class Settling {
    static final Spot[] recent = new Spot[1024];
    static class_638 world;

    static void set(class_638 class_6382) {
        if (class_6382 != world) {
            Arrays.fill(recent, null);
            world = class_6382;
        }
    }

    static int slot(int n, int n2) {
        return (n & 0x1F) + 32 * (n2 & 0x1F);
    }

    public static void placed(class_638 class_6382, int n, int n2, int n3) {
        Atmosphere atmosphere = Atmosphere.WEATHER;
        if (!(atmosphere.enabled() && atmosphere.ground.enabled() && atmosphere.mode.is("Snow"))) {
            return;
        }
        Settling.set(class_6382);
        Settling.recent[Settling.slot((int)n, (int)n3)] = new Spot(n, n2, n3, System.nanoTime());
        for (Powder.Cap cap : Powder.caps) {
            if (cap == null || cap.x != n || cap.z != n3 || !(cap.y >= (float)n2) || !(cap.y <= (float)(n2 + 1))) continue;
            cap.born = Powder.now;
        }
    }

    static float age(float f, float f2) {
        return Math.min(1.0f, Math.max(0.0f, (f - 0.55f) * (0.055f + 0.075f * f2)));
    }

    static ByteBuffer fill(ByteBuffer byteBuffer, int n, int n2, long l, float f) {
        byteBuffer.limit(4384).position(288);
        for (int i = 0; i < 1024; ++i) {
            Spot spot = recent[i];
            float f2 = 1.0f;
            if (spot != null) {
                float f3 = Settling.age((float)(l - spot.start) * 1.0E-9f, f);
                if (f3 >= 1.0f) {
                    Settling.recent[i] = null;
                } else if (Math.abs(spot.x - n) < 16 && Math.abs(spot.z - n2) < 16) {
                    f2 = (float)spot.y * 2.0f + f3;
                }
            }
            byteBuffer.putFloat(f2);
        }
        return byteBuffer.flip();
    }

    public static ByteBuffer uniforms(ByteBuffer byteBuffer, class_243 class_2432, class_638 class_6382) {
        Settling.set(class_6382);
        return Settling.fill(byteBuffer, (int)Math.floor(class_2432.field_1352), (int)Math.floor(class_2432.field_1350), System.nanoTime(), Atmosphere.WEATHER.intensity.floatValue());
    }

    record Spot(int x, int y, int z, long start) {
    }
}

