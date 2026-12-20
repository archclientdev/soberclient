/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  net.minecraft.class_490
 *  org.lwjgl.glfw.GLFW
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.sober.combat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sober.combat.Action;
import dev.sober.combat.AimAssistModule;
import dev.sober.combat.AnchorMacroModule;
import dev.sober.combat.AutoCrystalModule;
import dev.sober.combat.AutoDoubleHandModule;
import dev.sober.combat.AutoHitCrystalModule;
import dev.sober.combat.AutoInvTotemModule;
import dev.sober.combat.AutoJumpResetModule;
import dev.sober.combat.AutoTotemModule;
import dev.sober.combat.CrystalOptimizerModule;
import dev.sober.combat.DoubleAnchorModule;
import dev.sober.combat.ElytraSwapModule;
import dev.sober.combat.HitBoxModule;
import dev.sober.combat.HoverTotemModule;
import dev.sober.combat.MaceBomberModule;
import dev.sober.combat.MaceSwapModule;
import dev.sober.combat.NoHitDelayModule;
import dev.sober.combat.ShieldBreakerModule;
import dev.sober.combat.SoberModule;
import dev.sober.combat.SpearSwapModule;
import dev.sober.combat.StaticHitBoxesModule;
import dev.sober.combat.TotemOffhandModule;
import dev.sober.combat.TriggerBotModule;
import dev.sober.setting.Setting;
import dusk.bridge.Addons;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_490;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Combat
implements ClientModInitializer {
    static List<SoberModule> modules = List.of();
    static Path file;
    static boolean dirty;

    public static <T> T find(Class<T> type) {
        for (SoberModule m : modules) {
            if (!type.isInstance(m)) continue;
            return type.cast(m);
        }
        return null;
    }

    public static boolean standing() {
        StaticHitBoxesModule m = Combat.find(StaticHitBoxesModule.class);
        return m != null && m.isActive();
    }

    public static boolean optimize() {
        CrystalOptimizerModule m = Combat.find(CrystalOptimizerModule.class);
        return m != null && m.isActive();
    }

    public static void margin(class_1297 p, CallbackInfoReturnable<Float> ci) {
        HitBoxModule m = Combat.find(HitBoxModule.class);
        if (m != null && m.isActive()) {
            Action e = new Action();
            e.entity = p;
            e.callback = ci;
            m.margin(e);
        }
    }

    static boolean pressed(int key) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1755 != null || key < 0) {
            return false;
        }
        long h = mc.method_22683().method_4490();
        return (key < 8 ? GLFW.glfwGetMouseButton((long)h, (int)key) : GLFW.glfwGetKey((long)h, (int)key)) == 1;
    }

    static boolean world() {
        class_310 mc = class_310.method_1551();
        return mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && !mc.method_1493() && mc.method_1569();
    }

    public static boolean fire(String kind) {
        if (!Combat.world()) {
            return false;
        }
        Action event = new Action();
        for (SoberModule m : modules) {
            if (!m.isActive() || !Combat.allowed(m, kind)) continue;
            switch (kind) {
                case "attack": {
                    m.attack(event);
                    break;
                }
                case "use": {
                    m.use(event);
                    break;
                }
                case "mine": {
                    m.mine(event);
                    break;
                }
                case "pop": {
                    m.pop(event);
                    break;
                }
                case "tick": {
                    m.tick(event);
                    break;
                }
                case "frame": {
                    m.frame(event);
                }
            }
        }
        return event.cancelled;
    }

    static boolean allowed(SoberModule m, String kind) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1755 == null || kind.equals("pop")) {
            return true;
        }
        return mc.field_1755 instanceof class_490 && (m instanceof AutoInvTotemModule || m instanceof HoverTotemModule);
    }

    static void save() {
        JsonObject root = new JsonObject();
        for (SoberModule m : modules) {
            JsonObject obj = new JsonObject();
            for (Setting<?> s : m.getSettings()) {
                obj.add(s.name, s.save());
            }
            root.add(m.name, (JsonElement)obj);
        }
        try {
            Files.writeString(file, (CharSequence)root.toString(), new OpenOption[0]);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        dirty = false;
    }

    public void onInitializeClient() {
        modules = List.of(new AimAssistModule(), new AnchorMacroModule(), new AutoCrystalModule(), new AutoDoubleHandModule(), new AutoHitCrystalModule(), new AutoInvTotemModule(), new AutoJumpResetModule(), new AutoTotemModule(), new CrystalOptimizerModule(), new DoubleAnchorModule(), new ElytraSwapModule(), new HitBoxModule(), new HoverTotemModule(), new MaceBomberModule(), new MaceSwapModule(), new NoHitDelayModule(), new ShieldBreakerModule(), new SpearSwapModule(), new StaticHitBoxesModule(), new TotemOffhandModule(), new TriggerBotModule());
        file = FabricLoader.getInstance().getConfigDir().resolve("sober-combat.json");
        JsonObject root = new JsonObject();
        if (Files.isRegularFile(file, new LinkOption[0])) {
            try {
                root = JsonParser.parseString((String)Files.readString(file)).getAsJsonObject();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        for (SoberModule m : modules) {
            Addons.add(m);
            for (Setting<?> s : m.getSettings()) {
                try {
                    if (root.has(m.name) && root.getAsJsonObject(m.name).has(s.name)) {
                        s.load(root.getAsJsonObject(m.name).get(s.name));
                    }
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                s.onChanged(v -> {
                    dirty = true;
                });
            }
        }
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (dirty) {
                Combat.save();
            }
            Combat.fire("tick");
        });
        HudRenderCallback.EVENT.register((g, t) -> Combat.fire("frame"));
    }
}

