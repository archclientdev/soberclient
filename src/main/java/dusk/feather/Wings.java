/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_10192
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_4050
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  net.minecraft.class_765
 *  net.minecraft.class_9334
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 *  org.jspecify.annotations.Nullable
 */
package dusk.feather;

import dusk.Wardrobe;
import dusk.feather.IrisCompat;
import dusk.feather.WingDesign;
import dusk.feather.WingGeometry;
import dusk.feather.WingPalette;
import dusk.feather.WingRig;
import net.minecraft.class_10055;
import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4050;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_765;
import net.minecraft.class_9334;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class Wings {
    static final float ROOT_X = 1.6f;
    static final float ROOT_Y = 2.4f;
    static final float ROOT_Z = 2.25f;
    private static final WingRig RIG = new WingRig();
    private static final WingRig.Input INPUT = new WingRig.Input();
    private static final WingGeometry MESH = new WingGeometry();
    private static final WingPalette PALETTE = new WingPalette();
    private static final Vector3f ROOT = new Vector3f();
    private static final Vector3f V = new Vector3f();
    private static @Nullable WingDesign trying;
    private static long tryingUntil;
    private static boolean built;
    private static @Nullable WingDesign devDesign;
    private static float lastYaw;
    private static float yawRate;
    private static long lastYawNanos;
    private static final double[] DRAWN;
    private static final double[] MEASURED;
    private static long drawnNanos;

    private Wings() {
    }

    public static Wardrobe.Wings module() {
        return Wardrobe.WINGS;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean wears(class_10055 class_100552) {
        class_746 class_7462 = class_310.method_1551().field_1724;
        if (!Wings.module().enabled()) return false;
        if (class_7462 == null) return false;
        if (class_100552.field_53528 != class_7462.method_5628()) return false;
        if (class_100552.field_53333) return false;
        if (class_100552.field_53542) return false;
        if (class_100552.method_62613(class_4050.field_18078)) return false;
        if (false) return false;
        return true;
    }

    public static boolean hidesElytra(class_10055 class_100552) {
        return Wings.module().elytra.enabled() && Wings.wears(class_100552);
    }

    public static WingDesign shown() {
        if (devDesign != null) {
            return devDesign;
        }
        if (trying != null && System.nanoTime() < tryingUntil) {
            return trying;
        }
        return Wings.module().selected();
    }

    public static void tryOn(@Nullable WingDesign wingDesign) {
        trying = wingDesign;
        tryingUntil = System.nanoTime() + 400000000L;
    }

    public static WingRig rig() {
        return RIG;
    }

    public static void preview(WingRig.Mode mode, float f) {
        RIG.act(mode, f);
    }

    static WingGeometry update(class_10055 class_100552, int n) {
        Wardrobe.Wings wings = Wings.module();
        WingDesign wingDesign = Wings.shown();
        Wings.read(class_100552, wingDesign, wings);
        boolean bl = RIG.advance(INPUT);
        if (!bl && built) {
            return MESH;
        }
        built = true;
        boolean bl2 = Wings.covered(class_100552.field_53418);
        boolean bl3 = class_100552.field_53532 && class_100552.field_53520 != null && class_100552.field_53520.comp_1627() != null && !bl2;
        ROOT.set(1.6f, 2.4f, 2.25f + (bl2 ? 1.05f : 0.0f) + (bl3 ? 0.9f : 0.0f));
        float f = ((Double)wings.glow.get()).floatValue() * Wings.darkness(n);
        MESH.build(wingDesign, Wings.RIG.left, Wings.RIG.right, ROOT, wings.size(), PALETTE.of(wingDesign, wings.colour.get()), f, RIG.time());
        return MESH;
    }

    /*
     * Unable to fully structure code
     */
    private static void read(class_10055 var0, WingDesign var1_1, Wardrobe.Wings var2_2) {
        var3_3 = class_310.method_1551();
        var4_4 = Wings.INPUT;
        var5_5 = var3_3.field_1687 == null ? null : var3_3.field_1687.method_8469(var0.field_53528);
        var6_6 = var5_5 == null ? class_243.field_1353 : var5_5.method_18798();
        v0 = var4_4.ground = var5_5 == null || var5_5.method_24828() != false;
        if (!(var5_5 instanceof class_746)) ** GOTO lbl-1000
        var7_7 = (class_746)var5_5;
        if (var7_7.method_31549().field_7479) {
            v1 = true;
        } else lbl-1000:
        // 2 sources

        {
            v1 = false;
        }
        var4_4.flying = v1;
        var4_4.sprint = var5_5 != null && var5_5.method_5624() != false;
        var4_4.vy = (float)var6_6.field_1351;
        var4_4.speed = (float)Math.hypot(var6_6.field_1352, var6_6.field_1350);
        var4_4.elytra = var0.field_53411;
        var4_4.water = var0.field_53458 != false || var0.field_53412 != false;
        var4_4.seated = var0.field_53413 != false || var0.method_62613(class_4050.field_18080) != false;
        var4_4.crouch = var0.field_53410;
        var4_4.hurt = var0.field_53460;
        var4_4.pitch = var0.field_53448;
        var4_4.walk = var0.field_53450;
        var4_4.walkSpeed = var0.field_53451;
        var4_4.restOpen = var2_2.restsOpen();
        var4_4.flapOnJump = var2_2.flapOnJump();
        var4_4.kind = var1_1.kind;
        var7_8 = (float)Math.toRadians(var0.field_53446);
        var8_9 = System.nanoTime();
        var10_10 = (float)(var8_9 - Wings.lastYawNanos) / 1.0E9f;
        if (Wings.lastYawNanos == 0L || var10_10 > 0.5f) {
            Wings.yawRate = 0.0f;
            Wings.lastYaw = var7_8;
            Wings.lastYawNanos = var8_9;
        } else if (var10_10 > 5.0E-4f) {
            var11_11 = (float)Math.IEEEremainder(var7_8 - Wings.lastYaw, 6.283185307179586);
            Wings.yawRate += (var11_11 / var10_10 - Wings.yawRate) * Math.min(1.0f, var10_10 * 12.0f);
            Wings.lastYaw = var7_8;
            Wings.lastYawNanos = var8_9;
        }
        var4_4.yawRate = Wings.yawRate;
    }

    private static float darkness(int n) {
        class_638 class_6382 = class_310.method_1551().field_1687;
        float f = (float)class_765.method_24186((int)n) / 15.0f;
        float f2 = (float)class_765.method_24187((int)n) / 15.0f;
        float f3 = class_6382 == null ? 1.0f : (class_6382.method_8597().comp_642() ? 1.0f - (float)class_6382.method_8594() / 11.0f : 0.0f);
        float f4 = Math.max(f, f2 * Math.max(0.0f, Math.min(1.0f, f3)));
        return 1.0f - 0.7f * f4;
    }

    private static boolean covered(class_1799 class_17992) {
        class_10192 class_101922 = (class_10192)class_17992.method_58694(class_9334.field_54196);
        return class_101922 != null && class_101922.comp_3174() == class_1304.field_6174 && !class_17992.method_31574(class_1802.field_8833) && !class_17992.method_57826(class_9334.field_54197);
    }

    static void emitSurface(WingGeometry wingGeometry, class_4587.class_4665 class_46652, class_4588 class_45882, int n, int n2) {
        int n3 = wingGeometry.quads();
        for (int i = 0; i < n3; ++i) {
            if ((wingGeometry.passes[i] & 1) == 0) continue;
            for (int j = 0; j < 4; ++j) {
                int n4 = i * 4 + j;
                class_45882.method_56824(class_46652, wingGeometry.pos[n4 * 3] / 16.0f, wingGeometry.pos[n4 * 3 + 1] / 16.0f, wingGeometry.pos[n4 * 3 + 2] / 16.0f).method_39415(wingGeometry.colour[n4] | 0xFF000000).method_22913(wingGeometry.uv[n4 * 2], wingGeometry.uv[n4 * 2 + 1]).method_22922(n2).method_60803(n).method_60831(class_46652, wingGeometry.nrm[n4 * 3], wingGeometry.nrm[n4 * 3 + 1], wingGeometry.nrm[n4 * 3 + 2]);
            }
        }
    }

    static boolean emitGlow(WingGeometry wingGeometry, class_4587.class_4665 class_46652, class_4588 class_45882) {
        int n = wingGeometry.quads();
        boolean bl = false;
        for (int i = 0; i < n; ++i) {
            int n2;
            int n3;
            if ((wingGeometry.passes[i] & 2) == 0 || (n3 = (wingGeometry.light[n2 = i * 4] | wingGeometry.light[n2 + 1] | wingGeometry.light[n2 + 2] | wingGeometry.light[n2 + 3]) >>> 24) <= 2) continue;
            bl = true;
            for (int j = 0; j < 8; ++j) {
                int n4 = n2 + (j < 4 ? j : (8 - j) % 4);
                class_45882.method_56824(class_46652, wingGeometry.pos[n4 * 3] / 16.0f, wingGeometry.pos[n4 * 3 + 1] / 16.0f, wingGeometry.pos[n4 * 3 + 2] / 16.0f).method_39415(wingGeometry.light[n4]).method_22913(wingGeometry.uv[n4 * 2], wingGeometry.uv[n4 * 2 + 1]).method_22922(class_4608.field_21444).method_60803(0xF000F0).method_60831(class_46652, wingGeometry.nrm[n4 * 3], wingGeometry.nrm[n4 * 3 + 1], wingGeometry.nrm[n4 * 3 + 2]);
            }
        }
        return bl;
    }

    static boolean glows(WingGeometry wingGeometry) {
        int n = wingGeometry.quads();
        for (int i = 0; i < n; ++i) {
            if ((wingGeometry.passes[i] & 2) == 0 || wingGeometry.light[i * 4] >>> 24 <= 2) continue;
            return true;
        }
        return false;
    }

    static void drawn(class_10055 class_100552, Matrix4f matrix4f, WingGeometry wingGeometry) {
        if (IrisCompat.drawing()) {
            return;
        }
        class_243 class_2432 = class_310.method_1551().field_1773.method_19418().method_71156();
        for (int i = 0; i < 4; ++i) {
            float[] fArray = i < 2 ? wingGeometry.tips : wingGeometry.shoulders;
            int n = i & 1;
            matrix4f.transformPosition(V.set(fArray[n * 3] / 16.0f, fArray[n * 3 + 1] / 16.0f, fArray[n * 3 + 2] / 16.0f));
            double d = (double)Wings.V.x + class_2432.field_1352;
            double d2 = (double)Wings.V.y + class_2432.field_1351;
            double d3 = (double)Wings.V.z + class_2432.field_1350;
            if (Math.abs(d - class_100552.field_53325) > 6.0 || Math.abs(d2 - class_100552.field_53326) > 6.0 || Math.abs(d3 - class_100552.field_53327) > 6.0) {
                return;
            }
            Wings.MEASURED[i * 3] = d;
            Wings.MEASURED[i * 3 + 1] = d2;
            Wings.MEASURED[i * 3 + 2] = d3;
        }
        System.arraycopy(MEASURED, 0, DRAWN, 0, 12);
        Wings.DRAWN[12] = Wings.module().size();
        drawnNanos = System.nanoTime();
    }

    public static boolean drawn(double[] dArray) {
        if (drawnNanos == 0L || System.nanoTime() - drawnNanos > 250000000L) {
            return false;
        }
        System.arraycopy(DRAWN, 0, dArray, 0, DRAWN.length);
        return true;
    }

    static {
        DRAWN = new double[13];
        MEASURED = new double[12];
    }
}

