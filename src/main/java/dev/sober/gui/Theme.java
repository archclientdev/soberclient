/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11719
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_342$class_11734
 *  net.minecraft.class_5223
 *  net.minecraft.class_5224
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.Fonts;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.SdfText;
import dev.sober.render.Color;
import java.util.Locale;
import net.minecraft.class_11719;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_342;
import net.minecraft.class_5223;
import net.minecraft.class_5224;

public final class Theme {
    private static final Color[] GALAXY = new Color[]{new Color(120, 60, 255, 255), new Color(60, 140, 255, 255), new Color(220, 80, 220, 255), new Color(90, 40, 200, 255)};
    private static final int DEFAULT_PANEL = 1777187;
    private static final int DEFAULT_OPACITY = 88;
    private static MenuOptions gui;

    private Theme() {
    }

    private static MenuOptions gui() {
        if (gui == null) {
            gui = SoberClient.MODULES.get(MenuOptions.class);
        }
        return gui;
    }

    public static int accent() {
        return Theme.accent(0.0);
    }

    public static int accent(double d) {
        MenuOptions menuOptions = Theme.gui();
        double d2 = (double)menuOptions.accentSpeed.get().intValue() * 0.04;
        return Theme.neon(switch (menuOptions.accentMode.get()) {
            default -> throw new MatchException(null, null);
            case MenuOptions.AccentMode.Static -> 0xFF000000 | menuOptions.accent.get().packed();
            case MenuOptions.AccentMode.Rainbow -> Color.rainbow(d, d2, 0.7f, 1.0f, 255).packed();
            case MenuOptions.AccentMode.Galaxy -> Theme.galaxy((double)System.currentTimeMillis() / 1000.0 * d2 + d).packed();
        });
    }

    public static int neon(int n) {
        float f = (float)(n >> 16 & 0xFF) / 255.0f;
        float f2 = (float)(n >> 8 & 0xFF) / 255.0f;
        float f3 = (float)(n & 0xFF) / 255.0f;
        float f4 = Math.max(f, Math.max(f2, f3));
        float f5 = Math.min(f, Math.min(f2, f3));
        if (!(f4 <= 0.001f) && !(f4 - f5 <= 0.001f)) {
            float f6 = (f4 - f5) / f4;
            if (f6 < 0.12f) {
                return n;
            }
            float f7 = Math.max(f4, 0.97f);
            float f8 = Math.min(f6, Math.max(0.3f, Math.min(0.62f, f6 * 0.62f + 0.08f)));
            int n2 = Math.round(f7 * (1.0f - f8 * (1.0f - (f - f5) / (f4 - f5))) * 255.0f);
            int n3 = Math.round(f7 * (1.0f - f8 * (1.0f - (f2 - f5) / (f4 - f5))) * 255.0f);
            int n4 = Math.round(f7 * (1.0f - f8 * (1.0f - (f3 - f5) / (f4 - f5))) * 255.0f);
            return n & 0xFF000000 | n2 << 16 | n3 << 8 | n4;
        }
        return n;
    }

    public static Color galaxy(double d) {
        double d2 = (d % 1.0 + 1.0) % 1.0 * (double)GALAXY.length;
        int n = (int)Math.floor(d2);
        double d3 = d2 - (double)n;
        d3 = d3 * d3 * (3.0 - 2.0 * d3);
        return GALAXY[n % GALAXY.length].lerp(GALAXY[(n + 1) % GALAXY.length], d3);
    }

    public static int panel() {
        MenuOptions menuOptions = Theme.gui();
        int n = Math.round((float)menuOptions.panelOpacity.get().intValue() / 100.0f * 255.0f);
        return n << 24 | menuOptions.panelColor.get().packed() & 0xFFFFFF;
    }

    public static boolean liquidGlass() {
        MenuOptions menuOptions = Theme.gui();
        return menuOptions != null && menuOptions.format.get() == MenuOptions.Format.LiquidGlass;
    }

    public static boolean shimmer() {
        MenuOptions menuOptions = Theme.gui();
        return menuOptions != null && menuOptions.format.get() == MenuOptions.Format.LiquidGlass && menuOptions.shimmer.get() != false;
    }

    public static int glassTint() {
        MenuOptions menuOptions = Theme.gui();
        float f = menuOptions == null ? 0.0f : (float)menuOptions.glassTint.get().intValue() / 100.0f * 0.6f;
        return Theme.mix(724241, Theme.accent(), f);
    }

    public static int glassRim() {
        MenuOptions menuOptions = Theme.gui();
        float f = menuOptions == null ? 0.0f : Math.min(1.0f, (float)menuOptions.glassTint.get().intValue() / 100.0f + 0.15f) * 0.5f;
        return Theme.mix(0xFFFFFF, Theme.accent(), f);
    }

    private static int mix(int n, int n2, float f) {
        int n3 = Math.round((float)(n >> 16 & 0xFF) + (float)((n2 >> 16 & 0xFF) - (n >> 16 & 0xFF)) * f);
        int n4 = Math.round((float)(n >> 8 & 0xFF) + (float)((n2 >> 8 & 0xFF) - (n >> 8 & 0xFF)) * f);
        int n5 = Math.round((float)(n & 0xFF) + (float)((n2 & 0xFF) - (n & 0xFF)) * f);
        return n3 << 16 | n4 << 8 | n5;
    }

    public static int panelSolid(int n) {
        return (n & 0xFF) << 24 | Theme.gui().panelColor.get().packed() & 0xFFFFFF;
    }

    public static int text() {
        return 0xFF000000 | Theme.gui().textColor.get().packed();
    }

    public static int fill(int n) {
        int n2 = n >>> 24;
        int n3 = Theme.gui().panelOpacity.get();
        int n4 = n3 <= 88 ? Math.round((float)(n2 * n3) / 88.0f) : Math.round((float)n2 + (float)((255 - n2) * (n3 - 88)) / 12.0f);
        return Math.max(0, Math.min(255, n4)) << 24 | Theme.tint(n) & 0xFFFFFF;
    }

    public static int opacity(int n) {
        MenuOptions menuOptions = Theme.gui();
        if (menuOptions == null) {
            return n;
        }
        int n2 = n >>> 24;
        int n3 = menuOptions.panelOpacity.get();
        int n4 = n3 <= 88 ? Math.round((float)(n2 * n3) / 88.0f) : Math.round((float)n2 + (float)((255 - n2) * (n3 - 88)) / 12.0f);
        return Math.max(0, Math.min(255, n4)) << 24 | n & 0xFFFFFF;
    }

    public static int tint(int n) {
        int n2 = Theme.gui().panelColor.get().packed();
        int n3 = Theme.shift(n >> 16, n2 >> 16, 27);
        int n4 = Theme.shift(n >> 8, n2 >> 8, 6942);
        int n5 = Theme.shift(n, n2, 1777187);
        return n & 0xFF000000 | n3 << 16 | n4 << 8 | n5;
    }

    private static int shift(int n, int n2, int n3) {
        return Math.max(0, Math.min(255, (n & 0xFF) + (n2 & 0xFF) - (n3 & 0xFF)));
    }

    public static int textTint(int n) {
        int n2 = Theme.gui().textColor.get().packed();
        int n3 = (n >> 16 & 0xFF) * (n2 >> 16 & 0xFF) / 255;
        int n4 = (n >> 8 & 0xFF) * (n2 >> 8 & 0xFF) / 255;
        int n5 = (n & 0xFF) * (n2 & 0xFF) / 255;
        return n & 0xFF000000 | n3 << 16 | n4 << 8 | n5;
    }

    public static float animationSpeed() {
        return (float)Theme.gui().animationSpeed.get().intValue() / 100.0f;
    }

    private static class_2583 styleFor(Fonts.Family family, Fonts.Weight weight) {
        return switch (family) {
            case Fonts.Family.Minecraft -> {
                if (weight.ordinal() >= Fonts.Weight.Bold.ordinal()) {
                    yield class_2583.field_24360.method_27704((class_11719)Fonts.VANILLA).method_10982(Boolean.valueOf(true));
                }
                yield class_2583.field_24360.method_27704((class_11719)Fonts.VANILLA);
            }
            case Fonts.Family.Unifont -> class_2583.field_24360.method_27704((class_11719)Fonts.UNIFONT);
            default -> class_2583.field_24360.method_27704((class_11719)family.font(weight));
        };
    }

    public static class_2583 style() {
        Theme.gui().font.get();
        return Theme.styleFor(Fonts.Family.Xuong, Theme.gui().fontWeight.get());
    }

    public static class_11719 gameFont(class_11719 class_117192) {
        if (class_117192 != class_11719.field_61972 && !class_11719.field_61972.equals((Object)class_117192)) {
            return class_117192;
        }
        MenuOptions menuOptions = Theme.gui();
        if (menuOptions == null) {
            return class_117192;
        }
        Fonts.Family family = menuOptions.gameFont.get();
        if (family == Fonts.Family.Minecraft) {
            return class_117192;
        }
        return family == Fonts.Family.Unifont ? Fonts.UNIFONT : family.font(menuOptions.gameWeight.get());
    }

    private static Fonts.Family cleanFamily() {
        Fonts.Family family;
        MenuOptions menuOptions = Theme.gui();
        if (menuOptions == null) {
            family = Fonts.Family.Ubuntu;
        } else {
            menuOptions.font.get();
            family = Fonts.Family.Xuong;
        }
        Fonts.Family family2 = family;
        return family2.custom() ? family2 : Fonts.Family.Ubuntu;
    }

    public static class_2583 crispStyle() {
        return class_2583.field_24360.method_27704((class_11719)Theme.cleanFamily().large(Fonts.Weight.Medium));
    }

    public static class_342.class_11734 fieldFormatter() {
        return (string, n) -> class_52242 -> class_5223.method_27479((String)string, (class_2583)Theme.crispStyle(), (class_5224)class_52242);
    }

    public static String crispFile(boolean bl) {
        MenuOptions menuOptions = Theme.gui();
        Fonts.Weight weight = menuOptions == null ? Fonts.Weight.Medium : menuOptions.fontWeight.get();
        return Theme.cleanFamily().file(bl ? weight.heavier() : weight);
    }

    public static float crispScale() {
        return Theme.cleanFamily().scale();
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean menuCrisp() {
        MenuOptions menuOptions = Theme.gui();
        if (menuOptions == null) return false;
        menuOptions.font.get();
        if (!Fonts.Family.Xuong.custom()) return false;
        return true;
    }

    public static class_2561 text(String string) {
        return class_2561.method_43470((String)string).method_10862(Theme.style());
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean smoothFont(String string) {
        MenuOptions menuOptions = Theme.gui();
        if (menuOptions != null) {
            menuOptions.font.get();
            if (Fonts.Family.Xuong != Fonts.Family.Xuong) return false;
        }
        if (!SdfText.supports(string)) return false;
        return true;
    }

    public static class_2561 bold(String string) {
        Theme.gui().font.get();
        Fonts.Family family = Fonts.Family.Xuong;
        return class_2561.method_43470((String)string).method_10862(Theme.styleFor(family, family == Fonts.Family.Minecraft ? Fonts.Weight.Bold : Theme.gui().fontWeight.get().heavier()));
    }

    public static class_2561 large(String string) {
        Theme.gui().font.get();
        Fonts.Family family = Fonts.Family.Xuong;
        return !family.custom() ? Theme.bold(string) : class_2561.method_43470((String)string).method_10862(class_2583.field_24360.method_27704((class_11719)family.large(Theme.gui().fontWeight.get().heavier())));
    }

    public static String label(String string) {
        return Theme.gui().uppercase.get() != false ? string.toUpperCase(Locale.ROOT) : string;
    }
}

