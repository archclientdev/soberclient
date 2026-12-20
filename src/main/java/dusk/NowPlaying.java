/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParser
 */
package dusk;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

final class NowPlaying {
    private static final int ART_SIZE = 128;
    private static HttpClient http;
    volatile Track current;
    volatile Words words;
    volatile Art art;
    volatile String status = "Connecting to Spotify";
    volatile List<String> history = List.of();
    volatile boolean lyrics;
    volatile int generation;
    volatile Process process;
    String pending = "";
    long retry;
    private int coverHash;

    NowPlaying() {
    }

    static String clean(String string) {
        return string.replaceAll("[\\p{Cntrl}\u00a7]", " ").strip();
    }

    static String enc(String string) {
        return URLEncoder.encode(string, StandardCharsets.UTF_8);
    }

    static NavigableMap<Long, String> parse(String string) {
        TreeMap<Long, String> treeMap = new TreeMap<Long, String>();
        Pattern pattern = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?\\]");
        for (String string2 : string.split("\\R")) {
            Matcher matcher = pattern.matcher(string2);
            String string3 = NowPlaying.clean(matcher.replaceAll(""));
            matcher.reset();
            while (matcher.find()) {
                String string4 = matcher.group(3);
                long l = Long.parseLong(matcher.group(1)) * 60000L + Long.parseLong(matcher.group(2)) * 1000L + (long)Integer.parseInt(((string4 == null ? "" : string4) + "000").substring(0, 3));
                treeMap.put(l, string3);
            }
        }
        return treeMap;
    }

    private static synchronized HttpClient http() {
        if (http == null) {
            http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6L)).followRedirects(HttpClient.Redirect.NORMAL).build();
        }
        return http;
    }

    private static JsonElement get(String string) throws Exception {
        HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(string)).timeout(Duration.ofSeconds(10L)).header("User-Agent", "SoberClient/1.0 (Minecraft mod; synced lyrics)").header("Accept", "application/json").GET().build();
        HttpResponse<String> httpResponse = NowPlaying.http().send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return httpResponse.statusCode() != 200 ? null : JsonParser.parseString((String)httpResponse.body());
    }

    private static String synced(JsonElement jsonElement) {
        JsonElement jsonElement2;
        if (jsonElement != null && jsonElement.isJsonObject() && (jsonElement2 = jsonElement.getAsJsonObject().get("syncedLyrics")) != null && !jsonElement2.isJsonNull()) {
            String string = jsonElement2.getAsString();
            return string.isBlank() ? null : string;
        }
        return null;
    }

    static NavigableMap<Long, String> lookup(Track track) throws Exception {
        JsonElement jsonElement;
        String string;
        String string2 = "track_name=" + NowPlaying.enc(track.title) + "&artist_name=" + NowPlaying.enc(track.artist);
        String string3 = "https://lrclib.net/api/get?" + string2;
        if (track.duration > 0L) {
            string3 = string3 + "&duration=" + Math.round((double)track.duration / 1000.0);
        }
        if ((string = NowPlaying.synced(NowPlaying.get(string3))) == null && (jsonElement = NowPlaying.get("https://lrclib.net/api/search?" + string2)) != null && jsonElement.isJsonArray()) {
            long l = Long.MAX_VALUE;
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (JsonElement jsonElement2 : jsonArray) {
                String string4 = NowPlaying.synced(jsonElement2);
                if (string4 == null) continue;
                long l2 = 0L;
                JsonElement jsonElement3 = jsonElement2.getAsJsonObject().get("duration");
                if (track.duration > 0L && jsonElement3 != null && !jsonElement3.isJsonNull()) {
                    l2 = Math.abs(Math.round(Double.parseDouble(jsonElement3.getAsString()) * 1000.0) - track.duration);
                }
                if (l2 >= l) continue;
                l = l2;
                string = string4;
            }
            if (l > 8000L && track.duration > 0L) {
                string = null;
            }
        }
        return string == null ? new TreeMap() : NowPlaying.parse(string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Art decodeArt(String string, byte[] byArray) {
        try {
            int n;
            BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(byArray));
            if (bufferedImage == null) {
                return null;
            }
            int n2 = Math.min(bufferedImage.getWidth(), bufferedImage.getHeight());
            int n3 = Math.max(1, Math.min(128, n2));
            BufferedImage bufferedImage2 = new BufferedImage(n3, n3, 2);
            Graphics2D graphics2D = bufferedImage2.createGraphics();
            try {
                graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int n4 = (bufferedImage.getWidth() - n2) / 2;
                int n5 = (bufferedImage.getHeight() - n2) / 2;
                graphics2D.drawImage(bufferedImage, 0, 0, n3, n3, n4, n5, n4 + n2, n5 + n2, null);
            }
            finally {
                graphics2D.dispose();
            }
            byte[] byArray2 = new byte[n3 * n3 * 4];
            double d = 0.0;
            double d2 = 0.0;
            double d3 = 0.0;
            double d4 = 0.0;
            for (int i = 0; i < n3; ++i) {
                for (n = 0; n < n3; ++n) {
                    int n6 = bufferedImage2.getRGB(n, i);
                    int n7 = (i * n3 + n) * 4;
                    int n8 = n6 >> 16 & 0xFF;
                    int n9 = n6 >> 8 & 0xFF;
                    int n10 = n6 & 0xFF;
                    byArray2[n7] = (byte)n8;
                    byArray2[n7 + 1] = (byte)n9;
                    byArray2[n7 + 2] = (byte)n10;
                    byArray2[n7 + 3] = -1;
                    int n11 = Math.max(n8, Math.max(n9, n10));
                    int n12 = Math.min(n8, Math.min(n9, n10));
                    double d5 = 0.05 + (n11 == 0 ? 0.0 : (double)(n11 - n12) / (double)n11) * ((double)n11 / 255.0);
                    d += d5;
                    d2 += (double)n8 * d5;
                    d3 += (double)n9 * d5;
                    d4 += (double)n10 * d5;
                }
            }
            float[] fArray = Color.RGBtoHSB((int)(d2 / d), (int)(d3 / d), (int)(d4 / d), null);
            n = Color.HSBtoRGB(fArray[0], Math.min(0.78f, Math.max(fArray[1], 0.35f)), Math.max(0.82f, fArray[2])) & 0xFFFFFF;
            return new Art(string, n3, byArray2, n, Arrays.hashCode(byArray));
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    synchronized void stop() {
        ++this.generation;
        this.pending = "";
        if (this.process != null) {
            this.process.destroy();
        }
        this.process = null;
        this.current = null;
        this.words = null;
        this.art = null;
        this.coverHash = 0;
        this.history = List.of();
    }

    void start() {
        this.stop();
        int n = this.generation;
        this.status = "Connecting to Spotify";
        Thread.ofPlatform().daemon().name("Sober media").start(() -> {
            while (this.generation == n) {
                try (InputStream inputStream = NowPlaying.class.getResourceAsStream("/dusk/Media.ps1");){
                    String string = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).replace("PARENTID", "" + ProcessHandle.current().pid());
                    String string2 = System.getenv("SystemRoot") + "\\System32\\WindowsPowerShell\\v1.0\\powershell.exe";
                    Process process = new ProcessBuilder(string2, "-NoLogo", "-NoProfile", "-NonInteractive", "-Command", string).redirectError(ProcessBuilder.Redirect.DISCARD).start();
                    Object object = this;
                    synchronized (object) {
                        block29: {
                            if (n == this.generation) break block29;
                            process.destroy();
                            return;
                        }
                        this.process = process;
                    }
                    try (BufferedReader bufferedReader = process.inputReader(StandardCharsets.UTF_8);){
                        while (n == this.generation && (object = bufferedReader.readLine()) != null) {
                            try {
                                this.accept(n, (String)object);
                            }
                            catch (RuntimeException runtimeException) {}
                        }
                    }
                    finally {
                        process.destroy();
                    }
                }
                catch (Exception exception) {
                    // empty catch block
                }
                if (n != this.generation) {
                    return;
                }
                this.current = null;
                this.status = "Media session unavailable";
                try {
                    Thread.sleep(15000L);
                }
                catch (InterruptedException interruptedException) {
                    return;
                }
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void accept(int n, String string) {
        Object object;
        Record record;
        Object object2;
        JsonElement jsonElement = JsonParser.parseString((String)string);
        String string2 = null;
        Object object3 = this;
        synchronized (object3) {
            if (n != this.generation) {
                return;
            }
            if (!jsonElement.isJsonNull() && jsonElement.getAsJsonObject().has("title")) {
                String string3;
                object2 = jsonElement.getAsJsonObject();
                String string4 = string3 = object2.get("title").isJsonNull() ? "" : NowPlaying.clean(object2.get("title").getAsString());
                if (string3.isBlank()) {
                    this.current = null;
                    this.status = "Play a song in Spotify";
                } else {
                    record = new Track(string3, object2.get("artist").isJsonNull() ? "" : NowPlaying.clean(object2.get("artist").getAsString()), object2.get("pos").getAsLong(), object2.get("duration").getAsLong(), object2.get("playing").getAsBoolean(), System.nanoTime());
                    if (this.current != null && !this.current.key().equals(((Track)record).key())) {
                        object = new ArrayList<String>(this.history);
                        ((ArrayList)object).remove(this.current.key());
                        ((ArrayList)object).remove(((Track)record).key());
                        ((ArrayList)object).add(0, this.current.key());
                        this.history = List.copyOf(((ArrayList)object).subList(0, Math.min(3, ((ArrayList)object).size())));
                    }
                    if (this.art != null && !this.art.key().equals(((Track)record).key()) && !object2.has("cover")) {
                        this.art = null;
                        this.coverHash = 0;
                    }
                    this.current = record;
                    if (object2.has("cover") && !object2.get("cover").isJsonNull()) {
                        string2 = object2.get("cover").getAsString();
                    }
                    if (!(!this.lyrics || ((Track)record).artist.isBlank() || this.words != null && this.words.key.equals(((Track)record).key()) || this.pending.equals(((Track)record).key()) && System.nanoTime() < this.retry)) {
                        this.pending = ((Track)record).key();
                        this.retry = System.nanoTime() + 60000000000L;
                        Thread.ofPlatform().daemon().name("Sober lyrics").start(() -> this.lambda$accept$1(n, (Track)record));
                    }
                }
            } else {
                this.status = jsonElement.isJsonNull() ? "Waiting for playback" : "Open Spotify for Windows";
                this.current = null;
            }
        }
        if (string2 != null && !string2.isEmpty()) {
            try {
                object3 = Base64.getDecoder().decode(string2);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                return;
            }
            object2 = this.current;
            int n2 = Arrays.hashCode((byte[])object3);
            if (!(object2 == null || n2 == this.coverHash && this.art != null && this.art.key().equals(((Track)object2).key()))) {
                record = NowPlaying.decodeArt(((Track)object2).key(), (byte[])object3);
                object = this;
                synchronized (object) {
                    if (n == this.generation && record != null && this.current != null && this.current.key().equals(((Art)record).key())) {
                        this.art = record;
                        this.coverHash = n2;
                    }
                }
            }
        }
    }

    private /* synthetic */ void lambda$accept$1(int n, Track track) {
        try {
            if (n != this.generation || !this.lyrics) {
                return;
            }
            NavigableMap<Long, String> navigableMap = NowPlaying.lookup(track);
            if (n == this.generation && this.lyrics && this.current != null && this.current.key().equals(track.key())) {
                this.words = new Words(track.key(), navigableMap);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    record Track(String title, String artist, long pos, long duration, boolean playing, long at) {
        String key() {
            return this.artist + "\n" + this.title;
        }

        long time() {
            long l = this.pos + (this.playing ? (System.nanoTime() - this.at) / 1000000L : 0L);
            return Math.max(0L, this.duration > 0L ? Math.min(this.duration, l) : l);
        }
    }

    record Art(String key, int size, byte[] rgba, int accent, int hash) {
    }

    record Words(String key, NavigableMap<Long, String> lines) {
    }
}

