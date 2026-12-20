/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.render;

public record Color(int r, int g, int b, int a) {
    public static final Color WHITE = new Color(255, 255, 255, 255);

    public Color withAlpha(int n) {
        return new Color(this.r, this.g, this.b, Math.max(0, Math.min(255, n)));
    }

    public Color scaleAlpha(double d) {
        return this.withAlpha((int)((double)this.a * Math.max(0.0, Math.min(1.0, d))));
    }

    public Color lerp(Color color, double d) {
        return new Color((int)((double)this.r + (double)(color.r - this.r) * d), (int)((double)this.g + (double)(color.g - this.g) * d), (int)((double)this.b + (double)(color.b - this.b) * d), (int)((double)this.a + (double)(color.a - this.a) * d));
    }

    public int packed() {
        return (this.a & 0xFF) << 24 | (this.r & 0xFF) << 16 | (this.g & 0xFF) << 8 | this.b & 0xFF;
    }

    public static Color fromPacked(int n) {
        return new Color(n >> 16 & 0xFF, n >> 8 & 0xFF, n & 0xFF, n >>> 24);
    }

    public Color scaleRgb(double d) {
        return new Color(Color.clamp((double)this.r * d), Color.clamp((double)this.g * d), Color.clamp((double)this.b * d), this.a);
    }

    public float[] toHsv() {
        float f;
        float f2 = (float)this.r / 255.0f;
        float f3 = (float)this.g / 255.0f;
        float f4 = (float)this.b / 255.0f;
        float f5 = Math.max(f2, Math.max(f3, f4));
        float f6 = f5 - (f = Math.min(f2, Math.min(f3, f4)));
        float f7 = f6 == 0.0f ? 0.0f : (f5 == f2 ? (f3 - f4) / f6 % 6.0f : (f5 == f3 ? (f4 - f2) / f6 + 2.0f : (f2 - f3) / f6 + 4.0f));
        if ((f7 /= 6.0f) < 0.0f) {
            f7 += 1.0f;
        }
        float f8 = f5 == 0.0f ? 0.0f : f6 / f5;
        return new float[]{f7, f8, f5};
    }

    public static Color fromHsv(float f, float f2, float f3, int n) {
        float f4;
        float f5;
        float f6 = (f - (float)Math.floor(f)) * 6.0f;
        float f7 = Math.max(0.0f, Math.min(1.0f, f2));
        float f8 = Math.max(0.0f, Math.min(1.0f, f3));
        int n2 = (int)Math.floor(f6);
        float f9 = f6 - (float)n2;
        float f10 = f8 * (1.0f - f7);
        float f11 = f8 * (1.0f - f7 * f9);
        float f12 = f8 * (1.0f - f7 * (1.0f - f9));
        return new Color(Math.round(f5 * 255.0f), Math.round(f4 * 255.0f), Math.round((switch (n2 % 6) {
            case 0 -> {
                f5 = f8;
                f4 = f12;
                yield f10;
            }
            case 1 -> {
                f5 = f11;
                f4 = f8;
                yield f10;
            }
            case 2 -> {
                f5 = f10;
                f4 = f8;
                yield f12;
            }
            case 3 -> {
                f5 = f10;
                f4 = f11;
                yield f8;
            }
            case 4 -> {
                f5 = f12;
                f4 = f10;
                yield f8;
            }
            default -> {
                f5 = f8;
                f4 = f10;
                yield f11;
            }
        }) * 255.0f), n);
    }

    public static Color rainbow(double d, double d2, float f, float f2, int n) {
        double d3 = (double)System.currentTimeMillis() / 1000.0 * d2 + d;
        return Color.fromHsv((float)(d3 - Math.floor(d3)), f, f2, n);
    }

    private static int clamp(double d) {
        return (int)Math.max(0.0, Math.min(255.0, d));
    }
}

