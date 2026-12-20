/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  org.lwjgl.system.MemoryUtil
 */
package dev.sober.gui;

import dev.sober.gui.BrandTextures;
import dev.sober.gui.CardTexture;
import dev.sober.gui.ScWidgets;
import dev.sober.gui.Smooth;
import dev.sober.gui.SoberScreen;
import dev.sober.modules.sc.ScSpotify;
import dev.sober.music.SpotifyLink;
import dev.sober.render.Color;
import dev.sober.setting.Setting;
import dev.sober.util.spotify.AlbumArt;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Locale;
import net.minecraft.class_332;
import org.lwjgl.system.MemoryUtil;

final class ScSpotifyCard {
    static final String SANS = "geist-semibold.ttf";
    static final String SANS_LIGHT = "geist-medium.ttf";
    static final String MONO = "robotomono-medium.ttf";
    static final String SKY = "inter-bold.ttf";
    static final int W = 172;
    private static final int ART = 32;
    private static final float[][] BUTTONS = new float[5][4];
    private static final float[] VOLUME = new float[4];
    private static final float[] PROGRESS = new float[4];
    private static boolean volumeShown;
    private static boolean buttonsShown;
    private static boolean progressShown;
    private static CardTexture art;
    private static int artVersion;

    private ScSpotifyCard() {
    }

    private static Layout layout(ScSpotify scSpotify) {
        float f = 39.0f;
        float f2 = -1.0f;
        float f3 = -1.0f;
        float f4 = -1.0f;
        if (scSpotify.progress.get().booleanValue()) {
            f3 = f + 6.0f;
            f += 10.0f;
        }
        if (scSpotify.buttons.get().booleanValue() || scSpotify.volumeBar.get().booleanValue()) {
            f4 = f + 10.0f;
            f += 19.0f;
        }
        return new Layout(f2, f3, f4, Math.max(46.0f, f + 6.0f));
    }

    static float height(ScSpotify scSpotify) {
        return ScSpotifyCard.layout(scSpotify).height();
    }

    static void draw(class_332 class_3322, ScSpotify scSpotify, int n, int n2, float f) {
        float f2;
        float f3;
        float f4;
        Object object;
        float f5;
        Layout layout = ScSpotifyCard.layout(scSpotify);
        boolean bl = SpotifyLink.connected;
        int n3 = ScSpotifyCard.color(scSpotify.accentColor);
        int n4 = ScSpotifyCard.color(scSpotify.iconColor);
        int n5 = ScSpotifyCard.color(scSpotify.artistColor);
        String string = scSpotify.mcFont.get() != false ? "minecraft" : SANS;
        String string2 = scSpotify.mcFont.get() != false ? "minecraft" : SANS_LIGHT;
        String string3 = scSpotify.mcFont.get() != false ? "minecraft" : MONO;
        int n6 = ScSpotifyCard.color(scSpotify.tintColor);
        if (n6 >>> 24 > 0) {
            Smooth.rect(class_3322, 0, 0, n, n2, 10, n6);
        }
        float f6 = 9.0f;
        if (scSpotify.albumArt.get().booleanValue()) {
            ScSpotifyCard.refreshArt();
            if (art != null && bl) {
                SoberScreen.image(class_3322, new BrandTextures.Sprite(art.id(), 128, 128), 7.0f, 7.0f, 32.0f, 32.0f, -1);
                Smooth.outline(class_3322, 7, 7, 32, 32, 4, 0x30FFFFFF);
            } else {
                Smooth.rect(class_3322, 7, 7, 32, 32, 5, 0x38FFFFFF);
                ScSpotifyCard.note(class_3322, 23.0f, 23.0f, -1325400065);
            }
            f6 = 47.0f;
        }
        String string4 = bl ? SpotifyLink.title : "Spotify";
        String string5 = bl ? SpotifyLink.artist : SpotifyLink.status;
        float f7 = (float)n - f6 - (float)(scSpotify.bars.get() != false ? 22 : 9);
        ScWidgets.shadowed(class_3322, ScSpotifyCard.fit(string4, string, 8.0f, f7), string, f6, 17.0f, 8.0f, 0.0f, ScSpotifyCard.color(scSpotify.titleColor));
        ScWidgets.shadowed(class_3322, ScSpotifyCard.fit(string5, string2, 6.8f, f7), string2, f6, 28.5f, 6.8f, 0.0f, n5);
        if (scSpotify.bars.get().booleanValue()) {
            ScSpotifyCard.bars(class_3322, n - 17, 9.0f, n3, bl && SpotifyLink.playing);
        }
        boolean bl2 = progressShown = layout.progressY() > 0.0f;
        if (progressShown) {
            float f8;
            long l = SpotifyLink.position();
            long l2 = SpotifyLink.durationMs;
            f5 = layout.progressY();
            object = ScSpotifyCard.time(l);
            String string6 = ScSpotifyCard.time(l2);
            float f9 = Math.max(ScWidgets.width((String)object, string3, 5.6f, 0.0f), ScWidgets.width("0:00", string3, 5.6f, 0.0f));
            float f10 = ScWidgets.width(string6, string3, 5.6f, 0.0f);
            ScWidgets.text(class_3322, (String)object, string3, 9.0f, f5 + 2.2f, 5.6f, 0.0f, n5);
            ScWidgets.text(class_3322, string6, string3, (float)(n - 9) - f10, f5 + 2.2f, 5.6f, 0.0f, n5);
            f4 = 9.0f + f9 + 5.0f;
            float f11 = (float)(n - 9) - f10 - 5.0f - f4;
            Smooth.rect(class_3322, Math.round(f4), Math.round(f5 - 1.0f), Math.round(f11), 2, 1, 0x40FFFFFF);
            float f12 = f8 = l2 > 0L ? Math.min(1.0f, (float)l / (float)l2) : 0.0f;
            if (f8 > 0.0f) {
                Smooth.rect(class_3322, Math.round(f4), Math.round(f5 - 1.0f), Math.max(2, Math.round(f11 * f8)), 2, 1, n3);
            }
            ScSpotifyCard.PROGRESS[0] = f4;
            ScSpotifyCard.PROGRESS[1] = f5 - 4.0f;
            ScSpotifyCard.PROGRESS[2] = f11;
            ScSpotifyCard.PROGRESS[3] = 8.0f;
        }
        buttonsShown = scSpotify.buttons.get() != false && layout.controlsY() > 0.0f;
        volumeShown = scSpotify.volumeBar.get() != false && layout.controlsY() > 0.0f;
        float f13 = layout.controlsY();
        if (buttonsShown) {
            f3 = volumeShown ? 46.0f : 0.0f;
            float f14 = 14.0f;
            f2 = (float)(n - 12) - f3;
            f5 = (f2 - f14) / 4.0f;
            object = new float[5];
            for (int i = 0; i < 5; ++i) {
                object[i] = f14 + f5 * (float)i;
            }
            Boolean bl3 = SpotifyLink.shuffle;
            ScSpotifyCard.shuffleIcon(class_3322, (float)object[0], f13, bl3 != null && bl3 != false ? n3 : ScSpotifyCard.dim(n4, SpotifyLink.canShuffle));
            ScSpotifyCard.skipIcon(class_3322, (float)object[1], f13, false, n4);
            Smooth.circle(class_3322, Math.round((float)object[2]), Math.round(f13), 8, n3);
            if (bl && SpotifyLink.playing) {
                Smooth.rect(class_3322, Math.round((float)(object[2] - 3.0f)), Math.round(f13 - 3.5f), 2, 7, 0, -1);
                Smooth.rect(class_3322, Math.round((float)(object[2] + 1.0f)), Math.round(f13 - 3.5f), 2, 7, 0, -1);
            } else {
                ScSpotifyCard.tri(class_3322, (float)(object[2] - 2.0f), f13 - 4.0f, (float)(object[2] - 2.0f), f13 + 4.0f, (float)(object[2] + 4.0f), f13, -1);
            }
            ScSpotifyCard.skipIcon(class_3322, (float)object[3], f13, true, n4);
            int n7 = SpotifyLink.repeat;
            ScSpotifyCard.repeatIcon(class_3322, (float)object[4], f13, n7 > 0 ? n3 : ScSpotifyCard.dim(n4, SpotifyLink.canRepeat), n7 == 1);
            for (int i = 0; i < 5; ++i) {
                f4 = i == 2 ? 9.0f : 7.0f;
                ScSpotifyCard.BUTTONS[i][0] = (float)(object[i] - f4);
                ScSpotifyCard.BUTTONS[i][1] = f13 - f4;
                ScSpotifyCard.BUTTONS[i][2] = f4 * 2.0f;
                ScSpotifyCard.BUTTONS[i][3] = f4 * 2.0f;
            }
        } else {
            for (float[] fArray : BUTTONS) {
                fArray[2] = 0.0f;
            }
        }
        if (volumeShown) {
            f3 = buttonsShown ? 46.0f : (float)(n - 18);
            float f15 = (float)(n - 9) - f3;
            ScSpotifyCard.speaker(class_3322, f15 + 3.0f, f13, n4);
            f2 = f15 + 11.0f;
            f5 = f3 - 11.0f;
            float f16 = SpotifyLink.volume;
            Smooth.rect(class_3322, Math.round(f2), Math.round(f13 - 1.0f), Math.round(f5), 2, 1, 0x40FFFFFF);
            if (f16 >= 0.0f) {
                Smooth.rect(class_3322, Math.round(f2), Math.round(f13 - 1.0f), Math.max(2, Math.round(f5 * f16)), 2, 1, n4);
                Smooth.circle(class_3322, Math.round(f2 + f5 * f16), Math.round(f13), 2, n4);
            }
            ScSpotifyCard.VOLUME[0] = f2 - 2.0f;
            ScSpotifyCard.VOLUME[1] = f13 - 6.0f;
            ScSpotifyCard.VOLUME[2] = f5 + 4.0f;
            ScSpotifyCard.VOLUME[3] = 12.0f;
        }
    }

    static boolean click(ScSpotify scSpotify, float f, float f2) {
        if (buttonsShown) {
            if (ScSpotifyCard.inside(BUTTONS[0], f, f2)) {
                SpotifyLink.toggleShuffle();
                return true;
            }
            if (ScSpotifyCard.inside(BUTTONS[1], f, f2)) {
                SpotifyLink.previous();
                return true;
            }
            if (ScSpotifyCard.inside(BUTTONS[2], f, f2)) {
                SpotifyLink.togglePlay();
                return true;
            }
            if (ScSpotifyCard.inside(BUTTONS[3], f, f2)) {
                SpotifyLink.next();
                return true;
            }
            if (ScSpotifyCard.inside(BUTTONS[4], f, f2)) {
                SpotifyLink.cycleRepeat();
                return true;
            }
        }
        if (volumeShown && ScSpotifyCard.inside(VOLUME, f, f2)) {
            ScSpotifyCard.volumeAt(f);
            return true;
        }
        if (progressShown && ScSpotifyCard.inside(PROGRESS, f, f2) && SpotifyLink.durationMs > 0L) {
            float f3 = Math.max(0.0f, Math.min(1.0f, (f - PROGRESS[0]) / PROGRESS[2]));
            SpotifyLink.seek((long)(f3 * (float)SpotifyLink.durationMs));
            return true;
        }
        return false;
    }

    static boolean overVolume(float f, float f2) {
        return volumeShown && ScSpotifyCard.inside(VOLUME, f, f2);
    }

    static void volumeAt(float f) {
        float f2 = (f - (VOLUME[0] + 2.0f)) / (VOLUME[2] - 4.0f);
        SpotifyLink.setVolume(Math.max(0.0f, Math.min(1.0f, f2)));
    }

    static void scrollVolume(ScSpotify scSpotify, double d) {
        float f = Math.max(0.0f, SpotifyLink.volume);
        SpotifyLink.setVolume(f + (float)Math.signum(d) * (float)scSpotify.volumeStep.get().intValue() / 100.0f);
    }

    private static boolean inside(float[] fArray, float f, float f2) {
        return fArray[2] > 0.0f && f >= fArray[0] && f2 >= fArray[1] && f <= fArray[0] + fArray[2] && f2 <= fArray[1] + fArray[3];
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void refreshArt() {
        int n = SpotifyLink.coverVersion;
        if (n == artVersion) {
            return;
        }
        artVersion = n;
        byte[] byArray = SpotifyLink.cover;
        if (byArray == null) {
            return;
        }
        try {
            AlbumArt albumArt = AlbumArt.decode(byArray, 128);
            if (albumArt == null) {
                return;
            }
            ByteBuffer byteBuffer = MemoryUtil.memAlloc((int)albumArt.byteSize());
            try {
                albumArt.copyTo(byteBuffer);
                byteBuffer.flip();
                CardTexture cardTexture = CardTexture.fromPixels(byteBuffer, albumArt.size());
                if (art != null) {
                    art.release();
                }
                art = cardTexture;
            }
            finally {
                MemoryUtil.memFree((Buffer)byteBuffer);
            }
        }
        catch (LinkageError | RuntimeException throwable) {
            // empty catch block
        }
    }

    private static void tri(class_332 class_3322, float f, float f2, float f3, float f4, float f5, float f6, int n) {
        Smooth.polygon(class_3322, new float[]{f, f2, f3, f4, f5, f6, f5, f6}, n);
    }

    private static void skipIcon(class_332 class_3322, float f, float f2, boolean bl, int n) {
        if (bl) {
            ScSpotifyCard.tri(class_3322, f - 3.5f, f2 - 4.0f, f - 3.5f, f2 + 4.0f, f + 2.5f, f2, n);
            Smooth.rect(class_3322, Math.round(f + 2.5f), Math.round(f2 - 4.0f), 2, 8, 0, n);
        } else {
            ScSpotifyCard.tri(class_3322, f + 3.5f, f2 - 4.0f, f + 3.5f, f2 + 4.0f, f - 2.5f, f2, n);
            Smooth.rect(class_3322, Math.round(f - 4.5f), Math.round(f2 - 4.0f), 2, 8, 0, n);
        }
    }

    private static void shuffleIcon(class_332 class_3322, float f, float f2, int n) {
        ScSpotifyCard.line(class_3322, f - 5.0f, f2 - 3.0f, f + 3.0f, f2 + 3.0f, n);
        ScSpotifyCard.line(class_3322, f - 5.0f, f2 + 3.0f, f + 3.0f, f2 - 3.0f, n);
        ScSpotifyCard.tri(class_3322, f + 2.0f, f2 - 5.0f, f + 2.0f, f2 - 1.0f, f + 5.5f, f2 - 3.0f, n);
        ScSpotifyCard.tri(class_3322, f + 2.0f, f2 + 1.0f, f + 2.0f, f2 + 5.0f, f + 5.5f, f2 + 3.0f, n);
    }

    private static void repeatIcon(class_332 class_3322, float f, float f2, int n, boolean bl) {
        Smooth.outline(class_3322, Math.round(f - 5.0f), Math.round(f2 - 3.5f), 10, 7, 2, n);
        ScSpotifyCard.tri(class_3322, f + 0.5f, f2 - 6.0f, f + 0.5f, f2 - 1.0f, f + 3.5f, f2 - 3.5f, n);
        if (bl) {
            Smooth.circle(class_3322, Math.round(f + 5.0f), Math.round(f2 - 5.0f), 2, n);
        }
    }

    private static void speaker(class_332 class_3322, float f, float f2, int n) {
        Smooth.rect(class_3322, Math.round(f - 3.0f), Math.round(f2 - 1.5f), 2, 3, 0, n);
        Smooth.polygon(class_3322, new float[]{f - 1.5f, f2 - 1.5f, f + 1.5f, f2 - 4.0f, f + 1.5f, f2 + 4.0f, f - 1.5f, f2 + 1.5f}, n);
    }

    private static void note(class_332 class_3322, float f, float f2, int n) {
        Smooth.circle(class_3322, Math.round(f - 3.0f), Math.round(f2 + 3.0f), 3, n);
        Smooth.rect(class_3322, Math.round(f - 1.0f), Math.round(f2 - 7.0f), 1, 10, 0, n);
        Smooth.rect(class_3322, Math.round(f - 1.0f), Math.round(f2 - 7.0f), 5, 2, 0, n);
    }

    private static void bars(class_332 class_3322, float f, float f2, int n, boolean bl) {
        long l = System.currentTimeMillis();
        for (int i = 0; i < 4; ++i) {
            float f3 = bl ? 2.0f + 6.0f * (0.5f + 0.5f * (float)Math.sin((double)l / 170.0 + (double)i * 1.7)) : 2.0f;
            Smooth.rect(class_3322, Math.round(f + (float)i * 2.5f), Math.round(f2 + 8.0f - f3), 1, Math.max(1, Math.round(f3)), 0, n);
        }
    }

    private static void line(class_332 class_3322, float f, float f2, float f3, float f4, int n) {
        float f5 = f3 - f;
        float f6 = f4 - f2;
        float f7 = (float)Math.sqrt(f5 * f5 + f6 * f6);
        if (f7 == 0.0f) {
            return;
        }
        float f8 = -f6 / f7 * 0.65f;
        float f9 = f5 / f7 * 0.65f;
        Smooth.polygon(class_3322, new float[]{f + f8, f2 + f9, f3 + f8, f4 + f9, f3 - f8, f4 - f9, f - f8, f2 - f9}, n);
    }

    private static String fit(String string, String string2, float f, float f2) {
        if (string == null) {
            return "";
        }
        if (ScWidgets.width(string, string2, f, 0.0f) <= f2) {
            return string;
        }
        String string3 = string;
        while (string3.length() > 1 && ScWidgets.width(string3 + "...", string2, f, 0.0f) > f2) {
            string3 = string3.substring(0, string3.length() - 1);
        }
        return string3.strip() + "...";
    }

    private static String time(long l) {
        long l2 = Math.max(0L, l / 1000L);
        return String.format(Locale.ROOT, "%d:%02d", l2 / 60L, l2 % 60L);
    }

    private static int dim(int n, boolean bl) {
        return bl ? ScSpotifyCard.alpha(n, 0.55f) : ScSpotifyCard.alpha(n, 0.22f);
    }

    static int color(Setting<Color> setting) {
        return setting.get().packed();
    }

    private static int alpha(int n, float f) {
        int n2 = n >>> 24;
        return Math.round((float)n2 * Math.max(0.0f, Math.min(1.0f, f))) << 24 | n & 0xFFFFFF;
    }

    static {
        artVersion = -1;
    }

    private record Layout(float lyricY, float progressY, float controlsY, float height) {
    }
}

