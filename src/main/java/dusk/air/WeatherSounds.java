/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1101
 *  net.minecraft.class_1113
 *  net.minecraft.class_1113$class_1114
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_3419
 *  net.minecraft.class_5819
 *  net.minecraft.class_638
 */
package dusk.air;

import dusk.Atmosphere;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1101;
import net.minecraft.class_1113;
import net.minecraft.class_2902;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_5819;
import net.minecraft.class_638;

public final class WeatherSounds {
    private static final class_3414 RAIN = WeatherSounds.event("rain");
    private static final class_3414 SNOW = WeatherSounds.event("snow");
    private static final class_3414 FIRE = WeatherSounds.event("rain");
    private static final class_3414 WIND = WeatherSounds.event("wind");
    private static final class_3414 THUNDER = WeatherSounds.event("thunder");
    private static final List<Loop> retiring = new ArrayList<Loop>();
    private static final List<Loop> oneShots = new ArrayList<Loop>();
    private static final List<PendingThunder> pending = new ArrayList<PendingThunder>();
    private static class_638 level;
    private static Loop bed;
    private static Loop wind;
    private static String playingMode;
    private static long ticks;
    private static int generation;
    private static float exposure;
    private static boolean active;

    private WeatherSounds() {
    }

    private static class_3414 event(String string) {
        return class_3414.method_47908((class_2960)Atmosphere.id("weather." + string));
    }

    /*
     * Enabled aggressive block sorting
     */
    public static void tick(class_310 class_3102) {
        if (!WeatherSounds.allowed(class_3102)) {
            WeatherSounds.stop();
            return;
        }
        if (level != class_3102.field_1687) {
            WeatherSounds.stop();
            level = class_3102.field_1687;
            exposure = WeatherSounds.exposure(class_3102);
        }
        active = true;
        ++ticks;
        String string = (String)Atmosphere.WEATHER.mode.get();
        if (!string.equals(playingMode)) {
            if (bed != null) {
                WeatherSounds.retire(bed);
            }
            bed = null;
            playingMode = string;
            WeatherSounds.cancelThunder(class_3102);
        }
        if (ticks % 5L == 1L) {
            exposure += (WeatherSounds.exposure(class_3102) - exposure) * 0.3f;
        }
        float f = Atmosphere.WEATHER.volume.floatValue() * exposure;
        float f2 = Math.clamp(Atmosphere.WEATHER.intensity.floatValue(), 0.1f, 2.0f);
        float f3 = Math.clamp(Atmosphere.WEATHER.wind.floatValue(), 0.0f, 2.0f);
        boolean bl = string.equals("Rain") && Atmosphere.WEATHER.storm.enabled();
        class_3414 class_34142 = switch (string) {
            case "Snow" -> SNOW;
            case "Fire" -> FIRE;
            default -> RAIN;
        };
        bed = WeatherSounds.ensure(class_3102, bed, class_34142);
        float f4 = string.equals("Snow") ? 0.4f : (string.equals("Fire") ? 0.72f : 0.85f);
        bed.target(f * f4 * (0.35f + 0.4f * f2), 1.0f);
        float f5 = f * (0.045f + f3 * 0.1f + (bl ? 0.17f : 0.0f));
        wind = WeatherSounds.ensure(class_3102, wind, WIND);
        wind.target(f5, 0.9f + f3 * 0.05f);
        WeatherSounds.clean(class_3102, retiring);
        WeatherSounds.clean(class_3102, oneShots);
        if (!bl) {
            WeatherSounds.cancelThunder(class_3102);
            return;
        }
        int n = pending.size() - 1;
        while (n >= 0) {
            PendingThunder pendingThunder = pending.get(n);
            if (ticks >= pendingThunder.due) {
                pending.remove(n);
                if (oneShots.size() < 4) {
                    float f6 = (float)(1.0 / (1.0 + pendingThunder.distance / 180.0));
                    Loop loop = new Loop(THUNDER, false, Atmosphere.WEATHER.volume.floatValue() * f6 * (0.4f + 0.6f * exposure), 0.9f + (float)Math.random() * 0.13f);
                    oneShots.add(loop);
                    class_3102.method_1483().method_4873((class_1113)loop);
                }
            }
            --n;
        }
    }

    public static void thunder(double d) {
        class_310 class_3102 = class_310.method_1551();
        if (!(active && level == class_3102.field_1687 && WeatherSounds.allowed(class_3102) && Atmosphere.WEATHER.storm.enabled() && Atmosphere.WEATHER.mode.is("Rain") && Double.isFinite(d) && pending.size() < 6)) {
            return;
        }
        d = Math.max(0.0, d);
        long l = Math.clamp((long)Math.ceil(d / 343.0 * 20.0), 1, 80);
        pending.add(new PendingThunder(ticks + l, d));
    }

    public static void stop() {
        if (!active && level == null && bed == null && wind == null && retiring.isEmpty() && oneShots.isEmpty() && pending.isEmpty()) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        active = false;
        ++generation;
        if (bed != null) {
            bed.finish(class_3102);
        }
        if (wind != null) {
            wind.finish(class_3102);
        }
        for (Loop loop : retiring) {
            loop.finish(class_3102);
        }
        for (Loop loop : oneShots) {
            loop.finish(class_3102);
        }
        retiring.clear();
        oneShots.clear();
        pending.clear();
        wind = null;
        bed = null;
        level = null;
        playingMode = "";
        ticks = 0L;
        exposure = 1.0f;
    }

    public static int ownedVoices() {
        return (bed != null && !bed.method_4793() ? 1 : 0) + (wind != null && !wind.method_4793() ? 1 : 0) + (int)retiring.stream().filter(loop -> !loop.method_4793()).count() + (int)oneShots.stream().filter(loop -> !loop.method_4793()).count();
    }

    public static int pendingThunder() {
        return pending.size();
    }

    private static boolean allowed(class_310 class_3102) {
        return false;
    }

    private static float exposure(class_310 class_3102) {
        int n;
        if (class_3102.field_1724.method_5869()) {
            return 0.035f;
        }
        int n2 = class_3102.field_1724.method_31477();
        int n3 = class_3102.field_1687.method_8624(class_2902.class_2903.field_13197, n2, n = class_3102.field_1724.method_31479());
        double d = (double)n3 - class_3102.field_1724.method_23320();
        if (d <= 0.0) {
            return 1.0f;
        }
        return (float)(0.28 * Math.clamp(1.0 - d / 20.0, 0.0, 1.0));
    }

    private static void cancelThunder(class_310 class_3102) {
        pending.clear();
        for (Loop loop : oneShots) {
            loop.finish(class_3102);
        }
        oneShots.clear();
    }

    private static Loop ensure(class_310 class_3102, Loop loop, class_3414 class_34142) {
        if (loop != null && !loop.method_4793() && (ticks - loop.createdAt < 40L || class_3102.method_1483().method_4877((class_1113)loop))) {
            return loop;
        }
        if (loop != null) {
            loop.finish(class_3102);
        }
        Loop loop2 = new Loop(class_34142, true, 0.0f, 1.0f);
        class_3102.method_1483().method_4873((class_1113)loop2);
        return loop2;
    }

    private static void retire(Loop loop) {
        loop.retiring = true;
        loop.target(0.0f, 1.0f);
        retiring.add(loop);
    }

    private static void clean(class_310 class_3102, List<Loop> list) {
        list.removeIf(loop -> {
            if (!loop.method_4793() && (ticks - loop.createdAt < 40L || class_3102.method_1483().method_4877((class_1113)loop))) {
                return false;
            }
            loop.finish(class_3102);
            return true;
        });
    }

    static {
        playingMode = "";
        exposure = 1.0f;
    }

    private static final class Loop
    extends class_1101 {
        private final class_638 owner = level;
        private final int ownerGeneration = generation;
        private final long createdAt = ticks;
        private final boolean continuous;
        private final float oneShotGain;
        private float targetVolume;
        private float targetPitch;
        private boolean retiring;
        private int age;

        Loop(class_3414 class_34142, boolean bl, float f, float f2) {
            super(class_34142, class_3419.field_15252, class_5819.method_43047());
            this.continuous = this.field_5446 = bl;
            this.oneShotGain = f / Math.max(0.001f, Atmosphere.WEATHER.volume.floatValue());
            this.field_5451 = 0;
            this.field_18936 = true;
            this.field_5440 = class_1113.class_1114.field_5478;
            this.field_5449 = 0.0;
            this.field_5450 = 0.0;
            this.field_5439 = 0.0;
            this.field_5442 = this.targetVolume = f;
            this.field_5441 = this.targetPitch = f2;
        }

        void target(float f, float f2) {
            this.targetVolume = Math.clamp(f, 0.0f, 1.0f);
            this.targetPitch = Math.clamp(f2, 0.5f, 2.0f);
        }

        public boolean method_4785() {
            return this.continuous;
        }

        public boolean method_26273() {
            class_310 class_3102 = class_310.method_1551();
            return !this.method_4793() && active && this.ownerGeneration == generation && this.owner == class_3102.field_1687 && WeatherSounds.allowed(class_3102) && (this.continuous || Atmosphere.WEATHER.storm.enabled() && Atmosphere.WEATHER.mode.is("Rain"));
        }

        public void method_16896() {
            class_310 class_3102 = class_310.method_1551();
            ++this.age;
            if (!this.method_26273() || !this.continuous && this.age > 320) {
                this.finish(class_3102);
                return;
            }
            if (!this.continuous) {
                this.targetVolume = this.oneShotGain * Atmosphere.WEATHER.volume.floatValue();
            }
            this.field_5442 += (this.targetVolume - this.field_5442) * 0.13f;
            this.field_5441 += (this.targetPitch - this.field_5441) * 0.1f;
            if (this.retiring && this.field_5442 < 0.001f) {
                this.finish(class_3102);
            }
        }

        void finish(class_310 class_3102) {
            this.method_24876();
            class_3102.method_1483().method_4870((class_1113)this);
        }
    }

    private record PendingThunder(long due, double distance) {
    }
}

