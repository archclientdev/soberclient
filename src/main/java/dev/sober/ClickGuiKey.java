/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.minecraft.class_2960
 *  net.minecraft.class_304
 *  net.minecraft.class_304$class_11900
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_3675$class_307
 */
package dev.sober;

import dev.sober.SoberClient;
import dev.sober.gui.MenuOptions;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;

public final class ClickGuiKey {
    private static class_304 binding;
    private static class_3675.class_306 lastBound;
    private static int lastModuleKey;

    private ClickGuiKey() {
    }

    public static void register() {
        binding = KeyBindingHelper.registerKeyBinding((class_304)new class_304("key.sober.clickgui", class_3675.class_307.field_1668, 344, class_304.class_11900.method_74698((class_2960)class_2960.method_60655((String)"sober", (String)"main"))));
    }

    public static void sync(class_310 class_3102) {
        MenuOptions menuOptions = SoberClient.MODULES.get(MenuOptions.class);
        if (binding != null && menuOptions != null) {
            ClickGuiKey.push(class_3102, menuOptions.getKey());
        }
    }

    public static void tick(class_310 class_3102) {
        while (binding.method_1436()) {
            if (class_3102.field_1755 != null) continue;
            SoberClient.MENU.onEnable();
        }
    }

    private static void push(class_310 class_3102, int n) {
        class_3675.class_306 class_3062 = n < 0 ? class_3675.field_16237 : class_3675.class_307.field_1668.method_1447(n);
        lastModuleKey = n;
        lastBound = class_3062;
        if (!KeyBindingHelper.getBoundKeyOf((class_304)binding).equals((Object)class_3062)) {
            binding.method_1422(class_3062);
            class_304.method_1426();
            if (class_3102.field_1690 != null) {
                class_3102.field_1690.method_1640();
            }
        }
    }
}

