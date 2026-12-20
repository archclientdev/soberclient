/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.CrispText;
import dev.sober.gui.Icons;
import dev.sober.gui.MenuKit;
import dev.sober.gui.ModuleIcons;
import dev.sober.gui.Smooth;
import dev.sober.module.Module;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.KeySetting;
import dev.sober.setting.Setting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

final class MonoKit {
    static final String BOLD = "inter-bold.ttf";
    static final String REG = "inter-regular.ttf";
    static final int WHITE = -1;
    static final int T1 = -167772161;
    static final int T2 = -1711276033;
    static final int T3 = 0x59FFFFFF;
    static final int HAIR = 0x1AFFFFFF;
    static final int FILL = 0x14FFFFFF;
    static final int FILL_2 = 0x24FFFFFF;
    private static final float CAP = 0.73f;
    private static final Map<class_2960, Boolean> EXISTS = new HashMap<class_2960, Boolean>();

    private MonoKit() {
    }

    static float w(String string, String string2, float f) {
        return CrispText.width(string, string2, f, 0.0f);
    }

    static void top(class_332 class_3322, String string, String string2, float f, float f2, float f3, int n) {
        CrispText.draw(class_3322, string, string2, f, f2 + f3 * 0.73f, f3, 0.0f, n);
    }

    static void mid(class_332 class_3322, String string, String string2, float f, float f2, float f3, int n) {
        MonoKit.top(class_3322, string, string2, f, f2 - f3 * 0.73f / 2.0f, f3, n);
    }

    static void midRight(class_332 class_3322, String string, String string2, float f, float f2, float f3, int n) {
        MonoKit.mid(class_3322, string, string2, f - MonoKit.w(string, string2, f3), f2, f3, n);
    }

    static void midCenter(class_332 class_3322, String string, String string2, float f, float f2, float f3, int n) {
        MonoKit.mid(class_3322, string, string2, f - MonoKit.w(string, string2, f3) / 2.0f, f2, f3, n);
    }

    static String fit(String string, String string2, float f, float f2) {
        if (string == null || f2 <= 4.0f) {
            return "";
        }
        if (MonoKit.w(string, string2, f) <= f2) {
            return string;
        }
        String string3 = string;
        while (string3.length() > 1 && MonoKit.w(string3 + "\u2026", string2, f) > f2) {
            string3 = string3.substring(0, string3.length() - 1);
        }
        return string3.stripTrailing() + "\u2026";
    }

    static void glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        Smooth.shadow(class_3322, n, n2, n3, n4, n5, 20, 8, Integer.MIN_VALUE);
        Smooth.frost(class_3322, n, n2, n3, n4, n5, 1.0f, n6);
        Smooth.rim(class_3322, n, n2, n3, n4, n5, 1.0f);
    }

    static void rect(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n3 > 0 && n4 > 0) {
            Smooth.rect(class_3322, n, n2, n3, n4, n5, n6);
        }
    }

    static void hair(class_332 class_3322, int n, int n2, int n3) {
        class_3322.method_25294(n, n2, n + n3, n2 + 1, 0x1AFFFFFF);
    }

    static void moduleIcon(class_332 class_3322, Module module, int n, int n2, int n3) {
        class_2960 class_29602 = ModuleIcons.of(module);
        if (class_29602 != null) {
            class_3322.method_51448().pushMatrix();
            class_3322.method_51448().translate((float)n, (float)n2);
            class_3322.method_51448().scale((float)n3 / 64.0f, (float)n3 / 64.0f);
            class_3322.method_25293(class_10799.field_56883, class_29602, 0, 0, 0.0f, 0.0f, 64, 64, 64, 64, 64, 64, -1);
            class_3322.method_51448().popMatrix();
        } else {
            MonoKit.rect(class_3322, n, n2, n3, n3, n3 / 4, -14935010);
            Icons.draw(class_3322, MenuKit.icon(module), n + n3 / 5, n2 + n3 / 5, n3 - n3 * 2 / 5, -1);
        }
    }

    static void phosphor(class_332 class_3322, Module module, String string, int n, int n2, int n3, int n4) {
        String string2 = module.name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("textures/modicons2/" + string + "/" + string2 + ".png"));
        class_3322.method_51448().pushMatrix();
        class_3322.method_51448().translate((float)n, (float)n2);
        class_3322.method_51448().scale((float)n3 / 128.0f, (float)n3 / 128.0f);
        class_3322.method_25293(class_10799.field_56883, class_29602, 0, 0, 0.0f, 0.0f, 128, 128, 128, 128, 128, 128, n4);
        class_3322.method_51448().popMatrix();
    }

    static void mcIcon(class_332 class_3322, String string, int n, int n2, int n3) {
        class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("textures/modicons2/mc_color/" + string + ".png"));
        class_3322.method_51448().pushMatrix();
        class_3322.method_51448().translate((float)n, (float)n2);
        class_3322.method_51448().scale((float)n3 / 16.0f, (float)n3 / 16.0f);
        class_3322.method_25293(class_10799.field_56883, class_29602, 0, 0, 0.0f, 0.0f, 16, 16, 16, 16, 16, 16, -1);
        class_3322.method_51448().popMatrix();
    }

    static void iconFile(class_332 class_3322, String string, String string2, int n, int n2, int n3, int n4) {
        class_2960 class_29603 = class_2960.method_60655((String)"sober", (String)("textures/modicons2/" + string + "/" + string2 + ".png"));
        if (!EXISTS.computeIfAbsent(class_29603, class_29602 -> class_310.method_1551().method_1478().method_14486(class_29602).isPresent()).booleanValue()) {
            class_29603 = class_2960.method_60655((String)"sober", (String)("textures/modicons2/" + string + "/block_esp.png"));
        }
        class_3322.method_51448().pushMatrix();
        class_3322.method_51448().translate((float)n, (float)n2);
        class_3322.method_51448().scale((float)n3 / 128.0f, (float)n3 / 128.0f);
        class_3322.method_25293(class_10799.field_56883, class_29603, 0, 0, 0.0f, 0.0f, 128, 128, 128, 128, 128, 128, n4);
        class_3322.method_51448().popMatrix();
    }

    static String slug(Module module) {
        return module.name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    static void glyph(class_332 class_3322, Module module, int n, int n2, int n3, int n4) {
        Icons.draw(class_3322, MenuKit.icon(module), n, n2, n3, n4);
    }

    static void toggle(class_332 class_3322, int n, int n2, boolean bl) {
        int n3 = 22;
        int n4 = 13;
        MonoKit.rect(class_3322, n, n2, n3, n4, n4 / 2, bl ? -218103809 : 0x38FFFFFF);
        int n5 = n4 - 4;
        int n6 = bl ? n + n3 - n5 - 2 : n + 2;
        MonoKit.rect(class_3322, n6, n2 + 2, n5, n5, n5 / 2, bl ? -14935010 : -1);
    }

    static void chevronRight(class_332 class_3322, float f, float f2, int n) {
        Smooth.polyline(class_3322, new float[]{f - 1.5f, f + 1.5f, f - 1.5f}, new float[]{f2 - 3.0f, f2, f2 + 3.0f}, new float[]{1.2f, 1.2f, 1.2f}, new int[]{n, n, n}, 3);
    }

    static void chevronDown(class_332 class_3322, float f, float f2, int n) {
        Smooth.polyline(class_3322, new float[]{f - 3.0f, f, f + 3.0f}, new float[]{f2 - 1.5f, f2 + 1.5f, f2 - 1.5f}, new float[]{1.2f, 1.2f, 1.2f}, new int[]{n, n, n}, 3);
    }

    static void chevronLeft(class_332 class_3322, float f, float f2, int n) {
        Smooth.polyline(class_3322, new float[]{f + 1.5f, f - 1.5f, f + 1.5f}, new float[]{f2 - 3.0f, f2, f2 + 3.0f}, new float[]{1.3f, 1.3f, 1.3f}, new int[]{n, n, n}, 3);
    }

    static int keyCap(class_332 class_3322, String string, int n, int n2, float f) {
        int n3 = Math.max(Math.round(f) + 6, Math.round(MonoKit.w(string, BOLD, f)) + 7);
        int n4 = Math.round(f) + 5;
        MonoKit.rect(class_3322, n, n2 - n4 / 2, n3, n4, 3, 0x26FFFFFF);
        MonoKit.midCenter(class_3322, string, BOLD, (float)n + (float)n3 / 2.0f, n2, f, -1711276033);
        return n3;
    }

    static int setting(class_332 class_3322, Setting<?> setting, int n, int n2, int n3, float f) {
        int n4 = setting instanceof IntSetting ? 24 : 18;
        float f2 = n2 + 9;
        MonoKit.mid(class_3322, MonoKit.fit(setting.name, REG, f, (float)n3 * 0.45f), REG, n, f2, f, -167772161);
        int n5 = n + n3;
        if (setting instanceof BoolSetting) {
            BoolSetting boolSetting = (BoolSetting)setting;
            MonoKit.toggle(class_3322, n5 - 22, Math.round(f2) - 6, (Boolean)boolSetting.get());
        } else if (setting instanceof IntSetting) {
            IntSetting intSetting = (IntSetting)setting;
            MonoKit.midRight(class_3322, intSetting.display(), REG, n5, f2, f, -1711276033);
            float f3 = intSetting.max == intSetting.min ? 0.0f : (float)((Integer)intSetting.get() - intSetting.min) / (float)(intSetting.max - intSetting.min);
            int n6 = n2 + 19;
            MonoKit.rect(class_3322, n, n6, n3, 2, 1, 0x2EFFFFFF);
            MonoKit.rect(class_3322, n, n6, Math.max(2, Math.round((float)n3 * f3)), 2, 1, -419430401);
            int n7 = n + Math.round((float)n3 * f3);
            MonoKit.rect(class_3322, n7 - 4, n6 - 3, 8, 8, 4, -1);
        } else if (setting instanceof EnumSetting) {
            EnumSetting enumSetting = (EnumSetting)setting;
            String string = enumSetting.display();
            int n8 = Math.round(MonoKit.w(string, REG, f)) + 24;
            MonoKit.rect(class_3322, n5 - n8, Math.round(f2) - 7, n8, 14, 7, 0x24FFFFFF);
            MonoKit.mid(class_3322, string, REG, n5 - n8 + 8, f2, f, -167772161);
            MonoKit.chevronDown(class_3322, n5 - 8, f2, -1711276033);
        } else if (setting instanceof ColorSetting) {
            ColorSetting colorSetting = (ColorSetting)setting;
            MonoKit.rect(class_3322, n5 - 12, Math.round(f2) - 6, 12, 12, 6, ((Color)colorSetting.get()).packed() | 0xFF000000);
            Smooth.outline(class_3322, n5 - 12, Math.round(f2) - 6, 12, 12, 6, 0x4DFFFFFF);
        } else if (setting instanceof KeySetting) {
            KeySetting keySetting = (KeySetting)setting;
            String string = keySetting.display();
            MonoKit.keyCap(class_3322, string, n5 - Math.max(Math.round(f) + 6, Math.round(MonoKit.w(string, BOLD, f)) + 7), Math.round(f2), f);
        } else {
            MonoKit.midRight(class_3322, MonoKit.fit(setting.display().isEmpty() ? "\u2014" : setting.display(), REG, f, (float)n3 * 0.45f), REG, n5, f2, f, -1711276033);
        }
        return n4;
    }

    static List<Setting<?>> visible(Module module) {
        ArrayList arrayList = new ArrayList();
        for (Setting<?> setting : module.getSettings()) {
            if (!setting.isVisible()) continue;
            arrayList.add(setting);
        }
        return arrayList;
    }

    static String bind(Module module) {
        return module.getKey() < 0 ? "" : MenuKit.keyName(module.getKey()).toUpperCase(Locale.ROOT);
    }
}

