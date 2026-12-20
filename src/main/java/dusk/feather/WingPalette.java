/*
 * Decompiled with CFR 0.152.
 */
package dusk.feather;

import dusk.feather.WingDesign;

final class WingPalette {
    int root;
    int middle;
    int tip;
    int covert;
    int covertTip;
    int sheen;
    int glow;
    int bone;
    int claw;
    int spots;
    private int colour = 1;
    private WingDesign design;

    WingPalette() {
    }

    WingPalette of(WingDesign wingDesign, int n) {
        int n2 = n & 0xFFFFFF;
        if (n2 == this.colour && wingDesign == this.design) {
            return this;
        }
        this.colour = n2;
        this.design = wingDesign;
        float[] fArray = new float[3];
        WingPalette.toLab(n2, fArray);
        float f = fArray[0];
        float f2 = (float)Math.hypot(fArray[1], fArray[2]);
        float f3 = (float)Math.atan2(fArray[2], fArray[1]);
        switch (wingDesign) {
            case SERAPH: {
                this.covert = WingPalette.lch(WingPalette.lighter(f, 0.42f), f2 * 0.55f, f3);
                this.covertTip = WingPalette.lch(WingPalette.lighter(f, 0.22f), f2 * 0.78f, f3);
                this.root = WingPalette.lch(WingPalette.lighter(f, 0.3f), f2 * 0.7f, f3);
                this.middle = WingPalette.lch(WingPalette.lighter(f, 0.06f), f2 * 0.95f, f3);
                this.tip = WingPalette.lch(WingPalette.darker(f, 0.1f), f2 * 1.08f, f3);
                this.sheen = WingPalette.lch(WingPalette.lighter(f, 0.55f), f2 * 0.45f, f3);
                this.glow = WingPalette.lch(WingPalette.lighter(f, 0.4f), f2 * 1.05f + 0.02f, f3);
                this.bone = WingPalette.lch(WingPalette.lighter(f, 0.3f), f2 * 0.6f, f3);
                this.spots = this.glow;
                this.claw = this.covert;
                break;
            }
            case RAVEN: {
                float f4 = 0.15f + 0.28f * f;
                this.root = WingPalette.lch(f4 + 0.03f, f2 * 0.34f + 0.006f, f3);
                this.middle = WingPalette.lch(f4, f2 * 0.42f + 0.008f, f3);
                this.tip = WingPalette.lch(f4 - 0.035f, f2 * 0.46f + 0.01f, f3 + 0.12f);
                this.covert = WingPalette.lch(f4 + 0.05f, f2 * 0.5f + 0.01f, f3 + 0.18f);
                this.covertTip = WingPalette.lch(f4 + 0.015f, f2 * 0.55f + 0.01f, f3 + 0.25f);
                this.sheen = WingPalette.lch(0.36f + 0.42f * f, f2 * 0.95f + 0.035f, f3 + 0.35f);
                this.glow = WingPalette.lch(0.55f + 0.35f * f, f2 * 0.9f + 0.03f, f3 + 0.35f);
                this.bone = this.middle;
                this.spots = this.sheen;
                this.claw = this.covert;
                break;
            }
            case PHOENIX: {
                this.root = WingPalette.lch(WingPalette.lighter(f, 0.72f), f2 * 0.5f, f3 + 0.45f);
                this.middle = WingPalette.lch(f, f2, f3 + 0.08f);
                this.tip = WingPalette.lch(WingPalette.darker(f, 0.22f), f2 * 1.18f, f3 - 0.55f);
                this.covert = WingPalette.lch(WingPalette.lighter(f, 0.55f), f2 * 0.68f, f3 + 0.35f);
                this.covertTip = WingPalette.lch(WingPalette.lighter(f, 0.18f), f2 * 0.95f, f3 + 0.15f);
                this.sheen = WingPalette.lch(WingPalette.lighter(f, 0.85f), f2 * 0.35f, f3 + 0.5f);
                this.glow = WingPalette.lch(WingPalette.lighter(f, 0.45f), f2 * 1.05f, f3 + 0.2f);
                this.spots = WingPalette.lch(WingPalette.lighter(f, 0.8f), f2 * 0.8f, f3 + 0.6f);
                this.bone = this.covert;
                this.claw = this.covert;
                break;
            }
            case DRAGON: {
                this.root = WingPalette.lch(WingPalette.darker(f, 0.12f), f2 * 0.92f, f3);
                this.middle = WingPalette.lch(WingPalette.darker(f, 0.28f), f2, f3 - 0.06f);
                this.tip = WingPalette.lch(WingPalette.darker(f, 0.52f), f2 * 1.02f, f3 - 0.14f);
                this.bone = WingPalette.lch(0.17f + 0.24f * f, f2 * 0.45f, f3);
                this.covert = WingPalette.lch(WingPalette.darker(f, 0.4f), f2 * 0.8f, f3);
                this.covertTip = WingPalette.lch(WingPalette.darker(f, 0.55f), f2 * 0.75f, f3);
                this.claw = WingPalette.lch(0.86f, 0.022f, f3 + 0.9f);
                this.sheen = WingPalette.lch(WingPalette.lighter(f, 0.2f), f2 * 0.8f, f3);
                this.spots = this.glow = WingPalette.lch(WingPalette.lighter(f, 0.5f), f2 * 1.1f + 0.02f, f3 + 0.1f);
                break;
            }
            case BUTTERFLY: {
                this.root = WingPalette.lch(WingPalette.lighter(f, 0.4f), f2 * 0.68f, f3 - 0.3f);
                this.middle = WingPalette.lch(f, f2, f3);
                this.tip = WingPalette.lch(WingPalette.darker(f, 0.06f), f2 * 1.15f, f3 + 0.35f);
                this.bone = WingPalette.lch(0.12f + 0.1f * f, f2 * 0.25f, f3);
                this.spots = WingPalette.lch(0.97f, 0.012f, f3);
                this.covertTip = this.covert = WingPalette.lch(WingPalette.lighter(f, 0.15f), f2 * 1.05f, f3 + (float)Math.PI);
                this.sheen = WingPalette.lch(WingPalette.lighter(f, 0.5f), f2 * 0.6f, f3);
                this.glow = WingPalette.lch(WingPalette.lighter(f, 0.55f), f2 * 0.95f, f3);
                this.claw = this.bone;
            }
        }
        return this;
    }

    private static float lighter(float f, float f2) {
        return f + (1.0f - f) * f2 * (0.35f + 0.65f * f);
    }

    private static float darker(float f, float f2) {
        return f * (1.0f - f2);
    }

    static void toLab(int n, float[] fArray) {
        double d = WingPalette.linear(n >> 16 & 0xFF);
        double d2 = WingPalette.linear(n >> 8 & 0xFF);
        double d3 = WingPalette.linear(n & 0xFF);
        double d4 = Math.cbrt(0.4122214708 * d + 0.5363325363 * d2 + 0.0514459929 * d3);
        double d5 = Math.cbrt(0.2119034982 * d + 0.6806995451 * d2 + 0.1073969566 * d3);
        double d6 = Math.cbrt(0.0883024619 * d + 0.2817188376 * d2 + 0.6299787005 * d3);
        fArray[0] = (float)(0.2104542553 * d4 + 0.793617785 * d5 - 0.0040720468 * d6);
        fArray[1] = (float)(1.9779984951 * d4 - 2.428592205 * d5 + 0.4505937099 * d6);
        fArray[2] = (float)(0.0259040371 * d4 + 0.7827717662 * d5 - 0.808675766 * d6);
    }

    static int lch(float f, float f2, float f3) {
        double[] dArray;
        double d;
        double d2;
        float f4;
        float f5 = Math.max(0.0f, Math.min(1.0f, f));
        if (!WingPalette.rgb(f5, (double)(f4 = Math.max(0.0f, f2)) * (d2 = Math.cos(f3)), (double)f4 * (d = Math.sin(f3)), dArray = new double[3])) {
            double d3 = 0.0;
            double d4 = f4;
            for (int i = 0; i < 14; ++i) {
                double d5 = (d3 + d4) / 2.0;
                if (WingPalette.rgb(f5, d5 * d2, d5 * d, dArray)) {
                    d3 = d5;
                    continue;
                }
                d4 = d5;
            }
            WingPalette.rgb(f5, d3 * d2, d3 * d, dArray);
        }
        return 0xFF000000 | WingPalette.encode(dArray[0]) << 16 | WingPalette.encode(dArray[1]) << 8 | WingPalette.encode(dArray[2]);
    }

    private static boolean rgb(double d, double d2, double d3, double[] dArray) {
        double d4 = d + 0.3963377774 * d2 + 0.2158037573 * d3;
        double d5 = d - 0.1055613458 * d2 - 0.0638541728 * d3;
        double d6 = d - 0.0894841775 * d2 - 1.291485548 * d3;
        d4 = d4 * d4 * d4;
        d5 = d5 * d5 * d5;
        d6 = d6 * d6 * d6;
        dArray[0] = 4.0767416621 * d4 - 3.3077115913 * d5 + 0.2309699292 * d6;
        dArray[1] = -1.2684380046 * d4 + 2.6097574011 * d5 - 0.3413193965 * d6;
        dArray[2] = -0.0041960863 * d4 - 0.7034186147 * d5 + 1.707614701 * d6;
        double d7 = 5.0E-4;
        return dArray[0] >= -d7 && dArray[0] <= 1.0 + d7 && dArray[1] >= -d7 && dArray[1] <= 1.0 + d7 && dArray[2] >= -d7 && dArray[2] <= 1.0 + d7;
    }

    private static double linear(int n) {
        double d = (double)n / 255.0;
        return d <= 0.04045 ? d / 12.92 : Math.pow((d + 0.055) / 1.055, 2.4);
    }

    private static int encode(double d) {
        double d2 = Math.max(0.0, Math.min(1.0, d));
        d2 = d2 <= 0.0031308 ? d2 * 12.92 : 1.055 * Math.pow(d2, 0.4166666666666667) - 0.055;
        return (int)Math.round(d2 * 255.0);
    }

    static int scale(int n, float f) {
        int n2 = Math.min(255, Math.round((float)(n >> 16 & 0xFF) * f));
        int n3 = Math.min(255, Math.round((float)(n >> 8 & 0xFF) * f));
        int n4 = Math.min(255, Math.round((float)(n & 0xFF) * f));
        return n & 0xFF000000 | n2 << 16 | n3 << 8 | n4;
    }

    static int mix(int n, int n2, float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        int n3 = n >> 16 & 0xFF;
        int n4 = n >> 8 & 0xFF;
        int n5 = n & 0xFF;
        int n6 = n >>> 24;
        int n7 = n2 >> 16 & 0xFF;
        int n8 = n2 >> 8 & 0xFF;
        int n9 = n2 & 0xFF;
        int n10 = n2 >>> 24;
        return Math.round((float)n6 + (float)(n10 - n6) * f) << 24 | Math.round((float)n3 + (float)(n7 - n3) * f) << 16 | Math.round((float)n4 + (float)(n8 - n4) * f) << 8 | Math.round((float)n5 + (float)(n9 - n5) * f);
    }

    static int along(int n, int n2, int n3, float f) {
        return f < 0.5f ? WingPalette.mix(n, n2, f * 2.0f) : WingPalette.mix(n2, n3, f * 2.0f - 1.0f);
    }
}

