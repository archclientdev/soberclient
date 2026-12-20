/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package dev.sober.gui;

import dev.sober.module.Module;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_2960;
import net.minecraft.class_310;

final class ModuleIcons {
    private static final Map<String, class_2960> CACHE = new HashMap<String, class_2960>();
    private static final class_2960 NONE = class_2960.method_60655((String)"sober", (String)"none");

    private ModuleIcons() {
    }

    static class_2960 of(Module module) {
        class_2960 class_29602 = CACHE.computeIfAbsent(module.name, string -> {
            String string2 = string.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
            class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("textures/modicons/" + string2 + ".png"));
            try {
                return class_310.method_1551().method_1478().method_14486(class_29602).isPresent() ? class_29602 : NONE;
            }
            catch (Exception exception) {
                return NONE;
            }
        });
        return class_29602 == NONE ? null : class_29602;
    }
}

