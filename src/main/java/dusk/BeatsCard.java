/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4184
 *  org.joml.Matrix3x2fStack
 *  org.lwjgl.system.MemoryUtil
 */
package dusk;

import dusk.NowPlaying;
import dusk.NvgCanvas;
import dusk.StreamHud;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import org.joml.Matrix3x2fStack;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryUtil;

final class BeatsCard {
    static final int MARGIN = 12;
    static final int PAD = 7;
    static final int ART = 40;
    static final int HEIGHT = 54;
    static final int ROW = 11;
    static final int RADIUS = 11;
    static final int SPOTIFY_GREEN = 1947988;
    private static final NvgCanvas card = new NvgCanvas("card");
    private static final NvgCanvas lyric = new NvgCanvas("lyric");
    private static final NVGColor ca = NVGColor.create();
    private static final NVGColor cb = NVGColor.create();
    private static final NVGPaint paint = NVGPaint.create();
    private static final float[] bounds = new float[4];
    private static NowPlaying.Art shownArt;
    private static int artImage;
    private static long artAt;
    private static String shownKey;
    private static long keyAt;
    private static String shownLine;
    private static long lineAt;
    private static boolean glassOn;

    private BeatsCard() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static boolean draw(class_332 class_3322, class_310 class_3102) {
        if (!NvgCanvas.available()) {
            return false;
        }
        NowPlaying nowPlaying = StreamHud.media;
        NowPlaying.Track track = nowPlaying.current;
        List<String> list = nowPlaying.history;
        int n = class_3322.method_51421();
        int n2 = class_3322.method_51443();
        int n3 = Math.min(n - 10, 236);
        if (n3 < 150) {
            return true;
        }
        int n4 = (Boolean)StreamHud.player.recent.get() != false && track != null ? Math.min(3, list.size()) : 0;
        int n5 = n4 == 0 ? 0 : 5 + n4 * 11 + 8;
        int n6 = 5 + (n - n3 - 10) * (Integer)StreamHud.player.x.get() / 100;
        int n7 = 4 + Math.max(0, n2 - 54 - 8 - n5) * (Integer)StreamHud.player.y.get() / 100;
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        try {
            matrix3x2fStack.translate((float)n6, (float)n7);
            glassOn = StreamHud.glass.draw(class_3322, 0, n3, 54, 255) != 255;
        }
        finally {
            matrix3x2fStack.popMatrix();
        }
        float f3 = Math.max(1, class_3102.method_22683().method_4495());
        int n8 = n3 + 24;
        int n9 = 54 + n5 + 24;
        if (card.render(Math.round((float)n8 * f3), Math.round((float)n9 * f3), f3, (l, f, f2) -> BeatsCard.paintCard(l, n3, n4, track, list, nowPlaying))) {
            card.draw(class_3322, n6 - 12, n7 - 12, n8, n9);
        }
        BeatsCard.drawLyrics(class_3322, class_3102, nowPlaying, track, n, n2, n7, 54 + n5, f3);
        return true;
    }

    private static void paintCard(long l, int n, int n2, NowPlaying.Track track, List<String> list, NowPlaying nowPlaying) {
        float f;
        float f2;
        float f3;
        float f4;
        String string;
        long l2 = System.nanoTime();
        float f5 = 12.0f;
        float f6 = 12.0f;
        NowPlaying.Art art = nowPlaying.art;
        if (!(art == null || track != null && art.key().equals(track.key()))) {
            art = null;
        }
        BeatsCard.updateArt(l, art, l2);
        int n3 = art != null ? art.accent() : 1947988;
        String string2 = string = track == null ? "" : track.key();
        if (!string.equals(shownKey)) {
            shownKey = string;
            keyAt = l2;
        }
        BeatsCard.shadow(l, f5, f6, n, 54.0f, 11.0f, 0.5f);
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgRoundedRect(l, f5, f6, n, 54.0f, 11.0f);
        NanoVG.nvgFillColor(l, BeatsCard.rgba(ca, 920592, glassOn ? 0.4f : 0.86f));
        NanoVG.nvgFill(l);
        NanoVG.nvgLinearGradient(l, f5, 0.0f, f5 + (float)n * 0.8f, 0.0f, BeatsCard.rgba(ca, n3, 0.24f), BeatsCard.rgba(cb, n3, 0.0f), paint);
        NanoVG.nvgFillPaint(l, paint);
        NanoVG.nvgFill(l);
        NanoVG.nvgLinearGradient(l, 0.0f, f6, 0.0f, f6 + 32.4f, BeatsCard.white(ca, 0.085f), BeatsCard.white(cb, 0.0f), paint);
        NanoVG.nvgFillPaint(l, paint);
        NanoVG.nvgFill(l);
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgRoundedRect(l, f5 + 0.5f, f6 + 0.5f, (float)n - 1.0f, 53.0f, 10.5f);
        NanoVG.nvgStrokeWidth(l, 1.0f);
        NanoVG.nvgStrokeColor(l, BeatsCard.white(ca, 0.12f));
        NanoVG.nvgStroke(l);
        float f7 = f5 + 7.0f;
        float f8 = f6 + 7.0f;
        float f9 = f4 = artImage == 0 ? 0.0f : BeatsCard.ease((float)(l2 - artAt) / 2.6E8f);
        if (f4 < 1.0f) {
            BeatsCard.placeholder(l, f7, f8, n3);
        }
        if (artImage != 0) {
            NanoVG.nvgImagePattern(l, f7, f8, 40.0f, 40.0f, 0.0f, artImage, f4, paint);
            NanoVG.nvgBeginPath(l);
            NanoVG.nvgRoundedRect(l, f7, f8, 40.0f, 40.0f, 7.0f);
            NanoVG.nvgFillPaint(l, paint);
            NanoVG.nvgFill(l);
        }
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgRoundedRect(l, f7 + 0.5f, f8 + 0.5f, 39.0f, 39.0f, 6.5f);
        NanoVG.nvgStrokeColor(l, BeatsCard.white(ca, 0.1f));
        NanoVG.nvgStroke(l);
        float f10 = f7 + 40.0f + 9.0f;
        float f11 = f5 + (float)n - 7.0f;
        String string3 = track == null ? "Spotify" : track.title();
        String string4 = track == null ? nowPlaying.status : track.artist();
        NvgCanvas.needCjk(string3);
        NvgCanvas.needCjk(string4);
        float f12 = BeatsCard.ease((float)(l2 - keyAt) / 3.0E8f);
        float f13 = (1.0f - f12) * 3.0f;
        NanoVG.nvgTextAlign(l, 9);
        NanoVG.nvgFontBlur(l, 0.0f);
        NanoVG.nvgFontFaceId(l, NvgCanvas.sansBold);
        NanoVG.nvgFontSize(l, 11.5f);
        NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.97f * f12));
        BeatsCard.marquee(l, string3, f10, f6 + 8.0f + f13, f11 - (track == null ? 0.0f : 19.0f) - f10, l2);
        NanoVG.nvgFontFaceId(l, NvgCanvas.sans);
        NanoVG.nvgFontSize(l, 9.5f);
        NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.62f * f12));
        NanoVG.nvgText(l, f10, f6 + 21.5f + f13, BeatsCard.ellipsize(l, string4, f11 - f10));
        if (track != null) {
            boolean bl = track.playing();
            long l3 = track.time();
            long l4 = track.duration();
            BeatsCard.equalizer(l, f11 - 12.6f, f6 + 18.0f, n3, bl, l2);
            NanoVG.nvgFontFaceId(l, NvgCanvas.mono);
            NanoVG.nvgFontSize(l, 7.5f);
            NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.52f));
            NanoVG.nvgTextAlign(l, 9);
            NanoVG.nvgText(l, f10, f6 + 33.0f, StreamHud.clock(l3));
            NanoVG.nvgTextAlign(l, 12);
            NanoVG.nvgText(l, f11, f6 + 33.0f, l4 > 0L ? StreamHud.clock(l4) : "--:--");
            float f14 = f6 + 43.0f;
            f3 = f11 - f10;
            NanoVG.nvgBeginPath(l);
            NanoVG.nvgRoundedRect(l, f10, f14, f3, 3.0f, 1.5f);
            NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.16f));
            NanoVG.nvgFill(l);
            if (l4 > 0L) {
                f2 = Math.max(0.0f, Math.min(1.0f, (float)l3 / (float)l4));
                f = Math.max(3.0f, f3 * f2);
                NanoVG.nvgBeginPath(l);
                NanoVG.nvgRoundedRect(l, f10, f14, f, 3.0f, 1.5f);
                NanoVG.nvgLinearGradient(l, f10, 0.0f, f10 + f, 0.0f, BeatsCard.rgba(ca, n3, 0.7f), BeatsCard.rgba(cb, n3, 1.0f), paint);
                NanoVG.nvgFillPaint(l, paint);
                NanoVG.nvgFill(l);
                float f15 = f10 + f;
                NanoVG.nvgBoxGradient(l, f15 - 3.0f, f14 - 1.5f, 6.0f, 6.0f, 3.0f, 5.0f, BeatsCard.rgba(ca, n3, bl ? 0.55f : 0.25f), BeatsCard.rgba(cb, n3, 0.0f), paint);
                NanoVG.nvgBeginPath(l);
                NanoVG.nvgCircle(l, f15, f14 + 1.5f, 8.0f);
                NanoVG.nvgFillPaint(l, paint);
                NanoVG.nvgFill(l);
                NanoVG.nvgBeginPath(l);
                NanoVG.nvgCircle(l, f15, f14 + 1.5f, 3.1f);
                NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.97f));
                NanoVG.nvgFill(l);
            }
        }
        if (n2 > 0) {
            float f16 = f6 + 54.0f + 5.0f;
            float f17 = (float)(n2 * 11) + 8.0f;
            BeatsCard.shadow(l, f5, f16, n, f17, 8.0f, 0.32f);
            NanoVG.nvgBeginPath(l);
            NanoVG.nvgRoundedRect(l, f5, f16, n, f17, 8.0f);
            NanoVG.nvgFillColor(l, BeatsCard.rgba(ca, 920592, 0.82f));
            NanoVG.nvgFill(l);
            NanoVG.nvgBeginPath(l);
            NanoVG.nvgRoundedRect(l, f5 + 0.5f, f16 + 0.5f, (float)n - 1.0f, f17 - 1.0f, 7.5f);
            NanoVG.nvgStrokeColor(l, BeatsCard.white(ca, 0.08f));
            NanoVG.nvgStroke(l);
            NanoVG.nvgTextAlign(l, 9);
            for (int i = 0; i < n2; ++i) {
                String[] stringArray = list.get(i).split("\n", 2);
                String string5 = stringArray[0];
                String string6 = stringArray.length > 1 ? stringArray[1] : stringArray[0];
                NvgCanvas.needCjk(string6);
                NvgCanvas.needCjk(string5);
                f3 = f16 + 4.5f + (float)(i * 11);
                NanoVG.nvgFontFaceId(l, NvgCanvas.mono);
                NanoVG.nvgFontSize(l, 7.0f);
                NanoVG.nvgFillColor(l, BeatsCard.rgba(ca, n3, 0.75f));
                NanoVG.nvgText(l, f5 + 9.0f, f3 + 1.6f, Integer.toString(i + 1));
                f2 = f5 + 20.0f;
                f = f5 + (float)n - 9.0f - f2;
                NanoVG.nvgFontFaceId(l, NvgCanvas.sans);
                NanoVG.nvgFontSize(l, 8.5f);
                NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.8f));
                String string7 = BeatsCard.ellipsize(l, string6, f * (string5.isBlank() ? 1.0f : 0.62f));
                float f18 = NanoVG.nvgText(l, f2, f3, string7) - f2;
                if (string5.isBlank() || !(f - f18 > 18.0f)) continue;
                NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.42f));
                NanoVG.nvgText(l, f2 + f18, f3, BeatsCard.ellipsize(l, "  \u00b7  " + string5, f - f18));
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void updateArt(long l, NowPlaying.Art art, long l2) {
        if (art != shownArt) {
            if (artImage != 0) {
                NanoVG.nvgDeleteImage(l, artImage);
                artImage = 0;
            }
            shownArt = art;
            if (art != null) {
                ByteBuffer byteBuffer = MemoryUtil.memAlloc((int)art.rgba().length);
                try {
                    byteBuffer.put(art.rgba()).flip();
                    artImage = Math.max(0, NanoVG.nvgCreateImageRGBA(l, art.size(), art.size(), 1, byteBuffer));
                }
                finally {
                    MemoryUtil.memFree((Buffer)byteBuffer);
                }
                artAt = l2;
            }
        }
    }

    private static void placeholder(long l, float f, float f2, int n) {
        NanoVG.nvgLinearGradient(l, f, f2, f + 40.0f, f2 + 40.0f, BeatsCard.rgba(ca, n, 0.55f), BeatsCard.rgba(cb, 0x14141C, 0.95f), paint);
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgRoundedRect(l, f, f2, 40.0f, 40.0f, 7.0f);
        NanoVG.nvgFillPaint(l, paint);
        NanoVG.nvgFill(l);
        NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.88f));
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgEllipse(l, f + 16.5f, f2 + 27.0f, 4.6f, 3.6f);
        NanoVG.nvgFill(l);
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgRect(l, f + 19.6f, f2 + 11.5f, 1.8f, 15.5f);
        NanoVG.nvgFill(l);
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgMoveTo(l, f + 19.6f, f2 + 11.5f);
        NanoVG.nvgLineTo(l, f + 27.5f, f2 + 14.5f);
        NanoVG.nvgLineTo(l, f + 27.5f, f2 + 18.0f);
        NanoVG.nvgLineTo(l, f + 21.4f, f2 + 15.6f);
        NanoVG.nvgClosePath(l);
        NanoVG.nvgFill(l);
    }

    private static void equalizer(long l, float f, float f2, int n, boolean bl, long l2) {
        double d = (double)l2 / 1000000.0;
        NanoVG.nvgFillColor(l, BeatsCard.rgba(ca, n, bl ? 1.0f : 0.5f));
        for (int i = 0; i < 4; ++i) {
            float f3;
            if (bl) {
                double d2 = (0.5 + 0.5 * Math.sin(d * 0.0086 + (double)i * 1.7)) * (0.62 + 0.38 * Math.sin(d * 0.0033 + (double)i * 2.3));
                f3 = 2.5f + 7.0f * (float)Math.max(0.0, d2);
            } else {
                f3 = i % 2 == 0 ? 2.5f : 4.0f;
            }
            NanoVG.nvgBeginPath(l);
            NanoVG.nvgRoundedRect(l, f + (float)i * 3.4f, f2 - f3, 2.1f, f3, 1.05f);
            NanoVG.nvgFill(l);
        }
    }

    private static void shadow(long l, float f, float f2, float f3, float f4, float f5, float f6) {
        NanoVG.nvgBoxGradient(l, f, f2 + 2.5f, f3, f4, f5 + 2.0f, 11.0f, BeatsCard.rgba(ca, 0, f6), BeatsCard.rgba(cb, 0, 0.0f), paint);
        NanoVG.nvgBeginPath(l);
        NanoVG.nvgRect(l, f - 12.0f, f2 - 12.0f, f3 + 24.0f, f4 + 24.0f);
        NanoVG.nvgRoundedRect(l, f, f2, f3, f4, f5);
        NanoVG.nvgPathWinding(l, 2);
        NanoVG.nvgFillPaint(l, paint);
        NanoVG.nvgFill(l);
    }

    private static void marquee(long l, String string, float f, float f2, float f3, long l2) {
        float f4 = NanoVG.nvgTextBounds(l, 0.0f, 0.0f, (CharSequence)string, bounds);
        if (f4 <= f3) {
            NanoVG.nvgText(l, f, f2, string);
        } else {
            double d = 2.4;
            float f5 = 30.0f;
            float f6 = f4 + f5;
            double d2 = 22.0;
            double d3 = d + (double)f6 / d2;
            double d4 = (double)(l2 - keyAt) / 1.0E9 % d3;
            float f7 = d4 < d ? 0.0f : (float)((d4 - d) * d2);
            NanoVG.nvgSave(l);
            NanoVG.nvgIntersectScissor(l, f, f2 - 3.0f, f3, 18.0f);
            NanoVG.nvgText(l, f - f7, f2, string);
            NanoVG.nvgText(l, f - f7 + f6, f2, string);
            NanoVG.nvgRestore(l);
        }
    }

    private static String ellipsize(long l, String string, float f) {
        if (string == null || string.isEmpty() || f <= 0.0f) {
            return "";
        }
        if (NanoVG.nvgTextBounds(l, 0.0f, 0.0f, (CharSequence)string, bounds) <= f) {
            return string;
        }
        int n = 0;
        int n2 = string.length();
        while (n < n2) {
            int n3 = (n + n2 + 1) / 2;
            if (NanoVG.nvgTextBounds(l, 0.0f, 0.0f, (CharSequence)(BeatsCard.cut(string, n3) + "\u2026"), bounds) <= f) {
                n = n3;
                continue;
            }
            n2 = n3 - 1;
        }
        return n == 0 ? "\u2026" : BeatsCard.cut(string, n).stripTrailing() + "\u2026";
    }

    private static String cut(String string, int n) {
        if (n > 0 && n < string.length() && Character.isHighSurrogate(string.charAt(n - 1))) {
            --n;
        }
        return string.substring(0, n);
    }

    private static void drawLyrics(class_332 class_3322, class_310 class_3102, NowPlaying nowPlaying, NowPlaying.Track track, int n, int n2, int n3, int n4, float f3) {
        Map.Entry<Long, String> entry;
        NowPlaying.Words words = nowPlaying.words;
        if (((Boolean)StreamHud.player.sky.get()).booleanValue() && track != null && words != null && words.key().equals(track.key()) && (entry = words.lines().floorEntry(track.time() + (long)((Integer)StreamHud.player.sync.get()).intValue())) != null && !entry.getValue().isBlank()) {
            class_4184 class_41842 = class_3102.field_1773.method_19418();
            double d = Math.toRadians(class_41842.method_19330());
            class_243 class_2432 = class_41842.method_71156().method_1031(-80.0 * Math.sin(d), 80.0 * Math.tan(Math.toRadians(((Integer)StreamHud.player.elevation.get()).intValue())), 80.0 * Math.cos(d));
            class_243 class_2433 = class_3102.field_1773.method_70778(class_2432);
            if (class_2433.method_10215() >= -1.0 && class_2433.method_10215() < 1.0 && Math.abs(class_2433.method_10214()) < 1.0) {
                String string;
                int n5 = (int)((1.0 - class_2433.method_10214()) * (double)n2 / 2.0);
                if (n5 > n3 - 16 && n5 < n3 + n4 + 14) {
                    n5 = n3 + n4 + 18;
                }
                if (!(string = entry.getValue()).equals(shownLine)) {
                    shownLine = string;
                    lineAt = System.nanoTime();
                }
                int n6 = 36;
                if (lyric.render(Math.round((float)n * f3), Math.round((float)n6 * f3), f3, (l, f, f2) -> BeatsCard.paintLyric(l, string, f, f2))) {
                    lyric.draw(class_3322, 0.0f, (float)n5 - (float)n6 / 2.0f, n, n6);
                }
            }
        }
    }

    private static void paintLyric(long l, String string, float f, float f2) {
        NvgCanvas.needCjk(string);
        float f3 = BeatsCard.ease((float)(System.nanoTime() - lineAt) / 2.4E8f);
        NanoVG.nvgFontFaceId(l, NvgCanvas.sansBold);
        NanoVG.nvgFontSize(l, 12.0f);
        float f4 = Math.max(1.0f, NanoVG.nvgTextBounds(l, 0.0f, 0.0f, (CharSequence)string, bounds));
        float f5 = 12.0f * Math.max(0.85f, Math.min(1.45f, (f - 22.0f) / f4));
        NanoVG.nvgFontSize(l, f5);
        String string2 = BeatsCard.ellipsize(l, string, f - 18.0f);
        float f6 = f / 2.0f;
        float f7 = f2 / 2.0f + (1.0f - f3) * 4.0f;
        NanoVG.nvgTextAlign(l, 18);
        NanoVG.nvgFontBlur(l, 6.0f);
        NanoVG.nvgFillColor(l, BeatsCard.rgba(ca, 0, 0.7f * f3));
        NanoVG.nvgText(l, f6, f7 + 1.0f, string2);
        NanoVG.nvgFontBlur(l, 0.0f);
        NanoVG.nvgFillColor(l, BeatsCard.white(ca, 0.97f * f3));
        NanoVG.nvgText(l, f6, f7, string2);
    }

    private static float ease(float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        return 1.0f - (1.0f - f) * (1.0f - f) * (1.0f - f);
    }

    private static NVGColor rgba(NVGColor nVGColor, int n, float f) {
        return NanoVG.nvgRGBAf((float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, Math.max(0.0f, Math.min(1.0f, f)), nVGColor);
    }

    private static NVGColor white(NVGColor nVGColor, float f) {
        return NanoVG.nvgRGBAf(1.0f, 1.0f, 1.0f, Math.max(0.0f, Math.min(1.0f, f)), nVGColor);
    }

    static {
        shownKey = "";
        shownLine = "";
    }
}

