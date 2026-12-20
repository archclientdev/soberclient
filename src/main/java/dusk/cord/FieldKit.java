/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2586
 *  net.minecraft.class_2622
 *  net.minecraft.class_2680
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_2826
 *  net.minecraft.class_287
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_7923
 *  org.joml.Vector3fc
 */
package dusk.cord;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import dusk.cord.Gfx;
import dusk.cord.SurfaceMarks;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2622;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_287;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_7923;
import org.joml.Vector3fc;

public final class FieldKit
implements ClientModInitializer {
    static FieldKit kit;
    static final String STORAGE = "Chests,Trapped chests,Ender chests,Barrels,Shulkers,Hoppers";
    static final String MORE = "Furnaces,Dispensers,Spawners,Enchanting tables,Brewing stands,Beacons";
    final Storage storage = new Storage();
    final Blocks blocks = new Blocks();
    final Debug debug = new Debug();
    final Activity activity = new Activity();
    final List<Lens> lenses = List.of(this.storage, this.blocks, this.debug, this.activity);
    final Path file = FabricLoader.getInstance().getConfigDir().resolve("sober-field-kit.json");
    Object world;
    int scan;
    int tick;
    long lastLog;
    final Map<class_2338, Integer> previous = new LinkedHashMap<class_2338, Integer>();
    final Map<class_2338, Long> marks = new LinkedHashMap<class_2338, Long>();
    final Map<class_2338, Long> plants = new LinkedHashMap<class_2338, Long>();
    private static class_243 forward;
    private static class_243 left;
    private static class_243 up;
    private static double unit;

    static class_310 game() {
        return class_310.method_1551();
    }

    static String family(String id) {
        if (id.endsWith("shulker_box")) {
            return "Shulkers";
        }
        if (id.endsWith("_sign")) {
            return "Signs";
        }
        if (id.endsWith("_bed")) {
            return "Beds";
        }
        if (id.endsWith("_piston") || id.equals("piston")) {
            return "Pistons";
        }
        if (id.equals("blast_furnace") || id.equals("smoker")) {
            return "Furnaces";
        }
        if (id.endsWith("_ore")) {
            id = id.replace("deepslate_", "").replace("nether_gold", "gold").replace("_ore", "");
        }
        return switch (id) {
            case "chest" -> "Chests";
            case "trapped_chest" -> "Trapped chests";
            case "ender_chest" -> "Ender chests";
            case "barrel" -> "Barrels";
            case "hopper" -> "Hoppers";
            case "furnace" -> "Furnaces";
            case "dispenser", "dropper" -> "Dispensers";
            case "spawner", "trial_spawner" -> "Spawners";
            case "enchanting_table" -> "Enchanting tables";
            case "brewing_stand" -> "Brewing stands";
            case "ancient_debris" -> "Ancient debris";
            case "nether_portal" -> "Portals";
            case "crafting_table" -> "Crafting tables";
            case "beacon" -> "Beacons";
            case "obsidian" -> "Obsidian";
            case "diamond", "gold", "redstone", "iron", "copper", "coal", "emerald", "lapis" -> Character.toUpperCase(id.charAt(0)) + id.substring(1);
            default -> "Other entities";
        };
    }

    public void onInitializeClient() {
        JsonObject saved = new JsonObject();
        try {
            if (Files.exists(this.file, new LinkOption[0])) {
                saved = JsonParser.parseString((String)Files.readString(this.file)).getAsJsonObject();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        for (Lens l : this.lenses) {
            SoberClient.MODULES.add(l);
            if (saved.has(l.name)) {
                try {
                    JsonObject v2 = saved.getAsJsonObject(l.name);
                    for (Setting<?> s : l.getSettings()) {
                        if (!v2.has(s.name)) continue;
                        s.load(v2.get(s.name));
                    }
                    l.setEnabledSilently(v2.get("enabled").getAsBoolean());
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            l.refresh();
            for (Setting<?> s : l.getSettings()) {
                s.onChanged(v -> {
                    l.refresh();
                    this.scan = 0;
                    this.save();
                });
            }
        }
        kit = this;
        ClientTickEvents.END_CLIENT_TICK.register(mc -> this.step());
        WorldRenderEvents.END_MAIN.register(ctx -> this.render(ctx.worldState().field_63082.field_63078));
    }

    void save() {
        JsonObject root = new JsonObject();
        for (Lens l : this.lenses) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", Boolean.valueOf(l.isActive()));
            for (Setting<?> s : l.getSettings()) {
                if (s == this.activity.mark || s == this.activity.clear) continue;
                o.add(s.name, s.save());
            }
            root.add(l.name, (JsonElement)o);
        }
        try {
            Files.writeString(this.file, (CharSequence)root.toString(), new OpenOption[0]);
        }
        catch (Exception e) {
            System.err.println(e);
        }
    }

    void reset() {
        this.marks.clear();
        this.plants.clear();
    }

    static void say(String text) {
        FieldKit.game().field_1724.method_7353((class_2561)class_2561.method_43470((String)text), false);
    }

    static boolean near(class_2338 pos, int range) {
        return FieldKit.game().field_1724.method_24515().method_10262((class_2382)pos) <= (double)(range * range);
    }

    static void put(Lens l, class_2338 p, String type) {
        if (type != null && FieldKit.near(p, l.range.get()) && l.boxes.size() < l.limit.get()) {
            l.boxes.put(p.method_10062(), type);
        }
    }

    static int spread(int n) {
        return n % 2 == 0 ? n / 2 : -(n + 1) / 2;
    }

    void step() {
        int bottom;
        class_310 mc = FieldKit.game();
        if (this.world != mc.field_1687) {
            this.world = mc.field_1687;
            this.reset();
            this.previous.clear();
            this.scan = 0;
            for (Lens l : this.lenses) {
                l.boxes.clear();
            }
        }
        if (this.world == null || mc.field_1724 == null) {
            return;
        }
        class_2338 p = mc.field_1724.method_24515();
        long now = System.nanoTime();
        if (this.activity.clear.get().booleanValue()) {
            this.reset();
            this.activity.clear.set(false);
        }
        if (this.activity.mark.get().booleanValue()) {
            this.activity.mark.set(false);
            if (this.activity.isActive()) {
                this.mark(p, "Manual");
            } else {
                FieldKit.say("Enable Activity Inspector first.");
            }
        }
        if (this.activity.isActive()) {
            while (this.marks.size() > (Integer)this.activity.limit.get()) {
                this.marks.remove(this.marks.keySet().iterator().next());
            }
            this.marks.values().removeIf(t -> now - t > (long)this.activity.life.get().intValue() * 1000000000L);
            this.plants.values().removeIf(t -> now - t > (long)this.activity.window.get().intValue() * 1000000000L);
        }
        int radius = 0;
        for (Lens l : this.lenses) {
            if (l == this.activity || !l.isActive()) continue;
            radius = Math.max(radius, l.range.get());
        }
        if (radius == 0) {
            return;
        }
        if (++this.tick % 10 == 1) {
            for (Lens l : this.lenses) {
                if (l == this.activity || !l.isActive()) continue;
                l.boxes.keySet().removeIf(pos -> !FieldKit.near(pos, l.range.get()) || !mc.field_1687.method_22340(pos) || l.match(mc.field_1687.method_8320(pos)) == null);
            }
        }
        int side = (radius + 15) / 16 * 2 + 1;
        int rows = side * side;
        int top = Math.min(mc.field_1687.method_31597(), p.method_10264() + radius >> 4);
        if (top < (bottom = Math.max(mc.field_1687.method_32891(), p.method_10264() - radius >> 4))) {
            return;
        }
        int total = rows * (top - bottom + 1);
        int count = 0;
        for (int j = 0; j < Math.min(total, 48); ++j) {
            class_2826 sec;
            boolean pistons;
            int i = this.scan % total;
            this.scan = (i + 1) % total;
            int x = (p.method_10263() >> 4) + FieldKit.spread(i % side);
            int z = (p.method_10260() >> 4) + FieldKit.spread(i / side % side);
            int sy = bottom + Math.floorMod((p.method_10264() >> 4) - bottom + FieldKit.spread(i / rows), top - bottom + 1);
            class_2818 chunk = mc.field_1687.method_2935().method_2857(x, z, class_2806.field_12803, false);
            if (chunk == null) continue;
            if (i < rows) {
                for (Map.Entry e : chunk.method_12214().entrySet()) {
                    class_2680 state = ((class_2586)e.getValue()).method_11010();
                    if (this.storage.isActive()) {
                        FieldKit.put(this.storage, (class_2338)e.getKey(), this.storage.match(state));
                    }
                    if (!this.debug.isActive()) continue;
                    FieldKit.put(this.debug, (class_2338)e.getKey(), this.debug.match(state));
                }
            }
            boolean ores = this.blocks.isActive() && this.blocks.boxes.size() < (Integer)this.blocks.limit.get();
            boolean bl = pistons = this.storage.isActive() && ((Boolean)((Setting)this.storage.include.get("Pistons")).get() != false || !this.storage.ids.isEmpty()) && this.storage.boxes.size() < (Integer)this.storage.limit.get();
            if (!ores && !pistons || (sec = chunk.method_38259(mc.field_1687.method_31603(sy))).method_38292() || !sec.method_19523(s -> ores && this.blocks.match((class_2680)s) != null || pistons && this.storage.match((class_2680)s) != null)) continue;
            for (int n = 0; n < 4096; ++n) {
                String two;
                int a = n & 0xF;
                int b = n >> 8;
                int c = n >> 4 & 0xF;
                class_2680 state = sec.method_12254(a, b, c);
                if (state.method_26215()) continue;
                String one = ores ? this.blocks.match(state) : null;
                String string = two = pistons ? this.storage.match(state) : null;
                if (one == null && two == null) continue;
                class_2338 pos2 = new class_2338(x * 16 + a, sy * 16 + b, z * 16 + c);
                FieldKit.put(this.blocks, pos2, one);
                FieldKit.put(this.storage, pos2, two);
            }
            if (++count == 2) break;
        }
    }

    void mark(class_2338 p, String reason) {
        class_2338 key = new class_2338(p.method_10263() & 0xFFFFFFF0, 0, p.method_10260() & 0xFFFFFFF0);
        if (this.marks.put(key, System.nanoTime()) == null && this.activity.alerts.get().booleanValue()) {
            FieldKit.say("Activity Inspector / " + reason + " / " + key.method_10263() + ", " + key.method_10260());
        }
        while (this.marks.size() > (Integer)this.activity.limit.get()) {
            this.marks.remove(this.marks.keySet().iterator().next());
        }
    }

    static boolean plant(String id) {
        return id.equals("short_grass") || id.equals("tall_grass");
    }

    public static void change(class_2338 p, class_2680 before, class_2680 after) {
        FieldKit f = kit;
        if (f == null || FieldKit.game().field_1724 == null || before == after || f.world != FieldKit.game().field_1687) {
            return;
        }
        Activity a = f.activity;
        if (!a.isActive()) {
            return;
        }
        class_2338 q = FieldKit.game().field_1724.method_24515();
        if (Math.abs(q.method_10264() - p.method_10264()) > a.vertical.get() || Math.abs(q.method_10263() - p.method_10263()) > (Integer)a.range.get() || Math.abs(q.method_10260() - p.method_10260()) > (Integer)a.range.get()) {
            return;
        }
        String id = class_7923.field_41175.method_10221((Object)after.method_26204()).method_12832();
        if (a.kelp.get().booleanValue() && (id.equals("kelp") || id.equals("kelp_plant"))) {
            f.mark(p, "Kelp");
        }
        if (a.grass.get().booleanValue() && id.equals("grass_block")) {
            f.mark(p, "Grass block");
        }
        if (a.plants.get().booleanValue() && FieldKit.plant(id) && !FieldKit.plant(class_7923.field_41175.method_10221((Object)before.method_26204()).method_12832())) {
            long now = System.nanoTime();
            f.plants.put(p.method_10062(), now);
            while (f.plants.size() > 512) {
                f.plants.remove(f.plants.keySet().iterator().next());
            }
            int count = 0;
            for (Map.Entry<class_2338, Long> e : f.plants.entrySet()) {
                if (now - e.getValue() > (long)a.window.get().intValue() * 1000000000L || !(e.getKey().method_10262((class_2382)p) <= 64.0) || ++count < a.amount.get()) continue;
                f.mark(p, "Grass patch");
                break;
            }
        }
    }

    public static void update(class_2622 packet) {
        long now;
        FieldKit f = kit;
        if (f == null || FieldKit.game().field_1724 == null || FieldKit.game().field_1687 == null) {
            return;
        }
        Debug d = f.debug;
        class_2338 p = packet.method_11293();
        if (!(d.isActive() && d.updates.get().booleanValue() && FieldKit.near(p, (Integer)d.range.get()) && FieldKit.game().field_1687.method_22340(p))) {
            return;
        }
        class_2680 state = FieldKit.game().field_1687.method_8320(p);
        if (d.match(state) == null) {
            return;
        }
        int hash = Objects.hash(packet.method_11291(), packet.method_11290());
        if (d.unique.get().booleanValue() && Objects.equals(f.previous.put(p.method_10062(), hash), hash)) {
            return;
        }
        if (f.previous.size() > 512) {
            f.previous.remove(f.previous.keySet().iterator().next());
        }
        if ((now = System.nanoTime()) - f.lastLog < 300000000L) {
            return;
        }
        f.lastLog = now;
        String text = d.nbt.get() != false ? String.valueOf(packet.method_11290()) : "";
        FieldKit.say("Block update / " + class_7923.field_41175.method_10221((Object)state.method_26204()).method_12832() + " " + p.method_23854() + " " + text.substring(0, Math.min(text.length(), 160)));
    }

    private static class_243 vector(Vector3fc v) {
        return new class_243((double)v.x(), (double)v.y(), (double)v.z());
    }

    void render(class_243 eye) {
        boolean detached;
        class_310 mc = FieldKit.game();
        if (mc.field_1687 == null || this.world != mc.field_1687 || mc.field_1724 == null || mc.field_1690.field_1842) {
            return;
        }
        class_4184 camera = mc.field_1773.method_19418();
        if (eye == null) {
            return;
        }
        forward = FieldKit.vector(camera.method_19335());
        left = FieldKit.vector(camera.method_35689());
        up = FieldKit.vector(camera.method_19336());
        unit = Math.tan(Math.toRadians((double)((Integer)mc.field_1690.method_41808().method_41753()).intValue() * 0.5)) / (double)Math.max(1, mc.method_22683().method_4506());
        float partial = camera.method_55437();
        class_243 playerEye = mc.field_1724.method_5836(partial);
        class_243 origin = playerEye.method_1020(eye);
        boolean bl = detached = camera.method_19333() || origin.method_1027() > 0.09;
        if (!detached) {
            for (Module m : SoberClient.MODULES.all()) {
                if (!m.isActive() || !m.getClass().getSimpleName().equals("Freecam") && !m.getClass().getSimpleName().equals("Freelook")) continue;
                detached = true;
                break;
            }
        }
        origin = detached ? origin.method_1031(0.0, -0.35, 0.0) : forward.method_1021(0.8);
        class_287 buf = null;
        for (Lens l : this.lenses) {
            if (!l.isActive()) continue;
            if (l == this.activity) {
                if (!this.activity.show.get().booleanValue()) continue;
                for (class_2338 p : this.marks.keySet()) {
                    if (Math.abs(mc.field_1724.method_23317() - (double)p.method_10263() - 8.0) > (double)((Integer)this.activity.range.get() + 8) || Math.abs(mc.field_1724.method_23321() - (double)p.method_10260() - 8.0) > (double)((Integer)this.activity.range.get() + 8)) continue;
                    if (buf == null) {
                        buf = Gfx.begin();
                    }
                    FieldKit.box(buf, new class_243((double)p.method_10263() + 0.03, (double)SurfaceMarks.y(this.activity.y.get(), p), (double)p.method_10260() + 0.03).method_1020(eye), 15.94, this.activity.height.get().intValue(), l, l.color.get(), origin);
                }
                continue;
            }
            for (Map.Entry<class_2338, String> e : l.boxes.entrySet()) {
                if (buf == null) {
                    buf = Gfx.begin();
                }
                Color col = l.individual.get() != false && l.palette.containsKey(e.getValue()) ? l.palette.get(e.getValue()).get() : l.color.get();
                FieldKit.box(buf, class_243.method_24954((class_2382)((class_2382)e.getKey())).method_1020(eye).method_1031(0.015, 0.015, 0.015), 0.97, 0.97, l, col, origin);
            }
        }
        if (buf != null) {
            Gfx.draw(Gfx.BLEND_NO_DEPTH, buf);
        }
    }

    static void box(class_287 b, class_243 a, double w, double h, Lens l, Color c, class_243 origin) {
        boolean inside;
        class_243[] v = new class_243[8];
        for (int i = 0; i < 8; ++i) {
            v[i] = a.method_1031((double)(i & 1) * w, (double)(i >> 1 & 1) * h, (double)(i >> 2) * w);
        }
        int ink = c.scaleAlpha((double)l.outlineAlpha.get().intValue() * 0.01).packed();
        double thick = (double)l.outlineWidth.get().intValue() * 0.1;
        boolean bl = inside = a.field_1352 <= 0.0 && a.field_1352 + w >= 0.0 && a.field_1351 <= 0.0 && a.field_1351 + h >= 0.0 && a.field_1350 <= 0.0 && a.field_1350 + w >= 0.0;
        if (!inside && l.style.get() != Look.Outline && l.fillAlpha.get() > 0) {
            int tint = c.scaleAlpha((double)l.fillAlpha.get().intValue() * (l.style.get() == Look.Solid ? 0.01 : 0.005)).packed();
            for (int i = 0; i < 3; ++i) {
                int x = 1 << i;
                int y = 1 << (i + 1) % 3;
                int z = 1 << (i + 2) % 3;
                for (int k = 0; k <= x; k += x) {
                    FieldKit.quad(b, v[k], v[k | y], v[k | y | z], v[k | z], tint);
                }
            }
        }
        if (thick > 0.0 && l.outlineAlpha.get() > 0) {
            for (int i = 0; i < 8; ++i) {
                for (int j = 1; j <= 4; j *= 2) {
                    if ((i & j) != 0) continue;
                    FieldKit.line(b, v[i], v[i | j], thick, ink);
                }
            }
        }
        if (!inside && l.tracers.get().booleanValue() && l.traceAlpha.get() > 0) {
            FieldKit.line(b, origin, a.method_1031(w / 2.0, h / 2.0, w / 2.0), (double)l.traceWidth.get().intValue() * 0.1, c.scaleAlpha((double)l.traceAlpha.get().intValue() * 0.01).packed());
        }
    }

    static void line(class_287 b, class_243 u, class_243 v, double t, int c) {
        double dy;
        double dx;
        double len;
        double z0 = u.method_1026(forward);
        double z1 = v.method_1026(forward);
        double near = 0.055;
        if (z0 <= 0.055 && z1 <= 0.055) {
            return;
        }
        if (z0 < 0.055) {
            u = u.method_35590(v, (0.055 - z0) / (z1 - z0));
            z0 = 0.055;
        }
        if (z1 < 0.055) {
            v = v.method_35590(u, (0.055 - z1) / (z0 - z1));
            z1 = 0.055;
        }
        if ((len = Math.sqrt((dx = v.method_1026(left) / z1 - u.method_1026(left) / z0) * dx + (dy = v.method_1026(up) / z1 - u.method_1026(up) / z0) * dy)) < 1.0E-7) {
            return;
        }
        double factor = unit * t / len;
        class_243 screen = left.method_1021(-dy * factor).method_1019(up.method_1021(dx * factor));
        class_243 d0 = screen.method_1021(z0);
        class_243 d1 = screen.method_1021(z1);
        FieldKit.quad(b, u.method_1019(d0), v.method_1019(d1), v.method_1020(d1), u.method_1020(d0), c);
    }

    static void quad(class_287 b, class_243 u, class_243 v, class_243 x, class_243 y, int c) {
        FieldKit.vertex(b, u, c);
        FieldKit.vertex(b, v, c);
        FieldKit.vertex(b, x, c);
        FieldKit.vertex(b, y, c);
    }

    static void vertex(class_287 b, class_243 v, int c) {
        b.method_22912((float)v.field_1352, (float)v.field_1351, (float)v.field_1350).method_39415(c);
    }

    static final class Storage
    extends Lens {
        Storage() {
            super("Storage ESP", "Highlight selected containers in loaded chunks.", 16761443);
            this.types(FieldKit.STORAGE, "Furnaces,Dispensers,Spawners,Enchanting tables,Brewing stands,Beacons,Pistons");
        }
    }

    static final class Blocks
    extends Lens {
        Blocks() {
            super("Block ESP", "Select ores, building blocks or custom IDs.", 5627647);
            this.types("Diamond,Ancient debris", "Gold,Emerald,Redstone,Iron,Copper,Coal,Lapis,Obsidian,Portals,Crafting tables,Beds,Pistons,Beacons,Spawners,Chests,Trapped chests,Ender chests,Barrels,Shulkers,Hoppers");
        }
    }

    static final class Debug
    extends Lens {
        Setting<Boolean> nbt;
        Setting<Boolean> unique;
        Setting<Boolean> updates;

        Debug() {
            super("Block Entity Debug", "Highlight loaded block entities and inspect updates locally.", 13802751);
            this.group("Updates");
            this.updates = this.flag("Print updates", false);
            this.nbt = this.flag("Show NBT", false);
            this.unique = this.flag("Deduplicate", true);
            this.types("Chests,Trapped chests,Ender chests,Barrels,Shulkers,Hoppers,Furnaces,Dispensers,Spawners,Enchanting tables,Brewing stands,Beacons,Signs,Beds,Other entities", "Pistons");
        }
    }

    static final class Activity
    extends Lens {
        Setting<Boolean> plants;
        Setting<Boolean> grass;
        Setting<Boolean> kelp;
        Setting<Boolean> alerts;
        Setting<Boolean> show;
        Setting<Boolean> mark;
        Setting<Boolean> clear;
        Setting<Integer> amount;
        Setting<Integer> window;
        Setting<Integer> life;
        Setting<Integer> y;
        Setting<Integer> height;
        Setting<Integer> vertical;

        Activity() {
            super("Activity Inspector", "Flag nearby grass and kelp changes. Flagged chunks show as sus chunks on the surface. Signals may be natural.", 16749130);
            this.group("Signals");
            this.plants = this.flag("Grass patches", true);
            this.grass = this.flag("Grass blocks", false);
            this.kelp = this.flag("Kelp changes", true);
            this.amount = this.num("Patch size", 3, 1, 12);
            this.window = this.num("Patch seconds", 5, 1, 30);
            this.vertical = this.num("Vertical range", 64, 8, 384);
            this.group("Sus chunks");
            this.show = this.flag("Show chunks", true);
            this.alerts = this.flag("Chat alerts", false);
            this.life = this.num("Lifetime seconds", 120, 5, 900);
            this.y = this.num("Fallback Y", 60, -64, 319);
            this.height = this.num("Plate height", 1, 1, 384);
            this.mark = this.flag("Mark here", false);
            this.clear = this.flag("Clear marks", false);
        }
    }

    static class Lens
    extends Module {
        final Setting<Integer> range;
        final Setting<Integer> limit;
        final Setting<Boolean> tracers;
        final Setting<Integer> outlineWidth;
        final Setting<Integer> traceWidth;
        final Setting<Integer> outlineAlpha;
        final Setting<Integer> traceAlpha;
        final Setting<Integer> fillAlpha;
        final Setting<Look> style;
        final Setting<Color> color;
        final Map<String, Setting<Boolean>> include = new LinkedHashMap<String, Setting<Boolean>>();
        final Map<String, Setting<Color>> palette = new HashMap<String, Setting<Color>>();
        final Map<class_2338, String> boxes = new LinkedHashMap<class_2338, String>();
        Setting<String> custom;
        final Map<class_2680, String> cache = new IdentityHashMap<class_2680, String>();
        Set<String> ids = Set.of();
        Setting<Boolean> individual;

        Lens(String name, String help, int rgb) {
            super(name, help, Category.BASE_FINDING);
            this.group("Appearance");
            this.color = this.add(new ColorSetting("Color", "Open the color wheel", Color.fromPacked(0xE0000000 | rgb)));
            this.style = this.add(new EnumSetting<Look>("Shape", "Filled glass, outline or solid", Look.Glass));
            this.outlineWidth = this.add(new IntSetting("Outline width", "Tenths of a screen pixel. 10 = 1 pixel", 10, 0, 50));
            this.outlineAlpha = this.add(new IntSetting("Outline opacity", "Edge strength in percent", 64, 0, 100));
            this.fillAlpha = this.add(new IntSetting("Fill opacity", "Solid uses full strength. Glass halves it. Outline has no fill.", name.equals("Activity Inspector") ? 4 : 9, 0, 100));
            this.tracers = this.flag("Tracers", false);
            this.traceWidth = this.add(new IntSetting("Tracer width", "Tenths of a screen pixel. 10 = 1 pixel", 8, 1, 40)).visible(this.tracers::get);
            this.traceAlpha = this.add(new IntSetting("Tracer opacity", "Line strength in percent", 28, 0, 100)).visible(this.tracers::get);
            this.range = this.num("Range", 48, 8, 128);
            this.limit = this.num("Marker limit", 96, 1, 256);
        }

        Setting<Integer> num(String label, int n, int a, int b) {
            return this.add(new IntSetting(label, label, n, a, b));
        }

        Setting<Boolean> flag(String label, boolean on) {
            return this.add(new BoolSetting(label, label, on));
        }

        void types(String defaults, String others) {
            this.group("Show blocks");
            for (String name : (defaults + "," + others).split(",")) {
                Setting<Boolean> toggle = this.flag(name, Arrays.asList(defaults.split(",")).contains(name));
                this.include.put(name, toggle);
            }
            this.custom = this.add(new StringSetting("Other IDs", "Comma separated, e.g. minecraft:beacon,stone", ""));
            this.group("Individual colors");
            Setting<Boolean> per = this.flag("Per type", false);
            for (Map.Entry<String, Setting<Boolean>> e : this.include.entrySet()) {
                this.palette.put(e.getKey(), this.add(new ColorSetting(e.getKey() + " color", "Override color", this.color.get())).visible(() -> (Boolean)per.get() != false && (Boolean)((Setting)e.getValue()).get() != false));
            }
            this.individual = per;
        }

        void refresh() {
            this.boxes.clear();
            this.cache.clear();
            if (this.custom != null) {
                this.ids = new HashSet<String>();
                for (String id : this.custom.get().toLowerCase(Locale.ROOT).split("[, ]+")) {
                    if (id.isBlank()) continue;
                    this.ids.add((String)(id.contains(":") ? id : "minecraft:" + id));
                }
            }
        }

        String match(class_2680 state) {
            if (this.cache.containsKey(state)) {
                return this.cache.get(state);
            }
            String result = this.resolve(state);
            this.cache.put(state, result);
            return result;
        }

        String resolve(class_2680 state) {
            class_2960 id = class_7923.field_41175.method_10221((Object)state.method_26204());
            if (this.ids.contains(id.toString())) {
                return "Other";
            }
            String key = FieldKit.family(id.method_12832());
            Setting<Boolean> s = this.include.get(key);
            return s != null && s.get() != false ? key : null;
        }

        @Override
        public void onEnable() {
            this.refresh();
            if (kit != null) {
                kit.save();
            }
        }

        @Override
        public void onDisable() {
            this.boxes.clear();
            if (kit != null) {
                if (this == FieldKit.kit.activity) {
                    kit.reset();
                }
                kit.save();
            }
        }
    }

    static enum Look {
        Glass,
        Outline,
        Solid;

    }
}

