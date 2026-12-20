/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_3532
 */
package dusk.festive;

import dusk.festive.HatDesign;
import net.minecraft.class_10055;
import net.minecraft.class_3532;

final class HatMotion {
    float leanX;
    float leanZ;
    private float speedX;
    private float speedZ;
    private float droop = 1.0f;
    private float droopSpeed;
    float bob;
    private float bobSpeed;
    float time;
    private long last;
    private boolean started;
    private HatDesign design = HatDesign.SANTA;
    private float lastYaw;
    private float lastPitch;
    private double lastX;
    private double lastY;
    private double lastZ;
    private float velX;
    private float velY;
    private float velZ;
    private float turn;
    private float nod;

    HatMotion() {
    }

    boolean update(class_10055 class_100552, boolean bl, HatDesign hatDesign) {
        float f;
        float f2;
        boolean bl2;
        long l = System.nanoTime();
        float f3 = (float)(l - this.last) / 1.0E9f;
        if (this.started && f3 < 8.0E-4f && hatDesign == this.design) {
            return false;
        }
        this.last = l;
        float f4 = class_100552.field_53446 + class_100552.field_53447;
        float f5 = class_100552.field_53448;
        double d = class_100552.field_53325 - this.lastX;
        double d2 = class_100552.field_53326 - this.lastY;
        double d3 = class_100552.field_53327 - this.lastZ;
        boolean bl3 = bl2 = d * d + d2 * d2 + d3 * d3 > 16.0;
        if (!this.started || hatDesign != this.design || f3 > 0.5f || bl2) {
            this.started = true;
            this.design = hatDesign;
            this.nod = 0.0f;
            this.turn = 0.0f;
            this.velZ = 0.0f;
            this.velY = 0.0f;
            this.velX = 0.0f;
            this.lastX = class_100552.field_53325;
            this.lastY = class_100552.field_53326;
            this.lastZ = class_100552.field_53327;
            this.lastYaw = f4;
            this.lastPitch = f5;
            this.droop = 1.0f;
            this.bobSpeed = 0.0f;
            this.bob = 0.0f;
            this.speedZ = 0.0f;
            this.speedX = 0.0f;
            this.droopSpeed = 0.0f;
            this.leanX = this.restX(f5);
            this.leanZ = this.restZ(f5);
            return true;
        }
        f3 = Math.min(f3, 0.05f);
        this.time += f3;
        float f6 = 1.0f - (float)Math.exp(-f3 * 18.0f);
        this.velX += ((float)(d / (double)f3) - this.velX) * f6;
        this.velY += ((float)(d2 / (double)f3) - this.velY) * f6;
        this.velZ += ((float)(d3 / (double)f3) - this.velZ) * f6;
        this.turn += ((float)Math.toRadians(class_3532.method_15393((float)(f4 - this.lastYaw))) / f3 - this.turn) * f6;
        this.nod += ((float)Math.toRadians(f5 - this.lastPitch) / f3 - this.nod) * f6;
        this.lastX = class_100552.field_53325;
        this.lastY = class_100552.field_53326;
        this.lastZ = class_100552.field_53327;
        this.lastYaw = f4;
        this.lastPitch = f5;
        float f7 = HatMotion.clamp(this.velX, 12.0f);
        float f8 = HatMotion.clamp(this.velY, 30.0f);
        float f9 = HatMotion.clamp(this.velZ, 12.0f);
        float f10 = HatMotion.clamp(this.turn, 14.0f);
        float f11 = HatMotion.clamp(this.nod, 10.0f);
        double d4 = Math.toRadians(f4);
        float f12 = (float)(-Math.sin(d4) * (double)f7 + Math.cos(d4) * (double)f9);
        float f13 = (float)(-Math.cos(d4) * (double)f7 - Math.sin(d4) * (double)f9);
        boolean bl4 = hatDesign.cone();
        float f14 = bl4 ? 1.0f : (hatDesign == HatDesign.BEANIE ? 0.45f : 0.18f);
        float f15 = bl ? Math.max(0.3f, Math.min(1.5f, 1.0f + f8 * 0.085f)) : 1.0f;
        float f16 = this.restX(f5) * this.droop;
        float f17 = this.restZ(f5) * this.droop;
        if (bl) {
            f17 += (f12 * 0.11f + f11 * 0.09f) * f14;
            f16 += (-f13 * 0.11f + f10 * 0.15f) * f14;
        }
        f16 = Math.max(-2.0f, Math.min(2.0f, f16));
        f17 = Math.max(-1.6f, Math.min(2.4f, f17));
        float f18 = f2 = bl ? Math.max(-1.6f, Math.min(1.6f, f8 * 0.22f)) : 0.0f;
        if (!bl) {
            this.leanX = f16;
            this.leanZ = f17;
            this.droop = 1.0f;
            this.bob = 0.0f;
            return true;
        }
        float f19 = bl4 ? 46.0f : (f = hatDesign == HatDesign.BEANIE ? 90.0f : 150.0f);
        float f20 = bl4 ? 3.6f : (hatDesign == HatDesign.BEANIE ? 5.2f : 9.0f);
        int n = Math.max(1, (int)Math.ceil(f3 * 120.0f));
        float f21 = f3 / (float)n;
        for (int i = 0; i < n; ++i) {
            this.speedX += (f * (f16 - this.leanX) - f20 * this.speedX) * f21;
            this.speedZ += (f * (f17 - this.leanZ) - f20 * this.speedZ) * f21;
            this.leanX += this.speedX * f21;
            this.leanZ += this.speedZ * f21;
            this.droopSpeed += (60.0f * (f15 - this.droop) - 6.0f * this.droopSpeed) * f21;
            this.droop += this.droopSpeed * f21;
            this.bobSpeed += (110.0f * (f2 - this.bob) - 7.0f * this.bobSpeed) * f21;
            this.bob += this.bobSpeed * f21;
        }
        return true;
    }

    private float restX(float f) {
        return switch (this.design) {
            case HatDesign.SANTA -> 0.5f;
            case HatDesign.FROST -> -0.45f;
            case HatDesign.ELF -> 0.16f;
            default -> 0.0f;
        };
    }

    private float restZ(float f) {
        float f2 = -((float)Math.sin(Math.toRadians(f)));
        return switch (this.design) {
            case HatDesign.SANTA -> 1.45f + f2 * 0.85f;
            case HatDesign.FROST -> 1.35f + f2 * 0.85f;
            case HatDesign.ELF -> 1.05f + f2 * 0.75f;
            case HatDesign.BEANIE -> f2 * 0.35f;
            default -> f2 * 0.06f;
        };
    }

    void kick(float f, float f2, float f3) {
        this.speedX += f;
        this.speedZ += f2;
        this.droopSpeed += f3;
        this.bobSpeed += f3 * 9.0f;
    }

    private static float clamp(float f, float f2) {
        return Math.max(-f2, Math.min(f2, f));
    }
}

