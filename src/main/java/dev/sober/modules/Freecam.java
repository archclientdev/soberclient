/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10185
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_5498
 */
package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Cameras;
import net.minecraft.class_10185;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_5498;

public class Freecam
extends Module {
    private static final class_10185 SNEAKING = new class_10185(false, false, false, false, false, true, false);
    private final Setting<Integer> speed = this.add(new IntSetting("Speed", "Flying speed in blocks per second. Use the mouse wheel to change it while active.", 20, 1, 200));
    private final Setting<Boolean> scrollSpeed = this.add(new BoolSetting("Scroll Speed", "Change the speed with the mouse wheel while flying.", true));
    private final Setting<Boolean> lookDirection = this.add(new BoolSetting("Fly Where You Look", "Moving forward also goes up or down with your view.", false));
    private final Setting<Integer> smoothness = this.add(new IntSetting("Smoothness", "0 stops instantly, higher values glide a little.", 0, 0, 10));
    private final Setting<Boolean> showAll = this.add(new BoolSetting("Show All Chunks", "Renders every loaded chunk, also behind walls, so nothing pops in while flying.", true));
    private final Setting<Boolean> sneak = this.add(new BoolSetting("Sneak", "Your player sneaks while the camera flies around.", true));
    private final Setting<Boolean> hands = this.add(new BoolSetting("Show Hands", "Keeps your hands and what you hold, like totems, on screen while the camera flies.", true));
    private class_243 pos = class_243.field_1353;
    private class_243 velocity = class_243.field_1353;
    private float yaw;
    private float pitch;
    private long lastFrame;
    private long enabledAt;
    private class_5498 previous;
    private boolean previousCulling = true;

    public Freecam() {
        super("Freecam", "Fly the camera freely while your player stays where it is.", Category.BASE_FINDING);
    }

    @Override
    public void onEnable() {
        Cameras.exclusive(this);
        if (Freecam.mc.field_1724 == null) {
            this.setEnabledSilently(false);
        } else {
            this.pos = Freecam.mc.field_1724.method_33571();
            this.velocity = class_243.field_1353;
            this.lastFrame = 0L;
            this.enabledAt = System.nanoTime();
            this.yaw = Freecam.mc.field_1724.method_36454();
            this.pitch = Freecam.mc.field_1724.method_36455();
            this.previous = Freecam.mc.field_1690.method_31044();
            Freecam.mc.field_1690.method_31043(class_5498.field_26665);
            if (this.showAll.get().booleanValue()) {
                this.previousCulling = Freecam.mc.field_1730;
                Freecam.mc.field_1730 = false;
            }
            if (Freecam.mc.field_1769 != null) {
                Freecam.mc.field_1769.method_3292();
            }
        }
    }

    @Override
    public void onDisable() {
        if (this.previous != null) {
            Freecam.mc.field_1690.method_31043(this.previous);
        }
        this.previous = null;
        if (this.showAll.get().booleanValue()) {
            Freecam.mc.field_1730 = this.previousCulling;
        }
        if (Freecam.mc.field_1769 != null) {
            Freecam.mc.field_1769.method_3292();
        }
    }

    @Override
    public void onGameLeft() {
        this.setEnabled(false);
    }

    public class_243 update() {
        double d;
        long l = System.nanoTime();
        double d2 = this.lastFrame == 0L ? 0.0 : Math.min(0.1, (double)(l - this.lastFrame) / 1.0E9);
        this.lastFrame = l;
        class_243 class_2432 = class_243.field_1353;
        if (Freecam.mc.field_1755 == null) {
            class_243 class_2433;
            double d3;
            d = Freecam.axis(Freecam.mc.field_1690.field_1894.method_1434(), Freecam.mc.field_1690.field_1881.method_1434());
            double d4 = Freecam.axis(Freecam.mc.field_1690.field_1913.method_1434(), Freecam.mc.field_1690.field_1849.method_1434());
            double d5 = Freecam.axis(Freecam.mc.field_1690.field_1903.method_1434(), Freecam.mc.field_1690.field_1832.method_1434());
            double d6 = Math.toRadians(this.yaw);
            double d7 = Math.sin(d6);
            double d8 = Math.cos(d6);
            if (this.lookDirection.get().booleanValue()) {
                d3 = Math.toRadians(this.pitch);
                double d9 = Math.cos(d3);
                class_2433 = new class_243(-d7 * d9 * d + d8 * d4, -Math.sin(d3) * d + d5, d8 * d9 * d + d7 * d4);
            } else {
                class_2433 = new class_243(-d7 * d + d8 * d4, d5, d8 * d + d7 * d4);
            }
            if (class_2433.method_1027() > 1.0) {
                class_2433 = class_2433.method_1029();
            }
            d3 = this.speed.get().intValue();
            if (Freecam.mc.field_1690.field_1867.method_1434()) {
                d3 *= 2.0;
            }
            class_2432 = class_2433.method_1021(d3);
        }
        if (this.smoothness.get() == 0) {
            this.velocity = class_2432;
        } else {
            d = 30.0 / (double)this.smoothness.get().intValue();
            this.velocity = this.velocity.method_1019(class_2432.method_1020(this.velocity).method_1021(1.0 - Math.exp(-d * d2)));
            if (class_2432.method_1027() == 0.0 && this.velocity.method_1027() < 1.0E-4) {
                this.velocity = class_243.field_1353;
            }
        }
        this.pos = this.pos.method_1019(this.velocity.method_1021(d2));
        return this.pos;
    }

    private static double axis(boolean bl, boolean bl2) {
        return bl == bl2 ? 0.0 : (bl ? 1.0 : -1.0);
    }

    public void turn(double d, double d2) {
        this.yaw += (float)d * 0.15f;
        this.pitch = class_3532.method_15363((float)(this.pitch + (float)d2 * 0.15f), (float)-90.0f, (float)90.0f);
    }

    public boolean scroll(double d) {
        if (!this.scrollSpeed.get().booleanValue()) {
            return false;
        }
        int n = this.speed.get() >= 40 ? 5 : (this.speed.get() >= 10 ? 2 : 1);
        this.speed.set(this.speed.get() + (int)Math.signum(d) * n);
        return true;
    }

    public float hint() {
        if (!this.isActive()) {
            return 0.0f;
        }
        float f = Math.min(1.0f, (float)(System.nanoTime() - this.enabledAt) / 1.0E9f / 0.2f);
        float f2 = 1.0f - f;
        return 1.0f - f2 * f2 * f2;
    }

    public class_10185 frozenInput() {
        return this.sneak.get() != false ? SNEAKING : class_10185.field_54098;
    }

    public boolean showsHands() {
        return this.isActive() && this.hands.get() != false;
    }

    public float yaw() {
        return this.yaw;
    }

    public float pitch() {
        return this.pitch;
    }

    @Override
    public String getInfoString() {
        return String.valueOf(this.speed.get()) + " b/s";
    }
}

