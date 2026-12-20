/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_1113$class_1114
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_437
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.ModuleMenu;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_437;

public final class UiSounds {
    private static long lastHover;
    private static int burst;
    private static long lastPlayed;

    private UiSounds() {
    }

    private static MenuOptions gui() {
        return SoberClient.MODULES.get(MenuOptions.class);
    }

    public static boolean playedWithin(long l) {
        return System.currentTimeMillis() - lastPlayed < l;
    }

    public static boolean glass() {
        MenuOptions menuOptions = UiSounds.gui();
        return menuOptions != null && menuOptions.soundPack.get() == MenuOptions.SoundPack.Glass;
    }

    public static boolean island(String string) {
        if (!UiSounds.glass()) {
            return false;
        }
        lastPlayed = System.currentTimeMillis();
        UiSounds.silk("glass_" + string, 1.0f, string.equals("notify") ? 0.55f : 0.45f);
        return true;
    }

    private static boolean silk() {
        return UiSounds.gui().soundPack.get() == MenuOptions.SoundPack.Silk;
    }

    private static boolean pulse() {
        return UiSounds.gui().soundPack.get() == MenuOptions.SoundPack.Pulse || UiSounds.glide();
    }

    private static boolean glide() {
        return UiSounds.gui().soundPack.get() == MenuOptions.SoundPack.Glide;
    }

    private static void play(class_3414 class_34142, float f, float f2) {
        class_310 class_3102 = class_310.method_1551();
        float f3 = (float)UiSounds.gui().volume.get().intValue() / 100.0f;
        if (!(f3 <= 0.0f) && class_3102.method_1483() != null) {
            class_3102.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)class_34142, (float)f, (float)(f2 * f3)));
        }
    }

    private static void silk(String string, float f, float f2) {
        class_310 class_3102 = class_310.method_1551();
        float f3 = (float)UiSounds.gui().volume.get().intValue() / 100.0f;
        if (!(f3 <= 0.0f) && class_3102.method_1483() != null) {
            class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("ui." + string));
            class_3102.method_1483().method_4873((class_1113)new class_1109(class_29602, class_3419.field_61058, f2 * f3, f, class_1113.method_43221(), false, 0, class_1113.class_1114.field_5478, 0.0, 0.0, 0.0, true));
        }
    }

    private static float jitter(float f) {
        return 1.0f + (float)(Math.random() * (double)f * 2.0 - (double)f);
    }

    public static void open() {
        if (UiSounds.gui().openSound.get().booleanValue()) {
            if (UiSounds.glass()) {
                UiSounds.silk("glass_open", 1.0f, 0.5f);
            } else if (UiSounds.glide()) {
                UiSounds.silk("glide_open", 1.0f, 0.45f);
            } else if (UiSounds.pulse()) {
                UiSounds.silk("pulse_open", 1.0f, 0.3f);
            } else if (UiSounds.silk()) {
                UiSounds.silk("silk_open", 1.0f, 0.55f);
            } else {
                UiSounds.play(class_3417.field_26980, 1.35f, 0.8f);
            }
        }
    }

    public static void close() {
        if (UiSounds.gui().openSound.get().booleanValue()) {
            if (UiSounds.glass()) {
                UiSounds.silk("glass_close", 1.0f, 0.45f);
            } else if (UiSounds.glide()) {
                UiSounds.silk("glide_close", 1.0f, 0.45f);
            } else if (UiSounds.pulse()) {
                UiSounds.silk("pulse_close", 1.0f, 0.3f);
            } else if (UiSounds.silk()) {
                UiSounds.silk("silk_close", 1.0f, 0.45f);
            } else {
                UiSounds.play(class_3417.field_26980, 0.95f, 0.6f);
            }
        }
    }

    public static void hover() {
        long l = System.currentTimeMillis();
        if (UiSounds.gui().hoverSound.get().booleanValue()) {
            if (l - lastHover > 400L) {
                burst = 0;
            }
            if (l - lastHover >= 90L && burst < 4) {
                lastHover = l;
                ++burst;
                UiSounds.hoverSound();
            } else {
                lastHover = l;
            }
        }
    }

    public static void previewHover() {
        class_437 class_4372 = class_310.method_1551().field_1755;
        if (class_4372 instanceof ModuleMenu) {
            lastHover = System.currentTimeMillis();
            UiSounds.hoverSound();
        }
    }

    private static void hoverSound() {
        float f = (float)(Math.random() * 0.08 - 0.04);
        if (UiSounds.glass()) {
            UiSounds.silk("glass_hover", 1.0f + f * 0.5f, 0.22f);
            return;
        }
        switch (UiSounds.gui().hoverStyle.get()) {
            case Glide: {
                UiSounds.silk("glide_hover", UiSounds.jitter(0.02f), 0.2f);
                break;
            }
            case Silk: {
                UiSounds.silk("silk_hover", UiSounds.jitter(0.03f), 0.35f);
                break;
            }
            case Bubble: {
                UiSounds.play(class_3417.field_54891, 1.45f + f, 0.45f);
                break;
            }
            case Crystal: {
                UiSounds.play(class_3417.field_26982, 1.7f + f, 0.3f);
                break;
            }
            case Wood: {
                UiSounds.play(class_3417.field_40067, 1.75f + f, 0.22f);
                break;
            }
            case Tick: {
                UiSounds.play((class_3414)class_3417.field_15204.comp_349(), 1.8f + f, 0.18f);
                break;
            }
            case Classic: {
                UiSounds.play((class_3414)class_3417.field_15015.comp_349(), 1.9f + f * 1.5f, 0.2f);
            }
        }
    }

    public static void key(float f) {
        if (UiSounds.glass()) {
            UiSounds.silk("glass_type", UiSounds.jitter(0.03f), 0.25f * f + 0.12f);
        } else if (UiSounds.glide()) {
            UiSounds.silk("glide_type", UiSounds.jitter(0.02f), 0.22f * f + 0.1f);
        } else if (!UiSounds.silk() && !UiSounds.pulse()) {
            float f2 = 1.9f + (float)(Math.random() * 0.12 - 0.06);
            UiSounds.play((class_3414)class_3417.field_15015.comp_349(), f2, 0.2f * f);
        } else {
            UiSounds.silk("silk_type", UiSounds.jitter(0.025f), 0.5f * f + 0.15f);
        }
    }

    public static void click() {
        lastPlayed = System.currentTimeMillis();
        if (UiSounds.gui().clickSound.get().booleanValue()) {
            if (UiSounds.glass()) {
                UiSounds.silk("glass_click", UiSounds.jitter(0.015f), 0.42f);
            } else if (UiSounds.glide()) {
                UiSounds.silk("glide_click", 1.0f, 0.4f);
            } else if (UiSounds.pulse()) {
                UiSounds.silk("pulse_swish", 1.0f, 1.0f);
            } else if (UiSounds.silk()) {
                UiSounds.silk("silk_nav", 1.0f, 0.55f);
            } else {
                UiSounds.play((class_3414)class_3417.field_15015.comp_349(), 1.6f, 0.25f);
            }
        }
    }

    public static void select() {
        lastPlayed = System.currentTimeMillis();
        if (UiSounds.gui().clickSound.get().booleanValue()) {
            if (UiSounds.glass()) {
                UiSounds.silk("glass_select", 1.0f, 0.42f);
            } else if (UiSounds.glide()) {
                UiSounds.silk("glide_click", 1.19f, 0.4f);
            } else if (UiSounds.pulse()) {
                UiSounds.silk("pulse_swish", 1.06f, 1.0f);
            } else if (UiSounds.silk()) {
                UiSounds.silk("silk_select", 1.0f, 0.5f);
            } else {
                UiSounds.play((class_3414)class_3417.field_15015.comp_349(), 1.75f, 0.25f);
            }
        }
    }

    public static void keybind(boolean bl) {
        lastPlayed = System.currentTimeMillis();
        if (UiSounds.gui().hoverSound.get().booleanValue()) {
            if (UiSounds.glass()) {
                UiSounds.silk(bl ? "glass_check_on" : "glass_check_off", 1.0f, 0.4f);
            } else if (UiSounds.glide()) {
                UiSounds.silk("glide_click", bl ? 1.12f : 0.94f, 0.35f);
            } else if (UiSounds.pulse()) {
                UiSounds.silk("pulse_swish", bl ? 1.05f : 0.95f, 0.9f);
            } else if (UiSounds.silk()) {
                UiSounds.silk("silk_select", bl ? 1.06f : 0.94f, 0.45f);
            } else {
                UiSounds.play((class_3414)class_3417.field_15015.comp_349(), bl ? 1.9f : 1.75f, 0.2f);
            }
        }
    }

    public static void moduleToggle(boolean bl) {
        lastPlayed = System.currentTimeMillis();
        if (UiSounds.gui().moduleSound.get().booleanValue()) {
            if (UiSounds.glass()) {
                UiSounds.silk(bl ? "glass_check_on" : "glass_check_off", 1.0f, 0.55f);
            } else if (UiSounds.glide()) {
                UiSounds.silk(bl ? "glide_on" : "glide_off", 1.0f, 0.6f);
            } else if (UiSounds.pulse()) {
                UiSounds.silk(bl ? "pulse_on" : "pulse_off", 1.0f, 0.6f);
            } else if (UiSounds.silk()) {
                UiSounds.silk(bl ? "silk_on" : "silk_off", 1.0f, 0.5f);
            } else {
                UiSounds.play((class_3414)class_3417.field_14622.comp_349(), bl ? 1.7f : 1.2f, 0.3f);
            }
        }
    }

    public static void intro() {
        UiSounds.play(class_3417.field_14703, 1.5f, 0.7f);
    }

    public static void reveal() {
        UiSounds.play(class_3417.field_26980, 1.2f, 0.9f);
    }

    public static void toggle(boolean bl) {
        lastPlayed = System.currentTimeMillis();
        if (UiSounds.gui().clickSound.get().booleanValue()) {
            if (UiSounds.glass()) {
                UiSounds.silk(bl ? "glass_check_on" : "glass_check_off", 1.0f, 0.45f);
            } else if (UiSounds.glide()) {
                UiSounds.silk(bl ? "glide_check_on" : "glide_check_off", 1.0f, 0.45f);
            } else if (UiSounds.pulse()) {
                UiSounds.silk("pulse_check", bl ? 1.04f : 0.94f, 0.6f);
            } else if (UiSounds.silk()) {
                UiSounds.silk(bl ? "silk_on" : "silk_off", 1.0f, 0.5f);
            } else {
                UiSounds.play((class_3414)class_3417.field_14622.comp_349(), bl ? 1.7f : 1.2f, 0.3f);
            }
        }
    }
}

