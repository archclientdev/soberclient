/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.gui;

public final class Drift {
    public static int cols(int n) {
        return n >= 300 ? 2 : 1;
    }

    public static int rows(int n, int n2) {
        int n3 = Drift.cols(n2);
        return (n + n3 - 1) / n3;
    }

    public static int row(int n, int n2) {
        return n / Drift.cols(n2);
    }

    public static int left(int n, int n2, int n3) {
        return n + n2 % Drift.cols(n3) * (n3 / Drift.cols(n3));
    }

    public static int width(int n) {
        return n / Drift.cols(n);
    }

    public static boolean hover(boolean bl, int n, int n2, int n3, int n4) {
        return bl && n >= Drift.left(n3, n2, n4) && n < Drift.left(n3, n2, n4) + Drift.width(n4);
    }

    public static float drift(float f, double d, int n, int n2) {
        return f + (float)((double)n * (n2 == 0 ? 0.012 * Math.sin(d * 0.61) : 0.015 * Math.sin(d * 0.94) + 0.003 * Math.sin(d * 1.88)));
    }

    public static int mono(int n) {
        int n2 = ((n >> 16 & 0xFF) * 3 + (n >> 8 & 0xFF) * 6 + (n & 0xFF)) / 10;
        return n & 0xFF000000 | n2 * 65793;
    }
}

