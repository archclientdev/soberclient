/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.minecraft.class_310
 *  org.slf4j.Logger
 */
package dev.sober;

import com.mojang.logging.LogUtils;
import dev.sober.ClickGuiKey;
import dev.sober.Config;
import dev.sober.gui.MenuOptions;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dusk.Cameras;
import dusk.Dusk;
import dusk.PlayerTools;
import dusk.air.WeatherSounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_310;
import org.slf4j.Logger;

public class SoberClient
implements ClientModInitializer {
    public static final Logger LOG = LogUtils.getLogger();
    public static final ModuleManager MODULES = new ModuleManager();
    public static final Config CONFIG = new Config(MODULES);
    public static MenuOptions MENU;

    static boolean migrate() {
        return false;
    }

    public void onInitializeClient() {
        Module.bindClient();
        MENU = new MenuOptions();
        ClickGuiKey.register();
        ClientTickEvents.END_CLIENT_TICK.register(class_3102 -> {
            class_310 class_3103 = class_3102;
            Cameras.tick(class_3103);
            PlayerTools.tick(class_3103);
            ClickGuiKey.tick(class_3103);
            WeatherSounds.tick(class_3102);
        });
        Dusk.register(MODULES);
    }
}

