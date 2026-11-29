/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_12137
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_3532
 *  net.minecraft.class_4184
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fStack
 *  org.joml.Matrix3x2fc
 */
package dev.sober.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import dev.sober.SoberClient;
import dev.sober.mixin.GameRendererAccessor;
import dev.sober.modules.SpotifyPlayer;
import dev.sober.util.spotify.Lyrics;
import dev.sober.util.spotify.NowPlaying;
import dev.sober.util.spotify.PlaybackClock;
import dev.sober.util.spotify.SyncedLyrics;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;

public final class SkyLyrics {
    private static final int EM = 80;
    private static final int PAD = 30;
    private static final int TEX_W = 1600;
    private static final int TEX_H = 400;
    private static final int MAX_ROW = 1480;
    private static final float ROW_H = 92.799995f;
    private static final double DISTANCE = 100.0;
    private static final double TILT = Math.toRadians(10.0);
    private static final long FADE_IN = 220L;
    private static final long FADE_OUT = 380L;
    private static final Slot[] SLOTS = new Slot[]{new Slot(0), new Slot(1)};
    private static Font font;
    private static Slot current;
    private static Slot previous;
    private static String shown;
    private static final PlaybackClock CLOCK;
    private static float anchorYaw;
    private static long lastFrame;
    private static long statusSince;
    private static String statusSong;
    private static Lyrics.Status statusShown;

    private SkyLyrics() {
    }

    private static Font font() {
        if (font == null) {
            try (InputStream stream = class_310.method_1551().method_1478().open(class_2960.method_60655((String)"sober", (String)"font/ubuntu-bold.ttf"));){
                font = Font.createFont(0, stream).deriveFont(80.0f);
            }
            catch (Exception e) {
                SoberClient.LOG.warn("Could not load the sky lyrics font", (Throwable)e);
                font = new Font("SansSerif", 1, 80);
            }
        }
        return font;
    }

    public static void render(class_332 context, float tickProgress) {
        class_310 mc = class_310.method_1551();
        SpotifyPlayer module = SpotifyPlayer.active();
        long now = System.currentTimeMillis();
        float dt = lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(now - lastFrame) / 1000.0f);
        lastFrame = now;
        if (module != null && module.skyLyrics() && mc.field_1687 != null && mc.field_1724 != null) {
            NowPlaying track = module.nowPlaying();
            String text = "";
            SyncedLyrics.Line line = null;
            long lineEnd = 0L;
            long position = 0L;
            String key = "";
            float size = 1.0f;
            if (track != null && track.active() && track.hasTimeline() && module.wantsLyrics(track)) {
                CLOCK.update(track, now);
                Lyrics lyrics = module.lyricsFor(track);
                Lyrics.Status status = lyrics == null ? Lyrics.Status.LOADING : lyrics.status();
                String song = track.title() + "|" + track.artist();
                if (!song.equals(statusSong) || status != statusShown) {
                    statusSong = song;
                    statusShown = status;
                    statusSince = now;
                }
                if (status == Lyrics.Status.SYNCED) {
                    SyncedLyrics synced = lyrics.synced();
                    int index = synced.indexAt(position = CLOCK.positionAt(now));
                    if (index >= 0) {
                        line = synced.line(index);
                        text = line.text();
                        lineEnd = index + 1 < synced.size() ? synced.line(index + 1).timeMs() : line.timeMs() + 5000L;
                        key = line.timeMs() + "|" + text;
                    }
                } else {
                    String message = SkyLyrics.message(status, now - statusSince);
                    if (message != null) {
                        text = message;
                        line = new SyncedLyrics.Line(0L, message, List.of());
                        lineEnd = 1L;
                        position = 60000L;
                        size = 0.42f;
                        key = "message|" + message + "|" + song;
                    }
                }
            }
            if (!((String)key).equals(shown)) {
                shown = key;
                if (current != null) {
                    SkyLyrics.current.goneAt = now;
                    previous = current;
                }
                current = null;
                if (!text.isEmpty()) {
                    Slot slot = previous == SLOTS[0] ? SLOTS[1] : SLOTS[0];
                    SkyLyrics.build(slot, text, line, lineEnd, now - (position - line.timeMs()));
                    slot.size = size;
                    current = slot;
                }
            }
            if (previous != null && now - SkyLyrics.previous.goneAt > 380L) {
                previous = null;
            }
            if (current != null || previous != null) {
                class_4184 camera = mc.field_1773.method_19418();
                float yaw = camera.method_19330();
                float pitch = camera.method_19329();
                if (Float.isNaN(anchorYaw)) {
                    anchorYaw = yaw;
                }
                anchorYaw += class_3532.method_15393((float)(yaw - anchorYaw)) * (1.0f - (float)Math.exp(-dt * 0.9f));
                float fov = ((GameRendererAccessor)mc.field_1773).sober$getFov(camera, tickProgress, true);
                int sw = context.method_51421();
                int sh = context.method_51443();
                double focal = (double)sh / 2.0 / Math.tan(Math.toRadians(fov) / 2.0);
                double[] forward = SkyLyrics.direction(yaw, pitch);
                double[] right = SkyLyrics.normalize(SkyLyrics.cross(forward, new double[]{0.0, 1.0, 0.0}));
                double[] up = SkyLyrics.cross(right, forward);
                double elevation = module.skyHeight();
                double[] center = SkyLyrics.scale(SkyLyrics.direction(anchorYaw, (float)(-elevation)), 100.0);
                double[] axisX = SkyLyrics.normalize(SkyLyrics.cross(SkyLyrics.direction(anchorYaw, 0.0f), new double[]{0.0, 1.0, 0.0}));
                double[] p0 = SkyLyrics.project(center, forward, right, up, focal, sw, sh);
                double[] px = SkyLyrics.project(SkyLyrics.add(center, axisX), forward, right, up, focal, sw, sh);
                if (p0 != null && px != null) {
                    double unit = focal * Math.tan(Math.toRadians(6.0 * (double)module.skySize())) / 80.0;
                    double angle = class_3532.method_15350((double)Math.atan2(px[1] - p0[1], px[0] - p0[0]), (double)(-TILT), (double)TILT);
                    double ax = Math.cos(angle) * unit;
                    double ay = Math.sin(angle) * unit;
                    double bx = Math.sin(angle) * unit;
                    double by = -Math.cos(angle) * unit;
                    if (previous != null) {
                        float fade = 1.0f - (float)(now - SkyLyrics.previous.goneAt) / 380.0f;
                        SkyLyrics.draw(context, previous, p0, ax, ay, bx, by, now, class_3532.method_15363((float)fade, (float)0.0f, (float)1.0f), (1.0f - fade) * 80.0f * 0.5f);
                    }
                    if (current != null) {
                        SkyLyrics.draw(context, current, p0, ax, ay, bx, by, now, 1.0f, 0.0f);
                    }
                }
            }
        } else {
            shown = "";
            previous = null;
            current = null;
            anchorYaw = Float.NaN;
        }
    }

    private static String message(Lyrics.Status status, long since) {
        return switch (status) {
            case Lyrics.Status.LOADING -> {
                if (since > 1500L) {
                    yield "Loading lyrics\u2026";
                }
                yield null;
            }
            case Lyrics.Status.PLAIN, Lyrics.Status.NOT_FOUND -> {
                if (since < 6000L) {
                    yield "No synced lyrics for this song";
                }
                yield null;
            }
            case Lyrics.Status.INSTRUMENTAL -> {
                if (since < 6000L) {
                    yield "Instrumental";
                }
                yield null;
            }
            case Lyrics.Status.UNAVAILABLE -> {
                if (since < 6000L) {
                    yield "Lyrics are offline right now";
                }
                yield null;
            }
            default -> null;
        };
    }

    private static void draw(class_332 context, Slot slot, double[] p0, double ax, double ay, double bx, double by, long now, float alpha, float lift) {
        alpha *= slot.size < 1.0f ? 0.7f : 1.0f;
        double cx = (double)slot.w / 2.0;
        double cy = (double)slot.h / 2.0 + (double)lift;
        Matrix3x2f transform = new Matrix3x2f((float)(ax *= (double)slot.size), (float)ay, (float)(-bx), (float)(-(by *= (double)slot.size)), (float)(p0[0] - ax * cx + (bx *= (double)slot.size) * cy), (float)(p0[1] - (ay *= (double)slot.size) * cx + by * cy));
        Matrix3x2fStack matrices = context.method_51448();
        for (Word word : slot.words) {
            float reveal = class_3532.method_15363((float)((float)(now - word.at()) / 220.0f), (float)0.0f, (float)1.0f);
            float a = reveal * alpha;
            if (a <= 0.004f) continue;
            float rise = (1.0f - reveal) * (1.0f - reveal) * 80.0f * 0.22f;
            int top = slot.bands[word.row()];
            int bottom = slot.bands[word.row() + 1];
            matrices.pushMatrix();
            matrices.mul((Matrix3x2fc)transform);
            matrices.translate(0.0f, rise);
            context.method_25293(class_10799.field_56883, slot.id, word.x0(), top, (float)word.x0(), (float)top, word.x1() - word.x0(), bottom - top, word.x1() - word.x0(), bottom - top, 1600, 400, Math.round(a * 255.0f) << 24 | 0xFFFFFF);
            matrices.popMatrix();
        }
    }

    private static void build(Slot slot, String text, SyncedLyrics.Line line, long lineEnd, long lineStartAt) {
        slot.ensure();
        slot.goneAt = -1L;
        slot.words.clear();
        Font f = SkyLyrics.font();
        FontRenderContext frc = new FontRenderContext(null, true, true);
        String[] words = text.split(" ");
        float space = (float)f.getStringBounds(" ", frc).getWidth();
        float[] widths = new float[words.length];
        for (int i = 0; i < words.length; ++i) {
            widths[i] = (float)f.getStringBounds(words[i], frc).getWidth();
        }
        ArrayList<int[]> rows = new ArrayList<int[]>();
        ArrayList<Float> rowWidths = new ArrayList<Float>();
        int start = 0;
        float width = 0.0f;
        for (int i = 0; i < words.length; ++i) {
            float next;
            float f2 = next = width == 0.0f ? widths[i] : width + space + widths[i];
            if (width > 0.0f && next > 1480.0f && rows.size() < 2) {
                rows.add(new int[]{start, i});
                rowWidths.add(Float.valueOf(width));
                start = i;
                width = widths[i];
                continue;
            }
            width = next;
        }
        rows.add(new int[]{start, words.length});
        rowWidths.add(Float.valueOf(width));
        float widest = 0.0f;
        Iterator next = rowWidths.iterator();
        while (next.hasNext()) {
            float w = ((Float)next.next()).floatValue();
            widest = Math.max(widest, w);
        }
        float shrink = widest > 1480.0f ? 1480.0f / widest : 1.0f;
        Font drawFont = shrink < 1.0f ? f.deriveFont(80.0f * shrink) : f;
        slot.w = Math.min(1600, Math.round(Math.min(widest, 1480.0f)) + 60 + 8);
        slot.h = Math.min(400, Math.round((float)rows.size() * 92.799995f) + 60);
        BufferedImage glyphs = new BufferedImage(slot.w, slot.h, 2);
        Graphics2D g = glyphs.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setFont(drawFont);
        g.setColor(Color.WHITE);
        int total = Math.max(1, text.replace(" ", "").length());
        long span = Math.max(600L, Math.min(lineEnd - line.timeMs(), Math.max(900L, (long)total * 90L)) * 9L / 10L);
        List<Long> times = line.wordTimes();
        int before = 0;
        slot.bands = new int[rows.size() + 1];
        for (int r = 0; r < rows.size(); ++r) {
            int i;
            int[] row = (int[])rows.get(r);
            float rowW = ((Float)rowWidths.get(r)).floatValue() * shrink;
            float x = ((float)slot.w - rowW) / 2.0f;
            float baseline = 30.0f + (float)r * 92.799995f + 68.8f;
            slot.bands[r] = r == 0 ? 0 : Math.round(30.0f + (float)r * 92.799995f);
            float[] lefts = new float[row[1] - row[0]];
            float[] rights = new float[row[1] - row[0]];
            for (i = row[0]; i < row[1]; ++i) {
                g.drawString(words[i], x, baseline);
                lefts[i - row[0]] = x;
                rights[i - row[0]] = x + widths[i] * shrink;
                x += (widths[i] + space) * shrink;
            }
            for (i = row[0]; i < row[1]; ++i) {
                int j = i - row[0];
                int x0 = j == 0 ? 0 : Math.round((rights[j - 1] + lefts[j]) / 2.0f);
                int x1 = j == lefts.length - 1 ? slot.w : Math.round((rights[j] + lefts[j + 1]) / 2.0f);
                long at = times.size() == words.length ? lineStartAt + (times.get(i) - line.timeMs()) : lineStartAt + span * (long)before / (long)total;
                slot.words.add(new Word(r, x0, x1, at));
                before += words[i].length();
            }
        }
        slot.bands[rows.size()] = slot.h;
        g.dispose();
        int w = slot.w;
        int h = slot.h;
        float[] alpha = new float[w * h];
        int[] pixels = glyphs.getRGB(0, 0, w, h, null, 0, w);
        for (int i = 0; i < pixels.length; ++i) {
            alpha[i] = (float)(pixels[i] >>> 24) / 255.0f;
        }
        float[] glow = SkyLyrics.blur(SkyLyrics.blur(alpha, w, h, 9), w, h, 9);
        class_1011 image = slot.image;
        image.method_4326(0, 0, 1600, 400, 0);
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int i = y * w + x;
                float ink = alpha[i];
                float halo = Math.min(1.0f, glow[i] * 0.5f);
                float out = ink + halo * (1.0f - ink);
                if (out <= 0.0f) continue;
                float tint = ink / out;
                int r = Math.round(255.0f * tint + 228.0f * (1.0f - tint));
                int gg = Math.round(255.0f * tint + 214.0f * (1.0f - tint));
                image.method_61941(x, y, Math.round(out * 255.0f) << 24 | r << 16 | gg << 8 | 0xFF);
            }
        }
        slot.texture.method_4524();
    }

    private static float[] blur(float[] src, int w, int h, int radius) {
        float sum;
        float[] tmp = new float[w * h];
        float[] out = new float[w * h];
        float norm = 1.0f / (float)(2 * radius + 1);
        for (int y = 0; y < h; ++y) {
            int x;
            sum = 0.0f;
            for (x = -radius; x <= radius; ++x) {
                sum += src[y * w + class_3532.method_15340((int)x, (int)0, (int)(w - 1))];
            }
            for (x = 0; x < w; ++x) {
                tmp[y * w + x] = sum * norm;
                sum += src[y * w + Math.min(w - 1, x + radius + 1)] - src[y * w + Math.max(0, x - radius)];
            }
        }
        for (int x = 0; x < w; ++x) {
            int y;
            sum = 0.0f;
            for (y = -radius; y <= radius; ++y) {
                sum += tmp[class_3532.method_15340((int)y, (int)0, (int)(h - 1)) * w + x];
            }
            for (y = 0; y < h; ++y) {
                out[y * w + x] = sum * norm;
                sum += tmp[Math.min(h - 1, y + radius + 1) * w + x] - tmp[Math.max(0, y - radius) * w + x];
            }
        }
        return out;
    }

    private static double[] project(double[] p, double[] forward, double[] right, double[] up, double focal, int sw, int sh) {
        double[] dArray;
        double z = SkyLyrics.dot(p, forward);
        if (z < 1.0) {
            dArray = null;
        } else {
            double[] dArray2 = new double[2];
            dArray2[0] = (double)sw / 2.0 + SkyLyrics.dot(p, right) / z * focal;
            dArray = dArray2;
            dArray2[1] = (double)sh / 2.0 - SkyLyrics.dot(p, up) / z * focal;
        }
        return dArray;
    }

    private static double[] direction(float yaw, float pitch) {
        double y = Math.toRadians(yaw);
        double p = Math.toRadians(pitch);
        return new double[]{-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)};
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double[] normalize(double[] a) {
        double l = Math.sqrt(SkyLyrics.dot(a, a));
        return new double[]{a[0] / l, a[1] / l, a[2] / l};
    }

    private static double[] scale(double[] a, double s) {
        return new double[]{a[0] * s, a[1] * s, a[2] * s};
    }

    private static double[] add(double[] a, double[] b) {
        return new double[]{a[0] + b[0], a[1] + b[1], a[2] + b[2]};
    }

    static {
        shown = "";
        CLOCK = new PlaybackClock();
        anchorYaw = Float.NaN;
        statusSong = "";
    }

    private static final class Slot {
        final class_2960 id;
        class_1011 image;
        Texture texture;
        int w;
        int h;
        float size = 1.0f;
        final List<Word> words = new ArrayList<Word>();
        int[] bands = new int[0];
        long goneAt = -1L;

        Slot(int index) {
            this.id = class_2960.method_60655((String)"sober", (String)("sky_lyrics_" + index));
        }

        void ensure() {
            if (this.texture == null) {
                this.image = new class_1011(1600, 400, true);
                this.texture = new Texture(this.id, this.image);
                class_310.method_1551().method_1531().method_4616(this.id, (class_1044)this.texture);
            }
        }
    }

    private record Word(int row, int x0, int x1, long at) {
    }

    private static final class Texture
    extends class_1043 {
        Texture(class_2960 id, class_1011 image) {
            super(() -> ((class_2960)id).toString(), image);
        }

        public class_12137 method_75484() {
            return RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false);
        }
    }
}

