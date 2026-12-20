/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_10799
 *  net.minecraft.class_156
 *  net.minecraft.class_1799
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_437
 *  org.joml.Matrix3x2fStack
 */
package dev.sober.gui;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.sober.SoberClient;
import dev.sober.gui.Icons;
import dev.sober.gui.LivePalette;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.PanelScreen;
import dev.sober.gui.ScreenStyle;
import dev.sober.gui.Smooth;
import dev.sober.gui.Theme;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.Presets;
import dev.sober.render.Color;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_10789;
import net.minecraft.class_10799;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import org.joml.Matrix3x2fStack;

public final class MenuKit {
    public static final class_2960 BRAND = class_2960.method_60655((String)"sober", (String)"textures/gui/brand.png");
    static final RenderPipeline ICON_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"sober", (String)"icon_sdf")).withVertexShader(class_2960.method_60656((String)"core/position_tex_color")).withFragmentShader(class_2960.method_60655((String)"sober", (String)"icon_sdf")).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withSampler("Sampler0").withBlend(BlendFunction.TRANSLUCENT).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withVertexFormat(class_290.field_1575, VertexFormat.class_5596.field_27382).build();
    static final int DARK = -15069650;
    static final int TEXT = -855051;
    static final int MUTED = -4012338;
    static final int FAINT = -6906969;
    private static final Object[][] THEMES = new Object[][]{{"Mono", new Color(255, 255, 255, 255), new Color(8, 8, 10, 255)}, {"Graphite", new Color(205, 210, 220, 255), new Color(22, 23, 27, 255)}, {"Midnight", new Color(120, 150, 255, 255), new Color(10, 12, 26, 255)}, {"Ice", new Color(150, 215, 255, 255), new Color(9, 14, 20, 255)}, {"Mint", new Color(110, 245, 190, 255), new Color(8, 16, 14, 255)}, {"Gold", new Color(255, 200, 70, 255), new Color(16, 13, 8, 255)}, {"Rose", new Color(255, 130, 160, 255), new Color(18, 10, 14, 255)}, {"Ember", new Color(255, 96, 64, 255), new Color(18, 9, 8, 255)}, {"Lavender", new Color(176, 140, 240, 255)}, {"Blossom", new Color(255, 111, 181, 255)}, {"Amethyst", new Color(167, 121, 255, 255)}, {"Ocean", new Color(79, 163, 255, 255)}, {"Crimson", new Color(232, 58, 74, 255)}, {"Jade", new Color(63, 214, 155, 255)}, {"Sunset", new Color(255, 150, 60, 255)}, {"Rainbow", MenuOptions.AccentMode.Rainbow}, {"Galaxy", MenuOptions.AccentMode.Galaxy}};
    private static final Deque<Module> RECENT = new ArrayDeque<Module>();
    private static final Map<String, Float> WIDTHS = MenuKit.lru(6000);
    private static final Map<String, String> FITS = MenuKit.lru(2000);
    private static final Map<String, List<String>> WRAPS = MenuKit.lru(600);
    private static class_2960 pendingImage;

    private static <V> Map<String, V> lru(final int n) {
        return new LinkedHashMap<String, V>(256, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, V> entry) {
                return this.size() > n;
            }
        };
    }

    private MenuKit() {
    }

    static MenuOptions options() {
        return SoberClient.MODULES.get(MenuOptions.class);
    }

    static int accent() {
        return 0xFF000000 | Theme.accent();
    }

    static int alpha(int n, float f) {
        int n2 = Math.round((float)(n >>> 24) * Math.max(0.0f, Math.min(1.0f, f)));
        return n2 << 24 | n & 0xFFFFFF;
    }

    static int withAlpha(int n, int n2) {
        return (Math.max(0, Math.min(255, n2)) & 0xFF) << 24 | n & 0xFFFFFF;
    }

    static int lerp(int n, int n2, float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        int n3 = n >>> 24;
        int n4 = n >> 16 & 0xFF;
        int n5 = n >> 8 & 0xFF;
        int n6 = n & 0xFF;
        int n7 = n2 >>> 24;
        int n8 = n2 >> 16 & 0xFF;
        int n9 = n2 >> 8 & 0xFF;
        int n10 = n2 & 0xFF;
        return Math.round((float)n3 + (float)(n7 - n3) * f) << 24 | Math.round((float)n4 + (float)(n8 - n4) * f) << 16 | Math.round((float)n5 + (float)(n9 - n5) * f) << 8 | Math.round((float)n6 + (float)(n10 - n6) * f);
    }

    static float quint(float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        float f2 = 1.0f - f;
        return 1.0f - f2 * f2 * f2 * f2 * f2;
    }

    static float approach(float f, float f2, float f3, float f4) {
        float f5 = f + (f2 - f) * (1.0f - (float)Math.exp(-f4 * f3 * Theme.animationSpeed()));
        return Math.abs(f5 - f2) < 0.002f ? f2 : f5;
    }

    static void text(class_332 class_3322, String string, float f, float f2, float f3, int n, boolean bl) {
        ScreenStyle.crisp(class_3322, string, f, f2, f3, n, bl);
    }

    static float width(String string, float f, boolean bl) {
        if (string != null && !string.isEmpty()) {
            String string2 = Theme.crispFile(bl) + "|" + f + "|" + string;
            Float f2 = WIDTHS.get(string2);
            if (f2 != null) {
                return f2.floatValue();
            }
            float f3 = ScreenStyle.crispWidth(string, f, bl);
            WIDTHS.put(string2, Float.valueOf(f3));
            return f3;
        }
        return 0.0f;
    }

    static void centered(class_332 class_3322, String string, float f, float f2, float f3, int n, boolean bl) {
        MenuKit.text(class_3322, string, f - MenuKit.width(string, f3, bl) / 2.0f, f2, f3, n, bl);
    }

    static String fit(String string, float f, float f2, boolean bl) {
        if (string == null) {
            return "";
        }
        if (f < 8.0f) {
            return "";
        }
        if (MenuKit.width(string, f2, bl) <= f) {
            return string;
        }
        String string2 = Theme.crispFile(bl) + "|" + f2 + "|" + Math.round(f * 2.0f) + "|" + string;
        String string3 = FITS.get(string2);
        if (string3 != null) {
            return string3;
        }
        int n = 0;
        int n2 = string.length();
        while (n < n2) {
            int n3 = (n + n2 + 1) / 2;
            if (MenuKit.width(string.substring(0, n3).trim() + "...", f2, bl) <= f) {
                n = n3;
                continue;
            }
            n2 = n3 - 1;
        }
        String string4 = string.substring(0, n).trim() + "...";
        FITS.put(string2, string4);
        return string4;
    }

    static String tail(String string, float f, float f2, boolean bl) {
        if (MenuKit.width(string, f2, bl) <= f) {
            return string;
        }
        int n = 0;
        int n2 = string.length();
        while (n < n2) {
            int n3 = (n + n2) / 2;
            if (MenuKit.width(string.substring(n3), f2, bl) <= f) {
                n2 = n3;
                continue;
            }
            n = n3 + 1;
        }
        return string.substring(n);
    }

    static List<String> wrap(String string, float f, float f2, boolean bl) {
        if (string != null && !string.isEmpty()) {
            String string2 = Theme.crispFile(bl) + "|" + f2 + "|" + Math.round(f * 2.0f) + "|" + string;
            List<String> list = WRAPS.get(string2);
            if (list != null) {
                return list;
            }
            List<String> list2 = MenuKit.wrapUncached(string, f, f2, bl);
            WRAPS.put(string2, list2);
            return list2;
        }
        return new ArrayList<String>();
    }

    private static List<String> wrapUncached(String string, float f, float f2, boolean bl) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.split(" ")) {
            String string3;
            String string4 = string3 = stringBuilder.isEmpty() ? string2 : String.valueOf(stringBuilder) + " " + string2;
            if (MenuKit.width(string3, f2, bl) > f && !stringBuilder.isEmpty()) {
                arrayList.add(stringBuilder.toString());
                stringBuilder = new StringBuilder(string2);
                continue;
            }
            stringBuilder = new StringBuilder(string3);
        }
        if (!stringBuilder.isEmpty()) {
            arrayList.add(stringBuilder.toString());
        }
        return arrayList;
    }

    static String label(String string) {
        return string.toUpperCase(Locale.ROOT);
    }

    static void panel(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        if (n3 > 0 && n4 > 0 && !(f <= 0.01f)) {
            if (Theme.liquidGlass()) {
                Smooth.frost(class_3322, n, n2, n3, n4, n5, f, -1508567784);
            } else {
                int n6 = Theme.fill(-484893920);
                n6 = MenuKit.withAlpha(n6, Math.round((float)((n6 >>> 24) * MenuKit.options().glassOpacity.get()) / 100.0f));
                Smooth.rect(class_3322, n, n2 + 2, n3, n4 + 2, n5, MenuKit.alpha(0x30000000, f));
                Smooth.rect(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(n6, f));
                Smooth.sheen(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(0x12FFFFFF, f));
                Smooth.outline(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(0x24FFFFFF, f));
            }
        }
    }

    static void shadow(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        ScreenStyle.shadow(class_3322, n, n2, n3, n4, n5, f);
    }

    static void well(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, float f2) {
        Smooth.rect(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(MenuKit.lerp(0x12FFFFFF, 0x20FFFFFF, f), f2));
        Smooth.outline(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(MenuKit.lerp(0x1CFFFFFF, 0x34FFFFFF, f), f2));
    }

    static void toggle(class_332 class_3322, float f, float f2, float f3, float f4, float f5, float f6) {
        int n = Math.round(f);
        int n2 = Math.round(f2);
        int n3 = Math.round(f3);
        int n4 = Math.round(f4);
        int n5 = MenuKit.accent();
        if (f5 > 0.01f) {
            Smooth.glow(class_3322, n + n3 / 2, n2 + n4 / 2, Math.round((float)n3 * 0.75f), MenuKit.alpha(MenuKit.withAlpha(n5, 85), f5 * f6));
        }
        Smooth.rect(class_3322, n, n2, n3, n4, n4 / 2, MenuKit.alpha(MenuKit.lerp(0x3CFFFFFF, n5, f5), f6));
        if (f5 < 0.99f) {
            Smooth.outline(class_3322, n, n2, n3, n4, n4 / 2, MenuKit.alpha(0x22FFFFFF, (1.0f - f5) * f6));
        }
        int n6 = n4 - 4;
        int n7 = Math.round((float)(n + 2) + (float)(n3 - n6 - 4) * f5);
        Smooth.rect(class_3322, n7, n2 + 3, n6, n6, n6 / 2, MenuKit.alpha(0x38000000, f6));
        Smooth.rect(class_3322, n7, n2 + 2, n6, n6, n6 / 2, MenuKit.alpha(-855051, f6));
    }

    static void chip(class_332 class_3322, String string, float f, float f2, float f3, float f4) {
        float f5 = MenuKit.width(string, f3, true) + 10.0f;
        float f6 = 8.4f * f3 + 6.0f;
        Smooth.rect(class_3322, Math.round(f), Math.round(f2), Math.round(f5), Math.round(f6), 4, MenuKit.alpha(1510606354, f4));
        Smooth.outline(class_3322, Math.round(f), Math.round(f2), Math.round(f5), Math.round(f6), 4, MenuKit.alpha(0x30FFFFFF, f4));
        MenuKit.text(class_3322, string, f + 5.0f, f2 + 3.0f, f3, MenuKit.alpha(-420285451, f4), true);
    }

    static float chipWidth(String string, float f) {
        return MenuKit.width(string, f, true) + 10.0f;
    }

    static void hint(class_332 class_3322, float f, float f2, String string, String string2, float f3) {
        MenuKit.chip(class_3322, string, f, f2, 0.62f, f3);
        MenuKit.text(class_3322, string2, f + MenuKit.chipWidth(string, 0.62f) + 4.0f, f2 + 3.0f, 0.66f, MenuKit.alpha(-4012338, f3), false);
    }

    static float hintWidth(String string, String string2) {
        return MenuKit.chipWidth(string, 0.62f) + 4.0f + MenuKit.width(string2, 0.66f, false);
    }

    static void brand(class_332 class_3322, float f, float f2, float f3, float f4) {
        Smooth.glow(class_3322, Math.round(f + f3 / 2.0f), Math.round(f2 + f3 / 2.0f), Math.round(f3 * 0.85f), MenuKit.alpha(777384181, f4));
        Smooth.brandCrisp(class_3322, f, f2, f3, MenuKit.alpha(-1, f4));
    }

    static void tooltip(class_332 class_3322, String string, int n, int n2, int n3, int n4, float f) {
        MenuKit.tooltip(class_3322, string, n, n2, n3, n4, f, false);
    }

    static void tooltip(class_332 class_3322, String string, int n, int n2, int n3, int n4, float f, boolean bl) {
        if (string != null && !string.isEmpty() && !(f <= 0.01f)) {
            List<String> list = MenuKit.wrap(string, 190.0f, 0.72f, false);
            float f2 = 0.0f;
            for (String string2 : list) {
                f2 = Math.max(f2, MenuKit.width(string2, 0.72f, false));
            }
            int n5 = Math.round(f2 + 14.0f);
            int n6 = list.size() * 10 + 9;
            int n7 = Math.max(4, Math.min(n + 12, n3 - n5 - 4));
            int n8 = Math.max(4, Math.min(n2 + 14, n4 - n6 - 4));
            Smooth.rect(class_3322, n7, n8 + 2, n5, n6, 9, MenuKit.alpha(bl ? 0x18000000 : 0x50000000, f));
            Smooth.rect(class_3322, n7, n8, n5, n6, 9, MenuKit.alpha(bl ? -50331649 : -267382766, f));
            Smooth.rim(class_3322, n7, n8, n5, n6, 9, f);
            float f3 = n8 + 5;
            for (String string3 : list) {
                MenuKit.text(class_3322, string3, n7 + 7, f3, 0.72f, MenuKit.alpha(bl ? -14935010 : -1644308, f), false);
                f3 += 10.0f;
            }
        }
    }

    static void background(class_332 class_3322, class_310 class_3102, int n, int n2, float f, boolean bl) {
        MenuOptions menuOptions = MenuKit.options();
        if (bl && menuOptions.blur.get().booleanValue()) {
            class_3322.method_71278();
        }
        boolean bl2 = Theme.liquidGlass();
        int n3 = Math.round((float)(255 * menuOptions.backgroundDim.get()) / 100.0f * f * (bl2 ? 0.45f : 1.0f));
        class_3322.method_25294(0, 0, n, n2, MenuKit.withAlpha(526861, n3));
        if (bl2) {
            float f2 = (float)menuOptions.glassTint.get().intValue() / 100.0f * f;
            class_3322.method_25296(0, 0, n, n2, MenuKit.withAlpha(Theme.glassTint(), Math.round(80.0f * f2)), MenuKit.withAlpha(656912, Math.round(112.0f * f2)));
        }
    }

    static Icons.Icon icon(Category category) {
        return switch (category) {
            default -> Icons.Icon.PERSON;
            case Category.BASE_FINDING -> Icons.Icon.SEARCH;
            case Category.DONUT -> Icons.Icon.DONUT;
            case Category.COMBAT -> Icons.Icon.SWORD;
            case Category.VISUALS -> Icons.Icon.EYE;
            case Category.MOVEMENT -> Icons.Icon.SPEED;
            case Category.CLIENT -> Icons.Icon.GEAR;
            case Category.CONFIG -> Icons.Icon.COLUMNS;
        };
    }

    static Icons.Icon icon(Module module) {
        String string = module.name.toLowerCase(Locale.ROOT);
        if (string.equals("sky")) {
            return Icons.Icon.MOON;
        }
        if (string.contains("glint")) {
            return Icons.Icon.SPARKLE;
        }
        if (string.contains("accessories") || string.contains("crown")) {
            return Icons.Icon.CROWN;
        }
        if (string.contains("crosshair")) {
            return Icons.Icon.CROSSHAIR;
        }
        if (string.contains("freecam")) {
            return Icons.Icon.CAMERA;
        }
        if (string.contains("jump circle")) {
            return Icons.Icon.RINGS;
        }
        if (string.contains("name tag")) {
            return Icons.Icon.TAG;
        }
        if (string.contains("skin")) {
            return Icons.Icon.PERSON;
        }
        if (string.contains("swing")) {
            return Icons.Icon.SWING;
        }
        if (string.contains("weather")) {
            return Icons.Icon.CLOUD;
        }
        if (string.contains("key") || string.contains("typing")) {
            return Icons.Icon.KEY;
        }
        if (string.contains("blur") || string.contains("speed") || string.contains("fly") || string.contains("sprint")) {
            return Icons.Icon.SPEED;
        }
        if (string.contains("look") || string.contains("esp") || string.contains("inspector") || string.contains("hider")) {
            return Icons.Icon.EYE;
        }
        if (string.contains("overlay") || string.contains("model") || string.contains("chunk")) {
            return Icons.Icon.CUBE;
        }
        if (string.contains("tool") || string.contains("mine")) {
            return Icons.Icon.PICKAXE;
        }
        if (string.contains("sell") || string.contains("shop") || string.contains("auction") || string.contains("inventory")) {
            return Icons.Icon.CHEST;
        }
        if (string.contains("beam") || string.contains("live") || string.contains("notifier")) {
            return Icons.Icon.PULSE;
        }
        if (string.contains("hud") || string.contains("menu") || string.contains("spotify") || string.contains("map")) {
            return Icons.Icon.WINDOW;
        }
        if (string.contains("click gui") || string.contains("ribbon")) {
            return Icons.Icon.GRID;
        }
        if (string.contains("config")) {
            return Icons.Icon.COLUMNS;
        }
        if (string.contains("totem") || string.contains("crystal") || string.contains("anchor")) {
            return Icons.Icon.SPARKLE;
        }
        return !string.contains("rtp") && !string.contains("relog") ? MenuKit.icon(module.category) : Icons.Icon.CHEVRONS;
    }

    static void iconBox(class_332 class_3322, Module module, float f, float f2, float f3, float f4, float f5) {
        int n = Math.round(f);
        int n2 = Math.round(f2);
        int n3 = Math.round(f3);
        int n4 = Math.max(3, Math.round(f3 * 0.3f));
        int n5 = MenuKit.accent();
        if (f4 > 0.01f) {
            Smooth.glow(class_3322, n + n3 / 2, n2 + n3 / 2, Math.round(f3 * 0.95f), MenuKit.alpha(MenuKit.withAlpha(n5, 80), f4 * f5));
        }
        Smooth.rect(class_3322, n, n2, n3, n3, n4, MenuKit.alpha(MenuKit.lerp(0x12FFFFFF, MenuKit.withAlpha(n5, 68), f4), f5));
        Smooth.outline(class_3322, n, n2, n3, n3, n4, MenuKit.alpha(MenuKit.lerp(0x22FFFFFF, MenuKit.withAlpha(n5, 144), f4), f5));
        int n6 = Math.round(f3 * 0.52f);
        Icons.draw(class_3322, MenuKit.icon(module), n + (n3 - n6) / 2, n2 + (n3 - n6) / 2, n6, MenuKit.alpha(MenuKit.lerp(-420285451, MenuKit.lerp(n5, -1, 0.55f), f4), f5));
    }

    static void touch(Module module) {
        if (module != null) {
            RECENT.remove(module);
            RECENT.addFirst(module);
            while (RECENT.size() > 4) {
                RECENT.removeLast();
            }
        }
    }

    static List<Module> recent() {
        return new ArrayList<Module>(RECENT);
    }

    static int count(Category category) {
        int n = 0;
        for (Module module : SoberClient.MODULES.all()) {
            if (module.category != category) continue;
            ++n;
        }
        return n;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean opensMenu(Module module) {
        if (module instanceof MenuOptions) return true;
        if (false) return true;
        if (!false) return false;
        return true;
    }

    public static class_437 menu() {
        return new PanelScreen();
    }

    static int presetCount(Module module) {
        if (module instanceof Presets) {
            Presets presets = (Presets)((Object)module);
            return presets.presetCount();
        }
        return module instanceof MenuOptions ? THEMES.length : 0;
    }

    static int themeCount() {
        return THEMES.length;
    }

    static int themeColor(int n) {
        int n2;
        Object object = THEMES[n][1];
        if (object instanceof Color) {
            Color color = (Color)object;
            n2 = color.packed() & 0xFFFFFF;
        } else {
            n2 = -1;
        }
        return n2;
    }

    static String themeName(int n) {
        return (String)THEMES[n][0];
    }

    static String presetName(Module module, int n) {
        String string;
        if (module instanceof Presets) {
            Presets presets = (Presets)((Object)module);
            string = presets.presetName(n);
        } else {
            string = (String)THEMES[n][0];
        }
        return string;
    }

    static boolean presetActive(Module module, int n) {
        boolean bl;
        if (module instanceof Presets) {
            Presets presets = (Presets)((Object)module);
            return presets.presetActive(n);
        }
        MenuOptions menuOptions = MenuKit.options();
        Object object = THEMES[n][1];
        if (object instanceof MenuOptions.AccentMode) {
            MenuOptions.AccentMode accentMode = (MenuOptions.AccentMode)((Object)object);
            bl = menuOptions.accentMode.get() == accentMode;
        } else {
            bl = menuOptions.accentMode.get() == MenuOptions.AccentMode.Static && menuOptions.accent.get().equals(object);
        }
        return bl;
    }

    static String presetDescription(Module module) {
        String string;
        if (module instanceof Presets) {
            Presets presets = (Presets)((Object)module);
            string = presets.presetDescription();
        } else {
            string = "Applies this accent color to the menus and the HUD.";
        }
        return string;
    }

    static class_1799 presetIcon(Module module, int n) {
        class_1799 class_17992;
        pendingImage = null;
        if (module instanceof Presets) {
            Presets presets = (Presets)((Object)module);
            pendingImage = presets.presetImage(n);
            class_17992 = presets.presetIcon(n);
        } else {
            if (module instanceof MenuOptions) {
                pendingImage = class_2960.method_60655((String)"sober", (String)("textures/thumbs/theme_" + ((String)THEMES[n][0]).toLowerCase(Locale.ROOT) + ".png"));
            }
            class_17992 = class_1799.field_8037;
        }
        return class_17992;
    }

    static boolean presetIcons(Module module) {
        Presets presets;
        if (module instanceof MenuOptions) {
            return true;
        }
        return module instanceof Presets && (presets = (Presets)((Object)module)).presetCount() > 1 && (!presets.presetIcon(1).method_7960() || presets.presetImage(1) != null);
    }

    static void presetItem(class_332 class_3322, class_1799 class_17992, float f, float f2, float f3) {
        class_2960 class_29602 = pendingImage;
        pendingImage = null;
        if (class_29602 != null) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate(f - f3 / 2.0f, f2 - f3 / 2.0f);
            matrix3x2fStack.scale(f3 / 64.0f, f3 / 64.0f);
            class_3322.method_25293(class_10799.field_56883, class_29602, 0, 0, 0.0f, 0.0f, 64, 64, 64, 64, 64, 64, -1);
            matrix3x2fStack.popMatrix();
        } else if (!class_17992.method_7960()) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate(f - f3 / 2.0f, f2 - f3 / 2.0f);
            matrix3x2fStack.scale(f3 / 16.0f, f3 / 16.0f);
            class_3322.method_51427(class_17992, 0, 0);
            matrix3x2fStack.popMatrix();
        }
    }

    static void selectPreset(Module module, int n) {
        if (module instanceof Presets) {
            Presets presets = (Presets)((Object)module);
            presets.selectPreset(n);
        } else {
            MenuOptions menuOptions = MenuKit.options();
            Object object = THEMES[n][1];
            if (object instanceof MenuOptions.AccentMode) {
                MenuOptions.AccentMode accentMode = (MenuOptions.AccentMode)((Object)object);
                menuOptions.accentMode.set(accentMode);
            } else {
                menuOptions.accentMode.set(MenuOptions.AccentMode.Static);
                menuOptions.accent.set((Color)object);
                if (THEMES[n].length > 2) {
                    menuOptions.panelColor.set((Color)THEMES[n][2]);
                }
            }
        }
        LivePalette.choose(module, n);
    }

    public static String keyName(int n) {
        return n < 0 ? "None" : class_3675.class_307.field_1668.method_1447(n).method_27445().getString();
    }

    static void openLink(String string) {
        if (string != null && !string.isEmpty()) {
            try {
                class_156.method_668().method_673(URI.create(string));
            }
            catch (RuntimeException runtimeException) {
                SoberClient.LOG.warn("Could not open {}", (Object)string, (Object)runtimeException);
            }
        }
    }
}

