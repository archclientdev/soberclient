/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_10799
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_11908
 *  net.minecraft.class_11910
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_2338
 *  net.minecraft.class_2960
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_3414
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_408
 *  net.minecraft.class_640
 *  net.minecraft.class_746
 *  org.lwjgl.glfw.GLFW
 */
package dusk.cord;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import dusk.cord.KeyBed;
import dusk.cord.Liquid;
import dusk.cord.ScHudInput;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_10799;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_11908;
import net.minecraft.class_11910;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3675;
import net.minecraft.class_408;
import net.minecraft.class_640;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

public final class ClientWidgets
implements ClientModInitializer {
    private static ClientWidgets active;
    private final Liquid liquid = new Liquid();
    private final Path config = FabricLoader.getInstance().getConfigDir().resolve("sober-widgets.properties");
    private final Deque<Long> left = new ArrayDeque<Long>();
    private final Deque<Long> right = new ArrayDeque<Long>();
    private static long sample;
    private static long worldTime;
    private static int connection;
    private static double tps;
    private String regionLabel = "";
    private Set<String> last;
    private Set<String> staff = Set.of();
    private String notice = "";
    private String live = "";
    private long expires;
    private int ticks;
    private class_1309 focus;
    private long focused;
    private int ax;
    private int ay;
    private int col;
    private boolean ready;
    private final Hud hud = new Hud();
    private final Frames fps = new Frames(this);
    private final Position coords = new Position(this);
    private final Clicks cps = new Clicks(this);
    private final Keyboard keyboard = new Keyboard(this);
    private final Creamy creamy = new Creamy();
    private final List<Widget> widgets = ScHudInput.soundsOnly(this.hud, this.fps, this.coords, this.cps, this.keyboard, this.creamy);
    private static final class_2960 CAPS;
    private static final class_2960 GLOW;
    private static final class_2960 PRESSED;
    private static final Map<Integer, class_2960> assets;
    private Widget dragging;
    private int grabX;
    private int grabY;
    private final List<Widget> hits = new ArrayList<Widget>();
    private int screenW;
    private int screenH;

    private List<Widget> all() {
        ArrayList<Widget> a = new ArrayList<Widget>(this.widgets);
        this.hud.tiles.values();
        return a;
    }

    public static void timeSample(Object source, long game) {
        int next = System.identityHashCode(source);
        long now = System.nanoTime();
        double seconds = (double)(now - sample) * 1.0E-9;
        if (connection != next || seconds > 10.0 || game < worldTime) {
            tps = 0.0;
        } else if (seconds > 0.1) {
            double v = Math.min(20.0, (double)(game - worldTime) / seconds);
            tps = tps == 0.0 ? v : tps * 0.7 + v * 0.3;
        }
        connection = next;
        sample = now;
        worldTime = game;
    }

    private void notifyHud(String text) {
        this.notice = text;
        this.expires = System.nanoTime() + (long)this.hud.duration.get().intValue() * 1000000000L;
        if (this.hud.yes("Sound")) {
            (switch (this.hud.tone.get().ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> ClickSound.Creamy;
                case 1 -> ClickSound.Mouse;
                case 2 -> ClickSound.Honey;
            }).play(this.hud.level.get());
        }
    }

    /*
     * Could not resolve type clashes
     * Unable to fully structure code
     */
    private void update(class_310 mc) {
        if (!this.hud.isActive() || mc.field_1724 == null || mc.field_1687 == null) {
            this.last = null;
            this.focus = null;
            this.staff = Set.of();
            this.live = "";
            return;
        }
        if (this.hud.yes("Toggle island")) {
            now = new LinkedHashSet<String>();
            var3_4 = SoberClient.MODULES.all().iterator();
            while (var3_4.hasNext()) {
                m = (Module)var3_4.next();
                if (!m.isActive()) continue;
                now.add(m.name);
            }
            if (this.last != null && !this.last.equals(now)) {
                for (Object s : this.last) {
                    if (now.contains(s)) continue;
                    this.notifyHud((String)s + " off");
                }
                var3_4 = now.iterator();
                while (var3_4.hasNext()) {
                    s = (String)var3_4.next();
                    if (this.last.contains(s)) continue;
                    this.notifyHud((String)s + " on");
                }
            }
            this.last = now;
        } else {
            this.last = null;
        }
        if (!this.hud.yes("Target") || !((var3_4 = mc.field_1692) instanceof class_1309)) ** GOTO lbl-1000
        t = (class_1309)var3_4;
        if (this.hud.yes("Include mobs") || t instanceof class_1657) {
            this.focus = t;
            this.focused = System.nanoTime();
        } else if (this.focus != null && (this.focus.method_31481() || !this.focus.method_5805() || System.nanoTime() - this.focused > (long)this.hud.linger.get().intValue() * 1000000000L)) {
            this.focus = null;
        }
        if (++this.ticks % 20 != 1) {
            return;
        }
        if (this.hud.yes("Region")) {
            this.regionLabel = (mc.field_1724.method_31477() >> 9) + "  " + (mc.field_1724.method_31479() >> 9);
            if (mc.method_1558() != null && mc.method_1558().field_3761.toLowerCase(Locale.ROOT).contains("donutsmp.net")) {
                try {
                    reg = Class.forName("dev.sober.gui.RegionMap").getMethod("at", new Class[]{Double.TYPE, Double.TYPE}).invoke(null, new Object[]{mc.field_1724.method_23317(), mc.field_1724.method_23321()});
                    if (reg != null) {
                        this.regionLabel = String.valueOf(reg.getClass().getMethod("server", new Class[0]).invoke(reg, new Object[0])) + "  " + String.valueOf(reg.getClass().getMethod("number", new Class[0]).invoke(reg, new Object[0]));
                    }
                }
                catch (ReflectiveOperationException reg) {
                    // empty catch block
                }
            }
        }
        if (this.hud.yes("Staff list") && mc.method_1562() != null) {
            found = new TreeSet<String>();
            search = Arrays.asList(this.hud.names.get().toLowerCase(Locale.ROOT).split("[, ]+"));
            for (class_640 info : mc.method_1562().method_2880()) {
                name = info.method_2966().name();
                if (!search.contains(name.toLowerCase(Locale.ROOT))) continue;
                found.add(name);
            }
            if (this.hud.yes("Staff alerts") && !found.equals(this.staff)) {
                this.notifyHud("Staff online  " + found.size());
            }
            this.staff = found;
        }
        if (this.hud.yes("Staff live")) {
            this.live = "Off";
            for (Module m : SoberClient.MODULES.all()) {
                if (!m.isActive() || !m.getClass().getSimpleName().equals("StaffLive")) continue;
                try {
                    shows = new ArrayList<String>();
                    for (E entry : (List)m.getClass().getMethod("entries", new Class[0]).invoke((Object)m, new Object[0])) {
                        if (!Boolean.TRUE.equals(entry.getClass().getMethod("live", new Class[0]).invoke(entry, new Object[0]))) continue;
                        shows.add((String)entry.getClass().getMethod("name", new Class[0]).invoke(entry, new Object[0]));
                    }
                    this.live = shows.isEmpty() != false ? "None" : String.join((CharSequence)", ", shows);
                }
                catch (Exception e) {
                    this.live = "Unavailable";
                }
            }
        }
    }

    private void box(class_332 g, Widget w, int width, int height, boolean edit, int mx, int my) {
        float scale = Math.min((float)w.percent * 0.01f, Math.min((float)g.method_51421() / (float)width, ((float)g.method_51443() - 17.0f) / (float)height));
        if (w.ry < 0.0 && this.ay + Math.round((float)height * scale) > g.method_51443() - 17) {
            this.ax += this.col + 5;
            this.ay = 5;
            this.col = 0;
        }
        this.place(g, w, this.ax, this.ay, width, height, edit, mx, my);
        if (w.ry < 0.0) {
            this.ay += w.height + 2;
            this.col = Math.max(this.col, w.width);
        }
        this.transform(g, w);
    }

    private void backdrop(class_332 g, Widget w, int width, int h) {
        int a = w.alpha();
        this.liquid.draw(g, 0, width, h, a);
        g.method_25294(1, 0, width - 1, h, a * 2 / 3 << 24 | 0x101B2C);
        g.method_25294(2, 0, width - 2, 1, a << 24 | 0xE2F4FF);
        g.method_25294(2, h - 1, width - 2, h, a / 2 << 24 | 0xC8E5FF);
    }

    private void extras(class_332 g, boolean edit, int mx, int my, int y) {
        class_310 mc = class_310.method_1551();
        class_746 p = mc.field_1724;
        class_327 f = mc.field_1772;
        this.ax = 6;
        this.ay = y;
        this.col = this.keyboard.isActive() ? this.keyboard.width : 96;
        for (Widget w : this.hud.tiles.values()) {
            if (!w.isActive() && (!w.name.equals("Toggle island") || !this.hud.yes("Staff alerts") || System.nanoTime() >= this.expires)) continue;
            ArrayList<Row> lines = new ArrayList<Row>();
            switch (w.name) {
                case "Info line": {
                    class_640 i;
                    ArrayList<Object> info = new ArrayList<Object>();
                    if (this.hud.yes("Ping") && mc.method_1562() != null && (i = mc.method_1562().method_2871(p.method_5667())) != null) {
                        info.add(i.method_2959() + " ms");
                    }
                    if (this.hud.yes("Server")) {
                        info.add(mc.method_1558() == null ? "Local" : mc.method_1558().field_3761);
                    }
                    if (this.hud.yes("Clock")) {
                        info.add(LocalTime.now().toString().substring(0, 5));
                    }
                    if (info.isEmpty() && !edit) break;
                    lines.add(this.measure("", info.isEmpty() ? "Info" : String.join((CharSequence)"  /  ", info)));
                    break;
                }
                case "Speed": {
                    lines.add(this.measure("BPS", String.valueOf((double)Math.round(p.method_18798().method_37267() * 200.0) / 10.0)));
                    break;
                }
                case "TPS": {
                    lines.add(this.measure("TPS", System.nanoTime() - sample > 6000000000L || tps == 0.0 ? "--" : String.valueOf((double)Math.round(tps * 10.0) / 10.0)));
                    break;
                }
                case "Region": {
                    lines.add(this.measure("Region", this.regionLabel));
                    break;
                }
                case "Staff list": {
                    lines.add(this.measure("Staff", "" + this.staff.size()));
                    this.staff.stream().limit(this.hud.staffLimit.get().intValue()).forEach(n -> lines.add(this.measure("", (String)n)));
                    break;
                }
                case "Staff live": {
                    lines.add(this.measure("Live", this.live));
                    break;
                }
                case "Toggle island": {
                    if (!edit && System.nanoTime() >= this.expires) break;
                    lines.add(this.measure("", edit ? "Module updates" : this.notice));
                    break;
                }
                case "Hotkeys": {
                    for (Module m : SoberClient.MODULES.all()) {
                        if (!m.isActive() || m.getKey() < 32 || m.getKey() > 348) continue;
                        lines.add(this.measure(m.name, class_3675.class_307.field_1668.method_1447(m.getKey()).method_27445().getString()));
                    }
                    if (!lines.isEmpty() || !edit) break;
                    lines.add(this.measure("Hotkeys", "-"));
                    break;
                }
                case "Target": {
                    if (this.focus == null && !edit) break;
                    class_746 t = this.focus == null ? p : this.focus;
                    lines.add(this.measure(f.method_27523(t.method_5477().getString(), 105), Math.round(t.method_6032()) + " / " + Math.round(t.method_6063()) + " HP"));
                    break;
                }
                case "Armor": 
                case "Inventory": {
                    boolean armor = w.name.equals("Armor");
                    int width = armor ? 76 : 166;
                    int height = armor ? 22 : 58;
                    this.box(g, w, width, height, edit, mx, my);
                    this.backdrop(g, w, width, height);
                    List<class_1304> slots = List.of(class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166);
                    for (int i = 0; i < (armor ? 4 : 27); ++i) {
                        class_1799 item = armor ? p.method_6118(slots.get(i)) : p.method_31548().method_5438(i + 9);
                        int sx = 3 + i % 9 * 18;
                        int sy = 3 + i / 9 * 18;
                        if (this.hud.yes("Empty slots") || !item.method_7960()) {
                            g.method_25294(sx, sy, sx + 16, sy + 16, 0x26FFFFFF);
                        }
                        if (item.method_7960()) continue;
                        g.method_51427(item, sx, sy);
                        g.method_51431(f, item, sx, sy);
                    }
                    g.method_51448().popMatrix();
                    break;
                }
                case "Keystrokes": {
                    this.box(g, w, 58, 40, edit, mx, my);
                    int i = 0;
                    for (class_304 key : List.of(mc.field_1690.field_1894, mc.field_1690.field_1913, mc.field_1690.field_1881, mc.field_1690.field_1849)) {
                        boolean held;
                        int x = i == 0 ? 20 : 1 + 19 * (i - 1);
                        int yy = i == 0 ? 1 : 20;
                        ++i;
                        boolean bl = held = !edit && key.method_1434();
                        if (held || this.hud.yes("Key background")) {
                            g.method_25294(x, yy, x + 18, yy + 18, held ? -83886081 : w.alpha() << 24 | 0x192338);
                        }
                        String keyName = f.method_27523(key.method_16007().getString(), 16);
                        g.method_51433(f, keyName, x + 9 - f.method_1727(keyName) / 2, yy + 5, held ? -15260872 : -1, !held);
                    }
                    g.method_51448().popMatrix();
                    break;
                }
                case "Radar": {
                    this.box(g, w, 96, 96, edit, mx, my);
                    if (this.hud.yes("Radar glass")) {
                        this.backdrop(g, w, 96, 96);
                    }
                    double r = this.hud.range.get().intValue();
                    double a = this.hud.yes("Rotate") ? Math.toRadians(180.0f - p.method_36454()) : 0.0;
                    double cs = Math.cos(a);
                    double sn = Math.sin(a);
                    if (this.hud.yes("Chunk grid")) {
                        double step = 720.0 / r;
                        g.method_51448().pushMatrix();
                        g.method_51448().translate(48.0f, 48.0f);
                        g.method_51448().rotate((float)a);
                        for (int axis = 0; axis < 2; ++axis) {
                            double pos = axis == 0 ? p.method_23317() : p.method_23321();
                            double offset = (Math.floor(pos / 16.0) * 16.0 - pos) * 45.0 / r;
                            for (double i = offset - Math.ceil(44.0 / step) * step; i <= 44.0; i += step) {
                                if (i < -44.0) continue;
                                int bound = (int)Math.sqrt(1936.0 - i * i);
                                int at = (int)Math.round(i);
                                if (axis == 0) {
                                    g.method_25294(at, -bound, at + 1, bound, 0x31FFFFFF);
                                    continue;
                                }
                                g.method_25294(-bound, at, bound, at + 1, 0x31FFFFFF);
                            }
                        }
                        g.method_51448().popMatrix();
                    }
                    for (class_1297 e : mc.field_1687.method_18112()) {
                        boolean player = e instanceof class_1657;
                        if (e == p || !e.method_5805() || e.method_5756((class_1657)p)) continue;
                        if (player) {
                            if (!this.hud.yes("Players")) continue;
                        } else if (!this.hud.yes("Mobs") || !(e instanceof class_1308)) continue;
                        double dx = (e.method_23317() - p.method_23317()) * 45.0 / r;
                        double dz = (e.method_23321() - p.method_23321()) * 45.0 / r;
                        int x = (int)Math.round(dx * cs - dz * sn);
                        int z = (int)Math.round(dx * sn + dz * cs);
                        if (Math.abs(x) > 45 || Math.abs(z) > 45) continue;
                        g.method_25294(47 + x, 47 + z, 50 + x, 50 + z, player ? -8590593 : -16779);
                    }
                    g.method_25294(46, 46, 51, 51, -1);
                    g.method_51448().popMatrix();
                }
            }
            if (lines.isEmpty()) continue;
            int width = 0;
            int height = 0;
            for (Row row : lines) {
                width = Math.max(width, row.width);
                height += row.height;
            }
            this.box(g, w, width, height, edit, mx, my);
            int dy = 0;
            for (Row row : lines) {
                this.panel(g, w, 0, dy, row);
                dy += row.height;
            }
            g.method_51448().popMatrix();
        }
    }

    public void onInitializeClient() {
        this.hud.setup();
        for (Widget w : this.widgets) {
            SoberClient.MODULES.add(w);
        }
        if (Files.isRegularFile(this.config, new LinkOption[0])) {
            try (InputStream input = Files.newInputStream(this.config, new OpenOption[0]);){
                Properties p = new Properties();
                p.load(input);
                for (Widget widget : this.all()) {
                    widget.setEnabledSilently(Boolean.parseBoolean(p.getProperty(widget.name)));
                    widget.percent = Math.clamp((long)Integer.parseInt(p.getProperty(widget.name + ".scale", "100")), 20, 250);
                    if (widget.opacity != null) {
                        widget.opacity.set(Integer.parseInt(p.getProperty(widget.name + ".opacity", "100")));
                    }
                    widget.rx = Double.parseDouble(p.getProperty(widget.name + ".x", "-1"));
                    widget.ry = Double.parseDouble(p.getProperty(widget.name + ".y", "-1"));
                }
                for (Setting setting : this.hud.getSettings()) {
                    if (!p.containsKey("option." + setting.name)) continue;
                    try {
                        setting.load(JsonParser.parseString((String)p.getProperty("option." + setting.name)));
                    }
                    catch (Exception exception) {}
                }
                this.hud.refract.set(Boolean.parseBoolean(p.getProperty("liquid", "true")));
                this.hud.glass.set(Integer.parseInt(p.getProperty("allGlass", "55")));
                this.hud.style.set(Style.valueOf(p.getProperty("glass", "Night")));
                this.creamy.keys.set(ClickSound.valueOf(p.getProperty("keySound", "Honey")));
                this.creamy.buttons.set(ClickSound.valueOf(p.getProperty("mouseSound", "Mouse")));
                this.creamy.mouseVolume.set(Integer.parseInt(p.getProperty("mouseVolume", "35")));
                this.creamy.volume.set(Integer.parseInt(p.getProperty("volume", "35")));
            }
            catch (Exception e) {
                System.err.println("Sober widget load: " + String.valueOf(e));
            }
        }
        this.ready = true;
        active = this;
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> this.liquid.release());
        WorldRenderEvents.END_MAIN.register(context -> {
            class_310 mc = class_310.method_1551();
            this.liquid.capture(!(this.hud.refract.get() == false || mc.field_1690.field_1842 || this.hud.glass.get() <= 0 || !ClientWidgets.playing(mc) && !(mc.field_1755 instanceof class_408) || !this.hud.isActive() && !this.fps.isActive() && !this.coords.isActive() && !this.cps.isActive() && !this.keyboard.isActive()));
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            this.update(mc);
            if (!(mc.field_1755 instanceof class_408)) {
                this.finishDrag();
                this.hits.clear();
            }
            if (!ClientWidgets.playing(mc)) {
                this.clear();
            } else {
                this.trim(System.nanoTime());
            }
        });
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)"sobercord", (String)"widgets"), (g, t) -> this.draw(g));
    }

    private void save() {
        if (!this.ready) {
            return;
        }
        Properties p = new Properties();
        for (Widget widget : this.all()) {
            p.setProperty(widget.name, String.valueOf(widget.isActive()));
            p.setProperty(widget.name + ".scale", Integer.toString(widget.percent));
            if (widget.opacity != null) {
                p.setProperty(widget.name + ".opacity", widget.opacity.get().toString());
            }
            p.setProperty(widget.name + ".x", Double.toString(widget.rx));
            p.setProperty(widget.name + ".y", Double.toString(widget.ry));
        }
        for (Setting setting : this.hud.getSettings()) {
            p.setProperty("option." + setting.name, setting.save().toString());
        }
        p.setProperty("liquid", this.hud.refract.get().toString());
        p.setProperty("allGlass", this.hud.glass.get().toString());
        p.setProperty("glass", this.hud.style.get().name());
        p.setProperty("keySound", this.creamy.keys.get().name());
        p.setProperty("mouseSound", this.creamy.buttons.get().name());
        p.setProperty("mouseVolume", this.creamy.mouseVolume.get().toString());
        p.setProperty("volume", this.creamy.volume.get().toString());
        try (OutputStream out = Files.newOutputStream(this.config, new OpenOption[0]);){
            p.store(out, "Sober Client");
        }
        catch (Exception e) {
            System.err.println("Sober widget save: " + String.valueOf(e));
        }
    }

    private static boolean playing(class_310 mc) {
        return mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null && mc.method_1569() && !mc.method_1493();
    }

    private void clear() {
        this.left.clear();
        this.right.clear();
    }

    private void trim(long now) {
        while (!this.left.isEmpty() && now - this.left.peekFirst() >= 1000000000L) {
            this.left.removeFirst();
        }
        while (!this.right.isEmpty() && now - this.right.peekFirst() >= 1000000000L) {
            this.right.removeFirst();
        }
    }

    public static void mouse(long window, int action, class_11910 event) {
        ClientWidgets w = active;
        if (w == null || action != 1) {
            return;
        }
        class_310 mc = class_310.method_1551();
        if (!ClientWidgets.playing(mc) || window != mc.method_22683().method_4490()) {
            return;
        }
        if (w.creamy.isActive() && event.comp_4801() >= 0 && event.comp_4801() <= 2) {
            w.creamy.buttons.get().play(w.creamy.mouseVolume.get());
        }
        if (!w.cps.isActive()) {
            return;
        }
        if (event.comp_4801() == 0) {
            w.left.addLast(System.nanoTime());
        }
        if (event.comp_4801() == 1) {
            w.right.addLast(System.nanoTime());
        }
    }

    public static void keyboard(long window, int action, class_11908 event) {
        ClientWidgets w = active;
        if (w == null || action == 2) {
            return;
        }
        class_310 mc = class_310.method_1551();
        if (window != mc.method_22683().method_4490()) {
            return;
        }
        if (!ClientWidgets.playing(mc) || action != 1 || event.comp_4795() < 0) {
            return;
        }
        if (w.creamy.isActive() && SoberClient.MODULES.all().stream().noneMatch(m -> m.name.equals("Creamy Keys") && m.isActive())) {
            w.creamy.keys.get().play(w.creamy.volume.get());
        }
    }

    private static class_2960 texture(String name) {
        return class_2960.method_60655((String)"sobercord", (String)("textures/hud/" + name + ".png"));
    }

    private class_2960 skin(int width) {
        int id = this.hud.style.get() == Style.Pearl ? -width : width;
        return assets.computeIfAbsent(id, n -> ClientWidgets.texture((n < 0 ? "pearl" : "night") + width));
    }

    private void finishDrag() {
        if (this.dragging != null) {
            this.dragging = null;
            this.save();
        }
    }

    public static boolean scroll(int x, int y, double wheel) {
        if (active == null || ClientWidgets.active.dragging != null || wheel == 0.0) {
            return false;
        }
        for (int i = ClientWidgets.active.hits.size() - 1; i >= 0; --i) {
            Widget w = ClientWidgets.active.hits.get(i);
            if (!w.isActive() || !w.contains(x, y)) continue;
            int next = Math.clamp((long)(wheel > 0.0 ? w.percent + 5 : Math.min(w.percent, Math.round(w.scale * 100.0f)) - 5), 20, 250);
            if (next != w.percent) {
                double ratio = (double)next / (100.0 * (double)w.scale);
                w.rx = ClientWidgets.anchor(x, w.x, w.width, ClientWidgets.active.screenW, ratio);
                w.ry = ClientWidgets.anchor(y, w.y, w.height, ClientWidgets.active.screenH - 17, ratio);
                w.percent = next;
                active.save();
            }
            return true;
        }
        return false;
    }

    private static double anchor(int cursor, int origin, int size, int limit, double ratio) {
        return Math.clamp(((double)cursor - (double)(cursor - origin) * ratio) / Math.max(1.0, (double)limit - (double)size * ratio), 0.0, 1.0);
    }

    public static boolean grab(int x, int y) {
        if (active == null) {
            return false;
        }
        for (int i = ClientWidgets.active.hits.size() - 1; i >= 0; --i) {
            Widget w = ClientWidgets.active.hits.get(i);
            if (!w.isActive() || !w.contains(x, y)) continue;
            ClientWidgets.active.dragging = w;
            ClientWidgets.active.grabX = x - w.x;
            ClientWidgets.active.grabY = y - w.y;
            return true;
        }
        return false;
    }

    public static void editor(class_332 g, int x, int y) {
        if (active == null) {
            return;
        }
        if (ClientWidgets.active.hud.isActive() && !ClientWidgets.active.hud.yes("Chat editing")) {
            ClientWidgets.active.hits.clear();
            active.finishDrag();
            return;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null || mc.field_1690.field_1842) {
            ClientWidgets.active.hits.clear();
            active.finishDrag();
            return;
        }
        active.layout(g, true, x, y);
        if (GLFW.glfwGetMouseButton((long)mc.method_22683().method_4490(), (int)0) != 1) {
            active.finishDrag();
        }
    }

    private void place(class_332 g, Widget w, int x, int y, int width, int height, boolean edit, int mx, int my) {
        w.scale = Math.min((float)w.percent * 0.01f, Math.min((float)g.method_51421() / (float)width, ((float)g.method_51443() - 17.0f) / (float)height));
        width = Math.round((float)width * w.scale);
        height = Math.round((float)height * w.scale);
        int maxX = Math.max(0, g.method_51421() - width);
        int maxY = Math.max(0, g.method_51443() - height - 17);
        if (edit && this.dragging == w) {
            if (this.hud.isActive() && this.hud.yes("Snap edges")) {
                if (Math.abs(mx - this.grabX - 6) < 5) {
                    mx = this.grabX + 6;
                }
                if (Math.abs(my - this.grabY - 5) < 5) {
                    my = this.grabY + 5;
                }
                if (Math.abs(mx - this.grabX - maxX + 6) < 5) {
                    mx = this.grabX + maxX - 6;
                }
                if (Math.abs(my - this.grabY - maxY + 5) < 5) {
                    my = this.grabY + maxY - 5;
                }
            }
            w.rx = Math.clamp((double)(mx - this.grabX) / (double)Math.max(1, maxX), 0.0, 1.0);
            w.ry = Math.clamp((double)(my - this.grabY) / (double)Math.max(1, maxY), 0.0, 1.0);
        }
        if (w == this.hud) {
            x = g.method_51421() - width - 6;
        }
        w.x = w.rx < 0.0 ? Math.clamp((long)x, 0, maxX) : (int)Math.round(w.rx * (double)maxX);
        w.y = w.ry < 0.0 ? Math.clamp((long)y, 0, maxY) : (int)Math.round(w.ry * (double)maxY);
        w.width = width;
        w.height = height;
        if (edit) {
            this.hits.add(w);
        }
    }

    private void transform(class_332 g, Widget w) {
        g.method_51448().pushMatrix();
        g.method_51448().translate((float)w.x, (float)w.y);
        g.method_51448().scale(w.scale, w.scale);
    }

    private Row measure(String label, String value) {
        class_327 f = class_310.method_1551().field_1772;
        int offset = f.method_1727(label) + (label.isEmpty() || value.isEmpty() ? 0 : 3);
        Objects.requireNonNull(f);
        int height = 9 + 7;
        return new Row(label, value, offset, Math.max(height + 1, offset + f.method_1727(value) + 10), height);
    }

    private void panel(class_332 g, Widget w, int x, int y, Row row) {
        g.method_51448().pushMatrix();
        g.method_51448().translate((float)x, (float)y);
        int width = row.width;
        int h = row.height;
        int alpha = w.alpha();
        this.liquid.draw(g, 0, width, h, alpha);
        if (alpha > 0) {
            RenderPipeline pipe = class_10799.field_56883;
            class_2960 tex = this.skin(88);
            int tint = alpha << 24 | 0xFFFFFF;
            int cap = h / 2;
            g.method_25293(pipe, tex, 0, 0, 0.0f, 0.0f, cap, h, 12, 24, 88, 24, tint);
            g.method_25293(pipe, tex, cap, 0, 12.0f, 0.0f, width - 2 * cap, h, 64, 24, 88, 24, tint);
            g.method_25293(pipe, tex, width - cap, 0, 76.0f, 0.0f, cap, h, 12, 24, 88, 24, tint);
        }
        class_327 f = class_310.method_1551().field_1772;
        boolean light = this.hud.style.get() == Style.Pearl;
        int tx = (width - row.offset - f.method_1727(row.value)) / 2;
        if (!row.label.isEmpty()) {
            g.method_51433(f, row.label, tx, 4, light ? -13416087 : -1576708, !light);
        }
        if (!row.value.isEmpty()) {
            g.method_51433(f, row.value, tx + row.offset, 4, light ? -15722200 : -1, !light);
        }
        g.method_51448().popMatrix();
    }

    private int pill(class_332 g, Widget w, int y, String label, String value, boolean edit, int mx, int my) {
        Row row = this.measure(label, value);
        this.place(g, w, 6, y, row.width, row.height, edit, mx, my);
        this.transform(g, w);
        this.panel(g, w, 0, 0, row);
        g.method_51448().popMatrix();
        return y + w.height + 1;
    }

    private void draw(class_332 g) {
        class_310 mc = class_310.method_1551();
        if (ClientWidgets.playing(mc) && !mc.field_1690.field_1842) {
            this.layout(g, false, 0, 0);
        }
    }

    private void layout(class_332 g, boolean edit, int mx, int my) {
        if (edit) {
            this.hits.clear();
            this.screenW = g.method_51421();
            this.screenH = g.method_51443();
        }
        class_310 mc = class_310.method_1551();
        int y = 5;
        if (this.fps.isActive()) {
            y = this.pill(g, this.fps, y, "FPS", Integer.toString(mc.method_47599()), edit, mx, my);
        }
        if (this.coords.isActive()) {
            class_2338 p = mc.field_1724.method_24515();
            y = this.pill(g, this.coords, y, "XYZ", p.method_10263() + "  " + p.method_10264() + "  " + p.method_10260(), edit, mx, my);
        }
        if (this.cps.isActive()) {
            this.trim(System.nanoTime());
            y = this.pill(g, this.cps, y, "CPS", "L " + this.left.size() + "   R " + this.right.size(), edit, mx, my);
        }
        if (this.keyboard.isActive()) {
            this.place(g, this.keyboard, 6, y, 210, 87, edit, mx, my);
            this.transform(g, this.keyboard);
            RenderPipeline pipe = class_10799.field_56883;
            this.liquid.draw(g, 0, 210, 87, this.keyboard.alpha());
            int alpha = this.keyboard.alpha();
            if (alpha > 0) {
                g.method_25291(pipe, this.skin(210), 0, 0, 0.0f, 0.0f, 210, 87, 210, 87, alpha << 24 | 0xFFFFFF);
            }
            g.method_25290(pipe, CAPS, 0, 0, 0.0f, 0.0f, 210, 87, 210, 87);
            if (!edit) {
                for (KeyBed key : KeyBed.KEYS) {
                    if (GLFW.glfwGetKey((long)mc.method_22683().method_4490(), (int)key.code()) != 1) continue;
                    g.method_51448().pushMatrix();
                    g.method_51448().translate((float)key.x() - 3.0f, (float)key.y() - 3.0f);
                    g.method_51448().scale((float)(key.width() + 6) / 17.0f, 1.0f);
                    g.method_25290(pipe, GLOW, 0, 0, 0.0f, 0.0f, 17, 17, 17, 17);
                    g.method_51448().popMatrix();
                    g.method_25290(pipe, PRESSED, key.x(), key.y(), (float)key.x(), (float)key.y(), key.width(), 11, 210, 87);
                }
            }
            g.method_51448().popMatrix();
        }
        if (this.hud.isActive()) {
            this.extras(g, edit, mx, my, y + (this.keyboard.isActive() && this.keyboard.ry < 0.0 ? this.keyboard.height + 2 : 0));
            this.hud.rows.clear();
            if (this.hud.yes("Watermark")) {
                this.hud.rows.add(this.measure("SOBER", ""));
            }
            if (this.hud.yes("Module list")) {
                for (Module m : SoberClient.MODULES.all()) {
                    if (m == this.hud || !m.isActive()) continue;
                    for (String line : m.name.split("\\R")) {
                        String part;
                        while (!line.isEmpty() && !(part = mc.field_1772.method_27523(line, 245)).isEmpty()) {
                            this.hud.rows.add(this.measure("", part));
                            line = line.substring(part.length());
                        }
                    }
                }
            }
            if (this.hud.rows.isEmpty()) {
                return;
            }
            int height = 0;
            this.hud.widest = 0;
            for (Row row : this.hud.rows) {
                height += row.height;
                this.hud.widest = Math.max(this.hud.widest, row.width);
            }
            this.place(g, this.hud, 0, 5, this.hud.widest, height, edit, mx, my);
            this.transform(g, this.hud);
            int top = 0;
            for (Row row : this.hud.rows) {
                this.panel(g, this.hud, this.hud.widest - row.width, top, row);
                top += row.height;
            }
            g.method_51448().popMatrix();
        }
    }

    static {
        CAPS = ClientWidgets.texture("caps");
        GLOW = ClientWidgets.texture("halo");
        PRESSED = ClientWidgets.texture("pressed");
        assets = new HashMap<Integer, class_2960>();
    }

    private final class Hud
    extends Widget {
        final Setting<Style> style;
        final Setting<Boolean> refract;
        final Setting<Integer> glass;
        final List<Row> rows;
        int widest;
        final Map<String, Widget> tiles;
        final Map<String, Setting<Boolean>> flags;
        boolean changing;
        Setting<Integer> range;
        Setting<Integer> linger;
        Setting<Integer> staffLimit;
        Setting<Integer> duration;
        Setting<Integer> level;
        Setting<String> names;
        Setting<Preset> preset;
        Setting<Tone> tone;

        @Override
        boolean contains(int mx, int my) {
            if (!super.contains(mx, my)) {
                return false;
            }
            int top = 0;
            for (Row row : this.rows) {
                if (my - this.y < Math.round((float)(top + row.height) * this.scale)) {
                    return mx - this.x >= Math.round((float)(this.widest - row.width) * this.scale);
                }
                top += row.height;
            }
            return false;
        }

        <T> Setting<T> opt(Setting<T> s) {
            this.add(s);
            s.onChanged(v -> {
                if (!this.changing) {
                    ClientWidgets.this.save();
                }
            });
            return s;
        }

        Setting<Boolean> flag(String key, boolean def) {
            Setting<Boolean> s = this.opt(new BoolSetting(key, "HUD / " + key, def));
            this.flags.put(key, s);
            return s;
        }

        boolean yes(String key) {
            return this.flags.get(key).get();
        }

        void tile(String name) {
            final Setting<Boolean> show = this.flag(name, false);
            this.tiles.put(name, new Widget(name, name){

                @Override
                public boolean isActive() {
                    return ClientWidgets.this.hud.isActive() && (Boolean)show.get() != false;
                }
            });
        }

        void setup() {
            this.group("Quick setup");
            this.preset = this.opt(new EnumSetting<Preset>("Layout", "Choose a starting layout. Open chat to drag and scroll.", Preset.Custom));
            this.preset.onChanged(v -> {
                if (!ClientWidgets.this.ready || this.changing || v == Preset.Custom) {
                    return;
                }
                this.changing = true;
                Set visible = switch (v.ordinal()) {
                    case 1 -> Set.of("Info line", "FPS");
                    case 2 -> Set.of("FPS", "CPS", "Armor", "Target", "Speed", "Hotkeys");
                    case 3 -> Set.of("Coordinates", "Radar", "Info line", "Speed", "Armor", "Region");
                    default -> Set.of();
                };
                for (String string : this.tiles.keySet()) {
                    this.flags.get(string).set(visible.contains(string));
                }
                for (Widget widget : List.of(ClientWidgets.this.fps, ClientWidgets.this.coords, ClientWidgets.this.cps, ClientWidgets.this.keyboard)) {
                    widget.setEnabledSilently(visible.contains(widget.name));
                }
                this.flags.get("Module list").set(v == Preset.Combat);
                this.flags.get("Watermark").set(false);
                this.resetPositions();
                this.setEnabledSilently(true);
                this.changing = false;
                ClientWidgets.this.save();
            });
            this.flag("Reset layout", false).onChanged(v -> {
                if (ClientWidgets.this.ready && v.booleanValue() && !this.changing) {
                    this.changing = true;
                    this.resetPositions();
                    this.flags.get("Reset layout").set(false);
                    this.changing = false;
                    ClientWidgets.this.save();
                }
            });
            this.flag("Chat editing", true);
            this.flag("Snap edges", true);
            this.group("Overview");
            this.flag("Module list", true);
            this.flag("Watermark", true);
            this.tile("Info line");
            this.flag("Ping", true);
            this.flag("Server", false);
            this.flag("Clock", true);
            this.tile("Speed");
            this.tile("TPS");
            this.tile("Region");
            this.tile("Hotkeys");
            this.group("Equipment");
            this.tile("Armor");
            this.tile("Inventory");
            this.flag("Empty slots", true);
            this.tile("Target");
            this.flag("Include mobs", true);
            this.linger = this.opt(new IntSetting("Target linger", "Seconds after looking away", 3, 0, 10));
            this.tile("Keystrokes");
            this.flag("Key background", true);
            this.group("Radar");
            this.tile("Radar");
            this.range = this.opt(new IntSetting("Range", "Radius in blocks", 64, 16, 192));
            this.flag("Rotate", true);
            this.flag("Players", true);
            this.flag("Mobs", false);
            this.flag("Chunk grid", true);
            this.flag("Radar glass", true);
            this.group("Player list");
            this.tile("Staff list");
            this.names = this.opt(new StringSetting("Staff names", "Comma separated names in the player list", ""));
            this.staffLimit = this.opt(new IntSetting("Rows", "Maximum names", 4, 1, 10));
            this.flag("Staff alerts", false);
            this.tile("Staff live");
            this.group("Notifications");
            this.tile("Toggle island");
            this.duration = this.opt(new IntSetting("Seconds", "Notice duration", 3, 1, 10));
            this.flag("Sound", false);
            this.tone = this.opt(new EnumSetting<Tone>("Chime", "Notification sound", Tone.Soft));
            this.level = this.opt(new IntSetting("Volume", "Chime volume", 30, 0, 100));
        }

        void resetPositions() {
            for (Widget w : ClientWidgets.this.all()) {
                w.ry = -1.0;
                w.rx = -1.0;
                w.percent = w == ClientWidgets.this.keyboard ? 65 : 85;
            }
        }

        Hud() {
            super("HUD", "Choose Clean, Combat or Explore. Open chat to drag or scroll over widgets to resize.");
            this.rows = new ArrayList<Row>();
            this.tiles = new LinkedHashMap<String, Widget>();
            this.flags = new LinkedHashMap<String, Setting<Boolean>>();
            this.refract = this.add(new BoolSetting("Liquid Glass", "Refract the world through all widget backgrounds", true));
            this.refract.onChanged(v -> ClientWidgets.this.save());
            this.style = this.add(new EnumSetting<Style>("Glass", "Style for all widgets", Style.Night));
            this.glass = this.add(new IntSetting("All glass", "Background opacity for all widgets", 55, 0, 100));
            this.glass.onChanged(v -> ClientWidgets.this.save());
            this.style.onChanged(v -> ClientWidgets.this.save());
        }
    }

    private final class Frames
    extends Widget {
        Frames(ClientWidgets clientWidgets) {
            super("FPS", "Show frames per second.");
        }
    }

    private final class Position
    extends Widget {
        Position(ClientWidgets clientWidgets) {
            super("Coordinates", "Show your current block X Y Z.");
        }
    }

    private final class Clicks
    extends Widget {
        Clicks(ClientWidgets clientWidgets) {
            super("CPS", "Left and right clicks in the last second.");
        }
    }

    private final class Keyboard
    extends Widget {
        Keyboard(ClientWidgets clientWidgets) {
            super("Keyboard", "Movement binds and keys held in gameplay only.");
        }
    }

    private final class Creamy
    extends Widget {
        final Setting<Integer> volume;
        final Setting<Integer> mouseVolume;
        final Setting<ClickSound> keys;
        final Setting<ClickSound> buttons;

        Creamy() {
            super("Input Sounds", "Honey keys and mouse clicks. Creamy Keys takes priority for keyboard sounds.");
            this.group("Keyboard");
            this.keys = this.add(new EnumSetting<ClickSound>("Key sound", "Choose a key sound or Off", ClickSound.Honey));
            this.volume = this.add(new IntSetting("Key volume", "Keyboard volume", 35, 0, 100));
            this.group("Mouse");
            this.buttons = this.add(new EnumSetting<ClickSound>("Mouse sound", "Left, right and middle clicks or Off", ClickSound.Mouse));
            this.mouseVolume = this.add(new IntSetting("Mouse volume", "Mouse volume", 35, 0, 100));
            this.volume.onChanged(v -> ClientWidgets.this.save());
            this.mouseVolume.onChanged(v -> ClientWidgets.this.save());
            this.keys.onChanged(v -> {
                if (ClientWidgets.this.ready) {
                    ClientWidgets.this.save();
                    v.play(this.volume.get());
                }
            });
            this.buttons.onChanged(v -> {
                if (ClientWidgets.this.ready) {
                    ClientWidgets.this.save();
                    v.play(this.mouseVolume.get());
                }
            });
        }
    }

    static enum Tone {
        Soft,
        Click,
        Honey;

    }

    public static enum ClickSound {
        Off(""),
        Honey("honey"),
        Original("creamy"),
        Creamy("soft"),
        V3("v3"),
        Typing("typing"),
        Spacebar("spacebar"),
        Mouse("mouse");

        private final class_3414 sound;

        private ClickSound(String id) {
            this.sound = id.isEmpty() ? null : class_3414.method_47908((class_2960)class_2960.method_60655((String)"sobercord", (String)id));
        }

        void play(int volume) {
            if (this.sound != null && volume > 0) {
                class_310.method_1551().method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)this.sound, (float)1.0f, (float)((float)volume / 100.0f)));
            }
        }
    }

    private abstract class Widget
    extends Module {
        double rx;
        double ry;
        int percent;
        float scale;
        final Setting<Integer> opacity;
        int x;
        int y;
        int width;
        int height;

        int alpha() {
            return Math.round((float)(ClientWidgets.this.hud.glass.get() * this.opacity.get()) * 0.0255f);
        }

        boolean contains(int mx, int my) {
            return mx >= this.x && mx < this.x + this.width && my >= this.y && my < this.y + this.height;
        }

        Widget(String label, String help) {
            super(label, help, Category.CLIENT);
            this.rx = -1.0;
            this.ry = -1.0;
            this.percent = 100;
            this.scale = 1.0f;
            Setting<Integer> setting = this.opacity = label.equals("Input Sounds") ? null : this.add(new IntSetting("Opacity", "Glass background only, as a percentage of HUD glass", 100, 0, 100));
            if (this.opacity != null) {
                this.opacity.onChanged(v -> ClientWidgets.this.save());
            }
        }

        @Override
        public void onEnable() {
            ClientWidgets.this.save();
        }

        @Override
        public void onDisable() {
            ClientWidgets.this.clear();
            ClientWidgets.this.save();
        }
    }

    private record Row(String label, String value, int offset, int width, int height) {
    }

    public static enum Style {
        Night,
        Pearl;

    }

    static enum Preset {
        Custom,
        Clean,
        Combat,
        Explore;

    }
}

