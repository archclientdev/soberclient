/*
 * Decompiled with CFR 0.152.
 */
package dusk.feather;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.IntStream;

final class WingAtlas {
    static final int WIDTH = 2048;
    static final int HEIGHT = 1024;
    static final int GLOW_WIDTH = 1024;
    static final int GLOW_HEIGHT = 512;
    static final int GLOW_EDGE = 0;
    static final int GLOW_FLAME = 1;
    static final int GLOW_TIP = 2;
    static final int GLOW_SOFT = 3;
    static final Sprite SERAPH_PRIMARY = new Sprite(0, 0, 128, 512);
    static final Sprite SERAPH_SECONDARY = new Sprite(128, 0, 128, 512);
    static final Sprite SERAPH_COVERT = new Sprite(256, 0, 128, 256);
    static final Sprite SERAPH_DOWN = new Sprite(256, 256, 128, 256);
    static final Sprite RAVEN_PRIMARY = new Sprite(384, 0, 128, 512);
    static final Sprite RAVEN_SECONDARY = new Sprite(512, 0, 128, 512);
    static final Sprite RAVEN_COVERT = new Sprite(640, 0, 128, 256);
    static final Sprite RAVEN_DOWN = new Sprite(640, 256, 128, 256);
    static final Sprite PHOENIX_PRIMARY = new Sprite(768, 0, 128, 512);
    static final Sprite PHOENIX_SECONDARY = new Sprite(896, 0, 128, 512);
    static final Sprite PHOENIX_COVERT = new Sprite(1024, 0, 128, 256);
    static final Sprite PHOENIX_DOWN = new Sprite(1024, 256, 128, 256);
    static final Sprite CLAW = new Sprite(1152, 0, 128, 256);
    static final Sprite EMBER = new Sprite(1152, 256, 128, 128);
    static final Sprite DRAGON_SCALE = new Sprite(1152, 384, 128, 128);
    static final Sprite SERAPH_TERTIAL = new Sprite(1280, 0, 128, 512);
    static final Sprite RAVEN_TERTIAL = new Sprite(1408, 0, 128, 512);
    static final Sprite PHOENIX_TERTIAL = new Sprite(1536, 0, 128, 512);
    static final Sprite ALULA = new Sprite(1664, 0, 128, 256);
    static final Sprite MEMBRANE = new Sprite(0, 512, 512, 512);
    static final Sprite FORE = new Sprite(512, 512, 512, 512);
    static final Sprite HIND = new Sprite(1024, 512, 512, 512);
    static final Sprite FORE_SPOTS = new Sprite(1536, 512, 256, 256);
    static final Sprite HIND_SPOTS = new Sprite(1792, 512, 256, 256);
    static final Sprite LIMB = new Sprite(1536, 768, 512, 64);
    static final Sprite BLANKET = new Sprite(1536, 832, 512, 128);
    static final Sprite BONE = new Sprite(1536, 960, 512, 64);
    static final FeatherShape SERAPH_P = new FeatherShape(0.4f, 0.25f, 0.5f, 0.07f, 0.13f, 0.1f, 0.3f, 2.1f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.05f, 0.35f, 0.05f, 0, 11);
    static final FeatherShape SERAPH_S = new FeatherShape(0.44f, 0.36f, 0.5f, 0.06f, 0.12f, 0.03f, 0.22f, 2.6f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.05f, 0.3f, 0.05f, 0, 23);
    static final FeatherShape SERAPH_T = new FeatherShape(0.47f, 0.4f, 0.48f, 0.06f, 0.14f, 0.02f, 0.3f, 2.2f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.04f, 0.3f, 0.08f, 0, 37);
    static final FeatherShape SERAPH_C = new FeatherShape(0.48f, 0.41f, 0.44f, 0.05f, 0.2f, 0.04f, 0.48f, 2.3f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.02f, 0.25f, 0.12f, 0, 41);
    static final FeatherShape SERAPH_D = new FeatherShape(0.5f, 0.42f, 0.42f, 0.04f, 0.24f, 0.0f, 0.55f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f, 0.45f, 0.45f, 3, 53);
    static final FeatherShape RAVEN_P = new FeatherShape(0.4f, 0.26f, 0.5f, 0.07f, 0.11f, 0.08f, 0.2f, 1.7f, 0.56f, 0.55f, 0.4f, 0.0f, 0.0f, 0.07f, 0.35f, 0.04f, 2, 61);
    static final FeatherShape RAVEN_S = new FeatherShape(0.44f, 0.36f, 0.5f, 0.06f, 0.12f, 0.04f, 0.24f, 1.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.07f, 0.35f, 0.05f, 2, 67);
    static final FeatherShape RAVEN_T = new FeatherShape(0.46f, 0.4f, 0.48f, 0.06f, 0.13f, 0.04f, 0.3f, 1.8f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.06f, 0.3f, 0.08f, 2, 71);
    static final FeatherShape RAVEN_C = new FeatherShape(0.48f, 0.41f, 0.44f, 0.05f, 0.2f, 0.06f, 0.45f, 1.9f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.03f, 0.25f, 0.12f, 2, 73);
    static final FeatherShape RAVEN_D = new FeatherShape(0.5f, 0.42f, 0.42f, 0.04f, 0.24f, 0.0f, 0.55f, 1.9f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f, 0.45f, 0.45f, 3, 79);
    static final FeatherShape PHOENIX_P = new FeatherShape(0.46f, 0.34f, 0.42f, 0.05f, 0.2f, 0.5f, 0.5f, 1.25f, 0.0f, 0.0f, 0.0f, 0.12f, 0.12f, 0.3f, 0.75f, 0.08f, 1, 83);
    static final FeatherShape PHOENIX_S = new FeatherShape(0.46f, 0.38f, 0.44f, 0.05f, 0.18f, 0.4f, 0.45f, 1.35f, 0.0f, 0.0f, 0.0f, 0.14f, 0.1f, 0.3f, 0.7f, 0.08f, 1, 89);
    static final FeatherShape PHOENIX_T = new FeatherShape(0.47f, 0.4f, 0.44f, 0.05f, 0.2f, 0.4f, 0.5f, 1.3f, 0.0f, 0.0f, 0.0f, 0.16f, -0.08f, 0.28f, 0.7f, 0.1f, 1, 97);
    static final FeatherShape PHOENIX_C = new FeatherShape(0.48f, 0.4f, 0.44f, 0.05f, 0.22f, 0.35f, 0.6f, 1.3f, 0.0f, 0.0f, 0.0f, 0.12f, 0.06f, 0.25f, 0.65f, 0.12f, 1, 101);
    static final FeatherShape PHOENIX_D = new FeatherShape(0.5f, 0.4f, 0.4f, 0.04f, 0.25f, 0.3f, 0.6f, 1.3f, 0.0f, 0.0f, 0.0f, 0.15f, 0.08f, 0.4f, 0.7f, 0.4f, 1, 103);
    static final FeatherShape ALULA_F = new FeatherShape(0.42f, 0.3f, 0.46f, 0.06f, 0.16f, 0.12f, 0.35f, 1.9f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.3f, 0.06f, 0, 107);
    static final float[] D_SHOULDER = new float[]{0.0f, 0.0f};
    static final float[] D_ELBOW = new float[]{7.5f, -1.2f};
    static final float[] D_WRIST = new float[]{16.5f, -3.6f};
    static final float[] D_BODY = new float[]{1.2f, 15.0f};
    static final float[][] D_TIPS = new float[][]{{33.5f, -1.2f}, {30.8f, 10.2f}, {23.8f, 17.6f}, {13.8f, 20.6f}};
    static final float D_MIN_A = -2.5f;
    static final float D_MIN_B = -9.5f;
    static final float D_SIZE = 38.5f;
    static final float D_SCALLOP = 0.17f;
    static final float[][] FORE_POINTS = new float[][]{{0.0f, 0.7f}, {0.2f, -0.9f}, {2.5f, -3.7f}, {6.0f, -7.5f}, {10.0f, -10.7f}, {12.9f, -12.1f}, {14.7f, -11.3f}, {15.1f, -8.7f}, {14.1f, -4.9f}, {12.7f, -1.5f}, {10.9f, 1.2f}, {7.0f, 2.3f}, {3.2f, 2.1f}, {1.0f, 1.5f}};
    static final float[][] HIND_POINTS = new float[][]{{0.2f, 0.9f}, {3.8f, 1.6f}, {8.2f, 2.8f}, {11.2f, 5.0f}, {11.9f, 8.2f}, {10.7f, 11.1f}, {8.3f, 13.3f}, {5.2f, 13.7f}, {3.0f, 11.7f}, {1.6f, 8.4f}, {0.6f, 4.6f}, {0.0f, 2.3f}};
    static final float FORE_MIN_A = -1.0f;
    static final float FORE_MIN_B = -13.2f;
    static final float FORE_SIZE = 17.4f;
    static final float HIND_MIN_A = -1.0f;
    static final float HIND_MIN_B = -0.6f;
    static final float HIND_SIZE = 15.4f;
    static final float[] EYE = new float[]{7.4f, 8.4f};
    static final float[][] APEX_SPOTS = new float[][]{{11.3f, -9.4f, 0.62f}, {12.5f, -7.7f, 0.72f}, {12.9f, -5.7f, 0.6f}};
    private static final float[][] FORE_OUTLINE = WingAtlas.spline(FORE_POINTS, 96);
    private static final float[][] HIND_OUTLINE = WingAtlas.spline(HIND_POINTS, 96);
    private static final float[][] FORE_DOTS = WingAtlas.dots(FORE_OUTLINE, 0.3f, 0.8f, 13);
    private static final float[][] HIND_DOTS = WingAtlas.dots(HIND_OUTLINE, 0.08f, 0.86f, 11);

    private WingAtlas() {
    }

    static int[][] paint() {
        int[] nArray = new int[0x200000];
        int[] nArray2 = new int[524288];
        Arrays.fill(nArray, 0xD8D8D8);
        Arrays.fill(nArray2, 0xFFFFFF);
        Runnable[] runnableArray = new Runnable[]{() -> WingAtlas.feather(nArray, nArray2, SERAPH_PRIMARY, SERAPH_P), () -> WingAtlas.feather(nArray, nArray2, SERAPH_SECONDARY, SERAPH_S), () -> WingAtlas.feather(nArray, nArray2, SERAPH_TERTIAL, SERAPH_T), () -> WingAtlas.feather(nArray, nArray2, SERAPH_COVERT, SERAPH_C), () -> WingAtlas.feather(nArray, nArray2, SERAPH_DOWN, SERAPH_D), () -> WingAtlas.feather(nArray, nArray2, RAVEN_PRIMARY, RAVEN_P), () -> WingAtlas.feather(nArray, nArray2, RAVEN_SECONDARY, RAVEN_S), () -> WingAtlas.feather(nArray, nArray2, RAVEN_TERTIAL, RAVEN_T), () -> WingAtlas.feather(nArray, nArray2, RAVEN_COVERT, RAVEN_C), () -> WingAtlas.feather(nArray, nArray2, RAVEN_DOWN, RAVEN_D), () -> WingAtlas.feather(nArray, nArray2, PHOENIX_PRIMARY, PHOENIX_P), () -> WingAtlas.feather(nArray, nArray2, PHOENIX_SECONDARY, PHOENIX_S), () -> WingAtlas.feather(nArray, nArray2, PHOENIX_TERTIAL, PHOENIX_T), () -> WingAtlas.feather(nArray, nArray2, PHOENIX_COVERT, PHOENIX_C), () -> WingAtlas.feather(nArray, nArray2, PHOENIX_DOWN, PHOENIX_D), () -> WingAtlas.feather(nArray, nArray2, ALULA, ALULA_F), () -> WingAtlas.claw(nArray, nArray2), () -> WingAtlas.ember(nArray2), () -> WingAtlas.scales(nArray, nArray2, DRAGON_SCALE, 3.2f, 1.0f, false), () -> WingAtlas.limb(nArray, nArray2), () -> WingAtlas.scales(nArray, nArray2, BLANKET, 7.5f, 0.9f, true), () -> WingAtlas.bone(nArray, nArray2), () -> WingAtlas.membrane(nArray, nArray2), () -> WingAtlas.butterfly(nArray, nArray2, true), () -> WingAtlas.butterfly(nArray, nArray2, false)};
        IntStream.range(0, runnableArray.length).parallel().forEach(n -> runnableArray[n].run());
        return new int[][]{nArray, nArray2};
    }

    private static void vane(FeatherShape featherShape, float f, float[] fArray) {
        float f2;
        float f3;
        float f4;
        float f5 = 0.0f;
        if (f > featherShape.base) {
            f4 = WingAtlas.clamp01((f - featherShape.base) / featherShape.rise);
            f5 = (float)Math.sqrt(f4 * (2.0f - f4));
            f5 *= 1.0f - featherShape.taper * WingAtlas.smooth(0.1f, 1.0f, f);
            f3 = 1.0f - featherShape.cap;
            if (f > f3) {
                f2 = WingAtlas.clamp01((f - f3) / featherShape.cap);
                f5 *= (float)Math.pow(Math.max(0.0, 1.0 - Math.pow(f2, featherShape.round)), 1.0f / featherShape.round);
            }
        }
        f4 = featherShape.wave == 0.0f ? 0.0f : featherShape.wave * (float)Math.sin(f * 19.0f + (float)featherShape.seed) * WingAtlas.smooth(0.15f, 0.45f, f);
        f3 = featherShape.outer * f5 * (1.0f + f4);
        f2 = featherShape.inner * f5 * (1.0f - f4 * 0.8f);
        if (featherShape.notch > 0.0f) {
            f3 *= 1.0f - featherShape.notchOuter * WingAtlas.smooth(featherShape.notch - 0.02f, featherShape.notch + 0.07f, f);
            f2 *= 1.0f - featherShape.notchInner * WingAtlas.smooth(featherShape.notch - 0.08f, featherShape.notch + 0.05f, f);
        }
        fArray[0] = f3;
        fArray[1] = f2;
        fArray[2] = featherShape.shaft + featherShape.bend * f * f;
    }

    private static float barb(float f, float f2, float f3, float f4, float f5) {
        return (f * f4 - Math.abs(f2) * f3 * 1.05f) / f5;
    }

    private static boolean inFeather(FeatherShape featherShape, float f, float f2, float[] fArray, float f3, float f4) {
        float f5;
        float f6;
        if (f2 < 0.012f || f2 > 0.997f) {
            return false;
        }
        float f7 = f - fArray[2];
        float f8 = 0.018f * (1.0f - 0.6f * f2);
        if (f2 < featherShape.base + 0.12f && Math.abs(f7) < f8) {
            return true;
        }
        float f9 = f7 < 0.0f ? fArray[0] : fArray[1];
        float f10 = Math.abs(f7);
        if (f10 >= f9) {
            return false;
        }
        float f11 = f10 / f9;
        float f12 = f4 / 64.0f;
        float f13 = WingAtlas.barb(f2, f7, f3, f4, f12);
        if (featherShape.splits > 0.0f && f2 > featherShape.base + 0.08f) {
            float f14;
            float f15;
            float f16;
            int n;
            int n2 = (int)Math.floor(f13);
            int n3 = n = f7 < 0.0f ? 0 : 1;
            if (WingAtlas.hash(n2 * 2 + n, featherShape.seed) < featherShape.splits && f11 > (f16 = 1.0f - featherShape.splitDepth * (0.35f + 0.65f * WingAtlas.hash(n2 * 2 + n, featherShape.seed + 7))) && (f15 = Math.abs(WingAtlas.fract(f13) - 0.5f)) < 0.05f + 0.2f * (f14 = (f11 - f16) / Math.max(0.05f, 1.0f - f16))) {
                return false;
            }
        }
        return !(featherShape.fluff > 0.0f) || !(f2 < featherShape.base + featherShape.fluff) || !(f11 > 0.45f + 0.55f * (f6 = (f2 - featherShape.base) / featherShape.fluff) + 0.25f * (f5 = WingAtlas.hash((int)Math.floor(f13 * 2.3f) * 2 + (f7 < 0.0f ? 0 : 1), featherShape.seed + 13)));
    }

    private static void feather(int[] nArray, int[] nArray2, Sprite sprite, FeatherShape featherShape) {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        float f7;
        int n;
        int n2;
        int n3 = sprite.w;
        int n4 = sprite.h;
        float[][] fArray = new float[n4 * 3][3];
        for (int i = 0; i < fArray.length; ++i) {
            float f8 = 1.0f - ((float)i + 0.5f) / ((float)n4 * 3.0f);
            WingAtlas.vane(featherShape, f8, fArray[i]);
        }
        float[] fArray2 = new float[3];
        float[] fArray3 = new float[3];
        float[] fArray4 = new float[3];
        for (n2 = 0; n2 < n4; ++n2) {
            float f9 = 1.0f - ((float)n2 + 0.5f) / (float)n4;
            WingAtlas.vane(featherShape, f9, fArray2);
            WingAtlas.vane(featherShape, Math.min(1.0f, f9 + 0.004f), fArray3);
            WingAtlas.vane(featherShape, Math.max(0.0f, f9 - 0.004f), fArray4);
            for (n = 0; n < n3; ++n) {
                boolean bl;
                float f10;
                float f11 = ((float)n + 0.5f) / (float)n3;
                int n5 = 0;
                for (int i = 0; i < 3; ++i) {
                    float[] fArray5 = fArray[n2 * 3 + i];
                    f10 = 1.0f - ((float)(n2 * 3 + i) + 0.5f) / ((float)n4 * 3.0f);
                    for (int j = 0; j < 3; ++j) {
                        if (!WingAtlas.inFeather(featherShape, ((float)n + ((float)j + 0.5f) / 3.0f) / (float)n3, f10, fArray5, n3, n4)) continue;
                        ++n5;
                    }
                }
                float f12 = (float)n5 / 9.0f;
                float f13 = f11 - fArray2[2];
                f10 = Math.max(1.0E-4f, f13 < 0.0f ? fArray2[0] : fArray2[1]);
                f7 = Math.abs(f13);
                f6 = Math.min(1.0f, f7 / f10);
                int n6 = f13 < 0.0f ? 0 : 1;
                float f14 = (fArray3[n6] - fArray4[n6]) / 0.008f * (float)n3 / (float)n4;
                f5 = (f10 - f7) * (float)n3 / (float)Math.sqrt(1.0f + f14 * f14);
                f4 = WingAtlas.barb(f9, f13, n3, n4, (float)n4 / 64.0f);
                f3 = 0.5f + 0.5f * (float)Math.cos(Math.PI * 2 * (double)f4);
                f3 *= f3;
                f3 *= f3;
                f2 = 0.93f + 0.045f * (float)Math.sin(Math.PI * (double)f6) - 0.07f * f6 * f6 * f6 - 0.05f * f3;
                f2 -= 0.075f * (1.0f - WingAtlas.smooth(0.0f, 2.4f, f5));
                f = 0.024f - 0.016f * f9;
                boolean bl2 = bl = f7 < f && f9 > 0.01f;
                if (bl) {
                    float f15 = f7 / f;
                    f2 = 0.99f - 0.22f * f15 * f15;
                }
                if (f9 < featherShape.base + featherShape.fluff) {
                    f2 = WingAtlas.lerp(f2, 0.97f, 0.5f * (1.0f - WingAtlas.clamp01((f9 - featherShape.base) / Math.max(0.01f, featherShape.fluff))));
                }
                WingAtlas.put(nArray, 2048, sprite.x + n, sprite.y + n2, f12 > 0.0f ? (f2 -= 0.035f * WingAtlas.smooth(0.86f, 1.0f, f9)) : 0.85f, f12);
            }
        }
        n2 = n3 / 2;
        int n7 = n4 / 2;
        n = sprite.x / 2;
        int n8 = sprite.y / 2;
        float[] fArray6 = new float[3];
        for (int i = 0; i < n7; ++i) {
            for (int j = 0; j < n2; ++j) {
                int n9 = 0;
                f7 = 0.0f;
                for (int k = 0; k < 2; ++k) {
                    float f16 = 1.0f - ((float)(i * 2 + k) + 0.5f) / (float)n4;
                    WingAtlas.vane(featherShape, f16, fArray6);
                    for (int i2 = 0; i2 < 2; ++i2) {
                        f5 = ((float)(j * 2 + i2) + 0.5f) / (float)n3;
                        if (!WingAtlas.inFeather(featherShape, f5, f16, fArray6, n3, n4)) continue;
                        ++n9;
                        f4 = f5 - fArray6[2];
                        f3 = Math.max(1.0E-4f, f4 < 0.0f ? fArray6[0] : fArray6[1]);
                        f2 = Math.min(1.0f, Math.abs(f4) / f3);
                        f = Math.abs(f4) < 0.03f ? 1.0f - Math.abs(f4) / 0.03f : 0.0f;
                        float f17 = switch (featherShape.glow) {
                            case 0 -> 0.18f + 0.95f * (float)Math.pow(WingAtlas.smooth(0.45f, 1.0f, f2), 1.3) + 0.35f * f;
                            case 1 -> 0.55f + 0.45f * WingAtlas.smooth(0.2f, 1.0f, f2) + 0.08f * (float)Math.sin(f16 * 40.0f + (float)featherShape.seed);
                            case 2 -> 0.75f * WingAtlas.smooth(0.55f, 1.0f, f2) * WingAtlas.smooth(0.45f, 0.95f, f16) + 0.15f * f;
                            default -> 0.3f * WingAtlas.smooth(0.2f, 1.0f, f2);
                        };
                        f7 += WingAtlas.clamp01(f17);
                    }
                }
                f6 = n9 == 0 ? 0.0f : f7 / 4.0f;
                WingAtlas.put(nArray2, 1024, n + j, n8 + i, 1.0f, f6);
            }
        }
    }

    private static void scales(int[] nArray, int[] nArray2, Sprite sprite, float f, float f2, boolean bl) {
        int n;
        int n2;
        for (n2 = 0; n2 < sprite.h; ++n2) {
            for (n = 0; n < sprite.w; ++n) {
                float f3 = ((float)n2 + 0.5f) / (float)sprite.h;
                float[] fArray = WingAtlas.scale((float)n + 0.5f, (float)n2 + 0.5f, f * (bl ? 1.0f + 0.6f * f3 : 1.0f), f2);
                float f4 = 1.0f;
                if (bl) {
                    float f5 = f * 1.6f * 0.75f;
                    float f6 = (float)sprite.h - f5 * 0.55f - f5 * 0.45f * fArray[2];
                    f4 = WingAtlas.clamp01(f6 - (float)n2 + 0.5f);
                }
                WingAtlas.put(nArray, 2048, sprite.x + n, sprite.y + n2, fArray[0], f4);
            }
        }
        for (n2 = 0; n2 < sprite.h / 2; ++n2) {
            for (n = 0; n < sprite.w / 2; ++n) {
                float[] fArray = WingAtlas.scale(n * 2 + 1, n2 * 2 + 1, f, f2);
                WingAtlas.put(nArray2, 1024, sprite.x / 2 + n, sprite.y / 2 + n2, 1.0f, 0.08f + 0.5f * fArray[1]);
            }
        }
    }

    private static float[] scale(float f, float f2, float f3, float f4) {
        float f5 = f3 * 2.0f * f4;
        float f6 = f3 * 1.6f * 0.75f;
        float f7 = (float)Math.floor(f2 / f6);
        float f8 = f / f5 + (((int)f7 & 1) == 0 ? 0.0f : 0.5f);
        float f9 = WingAtlas.fract(f8) - 0.5f;
        float f10 = WingAtlas.fract(f2 / f6);
        float f11 = 1.0f - 4.0f * f9 * f9;
        float f12 = 0.62f + 0.38f * f11;
        float f13 = f10 / Math.max(0.2f, f12);
        float f14 = 0.94f - 0.1f * WingAtlas.smooth(0.55f, 1.0f, f13) + 0.03f * (1.0f - Math.abs(f9) * 2.0f) - 0.05f * (1.0f - WingAtlas.smooth(0.0f, 0.2f, f10));
        float f15 = WingAtlas.smooth(0.75f, 1.0f, f13) * (float)(f13 < 1.08f ? 1 : 0);
        return new float[]{f14, f15, f11};
    }

    private static void limb(int[] nArray, int[] nArray2) {
        int n;
        Sprite sprite = LIMB;
        for (n = 0; n < sprite.h; ++n) {
            float f = ((float)n + 0.5f) / (float)sprite.h;
            for (int i = 0; i < sprite.w; ++i) {
                float[] fArray = WingAtlas.scale((float)i + 0.5f, (float)n + 0.5f, 3.6f, 1.0f);
                float f2 = fArray[0] * (0.92f + 0.08f * (float)Math.sin(Math.PI * (double)f));
                WingAtlas.put(nArray, 2048, sprite.x + i, sprite.y + n, f2, 1.0f);
            }
        }
        for (n = 0; n < sprite.h / 2; ++n) {
            for (int i = 0; i < sprite.w / 2; ++i) {
                float f = ((float)(n * 2) + 1.0f) / (float)sprite.h;
                WingAtlas.put(nArray2, 1024, sprite.x / 2 + i, sprite.y / 2 + n, 1.0f, 0.25f + 0.45f * (1.0f - Math.abs(f - 0.5f) * 2.0f));
            }
        }
    }

    private static void bone(int[] nArray, int[] nArray2) {
        int n;
        Sprite sprite = BONE;
        for (n = 0; n < sprite.h; ++n) {
            float f = ((float)n + 0.5f) / (float)sprite.h;
            for (int i = 0; i < sprite.w; ++i) {
                float f2 = ((float)i + 0.5f) / (float)sprite.w;
                float f3 = 0.0f;
                for (float f4 : new float[]{0.22f, 0.5f, 0.74f}) {
                    float f5 = Math.abs(f2 - f4) * 40.0f;
                    f3 = Math.max(f3, (float)Math.exp(-f5 * f5));
                }
                float f6 = 0.62f + 0.36f * (float)Math.sin(Math.PI * (double)f) - 0.16f * f3 + 0.04f * (WingAtlas.noise((float)i * 0.08f, (float)n * 0.3f, 5) - 0.5f);
                WingAtlas.put(nArray, 2048, sprite.x + i, sprite.y + n, f6, 1.0f);
            }
        }
        for (n = 0; n < sprite.h / 2; ++n) {
            for (int i = 0; i < sprite.w / 2; ++i) {
                WingAtlas.put(nArray2, 1024, sprite.x / 2 + i, sprite.y / 2 + n, 1.0f, 0.0f);
            }
        }
    }

    private static void claw(int[] nArray, int[] nArray2) {
        int n;
        int n2;
        Sprite sprite = CLAW;
        for (n2 = 0; n2 < sprite.h; ++n2) {
            for (n = 0; n < sprite.w; ++n) {
                float f;
                float f2;
                float f3;
                int n3 = 0;
                for (int i = 0; i < 3; ++i) {
                    for (int j = 0; j < 3; ++j) {
                        f3 = 1.0f - ((float)n2 + ((float)i + 0.5f) / 3.0f) / (float)sprite.h;
                        f2 = ((float)n + ((float)j + 0.5f) / 3.0f) / (float)sprite.w;
                        f = 0.42f * (float)Math.pow(Math.max(0.0f, 1.0f - f3), 0.85);
                        float f4 = 0.38f + 0.3f * f3 * f3;
                        if (!(f3 > 0.02f) || !(Math.abs(f2 - f4) < f / 2.0f)) continue;
                        ++n3;
                    }
                }
                float f5 = 1.0f - ((float)n2 + 0.5f) / (float)sprite.h;
                float f6 = ((float)n + 0.5f) / (float)sprite.w;
                f3 = Math.max(0.01f, 0.42f * (float)Math.pow(Math.max(0.0f, 1.0f - f5), 0.85));
                f2 = (f6 - (0.38f + 0.3f * f5 * f5)) / (f3 / 2.0f);
                f = 0.97f - 0.25f * f2 * f2 - 0.18f * (1.0f - WingAtlas.smooth(0.0f, 0.3f, f5)) - 0.05f * (0.5f + 0.5f * (float)Math.cos(f5 * 70.0f));
                WingAtlas.put(nArray, 2048, sprite.x + n, sprite.y + n2, f, (float)n3 / 9.0f);
            }
        }
        for (n2 = 0; n2 < sprite.h / 2; ++n2) {
            for (n = 0; n < sprite.w / 2; ++n) {
                WingAtlas.put(nArray2, 1024, sprite.x / 2 + n, sprite.y / 2 + n2, 1.0f, 0.0f);
            }
        }
    }

    private static void ember(int[] nArray) {
        Sprite sprite = EMBER;
        for (int i = 0; i < sprite.h / 2; ++i) {
            for (int j = 0; j < sprite.w / 2; ++j) {
                float f = ((float)j + 0.5f) / ((float)sprite.w / 2.0f) * 2.0f - 1.0f;
                float f2 = ((float)i + 0.5f) / ((float)sprite.h / 2.0f) * 2.0f - 1.0f;
                float f3 = (float)Math.sqrt(f * f + f2 * f2);
                float f4 = WingAtlas.clamp01(1.0f - f3);
                WingAtlas.put(nArray, 1024, sprite.x / 2 + j, sprite.y / 2 + i, 1.0f, f4 * f4 * (0.6f + 0.4f * f4));
            }
        }
    }

    private static void membrane(int[] nArray, int[] nArray2) {
        Sprite sprite = MEMBRANE;
        float[][] fArray = WingAtlas.dragonOutline();
        float[][] fArray2 = WingAtlas.dragonVeins();
        for (int i = 0; i < 2; ++i) {
            int n = i == 0 ? sprite.w : sprite.w / 2;
            int n2 = i == 0 ? sprite.h : sprite.h / 2;
            int n3 = i == 0 ? sprite.x : sprite.x / 2;
            int n4 = i == 0 ? sprite.y : sprite.y / 2;
            float f = 38.5f / (float)n;
            for (int j = 0; j < n2; ++j) {
                for (int k = 0; k < n; ++k) {
                    float f2;
                    float f3 = -2.5f + ((float)k + 0.5f) * f;
                    float f4 = -9.5f + ((float)j + 0.5f) * f;
                    float f5 = WingAtlas.dragonDistance(f3, f4, fArray);
                    float f6 = WingAtlas.clamp01(0.5f + f5 / f);
                    if (f6 <= 0.0f) {
                        if (i == 0) {
                            WingAtlas.put(nArray, 2048, n3 + k, n4 + j, 0.8f, 0.0f);
                            continue;
                        }
                        WingAtlas.put(nArray2, 1024, n3 + k, n4 + j, 1.0f, 0.0f);
                        continue;
                    }
                    float f7 = 99.0f;
                    for (float[] fArray3 : fArray2) {
                        f7 = Math.min(f7, WingAtlas.segment(f3, f4, fArray3[0], fArray3[1], fArray3[2], fArray3[3]) - fArray3[4]);
                    }
                    float f8 = WingAtlas.trailingDistance(f3, f4);
                    if (i == 0) {
                        f2 = WingAtlas.noise(f3 * 1.4f, f4 * 1.4f, 3) * 0.6f + WingAtlas.noise(f3 * 3.1f, f4 * 3.1f, 4) * 0.4f;
                        float f9 = 0.86f + 0.08f * (f2 - 0.5f);
                        f9 -= 0.025f * (0.5f + 0.5f * (float)Math.sin(f8 * 9.0f));
                        f9 -= 0.3f * (1.0f - WingAtlas.smooth(0.0f, 0.16f, f7));
                        f9 += 0.05f * (1.0f - WingAtlas.smooth(0.0f, 0.5f, f7 + 0.1f));
                        WingAtlas.put(nArray, 2048, n3 + k, n4 + j, f9 *= 0.78f + 0.22f * WingAtlas.smooth(0.0f, 1.1f, f8), f6);
                        continue;
                    }
                    f2 = 0.9f * (1.0f - WingAtlas.smooth(0.0f, 0.42f, f7)) + 0.25f * (1.0f - WingAtlas.smooth(0.0f, 0.45f, f8));
                    WingAtlas.put(nArray2, 1024, n3 + k, n4 + j, 1.0f, f6 * WingAtlas.clamp01(f2));
                }
            }
        }
    }

    static float[][] dragonOutline() {
        return new float[][]{D_SHOULDER, D_ELBOW, D_WRIST, D_TIPS[0], D_TIPS[1], D_TIPS[2], D_TIPS[3], D_BODY};
    }

    private static float dragonDistance(float f, float f2, float[][] fArray) {
        float f3 = WingAtlas.polygonDistance(f, f2, fArray);
        for (int i = 3; i < 7; ++i) {
            float[] fArray2 = fArray[i];
            float[] fArray3 = fArray[(i + 1) % fArray.length];
            float[] fArray4 = WingAtlas.scallop(fArray2, fArray3);
            float f4 = fArray4[2] - (float)Math.hypot(f - fArray4[0], f2 - fArray4[1]);
            f3 = Math.min(f3, -f4);
        }
        return f3;
    }

    private static float trailingDistance(float f, float f2) {
        float f3 = 99.0f;
        float[][] fArray = WingAtlas.dragonOutline();
        for (int i = 3; i < 7; ++i) {
            float[] fArray2 = WingAtlas.scallop(fArray[i], fArray[(i + 1) % fArray.length]);
            f3 = Math.min(f3, Math.abs((float)Math.hypot(f - fArray2[0], f2 - fArray2[1]) - fArray2[2]));
        }
        return f3;
    }

    static float[] scallop(float[] fArray, float[] fArray2) {
        float f = (fArray[0] + fArray2[0]) / 2.0f;
        float f2 = (fArray[1] + fArray2[1]) / 2.0f;
        float f3 = fArray2[0] - fArray[0];
        float f4 = fArray2[1] - fArray[1];
        float f5 = (float)Math.hypot(f3, f4);
        float f6 = 0.17f * f5;
        float f7 = (f5 * f5 / 4.0f + f6 * f6) / (2.0f * f6);
        float f8 = f4 / f5;
        float f9 = -f3 / f5;
        float[] fArray3 = new float[]{(D_WRIST[0] + D_SHOULDER[0] + D_TIPS[2][0]) / 3.0f, (D_WRIST[1] + D_SHOULDER[1] + D_TIPS[2][1]) / 3.0f};
        float[] fArray4 = fArray3;
        if ((fArray4[0] - f) * f8 + (fArray4[1] - f2) * f9 > 0.0f) {
            f8 = -f8;
            f9 = -f9;
        }
        float f10 = f7 - f6;
        return new float[]{f + f8 * f10, f2 + f9 * f10, f7};
    }

    private static float[][] dragonVeins() {
        float f;
        ArrayList<float[]> arrayList = new ArrayList<float[]>();
        float[] fArray = D_WRIST;
        for (int i = 0; i < 3; ++i) {
            float[] fArray2 = D_TIPS[i];
            float[] fArray3 = D_TIPS[i + 1];
            for (float f2 : new float[]{0.3f, 0.62f}) {
                f = fArray2[0] + (fArray3[0] - fArray2[0]) * f2;
                float f3 = fArray2[1] + (fArray3[1] - fArray2[1]) * f2;
                float f4 = fArray[0] + (f - fArray[0]) * 0.86f;
                float f5 = fArray[1] + (f3 - fArray[1]) * 0.86f;
                arrayList.add(new float[]{fArray[0] + (f - fArray[0]) * 0.12f, fArray[1] + (f3 - fArray[1]) * 0.12f, f4, f5, 0.05f});
            }
        }
        for (float f6 : new float[]{0.25f, 0.5f, 0.75f}) {
            float f2;
            float f7 = D_ELBOW[0] + (D_WRIST[0] - D_ELBOW[0]) * f6;
            float f8 = D_ELBOW[1] + (D_WRIST[1] - D_ELBOW[1]) * f6;
            f2 = D_BODY[0] + (D_TIPS[3][0] - D_BODY[0]) * (0.35f + 0.5f * f6);
            f = D_BODY[1] + (D_TIPS[3][1] - D_BODY[1]) * (0.35f + 0.5f * f6);
            arrayList.add(new float[]{f7, f8 + 0.6f, f7 + (f2 - f7) * 0.82f, f8 + (f - f8) * 0.82f, 0.05f});
        }
        arrayList.add(new float[]{D_SHOULDER[0] + 1.2f, D_SHOULDER[1] + 1.0f, D_BODY[0] + 3.0f, D_BODY[1] - 3.0f, 0.05f});
        return (float[][])arrayList.toArray((T[])new float[0][]);
    }

    private static void butterfly(int[] nArray, int[] nArray2, boolean bl) {
        Sprite sprite = bl ? FORE : HIND;
        Sprite sprite2 = bl ? FORE_SPOTS : HIND_SPOTS;
        float[][] fArray = bl ? FORE_OUTLINE : HIND_OUTLINE;
        float f = bl ? -1.0f : -1.0f;
        float f2 = bl ? -13.2f : -0.6f;
        float f3 = bl ? 17.4f : 15.4f;
        float f4 = 0.0f;
        for (float[] fArray2 : fArray) {
            f4 = Math.max(f4, (float)Math.hypot(fArray2[0], fArray2[1]));
        }
        float[][] fArray3 = WingAtlas.rays(fArray, bl);
        for (int i = 0; i < 3; ++i) {
            Sprite sprite3 = i == 2 ? sprite2 : sprite;
            int n = i == 1 ? sprite.w / 2 : sprite3.w;
            int n2 = i == 1 ? sprite.h / 2 : sprite3.h;
            int n3 = i == 1 ? sprite.x / 2 : sprite3.x;
            int n4 = i == 1 ? sprite.y / 2 : sprite3.y;
            float f5 = f3 / (float)n;
            for (int j = 0; j < n2; ++j) {
                for (int k = 0; k < n; ++k) {
                    float f6 = f + ((float)k + 0.5f) * f5;
                    float f7 = f2 + ((float)j + 0.5f) * f5;
                    float f8 = WingAtlas.polygonDistance(f6, f7, fArray);
                    float f9 = WingAtlas.clamp01(0.5f + f8 / f5);
                    float f10 = WingAtlas.smooth(0.42f, 0.62f, (float)Math.hypot(f6, f7) / f4);
                    float f11 = f10 * (1.0f - WingAtlas.smooth(1.15f, 1.45f, f8));
                    float f12 = 99.0f;
                    for (float[] fArray4 : fArray3) {
                        f12 = Math.min(f12, WingAtlas.segment(f6, f7, fArray4[0], fArray4[1], fArray4[2], fArray4[3]) - 0.07f);
                    }
                    float f13 = WingAtlas.spot(f6, f7, f8, f10, bl, fArray);
                    if (i == 0) {
                        float f14 = 0.5f + 0.5f * (float)Math.sin(f6 * 9.0f) * (float)Math.sin(f7 * 9.0f);
                        float f15 = 0.95f + 0.03f * (f14 - 0.5f);
                        f15 = WingAtlas.lerp(f15, 0.3f, 1.0f - WingAtlas.smooth(0.0f, 0.09f, f12));
                        f15 = WingAtlas.lerp(f15, 0.085f, f11);
                        if (!bl) {
                            float f16 = (float)Math.hypot(f6 - EYE[0], f7 - EYE[1]);
                            f15 = WingAtlas.lerp(f15, 0.07f, 1.0f - WingAtlas.smooth(1.45f, 1.6f, f16));
                        }
                        WingAtlas.put(nArray, 2048, n3 + k, n4 + j, f9 > 0.0f ? f15 : 0.9f, f9);
                        continue;
                    }
                    if (i == 1) {
                        float f17 = 1.0f - WingAtlas.smooth(0.05f, 0.35f, f8);
                        float f18 = Math.max(f13, 0.55f * f17 * f10) + 0.12f * (1.0f - WingAtlas.smooth(0.0f, 0.12f, f12)) * (1.0f - f11);
                        WingAtlas.put(nArray2, 1024, n3 + k, n4 + j, 1.0f, f9 * WingAtlas.clamp01(f18));
                        continue;
                    }
                    WingAtlas.put(nArray, 2048, n3 + k, n4 + j, 1.0f, f9 * f13);
                }
            }
        }
    }

    private static float spot(float f, float f2, float f3, float f4, boolean bl, float[][] fArray) {
        float f5;
        float[][] fArray2;
        float f6 = 0.0f;
        for (float[] fArray3 : fArray2 = bl ? FORE_DOTS : HIND_DOTS) {
            f5 = (float)Math.hypot(f - fArray3[0], f2 - fArray3[1]);
            f6 = Math.max(f6, WingAtlas.clamp01((fArray3[2] - f5) * 9.0f));
        }
        if (bl) {
            for (float[] fArray3 : APEX_SPOTS) {
                f5 = (float)Math.hypot(f - fArray3[0], f2 - fArray3[1]);
                f6 = Math.max(f6, WingAtlas.clamp01((fArray3[2] - f5) * 10.0f));
            }
        } else {
            float f7 = (float)Math.hypot(f - EYE[0], f2 - EYE[1]);
            f6 = Math.max(f6, WingAtlas.clamp01((f7 - 1.5f) * 12.0f) * WingAtlas.clamp01((2.05f - f7) * 12.0f));
            f6 = Math.max(f6, WingAtlas.clamp01((0.42f - (float)Math.hypot(f - EYE[0] + 0.35f, f2 - EYE[1] + 0.35f)) * 12.0f));
        }
        return f6;
    }

    private static float[][] dots(float[][] fArray, float f, float f2, int n) {
        int n2 = fArray.length;
        float f3 = 0.0f;
        float f4 = 0.0f;
        float[][] object = fArray;
        int n3 = object.length;
        for (int f10 = 0; f10 < n3; ++f10) {
            float[] n32 = object[f10];
            f3 += n32[0] / (float)n2;
            f4 += n32[1] / (float)n2;
        }
        float[][] fArrayArray = new float[n][];
        for (n3 = 0; n3 < n; ++n3) {
            float f5;
            float f6;
            float f7;
            float[] fArray2;
            float[] fArray3;
            float f8;
            float f9;
            float f10 = f + (f2 - f) * ((float)n3 + 0.5f) / (float)n;
            int n4 = Math.min(n2 - 1, Math.round(f10 * (float)n2));
            float[] fArray4 = fArray[n4];
            if ((f3 - fArray4[0]) * (f9 = -(f8 = (fArray3 = fArray[(n4 + 1) % n2])[1] - (fArray2 = fArray[(n4 - 1 + n2) % n2])[1]) / (f7 = (float)Math.hypot(f6 = fArray3[0] - fArray2[0], f8))) + (f4 - fArray4[1]) * (f5 = f6 / f7) < 0.0f) {
                f9 = -f9;
                f5 = -f5;
            }
            float f11 = 0.26f + 0.1f * (float)Math.sin((float)n3 * 2.4f);
            fArrayArray[n3] = new float[]{fArray4[0] + f9 * 0.72f, fArray4[1] + f5 * 0.72f, f11};
        }
        return fArrayArray;
    }

    private static float[][] rays(float[][] fArray, boolean bl) {
        int n = bl ? 9 : 7;
        float[][] fArrayArray = new float[n + 2][];
        int n2 = fArray.length;
        int n3 = bl ? n2 * 18 / 96 : n2 * 10 / 96;
        int n4 = bl ? n2 * 70 / 96 : n2 * 82 / 96;
        for (int i = 0; i < n; ++i) {
            float[] fArray2 = fArray[n3 + (n4 - n3) * i / (n - 1)];
            float f = fArray2[0] * 0.18f;
            float f2 = fArray2[1] * 0.18f + (bl ? -0.1f : 1.4f);
            fArrayArray[i] = new float[]{f, f2, fArray2[0], fArray2[1]};
        }
        float f = bl ? 6.5f : 5.0f;
        float f3 = bl ? -4.0f : 5.4f;
        fArrayArray[n] = new float[]{f - 1.3f, f3 - 1.4f, f + 1.4f, f3 + 0.9f};
        fArrayArray[n + 1] = new float[]{bl ? 0.6f : 0.5f, bl ? -0.2f : 1.8f, f, f3};
        return fArrayArray;
    }

    private static float[][] spline(float[][] fArray, int n) {
        int n2 = fArray.length;
        float[][] fArray2 = new float[n][2];
        for (int i = 0; i < n; ++i) {
            float f = (float)(i * n2) / (float)n;
            int n3 = (int)Math.floor(f);
            float f2 = f - (float)n3;
            float[] fArray3 = fArray[(n3 - 1 + n2) % n2];
            float[] fArray4 = fArray[n3 % n2];
            float[] fArray5 = fArray[(n3 + 1) % n2];
            float[] fArray6 = fArray[(n3 + 2) % n2];
            for (int j = 0; j < 2; ++j) {
                fArray2[i][j] = 0.5f * (2.0f * fArray4[j] + (-fArray3[j] + fArray5[j]) * f2 + (2.0f * fArray3[j] - 5.0f * fArray4[j] + 4.0f * fArray5[j] - fArray6[j]) * f2 * f2 + (-fArray3[j] + 3.0f * fArray4[j] - 3.0f * fArray5[j] + fArray6[j]) * f2 * f2 * f2);
            }
        }
        return fArray2;
    }

    static float polygonDistance(float f, float f2, float[][] fArray) {
        float f3 = Float.MAX_VALUE;
        boolean bl = false;
        int n = fArray.length;
        int n2 = 0;
        int n3 = n - 1;
        while (n2 < n) {
            float[] fArray2 = fArray[n2];
            float[] fArray3 = fArray[n3];
            f3 = Math.min(f3, WingAtlas.segment(f, f2, fArray2[0], fArray2[1], fArray3[0], fArray3[1]));
            if (fArray2[1] > f2 != fArray3[1] > f2 && f < (fArray3[0] - fArray2[0]) * (f2 - fArray2[1]) / (fArray3[1] - fArray2[1]) + fArray2[0]) {
                bl = !bl;
            }
            n3 = n2++;
        }
        return bl ? f3 : -f3;
    }

    static float segment(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = f5 - f3;
        float f8 = f6 - f4;
        float f9 = f7 * f7 + f8 * f8;
        float f10 = f9 == 0.0f ? 0.0f : WingAtlas.clamp01(((f - f3) * f7 + (f2 - f4) * f8) / f9);
        return (float)Math.hypot(f - f3 - f7 * f10, f2 - f4 - f8 * f10);
    }

    private static void put(int[] nArray, int n, int n2, int n3, float f, float f2) {
        int n4 = Math.round(WingAtlas.clamp01(f) * 255.0f);
        int n5 = Math.round(WingAtlas.clamp01(f2) * 255.0f);
        nArray[n3 * n + n2] = n5 << 24 | n4 << 16 | n4 << 8 | n4;
    }

    static int[] halve(int[] nArray, int n, int n2) {
        int n3 = Math.max(1, n / 2);
        int n4 = Math.max(1, n2 / 2);
        int[] nArray2 = new int[n3 * n4];
        for (int i = 0; i < n4; ++i) {
            for (int j = 0; j < n3; ++j) {
                int n5;
                int n6;
                int n7;
                int n8;
                int n9 = 0;
                int n10 = 0;
                int n11 = 0;
                int n12 = 0;
                int n13 = 0;
                int n14 = 0;
                int n15 = 0;
                int n16 = 0;
                for (n8 = 0; n8 < 4; ++n8) {
                    n7 = Math.min(n - 1, j * 2 + (n8 & 1));
                    n6 = Math.min(n2 - 1, i * 2 + (n8 >> 1));
                    n5 = nArray[n6 * n + n7];
                    int n17 = n5 >>> 24;
                    n9 += n17;
                    n10 += (n5 >> 16 & 0xFF) * n17;
                    n11 += (n5 >> 8 & 0xFF) * n17;
                    n12 += (n5 & 0xFF) * n17;
                    n14 += n5 >> 16 & 0xFF;
                    n15 += n5 >> 8 & 0xFF;
                    n16 += n5 & 0xFF;
                    ++n13;
                }
                n8 = (n9 + 2) / 4;
                n7 = n9 > 0 ? n10 / n9 : n14 / n13;
                n6 = n9 > 0 ? n11 / n9 : n15 / n13;
                n5 = n9 > 0 ? n12 / n9 : n16 / n13;
                nArray2[i * n3 + j] = n8 << 24 | n7 << 16 | n6 << 8 | n5;
            }
        }
        return nArray2;
    }

    static float noise(float f, float f2, int n) {
        int n2 = (int)Math.floor(f);
        int n3 = (int)Math.floor(f2);
        float f3 = f - (float)n2;
        float f4 = f2 - (float)n3;
        f3 = f3 * f3 * (3.0f - 2.0f * f3);
        f4 = f4 * f4 * (3.0f - 2.0f * f4);
        float f5 = WingAtlas.hash(n2 + n3 * 7919, n);
        float f6 = WingAtlas.hash(n2 + 1 + n3 * 7919, n);
        float f7 = WingAtlas.hash(n2 + (n3 + 1) * 7919, n);
        float f8 = WingAtlas.hash(n2 + 1 + (n3 + 1) * 7919, n);
        return WingAtlas.lerp(WingAtlas.lerp(f5, f6, f3), WingAtlas.lerp(f7, f8, f3), f4);
    }

    static float hash(int n, int n2) {
        int n3 = n * 668265261 ^ n2 * 374761393;
        n3 ^= n3 >>> 15;
        n3 *= -2048144789;
        n3 ^= n3 >>> 13;
        n3 *= -1028477387;
        n3 ^= n3 >>> 16;
        return (float)(n3 & 0xFFFFFF) / 1.6777216E7f;
    }

    static float fract(float f) {
        return f - (float)Math.floor(f);
    }

    static float clamp01(float f) {
        return f < 0.0f ? 0.0f : Math.min(f, 1.0f);
    }

    static float smooth(float f, float f2, float f3) {
        float f4 = WingAtlas.clamp01((f3 - f) / (f2 - f));
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    static float lerp(float f, float f2, float f3) {
        return f + (f2 - f) * f3;
    }

    record FeatherShape(float shaft, float outer, float inner, float base, float rise, float taper, float cap, float round, float notch, float notchOuter, float notchInner, float wave, float bend, float splits, float splitDepth, float fluff, int glow, int seed) {
    }

    static final class Sprite {
        final int x;
        final int y;
        final int w;
        final int h;
        final float u0;
        final float v0;
        final float u1;
        final float v1;

        Sprite(int n, int n2, int n3, int n4) {
            this.x = n;
            this.y = n2;
            this.w = n3;
            this.h = n4;
            this.u0 = (float)n / 2048.0f;
            this.v0 = (float)n2 / 1024.0f;
            this.u1 = (float)(n + n3) / 2048.0f;
            this.v1 = (float)(n2 + n4) / 1024.0f;
        }

        float u(float f) {
            return this.u0 + (this.u1 - this.u0) * f;
        }

        float v(float f) {
            return this.v1 + (this.v0 - this.v1) * f;
        }

        float vDown(float f) {
            return this.v0 + (this.v1 - this.v0) * f;
        }
    }
}

