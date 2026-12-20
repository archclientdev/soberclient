/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1684
 *  net.minecraft.class_1937
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_310
 *  net.minecraft.class_3417
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package dusk;

import dev.sober.setting.BoolSetting;
import dusk.Dusk;
import dusk.Fullbright;
import dusk.Panorama;
import java.util.Collections;
import java.util.Properties;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.class_1684;
import net.minecraft.class_1937;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_310;
import net.minecraft.class_3417;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class Landing {
    public static final BoolSetting burst = new BoolSetting("Impact Burst", "A small ring of sparks when your pearl lands.", true);
    public static final BoolSetting sound = new BoolSetting("Impact Sound", "A soft amethyst chime on landing.", true);
    static boolean loading;
    static final Set<class_1684> played;

    public static void load(Properties properties) {
        Fullbright.load(properties);
        loading = true;
        try {
            burst.set(Boolean.parseBoolean(properties.getProperty("pearl.burst", "true")));
            sound.set(Boolean.parseBoolean(properties.getProperty("pearl.sound", "true")));
        }
        finally {
            loading = false;
        }
    }

    public static void save(Properties properties) {
        Fullbright.save(properties);
        properties.setProperty("pearl.burst", ((Boolean)burst.get()).toString());
        properties.setProperty("pearl.sound", ((Boolean)sound.get()).toString());
    }

    public static int decode(int n, int n2) {
        return n2 == 3 ? Math.max(0, n - 3) : Panorama.decode(n, n2);
    }

    public static int encode(int n, int n2) {
        return n2 == 3 ? n + 3 : Panorama.encode(n, n2);
    }

    public static void hit(class_1684 class_16842, double d, double d2, double d3, boolean bl) {
        class_638 class_6382;
        class_1937 class_19372;
        block11: {
            block10: {
                class_19372 = class_16842.method_73183();
                if (!(class_19372 instanceof class_638)) break block10;
                class_6382 = (class_638)class_19372;
                if (Dusk.mode(3) >= 0) break block11;
            }
            return;
        }
        class_19372 = class_310.method_1551();
        class_746 class_7462 = class_19372.field_1724;
        if (class_7462 == null || class_6382 != class_19372.field_1687 || class_16842.method_24921() != class_7462) {
            return;
        }
        if (bl) {
            double d4;
            double d5;
            double d6 = class_7462.method_23317() - d;
            if (d6 * d6 + (d5 = class_7462.method_23318() - d2) * d5 + (d4 = class_7462.method_23321() - d3) * d4 > 9.0) {
                return;
            }
            d = class_7462.method_23317();
            d2 = class_7462.method_23318();
            d3 = class_7462.method_23321();
        }
        if (!played.add(class_16842)) {
            return;
        }
        if (((Boolean)sound.get()).booleanValue()) {
            class_7462.method_5783(class_3417.field_26980, 0.55f, 1.35f);
        }
        if (((Boolean)burst.get()).booleanValue()) {
            for (int i = 0; i < 16; ++i) {
                double d7 = (double)i * Math.PI / 8.0;
                double d8 = Math.cos(d7);
                double d9 = Math.sin(d7);
                class_6382.method_8406((class_2394)class_2398.field_11207, d + 0.23 * d8, d2 + 0.16, d3 + 0.23 * d9, 0.115 * d8, 0.045 + 0.025 * (double)(i % 3), 0.115 * d9);
            }
        }
    }

    static {
        played = Collections.newSetFromMap(new WeakHashMap());
        burst.onChanged(bl -> {
            if (!loading) {
                Dusk.save();
            }
        });
        sound.onChanged(bl -> {
            if (!loading) {
                Dusk.save();
            }
        });
    }
}

