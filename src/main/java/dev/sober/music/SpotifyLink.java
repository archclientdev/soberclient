/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package dev.sober.music;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;

public final class SpotifyLink {
    public static volatile boolean connected;
    public static volatile String status;
    public static volatile String title;
    public static volatile String artist;
    public static volatile String album;
    public static volatile long durationMs;
    public static volatile boolean playing;
    public static volatile Boolean shuffle;
    public static volatile int repeat;
    public static volatile boolean canShuffle;
    public static volatile boolean canRepeat;
    public static volatile float volume;
    public static volatile byte[] cover;
    public static volatile int coverVersion;
    private static volatile long positionMs;
    private static volatile long stamp;
    private static volatile long localUntil;
    private static volatile Writer commands;
    private static volatile boolean started;

    private SpotifyLink() {
    }

    public static boolean supported() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    public static synchronized void start() {
        if (started) {
            return;
        }
        started = true;
        if (!SpotifyLink.supported()) {
            status = "Spotify linking needs Windows";
            return;
        }
        Thread thread = new Thread(SpotifyLink::loop, "Sober Spotify link");
        thread.setDaemon(true);
        thread.start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void loop() {
        while (true) {
            Process process = null;
            try {
                Path path = SpotifyLink.writeScript();
                String string = System.getenv().getOrDefault("SystemRoot", "C:\\Windows") + "\\System32\\WindowsPowerShell\\v1.0\\powershell.exe";
                process = new ProcessBuilder(string, "-NoLogo", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-File", path.toString()).redirectError(ProcessBuilder.Redirect.DISCARD).start();
                commands = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8);
                status = "Connecting to Spotify";
                try (BufferedReader bufferedReader = process.inputReader(StandardCharsets.UTF_8);){
                    String string2;
                    while ((string2 = bufferedReader.readLine()) != null) {
                        SpotifyLink.accept(string2);
                    }
                }
            }
            catch (Exception exception) {
                status = "Spotify link unavailable";
            }
            finally {
                commands = null;
                connected = false;
                if (process != null) {
                    process.destroy();
                }
            }
            try {
                Thread.sleep(4000L);
            }
            catch (InterruptedException interruptedException) {
                return;
            }
        }
    }

    private static Path writeScript() throws Exception {
        String string;
        try (Object object = SpotifyLink.class.getResourceAsStream("/dusk/SoberSpotify.ps1");){
            if (object == null) {
                throw new IllegalStateException("missing helper");
            }
            string = new String(((InputStream)object).readAllBytes(), StandardCharsets.UTF_8);
        }
        string = string.replace("PARENTID", Long.toString(ProcessHandle.current().pid()));
        object = Path.of(System.getProperty("java.io.tmpdir"), "sober-spotify.ps1");
        byte[] byArray = string.getBytes(StandardCharsets.UTF_8);
        byte[] byArray2 = new byte[byArray.length + 3];
        byArray2[0] = -17;
        byArray2[1] = -69;
        byArray2[2] = -65;
        System.arraycopy(byArray, 0, byArray2, 3, byArray.length);
        Files.write((Path)object, byArray2, new OpenOption[0]);
        return object;
    }

    private static void accept(String string) {
        JsonObject jsonObject;
        Object object;
        try {
            object = JsonParser.parseString((String)string);
            if (!object.isJsonObject()) {
                return;
            }
            jsonObject = object.getAsJsonObject();
        }
        catch (RuntimeException runtimeException) {
            return;
        }
        if (jsonObject.has("error")) {
            return;
        }
        if (jsonObject.has("none")) {
            connected = false;
            playing = false;
            status = "Play a song in Spotify";
            return;
        }
        connected = true;
        status = "";
        durationMs = jsonObject.has("duration") ? jsonObject.get("duration").getAsLong() : 0L;
        object = SpotifyLink.str(jsonObject, "title");
        String string2 = SpotifyLink.str(jsonObject, "artist");
        if (!((String)object).equals(title) || !string2.equals(artist)) {
            title = object;
            artist = string2;
            album = SpotifyLink.str(jsonObject, "album");
        }
        boolean bl = jsonObject.has("playing") && jsonObject.get("playing").getAsBoolean();
        long l = System.nanoTime();
        if (l > localUntil) {
            playing = bl;
            positionMs = jsonObject.has("pos") ? jsonObject.get("pos").getAsLong() : 0L;
            stamp = l;
        }
        shuffle = jsonObject.has("shuffle") ? Boolean.valueOf(jsonObject.get("shuffle").getAsBoolean()) : null;
        repeat = jsonObject.has("repeat") ? jsonObject.get("repeat").getAsInt() : -1;
        canShuffle = !jsonObject.has("canShuffle") || jsonObject.get("canShuffle").getAsBoolean();
        boolean bl2 = canRepeat = !jsonObject.has("canRepeat") || jsonObject.get("canRepeat").getAsBoolean();
        if (jsonObject.has("volume") && l > localUntil) {
            volume = (float)jsonObject.get("volume").getAsDouble();
        }
        if (jsonObject.has("cover")) {
            try {
                byte[] byArray = Base64.getDecoder().decode(jsonObject.get("cover").getAsString());
                if (byArray.length > 0) {
                    cover = byArray;
                    ++coverVersion;
                }
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        }
    }

    private static String str(JsonObject jsonObject, String string) {
        return jsonObject.has(string) && !jsonObject.get(string).isJsonNull() ? jsonObject.get(string).getAsString() : "";
    }

    public static long position() {
        long l = positionMs;
        if (playing) {
            l += (System.nanoTime() - stamp) / 1000000L;
        }
        return durationMs > 0L ? Math.max(0L, Math.min(durationMs, l)) : Math.max(0L, l);
    }

    private static void send(String string) {
        Writer writer = commands;
        if (writer == null) {
            return;
        }
        try {
            writer.write(string + "\n");
            writer.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public static void togglePlay() {
        positionMs = SpotifyLink.position();
        stamp = System.nanoTime();
        playing = !playing;
        localUntil = System.nanoTime() + 1200000000L;
        SpotifyLink.send("toggle");
    }

    public static void next() {
        SpotifyLink.send("next");
    }

    public static void previous() {
        SpotifyLink.send("prev");
    }

    public static void toggleShuffle() {
        boolean bl = shuffle == null || shuffle == false;
        shuffle = bl;
        SpotifyLink.send("shuffle " + bl);
    }

    public static void cycleRepeat() {
        int n;
        repeat = n = (switch (repeat) {
            case 2 -> 1;
            case 1 -> 0;
            default -> 2;
        });
        SpotifyLink.send("repeat " + n);
    }

    public static void seek(long l) {
        positionMs = Math.max(0L, l);
        stamp = System.nanoTime();
        localUntil = System.nanoTime() + 1200000000L;
        SpotifyLink.send("seek " + positionMs);
    }

    public static void setVolume(float f) {
        volume = Math.max(0.0f, Math.min(1.0f, f));
        localUntil = System.nanoTime() + 800000000L;
        SpotifyLink.send(String.format(Locale.ROOT, "volume %.3f", Float.valueOf(volume)));
    }

    static {
        status = "Open Spotify";
        title = "";
        artist = "";
        album = "";
        repeat = -1;
        canShuffle = true;
        canRepeat = true;
        volume = -1.0f;
    }
}

