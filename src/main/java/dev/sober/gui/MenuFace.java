/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.CrispText;
import dev.sober.gui.MenuOptions;
import dev.sober.module.Module;
import java.util.List;
import net.minecraft.class_327;
import net.minecraft.class_332;

public final class MenuFace {
    public static List<?> rows(Module module) {
        return module instanceof MenuOptions ? List.of() : module.getSettings();
    }

    public static boolean binding(Module module) {
        return !(module instanceof MenuOptions) && module.bindable();
    }

    public static String header(Module module) {
        return module instanceof MenuOptions ? "THEMES" : "PRESETS";
    }

    private static float width(String string) {
        return CrispText.width(string, "xuong-regular.ttf", 10.0f, 0.0f);
    }

    public static void skin(class_332 class_3322, String object, int n, int n2, int n3, int n4, boolean bl) {
        if (MenuFace.width((String)object) > (float)n3) {
            while (!((String)object).isEmpty() && MenuFace.width((String)object + "..") > (float)n3) {
                object = ((String)object).substring(0, ((String)object).offsetByCodePoints(((String)object).length(), -1));
            }
            object = (String)object + "..";
        }
        float f = (float)n + (bl ? ((float)n3 - MenuFace.width((String)object)) * 0.5f : 0.0f);
        if (n4 != -15724528) {
            CrispText.draw(class_3322, (String)object, "xuong-regular.ttf", f + 0.55f, (float)n2 + 8.55f, 10.0f, 0.0f, -1728053248);
        }
        CrispText.draw(class_3322, (String)object, "xuong-regular.ttf", f, (float)n2 + 8.0f, 10.0f, 0.0f, n4);
    }

    public static void dropdown(class_332 class_3322, class_327 class_3272, String string, int n, int n2, int n3) {
        MenuFace.centered(class_3322, string, n, n2, n3);
    }

    public static void centered(class_332 class_3322, String string, int n, int n2, int n3) {
        float f = (float)n - MenuFace.width(string) * 0.5f;
        CrispText.draw(class_3322, string, "xuong-regular.ttf", f + 0.55f, (float)n2 + 8.55f, 10.0f, 0.0f, -1728053248);
        CrispText.draw(class_3322, string, "xuong-regular.ttf", f, n2 + 8, 10.0f, 0.0f, n3);
    }
}

