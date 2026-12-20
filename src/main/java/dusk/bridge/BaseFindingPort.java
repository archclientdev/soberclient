/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 */
package dusk.bridge;

import dev.sober.SoberClient;
import dev.sober.gui.ScWidgets;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.LightFinder;
import dev.sober.modules.PlayerESP;
import dev.sober.modules.SpawnerBeam;
import dev.sober.modules.SusChunks;
import dev.sober.modules.sc.NameProtect;
import dev.sober.modules.sc.ScWidget;
import dev.sober.render.Render3D;
import dev.sober.util.LightLeak;
import dusk.bridge.Addons;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;

public final class BaseFindingPort
implements ClientModInitializer {
    static final List<Module> PORTED = new ArrayList<Module>();
    private static Render3D renderer;

    public void onInitializeClient() {
        BaseFindingPort.port(new PlayerESP());
        BaseFindingPort.port(new LightFinder());
        BaseFindingPort.port(new SusChunks());
        BaseFindingPort.port(new SpawnerBeam());
        BaseFindingPort.removeOldHud();
        for (ScWidget scWidget : ScWidgets.create()) {
            Addons.add(scWidget);
        }
        NameProtect nameProtect = new NameProtect();
        Addons.add(nameProtect);
        ScWidgets.remember(nameProtect);
        ScWidgets.load();
        WorldRenderEvents.END_MAIN.register(worldRenderContext -> BaseFindingPort.render());
        ClientChunkEvents.CHUNK_LOAD.register((class_6382, class_28182) -> {
            for (Module module : PORTED) {
                if (!module.isActive()) continue;
                try {
                    module.onChunkLoad(class_28182);
                }
                catch (RuntimeException runtimeException) {
                    BaseFindingPort.report(module, runtimeException);
                }
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((class_6342, class_3102) -> LightLeak.clear());
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)"sober", (String)"ported_sus_chunks"), (class_3322, class_97792) -> {
            try {
                SusChunks.renderHud(class_3322);
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        });
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)"sober", (String)"sc_hud"), (class_3322, class_97792) -> {
            try {
                ScWidgets.render(class_3322);
            }
            catch (RuntimeException runtimeException) {
                System.err.println("[Sober] SC HUD failed: " + String.valueOf(runtimeException));
            }
        });
    }

    private static void removeOldHud() {
        try {
            Field field = ModuleManager.class.getDeclaredField("modules");
            field.setAccessible(true);
            List list = (List)field.get(SoberClient.MODULES);
            list.removeIf(module -> {
                String string = module.getClass().getName();
                if (string.equals("dusk.StreamHud$Player") || string.equals("dusk.StreamHud$Songs")) {
                    try {
                        if (module.isActive()) {
                            module.setEnabled(false);
                        }
                    }
                    catch (RuntimeException runtimeException) {
                        // empty catch block
                    }
                    return true;
                }
                if (!string.startsWith("dusk.cord.ClientWidgets$") || string.equals("dusk.cord.ClientWidgets$Creamy")) {
                    return false;
                }
                try {
                    module.setEnabledSilently(false);
                }
                catch (RuntimeException runtimeException) {
                    // empty catch block
                }
                return true;
            });
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            System.err.println("[Sober] could not remove the old HUD: " + String.valueOf(exception));
        }
        BaseFindingPort.disableOldWidgets();
    }

    private static void disableOldWidgets() {
        try {
            Class<?> clazz = Class.forName("dusk.cord.ClientWidgets");
            Field field = clazz.getDeclaredField("active");
            field.setAccessible(true);
            Object object = field.get(null);
            if (object == null) {
                return;
            }
            for (String string : new String[]{"hud", "fps", "coords", "cps", "keyboard"}) {
                Object object2;
                Field field2 = clazz.getDeclaredField(string);
                field2.setAccessible(true);
                Object object3 = field2.get(object);
                if (object3 instanceof Module) {
                    object2 = (Module)object3;
                    ((Module)object2).setEnabledSilently(false);
                }
                if (!string.equals("hud") || object3 == null) continue;
                object2 = object3.getClass().getDeclaredField("tiles");
                ((Field)object2).setAccessible(true);
                Object object4 = ((Field)object2).get(object3);
                if (!(object4 instanceof Map)) continue;
                Map map = (Map)object4;
                for (Object v : map.values()) {
                    if (!(v instanceof Module)) continue;
                    Module module = (Module)v;
                    module.setEnabledSilently(false);
                }
            }
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            System.err.println("[Sober] could not switch off the old HUD widgets: " + String.valueOf(exception));
        }
    }

    private static void port(Module module) {
        PORTED.add(module);
        Addons.add(module);
    }

    private static void render() {
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1687 == null || class_3102.field_1724 == null) {
            return;
        }
        boolean bl = false;
        for (Module object : PORTED) {
            if (!object.isActive()) continue;
            bl = true;
            break;
        }
        if (!bl) {
            return;
        }
        try {
            if (renderer == null) {
                renderer = new Render3D();
            }
            class_4184 class_41842 = class_3102.field_1773.method_19418();
            renderer.begin(class_41842.method_71156(), class_41842.method_19329(), class_41842.method_19330());
            for (Module module : PORTED) {
                if (!module.isActive()) continue;
                try {
                    module.onRender(renderer);
                }
                catch (RuntimeException runtimeException) {
                    BaseFindingPort.report(module, runtimeException);
                }
            }
            renderer.end();
        }
        catch (RuntimeException runtimeException) {
            System.err.println("[Sober] ported render failed: " + String.valueOf(runtimeException));
        }
    }

    public static void onBlockUpdate(class_2338 class_23382, class_2680 class_26802, class_2680 class_26803) {
        for (Module module : PORTED) {
            if (!module.isActive()) continue;
            try {
                module.onBlockUpdate(class_23382, class_26802, class_26803);
            }
            catch (RuntimeException runtimeException) {
                BaseFindingPort.report(module, runtimeException);
            }
        }
    }

    private static void report(Module module, RuntimeException runtimeException) {
        System.err.println("[Sober] " + module.name + " failed: " + String.valueOf(runtimeException));
    }
}

