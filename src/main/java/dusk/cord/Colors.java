/*
 * Decompiled with CFR 0.152.
 */
package dusk.cord;

public final class Colors {
    private Colors() {
    }

    public static int a(int c) {
        return c >>> 24;
    }

    public static int r(int c) {
        return c >> 16 & 0xFF;
    }

    public static int g(int c) {
        return c >> 8 & 0xFF;
    }

    public static int b(int c) {
        return c & 0xFF;
    }

    public static int argb(int a, int r, int g, int b) {
        return Colors.clamp255(a) << 24 | Colors.clamp255(r) << 16 | Colors.clamp255(g) << 8 | Colors.clamp255(b);
    }

    public static int withAlpha(int c, int alpha) {
        return Colors.clamp255(alpha) << 24 | c & 0xFFFFFF;
    }

    public static int withAlpha(int c, float alpha) {
        return Colors.withAlpha(c, Math.round(alpha * 255.0f));
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        return Colors.argb(Math.round((float)Colors.a(c1) + (float)(Colors.a(c2) - Colors.a(c1)) * t), Math.round((float)Colors.r(c1) + (float)(Colors.r(c2) - Colors.r(c1)) * t), Math.round((float)Colors.g(c1) + (float)(Colors.g(c2) - Colors.g(c1)) * t), Math.round((float)Colors.b(c1) + (float)(Colors.b(c2) - Colors.b(c1)) * t));
    }

    public static int scale(int c, float f) {
        return Colors.argb(Colors.a(c), Math.round((float)Colors.r(c) * f), Math.round((float)Colors.g(c) * f), Math.round((float)Colors.b(c) * f));
    }

    public static float luma(int c) {
        return (0.2126f * (float)Colors.r(c) + 0.7152f * (float)Colors.g(c) + 0.0722f * (float)Colors.b(c)) / 255.0f;
    }

    public static int hsv(float h, float s, float v) {
        float b;
        float g;
        float r;
        h = (h % 360.0f + 360.0f) % 360.0f;
        float c = v * s;
        float x = c * (1.0f - Math.abs(h / 60.0f % 2.0f - 1.0f));
        float m = v - c;
        if (h < 60.0f) {
            r = c;
            g = x;
            b = 0.0f;
        } else if (h < 120.0f) {
            r = x;
            g = c;
            b = 0.0f;
        } else if (h < 180.0f) {
            r = 0.0f;
            g = c;
            b = x;
        } else if (h < 240.0f) {
            r = 0.0f;
            g = x;
            b = c;
        } else if (h < 300.0f) {
            r = x;
            g = 0.0f;
            b = c;
        } else {
            r = c;
            g = 0.0f;
            b = x;
        }
        return Colors.argb(255, Math.round((r + m) * 255.0f), Math.round((g + m) * 255.0f), Math.round((b + m) * 255.0f));
    }

    public static int shiftHue(int c, float degrees) {
        float min;
        float bf;
        float gf;
        if (degrees == 0.0f) {
            return c;
        }
        float rf = (float)Colors.r(c) / 255.0f;
        float max = Math.max(rf, Math.max(gf = (float)Colors.g(c) / 255.0f, bf = (float)Colors.b(c) / 255.0f));
        float d = max - (min = Math.min(rf, Math.min(gf, bf)));
        float h = d == 0.0f ? 0.0f : (max == rf ? 60.0f * ((gf - bf) / d % 6.0f) : (max == gf ? 60.0f * ((bf - rf) / d + 2.0f) : 60.0f * ((rf - gf) / d + 4.0f)));
        float s = max == 0.0f ? 0.0f : d / max;
        return Colors.withAlpha(Colors.hsv(h + degrees, s, max), Colors.a(c));
    }

    private static int clamp255(int v) {
        return v < 0 ? 0 : Math.min(255, v);
    }
}

