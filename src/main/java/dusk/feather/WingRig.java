/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.jspecify.annotations.Nullable
 */
package dusk.feather;

import dusk.feather.WingDesign;
import dusk.feather.WingPose;
import org.jspecify.annotations.Nullable;

public final class WingRig {
    private static final float DEG = (float)Math.PI / 180;
    private static final float STEP = 0.004166667f;
    private static final float TAU = (float)Math.PI * 2;
    private static final Preset TAKE_OFF = new Preset(2.3f, 36.0f, 16.0f, 20.0f, 2.0f, 0.32f, 0.9f, 14.0f, 0.12f, 0.44f);
    private static final Preset HOVER = new Preset(1.45f, 32.0f, 16.0f, 22.0f, 0.0f, 0.3f, 0.8f, 12.0f, 0.1f, 0.46f);
    private static final Preset CLIMB = new Preset(1.8f, 7.0f, 6.0f, 30.0f, 6.0f, 0.3f, 0.8f, 10.0f, 0.12f, 0.45f);
    private static final Preset LAZY = new Preset(1.05f, 16.0f, 24.0f, 10.0f, 14.0f, 0.12f, 0.5f, 6.0f, 0.05f, 0.5f);
    private static final Preset FLUTTER = new Preset(6.5f, 10.0f, 30.0f, 42.0f, 30.0f, 0.0f, 0.0f, 8.0f, 0.05f, 0.5f);
    private final Spring raise = new Spring(8.5f, 0.62f, 0.06981317f);
    private final Spring stroke = new Spring(7.5f, 0.72f, 0.06981317f);
    private final Spring twist = new Spring(8.0f, 0.8f, 0.0f);
    private final Spring fold = new Spring(8.8f, 0.86f, 1.0f);
    private final Spring sweep = new Spring(8.0f, 0.8f, 0.0f);
    private final Spring fan = new Spring(9.0f, 0.8f, 0.0f);
    private final Spring curl = new Spring(9.0f, 0.55f, 0.0f);
    private final Spring elbowBend = new Spring(8.0f, 0.8f, 0.0f);
    private final Spring wristBend = new Spring(8.0f, 0.8f, 0.0f);
    private final Spring billow = new Spring(10.0f, 0.5f, 0.0f);
    private final Spring turn = new Spring(6.0f, 0.6f, 0.0f);
    private final Spring lagRaise = new Spring(22.0f, 0.9f, 0.0f);
    private final Spring lagStroke = new Spring(22.0f, 0.9f, 0.0f);
    private float time;
    private float breath;
    private float still;
    private float airTime;
    private float nextShake = 9.0f;
    private float nextStretch = 28.0f;
    private float nextLazy = 10.0f;
    private float shake;
    private float stretch;
    private float phase = 0.75f;
    private float amp;
    private float beatsLeft;
    private @Nullable Preset beat;
    private boolean wasGround = true;
    private boolean wasHurt;
    private boolean settled;
    private float lastSpeed;
    private float lastRaise;
    private float lastStroke;
    private @Nullable Mode action;
    private float actionLeft;
    private long lastNanos;
    private @Nullable WingPose held;
    private float frozen = -1.0f;
    private int seed = 1;
    final WingPose left = new WingPose();
    final WingPose right = new WingPose();

    public float time() {
        return this.frozen >= 0.0f ? this.frozen : this.time;
    }

    public void act(Mode mode, float f) {
        this.action = mode;
        this.actionLeft = f;
        if (mode == Mode.FLAP) {
            this.beat(TAKE_OFF, Math.max(1, Math.round(f * WingRig.TAKE_OFF.hz)));
        }
    }

    void hold(@Nullable WingPose wingPose) {
        this.held = wingPose;
    }

    void freeze(float f) {
        this.frozen = f;
    }

    boolean advance(Input input) {
        float f;
        long l = System.nanoTime();
        float f2 = f = this.lastNanos == 0L ? 0.016666668f : (float)(l - this.lastNanos) / 1.0E9f;
        if (this.lastNanos != 0L && f < 5.0E-4f) {
            return false;
        }
        this.lastNanos = l;
        input.dt = f;
        this.update(input);
        return true;
    }

    void update(Input input) {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        float f7;
        float f8;
        Preset preset;
        float f9;
        float f10;
        float f11;
        float f12;
        float f13;
        boolean bl;
        boolean bl2 = !this.settled || input.dt > 0.5f;
        float f14 = Math.min(input.dt, 0.1f);
        this.settled = true;
        this.time += f14;
        boolean bl3 = input.kind == WingDesign.Kind.BUTTERFLY;
        boolean bl4 = input.kind == WingDesign.Kind.MEMBRANE;
        boolean bl5 = bl = !input.ground && !input.elytra && !input.water && !input.flying && !input.seated;
        if (bl) {
            if (this.wasGround && input.vy > 0.2f && input.flapOnJump) {
                this.beat(bl3 ? FLUTTER : TAKE_OFF, bl3 ? 6 : 2);
                this.phase = 0.72f;
            }
            this.airTime += f14;
        } else {
            if (!this.wasGround && input.ground && this.airTime > 0.35f) {
                this.raise.speed += 2.6f;
                this.fold.speed -= 1.8f;
                this.shake = Math.max(this.shake, 0.55f);
            }
            this.airTime = 0.0f;
        }
        this.wasGround = input.ground;
        if (input.hurt && !this.wasHurt) {
            this.fold.speed += 3.2f;
            this.raise.speed -= 1.5f;
            this.shake = Math.max(this.shake, 0.7f);
        }
        this.wasHurt = input.hurt;
        boolean bl6 = input.ground && input.speed < 0.02f && !input.crouch && !input.seated && !input.water;
        float f15 = this.still = bl6 ? this.still + f14 : 0.0f;
        if (bl6 && this.still > 2.0f) {
            this.nextShake -= f14;
            this.nextStretch -= f14;
            this.nextLazy -= f14;
            if (this.nextShake <= 0.0f) {
                this.shake = 1.0f;
                this.raise.speed += 0.9f;
                this.fold.speed -= 0.6f;
                this.nextShake = 7.0f + 8.0f * this.rand();
            }
            if (this.nextStretch <= 0.0f && !input.restOpen) {
                this.stretch = 1.0f;
                this.nextStretch = 26.0f + 18.0f * this.rand();
            }
            if (this.nextLazy <= 0.0f && input.restOpen) {
                this.beat(bl3 ? FLUTTER : LAZY, bl3 ? 4 : 1);
                this.phase = 0.6f;
                this.nextLazy = 7.0f + 8.0f * this.rand();
            }
        }
        this.shake = Math.max(0.0f, this.shake - f14 * 1.25f);
        this.stretch = Math.max(0.0f, this.stretch - f14 / 2.2f);
        float f16 = 0.0f;
        float f17 = 0.0f;
        float f18 = 0.0f;
        float f19 = 0.0f;
        float f20 = 0.0f;
        float f21 = 0.0f;
        boolean bl7 = input.restOpen;
        Mode mode = this.actionLeft > 0.0f ? this.action : null;
        this.actionLeft -= f14;
        if (mode == Mode.SPREAD) {
            bl7 = true;
        }
        if (input.elytra || mode == Mode.GLIDE) {
            f13 = input.elytra ? WingRig.smooth(35.0f, 70.0f, input.pitch) : 0.0f;
            f12 = WingRig.lerp(6.0f, -14.0f, f13) * ((float)Math.PI / 180);
            f11 = WingRig.lerp(7.0f, 12.0f, f13) * ((float)Math.PI / 180);
            f16 = -0.13962634f;
            f10 = WingRig.lerp(0.04f, 0.55f, f13);
            f18 = 0.35f * (1.0f - f13);
            f19 = 0.08f;
            f21 = -0.10471976f;
            if (input.elytra && (f9 = Math.max(0.0f, input.vy) * 8.0f + Math.max(0.0f, input.speed - this.lastSpeed) * 25.0f) > 0.12f && (this.beat == null || this.beatsLeft < 1.0f)) {
                this.beat(bl3 ? FLUTTER : CLIMB, 2);
            }
        } else if (input.flying) {
            f12 = 0.2443461f;
            f11 = (2.0f + Math.min(20.0f, input.speed * 30.0f)) * ((float)Math.PI / 180);
            f10 = 0.08f;
            f18 = 0.3f;
            if (this.beat == null || this.beatsLeft < 1.0f) {
                this.beat(bl3 ? FLUTTER : HOVER, 3);
            }
        } else if (bl && this.airTime > 0.22f) {
            f13 = WingRig.smooth(0.5f, 1.4f, -input.vy);
            f12 = WingRig.lerp(20.0f, 46.0f, f13) * ((float)Math.PI / 180);
            f11 = WingRig.lerp(10.0f, 26.0f, f13) * ((float)Math.PI / 180);
            f16 = WingRig.lerp(0.0f, 8.0f, f13) * ((float)Math.PI / 180);
            f10 = WingRig.lerp(0.1f, 0.04f, f13);
            f18 = WingRig.lerp(0.4f, 0.8f, f13);
            f19 = WingRig.lerp(0.05f, 0.14f, f13);
            f21 = -0.13962634f;
        } else if (input.water || input.seated) {
            f12 = 0.0f;
            f11 = 0.10471976f;
            f10 = 1.0f;
        } else if (input.crouch) {
            f12 = -0.05235988f;
            f11 = (float)Math.PI / 90;
            f16 = -0.08726646f;
            f10 = 1.0f;
        } else if (bl7 && mode != Mode.FOLD) {
            f13 = Math.min(1.0f, input.speed * 6.0f);
            f12 = WingRig.lerp(24.0f, 12.0f, f13) * ((float)Math.PI / 180);
            f11 = WingRig.lerp(14.0f, 22.0f, f13) * ((float)Math.PI / 180);
            f10 = WingRig.lerp(0.06f, 0.38f, f13);
            f17 = (float)Math.PI / 90;
            f18 = WingRig.lerp(0.25f, 0.0f, f13);
            f19 = 0.02f;
            f20 = 0.10471976f;
            f21 = -0.17453292f;
        } else {
            f12 = (float)(input.sprint ? -2 : -6) * ((float)Math.PI / 180);
            f11 = (float)(input.sprint ? 9 : 4) * ((float)Math.PI / 180);
            f16 = -0.06981317f;
            f10 = 1.0f;
            f18 = -0.2f;
        }
        if (bl3 && !input.elytra && !input.flying && !bl) {
            f13 = 0.5f + 0.5f * (float)Math.sin(this.time * 0.5f);
            if (bl7) {
                f12 = WingRig.lerp(28.0f, 36.0f, f13) * ((float)Math.PI / 180);
                f11 = WingRig.lerp(16.0f, 34.0f, f13) * ((float)Math.PI / 180);
            } else {
                f12 = WingRig.lerp(62.0f, 48.0f, f13) * ((float)Math.PI / 180);
                f11 = WingRig.lerp(72.0f, 52.0f, f13) * ((float)Math.PI / 180);
            }
            f10 = 0.0f;
        }
        if (this.stretch > 0.0f && !bl3) {
            f13 = (float)Math.sin(Math.PI * (double)Math.min(1.0f, (1.0f - this.stretch) * 1.15f));
            f10 = WingRig.lerp(f10, 0.3f, f13);
            f12 += 0.38397244f * f13;
            f11 += 0.17453292f * f13;
            f18 += 0.6f * f13;
        }
        this.breath += f14 * 0.23f;
        f13 = (float)Math.sin(this.breath * ((float)Math.PI * 2));
        f12 += (bl7 ? 2.4f : 1.1f) * ((float)Math.PI / 180) * f13;
        f10 -= (bl7 ? 0.02f : 0.012f) * (f13 + 1.0f);
        if (input.ground && input.walkSpeed > 0.05f) {
            f9 = (float)Math.sin(input.walk * 0.6662f * 2.0f) * Math.min(1.0f, input.walkSpeed);
            f12 += 0.038397245f * f9;
            f11 += 0.02617994f * f9;
        }
        float f22 = (preset = this.beat) != null && this.beatsLeft > 0.0f ? 1.0f : 0.0f;
        this.amp += (f22 - this.amp) * Math.min(1.0f, f14 * (f22 > this.amp ? 9.0f : 3.5f));
        if (preset != null && !bl3) {
            f10 = WingRig.lerp(f10, 0.05f, Math.max(f22, this.amp));
        }
        float f23 = WingRig.clamp(input.yawRate * 0.06f, -0.38f, 0.38f);
        if (bl2) {
            this.raise.value = f12;
            this.stroke.value = f11;
            this.twist.value = f16;
            this.fold.value = WingRig.clamp01(f10);
        }
        for (f8 = 0.0f; f8 < f14; f8 += 0.004166667f) {
            f7 = Math.min(0.004166667f, f14 - f8);
            this.raise.step(f12, f7);
            this.stroke.step(f11, f7);
            this.twist.step(f16, f7);
            this.fold.step(WingRig.clamp01(f10), f7);
            this.sweep.step(f17, f7);
            this.fan.step(f18, f7);
            this.curl.step(f19, f7);
            this.elbowBend.step(f20, f7);
            this.wristBend.step(f21, f7);
            this.turn.step(f23, f7);
        }
        f8 = 0.0f;
        f7 = 0.0f;
        float f24 = 0.0f;
        float f25 = 0.0f;
        float f26 = 0.0f;
        float f27 = 0.0f;
        if (preset != null && this.amp > 0.002f) {
            boolean bl8;
            this.phase += f14 * preset.hz;
            if (this.phase >= 1.0f) {
                this.phase -= 1.0f;
                this.beatsLeft -= 1.0f;
            }
            boolean bl9 = bl8 = this.phase < preset.down;
            if (bl8) {
                f6 = this.phase / preset.down;
                f5 = (float)Math.cos(Math.PI * (double)f6);
            } else {
                f6 = (this.phase - preset.down) / (1.0f - preset.down);
                f5 = -((float)Math.cos(Math.PI * (double)f6));
            }
            f4 = (float)Math.sin(Math.PI * (double)f6);
            f3 = this.amp;
            f8 = f3 * (preset.raise * f5 + preset.raiseAt) * ((float)Math.PI / 180);
            f7 = f3 * (preset.stroke * (0.8f * f5 + (bl8 ? -0.4f : 0.4f) * f4) + preset.strokeAt) * ((float)Math.PI / 180);
            f24 = bl8 ? 0.0f : f3 * preset.fold * f4;
            f25 = f3 * (bl8 ? -0.3f * f4 : preset.fan * f4);
            f26 = f3 * preset.twist * (bl8 ? f4 : -f4) * ((float)Math.PI / 180);
            f27 = f3 * preset.curl * (bl8 ? f4 : -0.5f * f4);
            f8 -= f3 * this.raise.value * 0.6f;
            f7 -= f3 * this.stroke.value * 0.6f;
        } else if (this.amp <= 0.002f) {
            this.beat = null;
            this.phase = 0.72f;
        }
        f5 = this.shake > 0.0f ? (float)Math.sin(Math.PI * (double)this.shake) : 0.0f;
        f6 = this.raise.value + f8;
        float f28 = this.stroke.value + f7;
        if (!bl2 && f14 > 0.0f) {
            f4 = (f6 - this.lastRaise) / f14;
            f3 = (f28 - this.lastStroke) / f14;
            for (f2 = 0.0f; f2 < f14; f2 += 0.004166667f) {
                f = Math.min(0.004166667f, f14 - f2);
                this.lagRaise.step(WingRig.clamp(f4 * 0.035f, -0.45f, 0.45f), f);
                this.lagStroke.step(WingRig.clamp(-f3 * 0.03f, -0.4f, 0.4f), f);
                this.billow.step(WingRig.clamp(-f3 * 0.06f, -0.8f, 0.8f) + (input.elytra ? 0.25f : 0.0f), f);
            }
        }
        this.lastRaise = f6;
        this.lastStroke = f28;
        this.lastSpeed = input.speed;
        for (int i = 0; i < 2; ++i) {
            WingPose wingPose = i == 0 ? this.left : this.right;
            f2 = i == 0 ? 1.0f : -1.0f;
            f = (float)Math.sin(this.time * 0.37f + (float)i * 2.1f) * 0.9f * ((float)Math.PI / 180);
            wingPose.raise = f6 + f;
            wingPose.stroke = f28 + f2 * this.turn.value + f * 0.6f;
            wingPose.twist = this.twist.value + f26;
            wingPose.fold = WingRig.clamp01(this.fold.value + f24 - f5 * 0.08f);
            wingPose.sweep = this.sweep.value;
            wingPose.fan = this.fan.value + f25 + f5 * 0.3f;
            wingPose.curl = this.curl.value + f27;
            wingPose.elbowBend = this.elbowBend.value;
            wingPose.wristBend = this.wristBend.value;
            wingPose.lagRaise = this.lagRaise.value;
            wingPose.lagStroke = this.lagStroke.value;
            wingPose.ruffle = f5 * (i == 0 ? 1.0f : 0.9f);
            float f29 = input.elytra || bl ? Math.min(1.0f, 0.4f + input.speed * 0.8f + Math.max(0.0f, -input.vy)) : (wingPose.flutter = input.flying ? 0.3f : 0.0f);
            wingPose.billow = bl4 ? this.billow.value : (bl3 ? this.billow.value * 0.4f : 0.0f);
            wingPose.clock = this.time + (float)i * 0.37f;
            if (this.held != null) {
                float f30 = wingPose.clock;
                wingPose.set(this.held);
                wingPose.clock = f30;
            }
            if (!(this.frozen >= 0.0f)) continue;
            wingPose.clock = this.frozen + (float)i * 0.37f;
        }
    }

    private void beat(Preset preset, int n) {
        if (this.beat != preset || this.amp < 0.05f) {
            this.phase = 0.72f;
        }
        this.beat = preset;
        this.beatsLeft = Math.max(this.beatsLeft, (float)n);
    }

    private float rand() {
        this.seed = this.seed * 1103515245 + 12345;
        return (float)(this.seed >>> 8 & 0xFFFF) / 65535.0f;
    }

    private static float smooth(float f, float f2, float f3) {
        float f4 = WingRig.clamp01((f3 - f) / (f2 - f));
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    private static float clamp(float f, float f2, float f3) {
        return f < f2 ? f2 : Math.min(f, f3);
    }

    private static float clamp01(float f) {
        return f < 0.0f ? 0.0f : Math.min(f, 1.0f);
    }

    private static float lerp(float f, float f2, float f3) {
        return f + (f2 - f) * f3;
    }

    private static final class Spring {
        final float omega;
        final float zeta;
        float value;
        float speed;

        Spring(float f, float f2, float f3) {
            this.omega = f;
            this.zeta = f2;
            this.value = f3;
        }

        void step(float f, float f2) {
            float f3 = this.omega * this.omega * (f - this.value) - 2.0f * this.zeta * this.omega * this.speed;
            this.speed += f3 * f2;
            this.value += this.speed * f2;
        }
    }

    public static enum Mode {
        SPREAD,
        FLAP,
        GLIDE,
        FOLD;

    }

    private record Preset(float hz, float raise, float raiseAt, float stroke, float strokeAt, float fold, float fan, float twist, float curl, float down) {
    }

    static final class Input {
        float dt;
        boolean ground = true;
        boolean elytra;
        boolean water;
        boolean flying;
        boolean crouch;
        boolean seated;
        boolean hurt;
        boolean sprint;
        float speed;
        float vy;
        float yawRate;
        float pitch;
        float walk;
        float walkSpeed;
        boolean restOpen;
        boolean flapOnJump = true;
        WingDesign.Kind kind = WingDesign.Kind.FEATHERS;

        Input() {
        }
    }
}

