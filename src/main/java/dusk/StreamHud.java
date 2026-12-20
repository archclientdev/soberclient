/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1109
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_4184
 *  net.minecraft.class_9779
 *  org.joml.Matrix3x2fStack
 */
package dusk;

import com.google.gson.JsonParser;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.BeatsCard;
import dusk.Choreo;
import dusk.Dance;
import dusk.NowPlaying;
import dusk.StreamGlass;
import dusk.Wheel;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1109;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_9779;
import org.joml.Matrix3x2fStack;

public final class StreamHud
implements ClientModInitializer {
    static final NowPlaying media = new NowPlaying();
    static final StreamGlass glass = new StreamGlass();
    static Path file;
    static boolean ready;
    static final Player player;
    static final Songs songs;
    static final List<Module> mods;
    static class_1109 sound;
    static Dance last;
    static int volume;

    static void save() {
        if (ready) {
            StreamHud.media.lyrics = (Boolean)StreamHud.player.sky.get();
            Properties properties = new Properties();
            for (Module module : mods) {
                properties.setProperty(module.name, "" + module.isActive());
                for (Setting<?> setting : module.getSettings()) {
                    properties.setProperty(setting.name, setting.save().toString());
                }
            }
            try (OutputStream outputStream = Files.newOutputStream(file, new OpenOption[0]);){
                properties.store(outputStream, "Sober music");
            }
            catch (Exception exception) {
                SoberClient.LOG.warn("Music settings could not be saved", (Throwable)exception);
            }
        }
    }

    public void onInitializeClient() {
        file = FabricLoader.getInstance().getConfigDir().resolve("sober-music.properties");
        Properties properties = new Properties();
        if (Files.isRegularFile(file, new LinkOption[0])) {
            try (InputStream inputStream = Files.newInputStream(file, new OpenOption[0]);){
                properties.load(inputStream);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        for (Module module : mods) {
            SoberClient.MODULES.add(module);
            for (Setting<?> setting : module.getSettings()) {
                if (properties.containsKey(setting.name)) {
                    try {
                        setting.load(JsonParser.parseString((String)properties.getProperty(setting.name)));
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                }
                setting.onChanged(object -> StreamHud.save());
            }
            module.setEnabled(Boolean.parseBoolean(properties.getProperty(module.name, module == songs ? "true" : "false")));
        }
        ready = true;
        WorldRenderEvents.END_MAIN.register(worldRenderContext -> glass.capture(player.isActive()));
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)"soberbeats", (String)"player"), StreamHud::draw);
        ClientTickEvents.END_CLIENT_TICK.register(StreamHud::tick);
    }

    static String song(Dance dance) {
        return Choreo.song(dance);
    }

    static void tick(class_310 class_3102) {
        Choreo.tick(class_3102);
    }

    static String clock(long l) {
        long l2 = l / 1000L;
        return l2 / 60L + ":" + (l2 % 60L < 10L ? "0" : "") + l2 % 60L;
    }

    static String fit(class_327 class_3272, String string, int n) {
        return class_3272.method_1727(string) <= n ? string : class_3272.method_27523(string, Math.max(1, n - 9)) + "...";
    }

    static void draw(class_332 class_3322, class_9779 class_97792) {
        class_310 class_3102 = class_310.method_1551();
        if (player.isActive() && class_3102.field_1724 != null && !class_3102.field_1690.field_1842 && !BeatsCard.draw(class_3322, class_3102)) {
            StreamHud.drawPlain(class_3322, class_3102);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void drawPlain(class_332 class_3322, class_310 class_3102) {
        class_327 class_3272 = class_3102.field_1772;
        NowPlaying.Track track = StreamHud.media.current;
        List<String> list = StreamHud.media.history;
        int n = class_3322.method_51421();
        int n2 = class_3322.method_51443();
        int n3 = Math.min(n - 10, 222);
        int n4 = 46;
        if (n3 >= 135) {
            Object object;
            int n5;
            int n6;
            int n7;
            int n8 = (Boolean)StreamHud.player.recent.get() != false && track != null ? list.size() : 0;
            int n9 = 5 + (n - n3 - 10) * (Integer)StreamHud.player.x.get() / 100;
            int n10 = 4 + Math.max(0, n2 - n4 - 8 - n8 * 12) * (Integer)StreamHud.player.y.get() / 100;
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            try {
                matrix3x2fStack.translate((float)n9, (float)n10);
                if (glass.draw(class_3322, 0, n3, n4, 255) == 255) {
                    Wheel.box(class_3322, n3 / 2, n4 / 2, n3, n4, -987287230);
                }
            }
            finally {
                matrix3x2fStack.popMatrix();
            }
            boolean bl = track != null && track.playing();
            long l = track == null ? 0L : track.time();
            long l2 = track == null ? 0L : track.duration();
            for (n7 = 0; n7 < 5; ++n7) {
                n6 = bl ? 3 + (int)(7.0 * (0.5 + 0.5 * Math.sin((double)l * 0.009 + (double)n7 * 1.55))) : 2 + (2 - Math.abs(2 - n7)) * 2;
                n5 = n9 + 13 + n7 * 5;
                class_3322.method_25294(n5, n10 + 23 - n6, n5 + 3, n10 + 23 + n6, -9830485);
            }
            n7 = n9 + 49;
            class_3322.method_51433(class_3272, StreamHud.fit(class_3272, track == null ? "Spotify" : track.title(), n3 - 63), n7, n10 + 8, -1, true);
            class_3322.method_51433(class_3272, StreamHud.fit(class_3272, track == null ? StreamHud.media.status : track.artist(), n3 - 63), n7, n10 + 20, -2037260, true);
            n6 = n3 - 99;
            class_3322.method_25294(n7, n10 + 34, n7 + n6, n10 + 36, -1996488705);
            if (l2 > 0L) {
                class_3322.method_25294(n7, n10 + 34, n7 + (int)((long)n6 * l / l2), n10 + 36, -10289242);
            }
            class_3322.method_51433(class_3272, StreamHud.clock(l), n9 + n3 - 42, n10 + 30, -1376266, true);
            for (n5 = 0; n5 < n8; ++n5) {
                object = list.get(n5).split("\n", 2);
                class_3322.method_25300(class_3272, StreamHud.fit(class_3272, object[1] + "  -  " + object[0], n3 - 12), n9 + n3 / 2, n10 + n4 + 3 + n5 * 12, -2431500);
            }
            NowPlaying.Words words = StreamHud.media.words;
            if (((Boolean)StreamHud.player.sky.get()).booleanValue() && track != null && words != null && words.key().equals(track.key()) && (object = words.lines().floorEntry(l + (long)((Integer)StreamHud.player.sync.get()).intValue())) != null && !((String)object.getValue()).isBlank()) {
                class_4184 class_41842 = class_3102.field_1773.method_19418();
                double d = Math.toRadians(class_41842.method_19330());
                class_243 class_2432 = class_41842.method_71156().method_1031(-80.0 * Math.sin(d), 80.0 * Math.tan(Math.toRadians(((Integer)StreamHud.player.elevation.get()).intValue())), 80.0 * Math.cos(d));
                class_243 class_2433 = class_3102.field_1773.method_70778(class_2432);
                if (class_2433.method_10215() >= -1.0 && class_2433.method_10215() < 1.0 && Math.abs(class_2433.method_10214()) < 1.0) {
                    int n11 = (int)((1.0 - class_2433.method_10214()) * (double)n2 / 2.0);
                    if (n11 > n10 - 13 && n11 < n10 + n4 + n8 * 12 + 10) {
                        n11 = n10 + n4 + n8 * 12 + 11;
                    }
                    float f = Math.min(1.45f, ((float)n - 22.0f) / (float)Math.max(1, class_3272.method_1727((String)object.getValue())));
                    f = Math.max(0.85f, f);
                    Matrix3x2fStack matrix3x2fStack2 = class_3322.method_51448();
                    matrix3x2fStack2.pushMatrix();
                    try {
                        matrix3x2fStack2.translate((float)n * 0.5f, (float)n11);
                        matrix3x2fStack2.scale(f, f);
                        class_3322.method_25300(class_3272, StreamHud.fit(class_3272, (String)object.getValue(), (int)((float)(n - 18) / f)), 0, -4, -590849);
                    }
                    finally {
                        matrix3x2fStack2.popMatrix();
                    }
                }
            }
        }
    }

    static {
        player = new Player();
        songs = new Songs();
        mods = List.of(player);
    }

    static final class Player
    extends Module {
        final BoolSetting sky = new BoolSetting("Sky Lyrics", "Send track title and artist to LRCLIB for synced lyrics in the sky.", false);
        final BoolSetting recent = new BoolSetting("Recent tracks", "Show up to three previous tracks from this session.", true);
        final IntSetting x = new IntSetting("Horizontal (%)", "Position across the screen.", 50, 0, 100);
        final IntSetting y = new IntSetting("Vertical (%)", "Position down the screen.", 2, 0, 100);
        final IntSetting elevation = new IntSetting("Sky angle", "Height of the lyric line above the horizon.", 20, 5, 65);
        final IntSetting sync = new IntSetting("Lyrics offset (ms)", "Positive values show lines earlier.", 0, -3000, 3000);

        Player() {
            super("Spotify", "Now playing from the Spotify desktop app on Windows.", Category.VISUALS);
            this.add(this.recent);
            this.add(this.x);
            this.add(this.y);
            this.add(this.sky);
            this.add(this.elevation.visible(this.sky::get));
            this.add(this.sync.visible(this.sky::get));
        }

        @Override
        public boolean bindable() {
            return false;
        }

        @Override
        public void onEnable() {
            StreamHud.media.lyrics = (Boolean)this.sky.get();
            media.start();
            StreamHud.save();
        }

        @Override
        public void onDisable() {
            media.stop();
            StreamHud.save();
        }
    }

    static final class Songs
    extends Module {
        final IntSetting level = new IntSetting("Volume (%)", "Also follows the Jukebox volume.", 45, 0, 100);

        Songs() {
            super("Emote Music", "Loop a local track while dancing.", Category.EMODES);
            this.add(this.level);
        }

        @Override
        public boolean bindable() {
            return false;
        }

        @Override
        public void onEnable() {
            StreamHud.save();
        }

        @Override
        public void onDisable() {
            StreamHud.save();
        }
    }
}

