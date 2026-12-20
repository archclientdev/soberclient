/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  it.unimi.dsi.fastutil.ints.Int2ObjectMap
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_2350
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3726
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_4184
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.jspecify.annotations.Nullable
 */
package dusk.wave;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dusk.Wave;
import dusk.wave.GroundHeights;
import dusk.wave.ShockwaveGpu;
import dusk.wave.ShockwaveMath;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

public final class Shockwaves {
    static final int MAX_WAVES = 48;
    static final int GRID = 64;
    private static final double FALL_LEAST = 0.6;
    private static final double FALL_MOST = 6.0;
    private static final double STEP_DISTANCE = 1.6666666666666667;
    private static final double OTHERS_RANGE = 48.0;
    static final List<ShockwaveMath.Ring> waves = new ArrayList<ShockwaveMath.Ring>();
    private static final GroundHeights GROUND = new GroundHeights();
    private static final Int2ObjectMap<Footing> footings = new Int2ObjectOpenHashMap();
    private static @Nullable class_638 lastLevel;
    static double clock;
    private static long lastFrame;
    private static boolean framed;
    static final Matrix4f viewProj;
    static final Matrix4f inverse;
    static float focal;
    static double camX;
    static double camY;
    static double camZ;
    static @Nullable GpuBufferSlice fog;
    static boolean shaders;
    static int originX;
    static int originZ;
    static int baseY;
    static final float[] tops;
    static final float[] sinks;
    static final float[] shines;
    static final float[] hues;
    private static final float[] weights;
    static int boxX0;
    static int boxZ0;
    static int boxX1;
    static int boxZ1;
    static float deepest;
    static float highest;
    static boolean moving;
    private static double frozenAge;
    private static boolean demo;
    private static double lastDemo;
    private static float demoFall;
    private static boolean watchAll;
    private static String lastError;

    private Shockwaves() {
    }

    public static void onLand(class_1297 class_12972, double d) {
        class_310 class_3102 = class_310.method_1551();
        if (class_12972 != class_3102.field_1724 || !Wave.SHOCKWAVE.enabled() || class_12972.method_7325()) {
            return;
        }
        Shockwaves.land(class_12972.method_23317(), class_12972.method_23318(), class_12972.method_23321(), d);
    }

    public static void onStep(class_1297 class_12972) {
        class_310 class_3102 = class_310.method_1551();
        if (class_12972 != class_3102.field_1724 || !class_12972.method_24828() || !Wave.SHOCKWAVE.enabled() || !Wave.SHOCKWAVE.steps.enabled() || class_12972.method_7325()) {
            return;
        }
        Shockwaves.step(class_12972.method_23317(), class_12972.method_23318(), class_12972.method_23321());
    }

    public static void onBlast(class_243 class_2432, float f) {
        class_310 class_3102 = class_310.method_1551();
        Wave wave = Wave.SHOCKWAVE;
        if (!wave.enabled() || !wave.blasts.enabled() || class_3102.field_1687 == null || class_3102.field_1724 == null || class_3102.field_1724.method_73189().method_1025(class_2432) > 2304.0) {
            return;
        }
        double d = Shockwaves.ground(class_3102.field_1687, class_2432, (double)f + 2.0);
        if (Double.isNaN(d)) {
            return;
        }
        float f2 = Math.clamp(f / 4.0f, 0.5f, 1.6f);
        Shockwaves.spawn(new ShockwaveMath.Ring(class_2432.field_1352, class_2432.field_1350, d, clock, wave.size.floatValue() * (5.0f + 5.0f * f2), wave.strength.floatValue() * (0.2f + 0.09f * f2), Shockwaves.hue(), 2));
    }

    static void land(double d, double d2, double d3, double d4) {
        if (d4 < 0.6) {
            return;
        }
        Wave wave = Wave.SHOCKWAVE;
        float f = (float)Math.clamp((d4 - 0.6) / 5.4, 0.0, 1.0);
        float f2 = wave.size.floatValue() * (3.4f + 7.0f * f);
        float f3 = wave.strength.floatValue() * (0.16f + 0.14f * f);
        Shockwaves.spawn(new ShockwaveMath.Ring(d, d3, d2, clock, f2, f3, Shockwaves.hue(), 0));
    }

    static void step(double d, double d2, double d3) {
        Shockwaves.spawn(new ShockwaveMath.Ring(d, d3, d2, clock, 1.25f, Wave.SHOCKWAVE.strength.floatValue() * 0.07f, Shockwaves.hue(), 1));
    }

    public static void previewLand(class_1309 class_13092, double d) {
        Shockwaves.land(class_13092.method_23317(), class_13092.method_23318(), class_13092.method_23321(), d);
    }

    public static void previewStep(class_1309 class_13092, double d, double d2) {
        Shockwaves.step(class_13092.method_23317() + d, class_13092.method_23318(), class_13092.method_23321() + d2);
    }

    public static void previewBlast(class_1309 class_13092, double d, double d2) {
        Wave wave = Wave.SHOCKWAVE;
        Shockwaves.spawn(new ShockwaveMath.Ring(class_13092.method_23317() + d, class_13092.method_23321() + d2, class_13092.method_23318(), clock, wave.size.floatValue() * 10.0f, wave.strength.floatValue() * 0.29f, Shockwaves.hue(), 2));
    }

    private static void spawn(ShockwaveMath.Ring ring) {
        if (waves.size() >= 48) {
            waves.removeFirst();
        }
        waves.add(ring);
    }

    private static float hue() {
        return ThreadLocalRandom.current().nextFloat();
    }

    private static double ground(class_638 class_6382, class_243 class_2432, double d) {
        class_3965 class_39652 = class_6382.method_17742(new class_3959(class_2432, class_2432.method_1031(0.0, -d, 0.0), class_3959.class_3960.field_17558, class_3959.class_242.field_1347, class_3726.method_16194()));
        if (class_39652.method_17783() != class_239.class_240.field_1332 || class_39652.method_17780() != class_2350.field_11036) {
            return Double.NaN;
        }
        return class_39652.method_17784().field_1351;
    }

    private static void watchOthers(class_310 class_3102, class_638 class_6382) {
        Wave wave = Wave.SHOCKWAVE;
        if (!wave.others.enabled() && !watchAll || class_3102.field_1724 == null) {
            footings.clear();
            return;
        }
        int n = 0;
        if (watchAll) {
            for (Object object : class_6382.method_18112()) {
                if (!(object instanceof class_1309)) continue;
                class_1309 class_13092 = (class_1309)object;
                if (object == class_3102.field_1724) continue;
                Shockwaves.watch(class_3102.field_1724, class_13092, wave.steps.enabled());
                ++n;
            }
        } else {
            for (Object object : class_6382.method_18456()) {
                if (object == class_3102.field_1724) continue;
                Shockwaves.watch(class_3102.field_1724, (class_1309)object, wave.steps.enabled());
                ++n;
            }
        }
        if (footings.size() > n) {
            footings.values().removeIf(footing -> !footing.seen);
        }
        for (Object object : footings.values()) {
            object.seen = false;
        }
    }

    private static void watch(class_746 class_7462, class_1309 class_13092, boolean bl) {
        boolean bl2;
        Footing footing = (Footing)footings.get(class_13092.method_5628());
        if (footing == null) {
            footings.put(class_13092.method_5628(), (Object)new Footing(class_13092));
            return;
        }
        footing.seen = true;
        if (class_13092.field_6012 == footing.tick) {
            return;
        }
        footing.tick = class_13092.field_6012;
        double d = class_13092.method_23317();
        double d2 = class_13092.method_23318();
        double d3 = class_13092.method_23321();
        boolean bl3 = class_13092.method_24828();
        boolean bl4 = bl2 = class_13092.method_5756((class_1657)class_7462) || class_13092.method_7325() || class_13092.method_5765() || class_13092.method_5799() || class_13092.method_6128() || class_13092.method_5858((class_1297)class_7462) > 2304.0;
        if (!bl3) {
            footing.peak = footing.grounded ? d2 : Math.max(footing.peak, d2);
            footing.walked = 0.0;
        } else if (!footing.grounded) {
            if (!bl2) {
                Shockwaves.land(d, d2, d3, footing.peak - d2);
            }
            footing.walked = 0.0;
        } else {
            double d4 = d - footing.x;
            double d5 = d3 - footing.z;
            footing.walked += Math.sqrt(d4 * d4 + d5 * d5);
            if (footing.walked > 1.6666666666666667) {
                footing.walked -= 1.6666666666666667;
                if (bl && !bl2) {
                    Shockwaves.step(d, d2, d3);
                }
            }
        }
        footing.grounded = bl3;
        footing.x = d;
        footing.z = d3;
    }

    public static void clear() {
        waves.clear();
        footings.clear();
        GROUND.clear();
        moving = false;
    }

    public static void beginFrame(class_4184 class_41842, Matrix4fc matrix4fc, Matrix4fc matrix4fc2, GpuBufferSlice gpuBufferSlice) {
        framed = Wave.SHOCKWAVE.enabled();
        if (!framed) {
            return;
        }
        viewProj.set(matrix4fc2).mul(matrix4fc);
        viewProj.invert(inverse);
        focal = matrix4fc2.m11();
        class_243 class_2432 = class_41842.method_71156();
        camX = class_2432.field_1352;
        camY = class_2432.field_1351;
        camZ = class_2432.field_1350;
        fog = gpuBufferSlice;
        shaders = false;
        if (!shaders || !waves.isEmpty()) {
            // empty if block
        }
    }

    public static void render(boolean bl) {
        block10: {
            if (bl != Shockwaves.cyberspace() || false) {
                return;
            }
            boolean bl2 = framed;
            framed = false;
            class_310 class_3102 = class_310.method_1551();
            class_638 class_6382 = class_3102.field_1687;
            if (class_6382 != lastLevel) {
                lastLevel = class_6382;
                Shockwaves.clear();
            }
            if (!bl2 || class_6382 == null) {
                if (!waves.isEmpty() || !footings.isEmpty()) {
                    Shockwaves.clear();
                }
                lastFrame = 0L;
                return;
            }
            long l = System.nanoTime();
            float f = lastFrame == 0L ? 0.0f : Math.min((float)(l - lastFrame) / 1.0E9f, 0.1f);
            lastFrame = l;
            if (frozenAge < 0.0 && !class_3102.method_1493()) {
                clock += (double)f;
            }
            Shockwaves.watchOthers(class_3102, class_6382);
            if (demo && class_3102.field_1724 != null && frozenAge < 0.0 && clock - lastDemo > 2.4) {
                lastDemo = clock;
                Shockwaves.land(class_3102.field_1724.method_23317(), class_3102.field_1724.method_23318(), class_3102.field_1724.method_23321(), demoFall);
            }
            double d = clock;
            waves.removeIf(ring -> !ring.alive(d));
            if (waves.isEmpty()) {
                moving = false;
                return;
            }
            GROUND.tick(l);
            try {
                Shockwaves.build(class_6382, d);
                if (moving) {
                    ShockwaveGpu.draw(class_3102);
                }
            }
            catch (Throwable throwable) {
                String string = throwable.toString();
                if (string.equals(lastError)) break block10;
                lastError = string;
                Wave.LOGGER.error("Sober shockwave failed", throwable);
            }
        }
    }

    private static boolean cyberspace() {
        return false;
    }

    static void build(class_638 class_6382, double d) {
        int n = (int)Math.floor(camX);
        int n2 = (int)Math.floor(camZ);
        originX = n - 32;
        originZ = n2 - 32;
        baseY = (int)Math.floor(camY);
        for (int i = boxZ0; i <= boxZ1; ++i) {
            int n3 = i * 64;
            Arrays.fill(tops, n3 + boxX0, n3 + boxX1 + 1, Float.NaN);
            Arrays.fill(sinks, n3 + boxX0, n3 + boxX1 + 1, 0.0f);
            Arrays.fill(shines, n3 + boxX0, n3 + boxX1 + 1, 0.0f);
            Arrays.fill(hues, n3 + boxX0, n3 + boxX1 + 1, 0.0f);
            Arrays.fill(weights, n3 + boxX0, n3 + boxX1 + 1, 0.0f);
        }
        boxZ0 = 64;
        boxX0 = 64;
        boxZ1 = -1;
        boxX1 = -1;
        for (ShockwaveMath.Ring ring : waves) {
            float f = ring.extent() + 1.0f;
            int n4 = Math.max((int)Math.floor(ring.x - (double)f) - originX, 0);
            int n5 = Math.min((int)Math.floor(ring.x + (double)f) - originX, 63);
            int n6 = Math.max((int)Math.floor(ring.z - (double)f) - originZ, 0);
            int n7 = Math.min((int)Math.floor(ring.z + (double)f) - originZ, 63);
            if (n4 > n5 || n6 > n7) continue;
            boxX0 = Math.min(boxX0, n4);
            boxZ0 = Math.min(boxZ0, n6);
            boxX1 = Math.max(boxX1, n5);
            boxZ1 = Math.max(boxZ1, n7);
            for (int i = n6; i <= n7; ++i) {
                int n8 = originZ + i;
                for (int j = n4; j <= n5; ++j) {
                    int n9 = originX + j;
                    int n10 = i * 64 + j;
                    float f2 = tops[n10];
                    if (Float.isNaN(f2)) {
                        f2 = GROUND.top((class_1922)class_6382, n9, n8, ring.floor);
                        if (Float.isNaN(f2)) continue;
                        Shockwaves.tops[n10] = f2;
                    }
                    double d2 = (double)n9 + 0.5;
                    double d3 = (double)n8 + 0.5;
                    float f3 = ShockwaveMath.sink(ring, d2, d3, f2, d);
                    float f4 = ShockwaveMath.shine(ring, d2, d3, f2, d);
                    int n11 = n10;
                    sinks[n11] = sinks[n11] + f3;
                    int n12 = n10;
                    shines[n12] = shines[n12] + f4;
                    float f5 = Math.abs(f3) + f4 * 0.05f;
                    if (!(f5 > weights[n10])) continue;
                    Shockwaves.weights[n10] = f5;
                    Shockwaves.hues[n10] = ShockwaveMath.turn(ring, d2, d3);
                }
            }
        }
        deepest = 0.0f;
        highest = 0.0f;
        moving = false;
        if (boxX1 < boxX0) {
            return;
        }
        for (int i = boxZ0; i <= boxZ1; ++i) {
            for (int j = boxX0; j <= boxX1; ++j) {
                float f;
                int n13 = i * 64 + j;
                Shockwaves.sinks[n13] = f = Math.clamp(sinks[n13], -0.25f, 0.45f);
                Shockwaves.shines[n13] = Math.min(shines[n13], 1.0f);
                deepest = Math.max(deepest, f);
                highest = Math.max(highest, -f);
                if (!(Math.abs(f) > 0.0015f) && !(shines[n13] > 0.01f)) continue;
                moving = true;
            }
        }
    }

    static {
        viewProj = new Matrix4f();
        inverse = new Matrix4f();
        tops = new float[4096];
        sinks = new float[4096];
        shines = new float[4096];
        hues = new float[4096];
        weights = new float[4096];
        boxX0 = 64;
        boxZ0 = 64;
        boxX1 = -1;
        boxZ1 = -1;
        Arrays.fill(tops, Float.NaN);
        frozenAge = -1.0;
        demoFall = 3.0f;
    }

    private static final class Footing {
        double x;
        double z;
        double peak;
        double walked;
        boolean grounded;
        int tick;
        boolean seen = true;

        Footing(class_1309 class_13092) {
            this.x = class_13092.method_23317();
            this.z = class_13092.method_23321();
            this.peak = class_13092.method_23318();
            this.grounded = class_13092.method_24828();
            this.tick = class_13092.field_6012;
        }
    }
}

