/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1268
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1713
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_287
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 *  net.minecraft.class_5321
 *  net.minecraft.class_746
 *  org.joml.Vector3fc
 */
package dusk.cord;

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
import dusk.cord.BlockDodge;
import dusk.cord.BoostPace;
import dusk.cord.FlightPlan;
import dusk.cord.Gfx;
import dusk.cord.Route;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_437;
import net.minecraft.class_490;
import net.minecraft.class_5321;
import net.minecraft.class_746;
import org.joml.Vector3fc;

public final class CordFinder
extends Module
implements ClientModInitializer {
    private final Setting<Integer> interval;
    private final Setting<Integer> slotNumber;
    private final Setting<Boolean> refill;
    private final BoostPace pace = new BoostPace();
    private class_490 refillScreen;
    private int retry;
    private final Setting<String> overworld;
    private final Setting<String> nether;
    private final Setting<String> end;
    private final Setting<Color> color;
    private final Setting<Beam> beam;
    private final Setting<PathStyle> path;
    private Path file;
    private final BlockDodge dodge = new BlockDodge();
    private final Setting<Boolean> steer;
    private final Setting<Boolean> boost;
    private final Setting<Boolean> dodgeEnabled;
    private class_243 target;
    private class_243 previous;
    private class_243 start;
    private class_243 forward;
    private class_243 side;
    private class_243 up;
    private class_1937 world;
    private Object rider;
    private double length;
    private final Route.Checkpoints checkpoints = new Route.Checkpoints();
    private double yawRate;
    private double pitchRate;
    private boolean levelGuide;

    public CordFinder() {
        super("Cord Finder", "Enter X Y Z for each dimension. Blank disables a target.", Category.BASE_FINDING);
        this.group("Destinations (X Y Z)");
        this.overworld = this.destination("Overworld");
        this.nether = this.destination("Nether");
        this.end = this.destination("End");
        this.group("Appearance");
        this.color = this.add(new ColorSetting("Color", "Beam and guide color", new Color(53, 230, 255, 255)));
        this.beam = this.add(new EnumSetting<Beam>("Beam", "Destination marker", Beam.Beacon));
        this.path = this.add(new EnumSetting<PathStyle>("Path", "Direct line through terrain", PathStyle.Arrows));
        this.group("Elytra - hold sneak to pause");
        this.steer = this.add(new BoolSetting("Auto Fly", "Cruise at target Y and climb over water. Enable Block Dodge for terrain.", false));
        this.dodgeEnabled = this.add(new BoolSetting("Block Dodge", "Steer around terrain during Auto Fly. Water checks stay on.", false));
        this.boost = this.add(new BoolSetting("Auto Rockets", "Paced boosts at checkpoints and on slow detours.", false));
        this.interval = this.add(new IntSetting("Boost gap", "Minimum seconds between rockets", 3, 2, 8));
        this.refill = this.add(new BoolSetting("Auto Refill", "Swap inventory rockets into the chosen slot when the hotbar runs out", false));
        this.slotNumber = this.add(new IntSetting("Rocket slot", "Hotbar position, counted from the left", 9, 1, 9));
    }

    private Setting<String> destination(String name) {
        return this.add(new StringSetting(name, "Block coordinates, e.g. -120 64 350. Clear to remove.", ""));
    }

    public void onInitializeClient() {
        SoberClient.MODULES.add(this);
        Path config = FabricLoader.getInstance().getConfigDir().resolve("sober-cord-finder.json");
        if (Files.isRegularFile(config, new LinkOption[0])) {
            try {
                JsonObject data = JsonParser.parseString((String)Files.readString(config)).getAsJsonObject();
                for (Setting<?> setting : this.getSettings()) {
                    if (!data.has(setting.name)) continue;
                    setting.load(data.get(setting.name));
                }
                if (!data.has("Block Dodge") && data.has("blockDodge")) {
                    this.dodgeEnabled.set(data.get("blockDodge").getAsBoolean());
                }
                if (data.has("enabled")) {
                    this.setEnabledSilently(data.get("enabled").getAsBoolean());
                }
            }
            catch (Exception e) {
                System.err.println("Cord Finder load: " + String.valueOf(e));
            }
        }
        this.file = config;
        for (Setting<?> setting : this.getSettings()) {
            setting.onChanged(value -> {
                this.dodge.reset();
                this.save();
            });
        }
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        WorldRenderEvents.END_MAIN.register(context -> {
            if (this.isActive() && CordFinder.client().field_1687 != null && CordFinder.client().field_1724 != null) {
                this.draw();
            }
        });
    }

    @Override
    public void onEnable() {
        this.save();
    }

    @Override
    public void onDisable() {
        this.resetRoute();
        this.save();
    }

    private void save() {
        if (this.file == null) {
            return;
        }
        try {
            JsonObject data = new JsonObject();
            for (Setting<?> setting : this.getSettings()) {
                data.add(setting.name, setting.save());
            }
            data.addProperty("enabled", Boolean.valueOf(this.isActive()));
            Files.writeString(this.file, (CharSequence)data.toString(), new OpenOption[0]);
        }
        catch (Exception e) {
            System.err.println("Cord Finder save: " + String.valueOf(e));
        }
    }

    private static class_310 client() {
        return class_310.method_1551();
    }

    public static class_243 parse(String text) {
        String[] parts = text.trim().split("(?:\\s*,\\s*|\\s+)");
        if (parts.length != 3) {
            return null;
        }
        try {
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            int z = Integer.parseInt(parts[2]);
            if (Math.abs((long)x) > 30000000L || Math.abs((long)z) > 30000000L || y < -2048 || y > 2047) {
                return null;
            }
            return new class_243((double)x + 0.5, (double)y, (double)z + 0.5);
        }
        catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void resetSteering() {
        this.dodge.reset();
        this.pitchRate = 0.0;
        this.yawRate = 0.0;
    }

    private void resetRoute() {
        this.resetSteering();
        this.pace.cancel();
        this.start = null;
        this.previous = null;
        this.target = null;
        this.world = null;
        this.rider = null;
    }

    private double height() {
        return this.beam.get() == Beam.Post ? 3.0 : 96.0;
    }

    private void anchor(class_243 pos) {
        this.checkpoints.reset();
        this.levelGuide = this.steer.get() != false && CordFinder.client().field_1724.method_6128();
        this.start = this.levelGuide ? new class_243(pos.field_1352, this.target.field_1351, pos.field_1350) : pos;
        class_243 delta = this.target.method_1020(this.start);
        this.length = delta.method_1033();
        this.forward = delta.method_1029();
        this.side = this.forward.method_1036(new class_243(0.0, 1.0, 0.0)).method_1029();
        if (this.side.method_1027() < 0.01) {
            this.side = new class_243(1.0, 0.0, 0.0);
        }
        this.up = this.side.method_1036(this.forward);
    }

    private static int findRocket(class_746 player, int from, int to) {
        for (int i = from; i < to; ++i) {
            if (!player.method_31548().method_5438(i).method_31574(class_1802.field_8639)) continue;
            return i;
        }
        return -1;
    }

    private boolean mayRefill(class_310 game) {
        class_746 p = game.field_1724;
        return p != null && p == this.rider && game.field_1687 == this.world && p.method_5805() && p.method_6128() && !p.method_7325() && !p.method_6115() && !p.method_5715() && !p.method_5799() && game.method_1569() && game.field_1761 != null && this.isActive() && this.boost.get() != false && this.refill.get() != false && p.field_7512 == p.field_7498 && p.field_7498.method_34255().method_7960() && !p.method_6079().method_31574(class_1802.field_8639) && CordFinder.findRocket(p, 0, 9) < 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void refillTick(class_310 game) {
        class_490 screen = this.refillScreen;
        this.refillScreen = null;
        if (game.field_1755 != screen) {
            return;
        }
        try {
            if (!this.mayRefill(game)) {
                return;
            }
            int from = CordFinder.findRocket(game.field_1724, 9, 36);
            if (from >= 0) {
                game.field_1761.method_2906(game.field_1724.field_7498.field_7763, from, this.slotNumber.get() - 1, class_1713.field_7791, (class_1657)game.field_1724);
            }
        }
        finally {
            if (game.field_1755 == screen) {
                screen.method_25419();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void tick(class_310 game) {
        boolean detour;
        class_243 point;
        if (this.refillScreen != null) {
            this.refillTick(game);
            return;
        }
        if (this.retry > 0) {
            --this.retry;
        }
        class_746 player = game.field_1724;
        if (!this.isActive() || player == null || game.field_1687 == null || !player.method_5805() || player.method_7325() || game.field_1755 != null || game.method_1493() || !game.method_1569()) {
            this.resetRoute();
            return;
        }
        class_5321 dim = game.field_1687.method_27983();
        Setting<String> slot = dim.equals(class_1937.field_25179) ? this.overworld : (dim.equals(class_1937.field_25180) ? this.nether : (dim.equals(class_1937.field_25181) ? this.end : null));
        class_243 class_2432 = point = slot == null ? null : CordFinder.parse(slot.get());
        if (point == null) {
            this.resetRoute();
            return;
        }
        class_243 pos = player.method_73189();
        if (this.world != game.field_1687 || this.rider != player || !point.equals((Object)this.target) || this.previous.method_1025(pos) > 4096.0) {
            this.resetRoute();
            this.world = game.field_1687;
            this.rider = player;
            this.target = point;
            this.previous = pos;
            this.anchor(pos);
        }
        class_243 rel = this.previous.method_1020(point);
        class_243 motion = pos.method_1020(this.previous);
        this.previous = pos;
        if (Route.touches(rel.field_1352, rel.field_1351, rel.field_1350, motion.field_1352, motion.field_1351, motion.field_1350, this.height())) {
            this.resetRoute();
            slot.set("");
            game.field_1705.method_1758((class_2561)class_2561.method_43470((String)"Point reached"), false);
            return;
        }
        class_243 offset = pos.method_1020(this.start);
        if (this.levelGuide) {
            offset = new class_243(offset.field_1352, 0.0, offset.field_1350);
        }
        double along = offset.method_1026(this.forward);
        if (this.levelGuide != (this.steer.get() != false && player.method_6128()) || along < -12.0 || along >= this.length || offset.method_1020(this.forward.method_1021(along)).method_1027() > 144.0) {
            this.anchor(pos);
            along = 0.0;
        }
        int every = switch (this.path.get().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> 2;
            case 1, 2 -> 1;
            case 3 -> 0;
        };
        boolean checkpoint = this.checkpoints.cross(along, this.length, every);
        if (!player.method_6128() || player.method_5715() || player.method_5799()) {
            this.resetSteering();
            this.pace.cancel();
            return;
        }
        class_243 delta = point.method_1020(pos);
        class_243 velocity = player.method_18798();
        double horizontal = delta.method_37267();
        boolean climbing = false;
        if (this.steer.get().booleanValue()) {
            double pitch;
            double yaw = horizontal <= 0.1 ? (double)player.method_36454() : Math.toDegrees(Math.atan2(-delta.field_1352, delta.field_1350));
            FlightPlan.Heading heading = new FlightPlan.Heading(yaw, pitch = FlightPlan.cruise(delta.field_1351, velocity.field_1351));
            climbing = this.dodge.waterAhead(game, heading);
            if (climbing) {
                heading = new FlightPlan.Heading(yaw, Math.min(-23.0, pitch));
            }
            if (this.dodgeEnabled.get().booleanValue() || climbing) {
                if ((heading = this.dodge.choose(game, heading, Math.max(12.0, delta.method_1033()))) == null) {
                    this.pitchRate = 0.0;
                    this.yawRate = 0.0;
                    return;
                }
            } else {
                this.dodge.reset();
            }
            this.yawRate = FlightPlan.ease(FlightPlan.wrap(heading.yaw() - (double)player.method_36454()), this.yawRate, 6.0);
            this.pitchRate = FlightPlan.ease(heading.pitch() - (double)player.method_36455(), this.pitchRate, climbing ? 5.0 : 3.0);
            player.method_36456((float)((double)player.method_36454() + this.yawRate));
            player.method_36457((float)((double)player.method_36455() + this.pitchRate));
        } else {
            this.resetSteering();
        }
        if (!this.boost.get().booleanValue() || game.field_1761 == null || player.method_6115()) {
            this.pace.cancel();
            return;
        }
        if (this.retry == 0 && this.mayRefill(game) && CordFinder.findRocket(player, 9, 36) >= 0) {
            this.retry = 40;
            this.refillScreen = new class_490((class_1657)player);
            game.method_1507((class_437)this.refillScreen);
            return;
        }
        long now = System.nanoTime();
        boolean bl = detour = this.dodge.diverting() || climbing;
        if (!this.pace.ready(now, this.interval.get(), checkpoint, detour, velocity.method_1033(), delta.method_1033())) {
            return;
        }
        if (climbing && player.method_36455() > -12.0f) {
            return;
        }
        if (!detour && player.method_5720().method_1026(delta.method_1029()) < 0.85) {
            return;
        }
        if (!this.dodge.clearForBoost(game, detour)) {
            return;
        }
        class_1661 inventory = player.method_31548();
        int old = inventory.method_67532();
        class_1268 hand = class_1268.field_5808;
        if (!player.method_6047().method_31574(class_1802.field_8639)) {
            if (player.method_6079().method_31574(class_1802.field_8639)) {
                hand = class_1268.field_5810;
            } else {
                int rocketIndex;
                if (!this.refill.get().booleanValue()) {
                    return;
                }
                int preferred = this.slotNumber.get() - 1;
                int n = rocketIndex = inventory.method_5438(preferred).method_31574(class_1802.field_8639) ? preferred : CordFinder.findRocket(player, 0, 9);
                if (rocketIndex < 0) {
                    return;
                }
                inventory.method_61496(rocketIndex);
            }
        }
        try {
            if (game.field_1761.method_2919((class_1657)player, hand).method_23665()) {
                this.pace.used(now);
            }
        }
        finally {
            if (inventory.method_67532() != old) {
                inventory.method_61496(old);
            }
        }
    }

    private static int tint(int rgb, double alpha) {
        return rgb | (int)Math.clamp(alpha, 0.0, 255.0) << 24;
    }

    private void draw() {
        if (this.target == null || CordFinder.client().field_1687 != this.world || CordFinder.client().field_1724 != this.rider) {
            return;
        }
        class_4184 cam = CordFinder.client().field_1773.method_19418();
        class_243 camera = cam.method_71156();
        class_243 base = this.target.method_1020(camera);
        int rgb = this.color.get().packed() & 0xFFFFFF;
        int ice = this.color.get().lerp(Color.WHITE, 0.72).packed() & 0xFFFFFF;
        double time = (double)System.nanoTime() * 1.0E-9;
        class_287 b = Gfx.begin();
        double progress = camera.method_1020(this.start).method_1026(this.forward);
        if (this.path.get() != PathStyle.Off) {
            double first;
            for (double d = first = Route.first(progress); d < Math.min(this.length - 3.0, first + 200.0); d += 25.0) {
                double gap = d - progress;
                double fade = Route.fade(gap) * Route.fade((201.0 - gap) * 0.3);
                if (fade <= 0.0) continue;
                class_243 center = this.start.method_1019(this.forward.method_1021(d)).method_1020(camera).method_1031(0.0, this.levelGuide ? 0.0 : 0.8, 0.0);
                if (this.path.get() != PathStyle.Tunnel) {
                    for (int i = 0; i < 2; ++i) {
                        class_243 tip = center.method_1019(this.up.method_1021(0.24 - (double)i * 0.58)).method_1020(this.forward.method_1021((double)i * 0.55));
                        double opacity = fade * (0.85 + 0.15 * Math.sin(time * 3.0 - d * 0.04 - (double)i * 0.6)) * (1.0 - (double)i * 0.45);
                        for (int sign = -1; sign <= 1; sign += 2) {
                            class_243 wing = tip.method_1019(this.side.method_1021(0.94 * (double)sign)).method_1020(this.forward.method_1021(1.1)).method_1020(this.up.method_1021(0.48));
                            this.line(b, wing, tip, 0.23, CordFinder.tint(rgb, 38.0 * opacity));
                            this.line(b, wing, tip, 0.105, CordFinder.tint(rgb, 230.0 * opacity));
                            this.line(b, wing, tip, 0.041, CordFinder.tint(ice, 245.0 * opacity));
                        }
                    }
                }
                if (this.path.get() == PathStyle.Arrows) continue;
                this.ring(b, center, this.side, this.up, 2.4, 0.045, CordFinder.tint(rgb, 155.0 * fade));
            }
        }
        double height = this.height();
        class_243 top = base.method_1031(0.0, height, 0.0);
        double pulse = 0.5 + 0.5 * Math.sin(time * 3.4);
        double scale = Math.clamp(base.method_37267() * 0.002, 1.0, 3.0);
        for (int layer = 6; layer >= 1; --layer) {
            this.line(b, base, top, scale * (0.09 + (double)(layer * layer) * 0.018) * (0.91 + 0.17 * pulse), CordFinder.tint(rgb, 12 + (6 - layer) * 6));
        }
        this.line(b, base, top, scale * 0.107, CordFinder.tint(rgb, 206.0));
        this.line(b, base, top, scale * (0.026 + 0.018 * pulse), CordFinder.tint(ice, 193.0 + 60.0 * pulse));
        class_243 east = new class_243(1.0, 0.0, 0.0);
        class_243 south = new class_243(0.0, 0.0, 1.0);
        this.ring(b, base.method_1031(0.0, 0.05, 0.0), east, south, 1.05, 0.036, CordFinder.tint(rgb, 211.0));
        double wave = time * 0.65 % 1.0;
        this.ring(b, base.method_1031(0.0, 0.06, 0.0), east, south, 1.05 + wave * 1.65, 0.05, CordFinder.tint(rgb, 175.0 * (1.0 - wave)));
        int count = this.beam.get() == Beam.Post ? 1 : 5;
        for (int i = 0; i < count; ++i) {
            double phase = (wave + (double)i) / (double)count;
            double glow = Math.sin(phase * Math.PI);
            class_243 p = base.method_1031(0.0, height * phase, 0.0);
            double extent = height / (double)count * 0.11;
            this.line(b, p.method_1031(0.0, -extent, 0.0), p.method_1031(0.0, extent, 0.0), scale * 0.14, CordFinder.tint(ice, 110.0 * glow));
            float size = (float)(scale * (0.65 + glow * 0.6));
            Vector3fc l = cam.method_35689();
            Vector3fc u = cam.method_19336();
            Gfx.softDisc(b, (float)p.field_1352, (float)p.field_1351, (float)p.field_1350, l.x() * size, l.y() * size, l.z() * size, u.x() * size, u.y() * size, u.z() * size, CordFinder.tint(rgb, glow * (double)this.color.get().a() * 0.68), 20);
        }
        if (this.beam.get() == Beam.Post) {
            this.line(b, top.method_1020(this.side.method_1021(0.65)), top.method_1019(this.side.method_1021(0.65)), 0.09, CordFinder.tint(ice, 244.0));
        } else if (this.beam.get() == Beam.Lightning) {
            for (int arm = 0; arm < 3; ++arm) {
                class_243 last = base;
                for (int i = 1; i <= 20; ++i) {
                    double a = (double)arm * 2.094 + (double)i * 0.35 + time * 0.9;
                    double radius = Math.sin((double)i * Math.PI / 20.0) * (1.3 + 0.54 * Math.sin((double)(i * 73) + time * 8.0));
                    class_243 next = base.method_1031(radius * Math.cos(a), (double)i, radius * Math.sin(a));
                    this.line(b, last, next, 0.08, CordFinder.tint(rgb, 91.0));
                    this.line(b, last, next, 0.022, CordFinder.tint(ice, 209.0));
                    last = next;
                }
            }
        }
        Gfx.draw(Gfx.BLEND_NO_DEPTH, b);
    }

    private void ring(class_287 b, class_243 p, class_243 x, class_243 y, double r, double width, int tint) {
        class_243 prev = p.method_1019(x.method_1021(r));
        for (int i = 1; i <= 32; ++i) {
            double a = (double)i * Math.PI / 16.0;
            class_243 next = p.method_1019(x.method_1021(r * Math.cos(a))).method_1019(y.method_1021(r * Math.sin(a)));
            this.line(b, prev, next, width, tint);
            prev = next;
        }
    }

    private void line(class_287 b, class_243 a, class_243 z, double width, int color) {
        int opacity = (color >>> 24) * this.color.get().a() / 255;
        color = color & 0xFFFFFF | opacity << 24;
        class_243 normal = a.method_1036(z).method_1029();
        if (normal.method_1027() < 0.01) {
            normal = new class_243(1.0, 0.0, 0.0);
        }
        class_243 offset = normal.method_1021(width);
        CordFinder.vertex(b, a.method_1019(offset), color);
        CordFinder.vertex(b, z.method_1019(offset), color);
        CordFinder.vertex(b, z.method_1020(offset), color);
        CordFinder.vertex(b, a.method_1020(offset), color);
    }

    private static void vertex(class_287 b, class_243 v, int color) {
        b.method_22912((float)v.field_1352, (float)v.field_1351, (float)v.field_1350).method_39415(color);
    }

    public static enum Beam {
        Beacon,
        Post,
        Lightning;

    }

    public static enum PathStyle {
        Arrows,
        Tunnel,
        Both,
        Off;

    }
}

