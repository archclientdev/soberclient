/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Platform
 *  net.minecraft.class_310
 *  org.lwjgl.glfw.GLFW
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dev.sober.modules;

import com.sun.jna.Platform;
import dev.sober.chat.ModuleChat;
import dev.sober.event.Stage;
import dev.sober.event.impl.TickEvent;
import dev.sober.input.ModuleKeybinds;
import dev.sober.input.SoberKeyPolling;
import dev.sober.module.BusModule;
import dev.sober.module.ModuleCategory;
import dev.sober.module.ModuleRegistry;
import dev.sober.setting.lite.BooleanSetting;
import dev.sober.setting.lite.ColorSetting;
import dev.sober.setting.lite.KeySetting;
import dev.sober.setting.lite.ModeSetting;
import dev.sober.setting.lite.NumberSetting;
import dev.sober.util.spotify.AlbumArt;
import dev.sober.util.spotify.Lyrics;
import dev.sober.util.spotify.LyricsQuery;
import dev.sober.util.spotify.LyricsService;
import dev.sober.util.spotify.MediaSession;
import dev.sober.util.spotify.NowPlaying;
import dev.sober.util.spotify.SpotifyWindow;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SpotifyPlayer
extends BusModule {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"Sober");
    private static final long POLL_INTERVAL_MS = 500L;
    private static final long WINDOW_POLL_MS = 1000L;
    private static final long REPOLL_AFTER_KEY_MS = 250L;
    private static final long KEY_COOLDOWN_MS = 200L;
    private static final int ART_MAX_SIDE = 256;
    private static final int STABLE_POLLS = 2;
    private static final int SESSION_HICCUPS = 2;
    private static final long ERROR_LOG_INTERVAL_MS = 60000L;
    private final BooleanSetting showArtist = this.addSetting("show-artist", new BooleanSetting("Show Artist", true));
    private final BooleanSetting showAlbumArt = this.addSetting("show-album-art", new BooleanSetting("Show Album Art", true));
    private final BooleanSetting showProgress = this.addSetting("show-progress", new BooleanSetting("Show Progress", true));
    private final BooleanSetting scrollTitles = this.addSetting("scroll-titles", new BooleanSetting("Scroll Long Titles", true));
    private final BooleanSetting showLyrics = this.addSetting("show-lyrics", new BooleanSetting("Show Lyrics", true));
    private final ModeSetting lyricLines = this.addSetting("lyric-lines", new ModeSetting("Lyric Lines", "2", "1", "2", "3"));
    private final ModeSetting lyricMotion = this.addSetting("lyric-motion", new ModeSetting("Lyric Motion", "Wave", "Wave", "Glide", "Fade"));
    private final ModeSetting lyricHighlight = this.addSetting("lyric-highlight", new ModeSetting("Lyric Highlight", "Karaoke", "Karaoke", "Line", "Off"));
    private final BooleanSetting lyricsOnline = this.addSetting("lyrics-online", new BooleanSetting("Lyrics Online", true));
    private final BooleanSetting skyLyrics = this.addSetting("sky-lyrics", new BooleanSetting("Lyrics In Sky", false));
    private final NumberSetting skySize = this.addSetting("sky-lyrics-size", new NumberSetting("Sky Text Size", 1.0f, 0.5f, 2.0f).step(0.1f));
    private final NumberSetting skyHeight = this.addSetting("sky-lyrics-height", new NumberSetting("Sky Height", 24.0f, 5.0f, 60.0f).step(1.0f));
    private final NumberSetting cardWidth = this.addSetting("card-width", new NumberSetting("Card Width", 320.0f, 200.0f, 560.0f).step(1.0f));
    private final ColorSetting titleColor = this.addSetting("title-color", new ColorSetting("Title Color", -1447442));
    private final ColorSetting artistColor = this.addSetting("artist-color", new ColorSetting("Artist Color", -6052949));
    private final ColorSetting lyricsColor = this.addSetting("lyrics-color", new ColorSetting("Lyrics Color", -657929));
    private final ColorSetting upcomingLyricsColor = this.addSetting("upcoming-lyrics-color", new ColorSetting("Upcoming Lyrics Color", -6052949));
    private final ColorSetting highlightColor = this.addSetting("highlight-color", new ColorSetting("Highlight Color", -14756000));
    private final BooleanSetting showWhenIdle = this.addSetting("show-when-idle", new BooleanSetting("Show When Idle", false));
    private final BooleanSetting mediaKeys = this.addSetting("media-keys", new BooleanSetting("Media Keys", false));
    private final KeySetting playPauseKey = this.addSetting("play-pause-key", new KeySetting("Play / Pause", -1));
    private final KeySetting nextKey = this.addSetting("next-key", new KeySetting("Next Track", -1));
    private final KeySetting previousKey = this.addSetting("previous-key", new KeySetting("Previous Track", -1));
    private volatile NowPlaying nowPlaying = NowPlaying.WAITING;
    private volatile TrackLyrics lyrics;
    private volatile Poller poller;
    private final Object publishLock = new Object();
    private final KeySetting[] keys = new KeySetting[]{this.playPauseKey, this.nextKey, this.previousKey};
    private final SpotifyWindow.MediaKey[] actions = new SpotifyWindow.MediaKey[]{SpotifyWindow.MediaKey.PLAY_PAUSE, SpotifyWindow.MediaKey.NEXT, SpotifyWindow.MediaKey.PREVIOUS};
    private final boolean[] wasDown = new boolean[this.keys.length];
    private long lastKeyAt;

    public SpotifyPlayer() {
        super("spotify-player", "Spotify Player", "Shows what Spotify is playing, with synced lyrics and optional media keys.", ModuleCategory.CLIENT);
        this.usesNotifications();
        this.artistColor.visibleWhen(this.showArtist::get);
        this.lyricsColor.visibleWhen(() -> this.showLyrics.get() && !this.lyricHighlight.is("Line"));
        this.upcomingLyricsColor.visibleWhen(this.showLyrics::get);
        this.highlightColor.visibleWhen(() -> this.showLyrics.get() && !this.lyricHighlight.is("Off"));
        this.lyricLines.visibleWhen(this.showLyrics::get);
        this.lyricMotion.visibleWhen(this.showLyrics::get);
        this.lyricHighlight.visibleWhen(this.showLyrics::get);
        this.lyricsOnline.visibleWhen(() -> this.showLyrics.get() || this.skyLyrics.get());
        this.skySize.visibleWhen(this.skyLyrics::get);
        this.skyHeight.visibleWhen(this.skyLyrics::get);
        this.lyricsOnline.onChange(() -> {
            Poller running = this.poller;
            if (running != null) {
                running.lyricsService.setOnline(this.lyricsOnline.get());
            }
        });
        this.playPauseKey.visibleWhen(this.mediaKeys::get);
        this.nextKey.visibleWhen(this.mediaKeys::get);
        this.previousKey.visibleWhen(this.mediaKeys::get);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onEnable() {
        Arrays.fill(this.wasDown, true);
        if (!Platform.isWindows()) {
            Object object = this.publishLock;
            synchronized (object) {
                this.nowPlaying = NowPlaying.UNSUPPORTED;
                this.lyrics = null;
            }
            ModuleChat.send((BusModule)this, ModuleChat.body().danger("Not supported").text(", only the Spotify app on Windows works"));
        } else {
            Poller started = new Poller();
            Object object = this.publishLock;
            synchronized (object) {
                this.poller = started;
                this.nowPlaying = NowPlaying.WAITING;
                this.lyrics = null;
            }
            started.start();
            this.on(TickEvent.TYPE, Stage.POST, this::onTick);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void onDisable() {
        Poller stopped;
        Object object = this.publishLock;
        synchronized (object) {
            stopped = this.poller;
            this.poller = null;
            this.nowPlaying = Platform.isWindows() ? NowPlaying.WAITING : NowPlaying.UNSUPPORTED;
            this.lyrics = null;
        }
        if (stopped != null) {
            stopped.stop();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void publish(Poller from, NowPlaying state, TrackLyrics trackLyrics) {
        Object object = this.publishLock;
        synchronized (object) {
            if (from == this.poller) {
                this.nowPlaying = state;
                this.lyrics = trackLyrics;
            }
        }
    }

    public static SpotifyPlayer get() {
        return ModuleRegistry.get(SpotifyPlayer.class);
    }

    public static SpotifyPlayer active() {
        SpotifyPlayer module = SpotifyPlayer.get();
        return module != null && module.isEnabled() ? module : null;
    }

    public static void hudButton(SpotifyWindow.MediaKey key) {
        SpotifyPlayer module = SpotifyPlayer.active();
        if (module != null) {
            module.press(key);
        }
    }

    public static boolean shouldShowHud() {
        SpotifyPlayer module = SpotifyPlayer.active();
        if (module == null) {
            return false;
        }
        NowPlaying now = module.nowPlaying;
        return now.status() != NowPlaying.Status.UNSUPPORTED && now.status() != NowPlaying.Status.WAITING ? now.active() || module.showWhenIdle.get() : false;
    }

    public NowPlaying nowPlaying() {
        return this.nowPlaying;
    }

    public Lyrics lyricsFor(NowPlaying now) {
        TrackLyrics current = this.lyrics;
        Poller running = this.poller;
        if (current != null && running != null && this.wantsLyrics(now)) {
            return current.title().equals(now.title()) && current.artist().equals(now.artist()) ? running.lyricsService.lookup(current.query()) : null;
        }
        return null;
    }

    public boolean wantsLyrics(NowPlaying now) {
        return (this.showLyrics.get() || this.skyLyrics.get()) && now != null && now.lyricsEligible();
    }

    public boolean showArtist() {
        return this.showArtist.get();
    }

    public boolean showAlbumArt() {
        return this.showAlbumArt.get();
    }

    public boolean showProgress() {
        return this.showProgress.get();
    }

    public boolean scrollTitles() {
        return this.scrollTitles.get();
    }

    public boolean showLyrics() {
        return this.showLyrics.get() && !this.skyLyrics.get();
    }

    public boolean skyLyrics() {
        return this.skyLyrics.get();
    }

    public float skySize() {
        return this.skySize.get();
    }

    public float skyHeight() {
        return this.skyHeight.get();
    }

    public int lyricLines() {
        try {
            return Math.max(1, Math.min(3, Integer.parseInt(this.lyricLines.get())));
        }
        catch (NumberFormatException var2) {
            return 2;
        }
    }

    public LyricMotion lyricMotion() {
        String var1;
        return switch (var1 = this.lyricMotion.get()) {
            case "Glide" -> LyricMotion.GLIDE;
            case "Fade" -> LyricMotion.FADE;
            default -> LyricMotion.WAVE;
        };
    }

    public LyricHighlight lyricHighlight() {
        String var1;
        return switch (var1 = this.lyricHighlight.get()) {
            case "Line" -> LyricHighlight.LINE;
            case "Off" -> LyricHighlight.OFF;
            default -> LyricHighlight.KARAOKE;
        };
    }

    public boolean lyricsOnline() {
        return this.lyricsOnline.get();
    }

    public float cardWidth() {
        return this.cardWidth.get();
    }

    public int titleColor() {
        return this.titleColor.argb();
    }

    public int artistColor() {
        return this.artistColor.argb();
    }

    public int lyricsColor() {
        return this.lyricsColor.argb();
    }

    public int upcomingLyricsColor() {
        return this.upcomingLyricsColor.argb();
    }

    public int highlightColor() {
        return this.highlightColor.argb();
    }

    private void onTick(TickEvent event) {
        class_310 mc = class_310.method_1551();
        boolean accept = this.mediaKeys.get() && mc.field_1755 == null && mc.method_1569() && mc.field_1724 != null;
        for (int i = 0; i < this.keys.length; ++i) {
            boolean down = SpotifyPlayer.isDown(mc, this.keys[i].value());
            if (down && !this.wasDown[i] && accept) {
                this.press(this.actions[i]);
            }
            this.wasDown[i] = down;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void press(SpotifyWindow.MediaKey key) {
        long now = System.currentTimeMillis();
        Poller running = this.poller;
        if (running != null && now - this.lastKeyAt >= 200L) {
            this.lastKeyAt = now;
            if (running.press(key) && key == SpotifyWindow.MediaKey.PLAY_PAUSE) {
                Object object = this.publishLock;
                synchronized (object) {
                    if (this.poller == running) {
                        this.nowPlaying = this.nowPlaying.toggled();
                    }
                }
            }
        }
    }

    private static boolean isDown(class_310 mc, int key) {
        if (!ModuleKeybinds.isBindable(key)) {
            return false;
        }
        return key >= 1000 ? GLFW.glfwGetMouseButton((long)mc.method_22683().method_4490(), (int)(key - 1000)) == 1 : SoberKeyPolling.isKeyDown(mc.method_22683(), key);
    }

    private record TrackLyrics(String title, String artist, LyricsQuery query) {
    }

    private final class Poller {
        final ScheduledThreadPoolExecutor executor;
        final LyricsService lyricsService = new LyricsService();
        private MediaSession media;
        private boolean mediaFailed;
        private SpotifyWindow window;
        private boolean windowFailed;
        private long nextWindowReadAt;
        private AlbumArt art;
        private int artVersion;
        private boolean artDecoded;
        private LyricsQuery lyricsCandidate;
        private int lyricsCandidatePolls;
        private LyricsQuery lyricsQuery;
        private TrackLyrics published;
        private int sessionFailures;
        private String lastError;
        private long lastErrorLoggedAt;

        Poller() {
            this.lyricsService.setOnline(SpotifyPlayer.this.lyricsOnline.get());
            this.executor = new ScheduledThreadPoolExecutor(1, runnable -> {
                Thread thread = new Thread(runnable, "Sober-Spotify");
                thread.setDaemon(true);
                return thread;
            });
            this.executor.setRemoveOnCancelPolicy(true);
            this.executor.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        }

        void start() {
            this.executor.scheduleWithFixedDelay(this::poll, 0L, 500L, TimeUnit.MILLISECONDS);
        }

        void stop() {
            try {
                this.executor.execute(this::closeMedia);
            }
            catch (RejectedExecutionException rejectedExecutionException) {
                // empty catch block
            }
            this.executor.shutdown();
            this.lyricsService.close();
        }

        private void closeMedia() {
            if (this.media != null) {
                this.media.close();
            }
        }

        boolean press(SpotifyWindow.MediaKey key) {
            try {
                this.executor.execute(() -> this.control(key));
                this.executor.schedule(this::poll, 250L, TimeUnit.MILLISECONDS);
                return true;
            }
            catch (RejectedExecutionException var3) {
                return false;
            }
        }

        private void poll() {
            if (SpotifyPlayer.this.poller == this) {
                try {
                    NowPlaying next = this.readSession();
                    if (next == null) {
                        if (this.sessionFailures > 0 && this.sessionFailures <= 2 && SpotifyPlayer.this.nowPlaying.source() == NowPlaying.Source.SESSION) {
                            return;
                        }
                        long now = System.currentTimeMillis();
                        if (SpotifyPlayer.this.nowPlaying.source() != NowPlaying.Source.SESSION && now < this.nextWindowReadAt) {
                            return;
                        }
                        this.nextWindowReadAt = now + 1000L;
                        next = this.readWindow();
                    }
                    if (next != null) {
                        SpotifyPlayer.this.publish(this, next, this.lyricsFor(next));
                    }
                }
                catch (LinkageError | RuntimeException var4) {
                    LOGGER.debug("[Sober] Spotify HUD poll failed", var4);
                }
            }
        }

        private NowPlaying readSession() {
            if (this.mediaFailed) {
                return null;
            }
            if (this.media == null) {
                try {
                    this.media = MediaSession.spotify();
                }
                catch (LinkageError var3) {
                    LOGGER.warn("[Sober] Spotify HUD: media session unavailable ({})", var3.toString());
                    this.mediaFailed = true;
                    return null;
                }
            }
            if (this.media.isUnsupported()) {
                return null;
            }
            MediaSession.Snapshot snapshot = this.media.poll();
            if (snapshot != null) {
                this.sessionFailures = 0;
                return NowPlaying.fromSession(snapshot, this.artFor(snapshot), SpotifyPlayer.this.nowPlaying);
            }
            String error = this.media.lastError();
            this.logError(error);
            this.sessionFailures = error != null && !this.media.isUnsupported() ? this.sessionFailures + 1 : 0;
            return null;
        }

        private AlbumArt artFor(MediaSession.Snapshot snapshot) {
            if (!SpotifyPlayer.this.showAlbumArt.get()) {
                this.art = null;
                this.artDecoded = false;
                return null;
            }
            if (!this.artDecoded || snapshot.thumbnailVersion() != this.artVersion) {
                this.artDecoded = true;
                this.artVersion = snapshot.thumbnailVersion();
                this.art = null;
                if (snapshot.hasThumbnail()) {
                    try {
                        this.art = AlbumArt.decode(snapshot.thumbnail(), 256);
                    }
                    catch (LinkageError | RuntimeException var3) {
                        LOGGER.debug("[Sober] Spotify HUD: album art could not be decoded", var3);
                    }
                }
            }
            return this.art;
        }

        private NowPlaying readWindow() {
            if (!this.windowFailed && this.window == null) {
                try {
                    this.window = new SpotifyWindow();
                }
                catch (LinkageError var2) {
                    this.windowFailed(var2);
                }
            }
            if (this.window != null) {
                try {
                    return NowPlaying.fromWindowTitle(this.window.readTitle(), SpotifyPlayer.this.nowPlaying);
                }
                catch (LinkageError var3) {
                    this.windowFailed(var3);
                }
            }
            if (this.media != null && !this.mediaFailed && !this.media.isUnsupported()) {
                return NowPlaying.NOT_RUNNING;
            }
            this.executor.shutdown();
            return NowPlaying.UNSUPPORTED;
        }

        private void windowFailed(LinkageError failure) {
            LOGGER.warn("[Sober] Spotify HUD: Win32 access unavailable ({})", failure.toString());
            this.window = null;
            this.windowFailed = true;
        }

        private TrackLyrics lyricsFor(NowPlaying now) {
            if (!SpotifyPlayer.this.wantsLyrics(now)) {
                this.lyricsCandidate = null;
                this.lyricsCandidatePolls = 0;
                this.lyricsQuery = null;
                this.published = null;
                return null;
            }
            LyricsQuery query = new LyricsQuery(now.title(), now.artist(), now.album(), 0).withDurationMillis(now.durationMs());
            if (query.equals(this.lyricsCandidate)) {
                ++this.lyricsCandidatePolls;
            } else {
                this.lyricsCandidate = query;
                this.lyricsCandidatePolls = 1;
            }
            if (this.lyricsCandidatePolls >= 2) {
                this.lyricsQuery = this.lyricsCandidate;
            }
            if (this.lyricsQuery != null && this.lyricsQuery.title().equals(now.title()) && this.lyricsQuery.artist().equals(now.artist())) {
                if (!(this.published != null && this.published.query().equals(this.lyricsQuery) && this.published.title().equals(now.title()) && this.published.artist().equals(now.artist()))) {
                    this.published = new TrackLyrics(now.title(), now.artist(), this.lyricsQuery);
                }
                return this.published;
            }
            return this.published;
        }

        private void control(SpotifyWindow.MediaKey key) {
            if (SpotifyPlayer.this.poller == this) {
                if (this.media != null && SpotifyPlayer.this.nowPlaying.source() == NowPlaying.Source.SESSION) {
                    boolean accepted;
                    switch (key) {
                        default: {
                            throw new MatchException(null, null);
                        }
                        case PLAY_PAUSE: {
                            accepted = this.media.togglePlayPause();
                            break;
                        }
                        case NEXT: {
                            accepted = this.media.skipNext();
                            break;
                        }
                        case PREVIOUS: {
                            accepted = this.media.skipPrevious();
                        }
                    }
                    if (accepted || this.media.lastError() == null) {
                        return;
                    }
                    LOGGER.debug("[Sober] Spotify HUD: media session control failed ({}); sending the media key", this.media.lastError());
                }
                try {
                    SpotifyWindow.tap(key);
                }
                catch (LinkageError | RuntimeException var3) {
                    LOGGER.debug("[Sober] Spotify HUD media key failed", var3);
                }
            }
        }

        private void logError(String error) {
            if (error != null) {
                long now = System.currentTimeMillis();
                if (!Objects.equals(error, this.lastError) || now - this.lastErrorLoggedAt >= 60000L) {
                    this.lastError = error;
                    this.lastErrorLoggedAt = now;
                    LOGGER.debug("[Sober] Spotify HUD media session: {}", error);
                }
            }
        }
    }

    public static enum LyricMotion {
        WAVE,
        GLIDE,
        FADE;

    }

    public static enum LyricHighlight {
        KARAOKE,
        LINE,
        OFF;

    }
}

