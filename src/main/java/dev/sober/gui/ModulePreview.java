/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.Smooth;
import dev.sober.module.Module;
import dev.sober.module.Presets;
import dusk.Dusk;
import dusk.LiveGlint;
import dusk.Username;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class ModulePreview {
    private static final String[] names = new String[]{"Custom Glint", "Custom Sky", "Custom Totems", "Custom Pearls", "Custom Name Tags", "Custom Skins", "Custom Weapons"};
    private static final Map<String, class_2960> images = new HashMap<String, class_2960>();

    public static float ratio(Module module) {
        return ModulePreview.index(module) == 0 ? 0.31f : 0.34444445f;
    }

    static int index(Module module) {
        if (module != null) {
            for (int i = 0; i < names.length; ++i) {
                if (!names[i].equals(module.name)) continue;
                return i;
            }
        }
        return -1;
    }

    public static boolean supports(Module module) {
        return ModulePreview.index(module) >= 0;
    }

    public static String subtitle(Module module) {
        if (ModulePreview.index(module) == 2) {
            return Username.title(((Presets)((Object)module)).presetName(((Enum)module.getSettings().getFirst().get()).ordinal()), module);
        }
        if (ModulePreview.index(module) == 0 && ((Enum)module.getSettings().getFirst().get()).ordinal() != 2) {
            return Username.title(((Presets)((Object)module)).presetName(Dusk.finish.ordinal()), module);
        }
        return Username.title(ModulePreview.supports(module) ? module.getSettings().getFirst().display() : "", module);
    }

    static String file(Module module) {
        return "v" + ModulePreview.index(module) + "_" + ((Enum)module.getSettings().getFirst().get()).ordinal();
    }

    static void image(class_332 class_3322, String string2, int n, int n2, int n3, int n4, int n5) {
        class_2960 class_29602 = images.computeIfAbsent(string2, string -> class_2960.method_60655((String)"dusk", (String)("textures/preview/" + string + ".png")));
        class_3322.method_25293(class_10799.field_56883, class_29602, n, n2, 0.0f, 0.0f, n3, n4, 1, 1, 1, 1, n5);
    }

    public static void draw(class_332 class_3322, Module module, float f, float f2, float f3, float f4, float f5) {
        if (Username.draw(class_3322, module, f, f2, f3, f4, f5)) {
            return;
        }
        if (!ModulePreview.supports(module) || f3 < 1.0f || f4 < 1.0f) {
            return;
        }
        int n = Math.round(f);
        int n2 = Math.round(f2);
        int n3 = Math.round(f3);
        int n4 = Math.round(f4);
        int n5 = Math.clamp((long)Math.round(f5 * 255.0f), 0, 255) << 24 | 0xFFFFFF;
        if (ModulePreview.index(module) != 0) {
            ModulePreview.image(class_3322, ModulePreview.file(module), n, n2, n3, n4, n5);
            return;
        }
        int n6 = n5 >>> 24;
        Smooth.rect(class_3322, n, n2, n3, n4, Math.max(3, Math.round((float)n4 * 0.09f)), n6 << 24 | 0x100F16);
        int n7 = Math.round((float)n4 * 0.8f);
        int n8 = n + (n3 - n7) / 2;
        int n9 = n2 + (n4 - n7) / 2;
        Smooth.glow(class_3322, n + n3 / 2, n2 + n4 / 2, n4 / 2, n6 / 5 << 24 | 0x9887EE);
        LiveGlint.draw(class_3322, n8, n9, n7);
    }
}

