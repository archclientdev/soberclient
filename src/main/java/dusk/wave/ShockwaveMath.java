/*
 * Decompiled with CFR 0.152.
 */
package dusk.wave;

public final class ShockwaveMath {
    public static final int LANDING = 0;
    public static final int STEP = 1;
    public static final int BLAST = 2;
    public static final float MAX_RISE = 0.25f;
    public static final float MAX_SINK = 0.45f;
    static final float FRONT_SPEED = 12.0f;
    static final float PERIOD = 0.4f;
    static final float DAMPING = 0.17f;
    static final float CALM = 0.35f;
    static final float FULL = 1.45f;
    static final float STEP_REACH = 1.25f;
    static final float STEP_PRESS = 0.045f;
    static final float STEP_RELEASE = 0.26f;
    static final float LEVEL_NEAR = 0.6f;
    static final float LEVEL_FAR = 2.1f;
    static final float GLOW_TIME = 0.4f;
    private static final float TAU = (float)Math.PI * 2;
    private static final float STEP_PEAK = ShockwaveMath.pressPeak();

    private ShockwaveMath() {
    }

    static float level(double d) {
        return 1.0f - ShockwaveMath.smoothstep(0.6f, 2.1f, (float)Math.abs(d));
    }

    public static float sink(Ring ring, double d, double d2, double d3, double d4) {
        float f = (float)(d4 - ring.born);
        if (f <= 0.0f) {
            return 0.0f;
        }
        float f2 = ShockwaveMath.distance(ring, d, d2);
        float f3 = ring.amplitude(f2);
        if (f3 <= 0.0f) {
            return 0.0f;
        }
        f3 *= ShockwaveMath.level(d3 - ring.floor);
        if (ring.kind == 1) {
            return f3 * ShockwaveMath.press(f);
        }
        float f4 = f - ring.arrival(f2);
        return f4 <= 0.0f ? 0.0f : f3 * ShockwaveMath.swing(f4);
    }

    public static float shine(Ring ring, double d, double d2, double d3, double d4) {
        float f = (float)(d4 - ring.born);
        if (f <= 0.0f) {
            return 0.0f;
        }
        float f2 = ShockwaveMath.distance(ring, d, d2);
        float f3 = ring.amplitude(f2);
        if (f3 <= 0.0f) {
            return 0.0f;
        }
        float f4 = Math.min(f3 / 0.12f, 1.0f) * ShockwaveMath.level(d3 - ring.floor);
        if (ring.kind == 1) {
            return f4 * 0.5f * ShockwaveMath.press(f);
        }
        float f5 = f - ring.arrival(f2);
        if (f5 <= 0.0f) {
            return 0.0f;
        }
        return f4 * ShockwaveMath.smoothstep(0.0f, 0.035f, f5) * (float)Math.exp(-f5 / 0.4f);
    }

    static float swing(float f) {
        return (float)(Math.sin((float)Math.PI * 2 * f / 0.4f) * Math.exp(-f / 0.17f));
    }

    static float press(float f) {
        return (float)((1.0 - Math.exp(-f / 0.045f)) * Math.exp(-f / 0.26f)) / STEP_PEAK;
    }

    private static float pressPeak() {
        double d = 0.045f;
        double d2 = 0.26f;
        double d3 = d * Math.log((d + d2) / d);
        return (float)((1.0 - Math.exp(-d3 / d)) * Math.exp(-d3 / d2));
    }

    public static float turn(Ring ring, double d, double d2) {
        double d3 = Math.atan2(d2 - ring.z, d - ring.x) / 6.2831854820251465;
        double d4 = d3 + (double)ring.hue;
        return (float)(d4 - Math.floor(d4));
    }

    static float distance(Ring ring, double d, double d2) {
        double d3 = d - ring.x;
        double d4 = d2 - ring.z;
        return (float)Math.sqrt(d3 * d3 + d4 * d4);
    }

    static float smoothstep(float f, float f2, float f3) {
        float f4 = Math.clamp((f3 - f) / (f2 - f), 0.0f, 1.0f);
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    public static final class Ring {
        public final double x;
        public final double z;
        public final double floor;
        public final double born;
        public final float reach;
        public final float depth;
        public final float hue;
        public final int kind;
        final float travel;

        public Ring(double d, double d2, double d3, double d4, float f, float f2, float f3, int n) {
            this.x = d;
            this.z = d2;
            this.floor = d3;
            this.born = d4;
            this.reach = Math.max(f, 0.5f);
            this.depth = f2;
            this.hue = f3;
            this.kind = n;
            this.travel = 2.0f * this.reach / 12.0f;
        }

        public float life() {
            return this.kind == 1 ? 1.3f : this.travel + 1.02f;
        }

        public boolean alive(double d) {
            return d - this.born < (double)this.life();
        }

        public float extent() {
            return this.kind == 1 ? 1.75f : this.reach;
        }

        public float front(float f) {
            if (this.kind == 1) {
                return 1.25f;
            }
            float f2 = Math.clamp(f / this.travel, 0.0f, 1.0f);
            return this.reach * (1.0f - (1.0f - f2) * (1.0f - f2));
        }

        float arrival(float f) {
            if (f >= this.reach) {
                return Float.POSITIVE_INFINITY;
            }
            return this.travel * (1.0f - (float)Math.sqrt(1.0f - f / this.reach));
        }

        float amplitude(float f) {
            if (this.kind == 1) {
                return this.depth * (1.0f - ShockwaveMath.smoothstep(0.3f, 1.25f, f));
            }
            if (f >= this.reach) {
                return 0.0f;
            }
            float f2 = f / this.reach;
            return this.depth * ShockwaveMath.smoothstep(0.35f, 1.45f, f) * (float)Math.pow(1.0f - f2 * f2, 1.2f);
        }
    }
}

