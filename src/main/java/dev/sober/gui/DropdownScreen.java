/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1041
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_3675
 *  net.minecraft.class_408
 *  net.minecraft.class_437
 *  net.minecraft.class_5348
 *  net.minecraft.class_8685
 *  org.joml.Matrix3x2fStack
 */
package dev.sober.gui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sober.ConfigSlots;
import dev.sober.SoberClient;
import dev.sober.gui.Avatars;
import dev.sober.gui.BlockPickerScreen;
import dev.sober.gui.ColorWheel;
import dev.sober.gui.CrispText;
import dev.sober.gui.ExactImage;
import dev.sober.gui.Icons;
import dev.sober.gui.MenuKit;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.ModuleMenu;
import dev.sober.gui.Notifications;
import dev.sober.gui.ScreenStyle;
import dev.sober.gui.SdfText;
import dev.sober.gui.Smooth;
import dev.sober.gui.Theme;
import dev.sober.gui.TypedText;
import dev.sober.gui.UiSounds;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.Presets;
import dev.sober.module.Status;
import dev.sober.render.Color;
import dev.sober.setting.BlockListSetting;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.ItemSetting;
import dev.sober.setting.KeySetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import dusk.gifts.Custom;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1041;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_408;
import net.minecraft.class_437;
import net.minecraft.class_5348;
import net.minecraft.class_8685;
import org.joml.Matrix3x2fStack;

public final class DropdownScreen
extends class_437
implements ModuleMenu {
    private static final int CANVAS_W = 1386;
    private static final int CANVAS_H = 780;
    private static final int PANEL_W = 166;
    private static final int GAP = 12;
    private static final int HEADER_H = 34;
    private static final int BAR_H = 34;
    private static final int ROW_H = 20;
    private static final int ROW_STEP = 21;
    private static final int PAD = 6;
    private static final int PICKER_H = 150;
    private static final int BAR_W = 436;
    private static final int PILL_H = 22;
    private static final int TOP_SPACE = 76;
    private static final int POPUP_H = 254;
    private static final int GROUP_H = 13;
    private static final int TILE = 24;
    private static final int TILE_GAP = 3;
    private static final int LINK = -2829096;
    private static final ExactImage LOGO = new ExactImage("textures/brand/orbit_glow.png");
    private static final ExactImage WORDMARK = new ExactImage("textures/brand/wordmark.png");
    private static final String[] BOTTOM = new String[]{"CONFIGS", "HUD", "SETTINGS"};
    private static final int PANEL_BASE = -401270497;
    private static final int CARD_BASE = 0xBFFFFFF;
    private static final int CARD_HOVER_BASE = 0x16FFFFFF;
    private static final int SUB_BASE = 0x8FFFFFF;
    private static final int SUB_HOVER_BASE = 0x12FFFFFF;
    private static final int BORDER_BASE = 0x38FFFFFF;
    private static final int TEXT_BASE = -1184016;
    private static final int MUTED_BASE = -6052178;
    private static final int VALUE_BASE = 0x14FFFFFF;
    private static int PANEL = -401270497;
    private static int CARD = 0xBFFFFFF;
    private static int CARD_HOVER = 0x16FFFFFF;
    private static int SUB = 0x8FFFFFF;
    private static int SUB_HOVER = 0x12FFFFFF;
    private static int BORDER = 0x38FFFFFF;
    private static int TEXT = -1184016;
    private static int MUTED = -6052178;
    private static int ACCENT = -2762274;
    private static int VALUE = 0x14FFFFFF;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("soberclient-dropdown.json");
    private static final EnumMap<Category, Panel> PANELS = new EnumMap(Category.class);
    private static final List<Panel> ORDER = new ArrayList<Panel>();
    private static final List<Panel> HOME = new ArrayList<Panel>();
    private static final Set<Module> EXPANDED = new HashSet<Module>();
    private static final Set<ColorSetting> OPEN_COLORS = new HashSet<ColorSetting>();
    private final Map<Object, Float> animations = new HashMap<Object, Float>();
    private final Map<Key, Timed> timed = new HashMap<Key, Timed>();
    private Supplier<class_8685> skin;
    private long frame = System.nanoTime();
    private final Map<Object, Long> pressedAt = new HashMap<Object, Long>();
    private final List<Hit> hits = new ArrayList<Hit>();
    private String search = "";
    private final TypedText searchText = new TypedText();
    private boolean searching;
    private Panel draggingPanel;
    private float grabX;
    private float grabY;
    private double pressX;
    private double pressY;
    private boolean panelMoved;
    private Hit dragging;
    private Setting<?> editing;
    private String editBuffer = "";
    private long invalidUntil;
    private Setting<?> invalidSetting;
    private Module binding;
    private KeySetting keyBinding;
    private long swallowUntil;
    private long lastFrame = System.nanoTime();
    private float delta;
    private float openProgress;
    private final long openedAt = System.nanoTime();
    private float alpha;
    private boolean closing;
    private float renderScale = 1.0f;
    private float scaleShown = -1.0f;
    private Object hoveredKey;
    private long hoverStart;
    private String tooltip;
    private boolean configOpen;
    private float popupOpen;
    private int popupX;
    private int popupY;
    private boolean renaming;
    private String renameBuffer = "";
    private static final int GLASS_VEIL = -2146825716;

    public static void resetLayout() {
        float f = DropdownScreen.layoutLeft(HOME.size());
        for (int i = 0; i < HOME.size(); ++i) {
            Panel panel = HOME.get(i);
            panel.x = f + (float)(i * 178);
            panel.y = 76.0f;
            panel.collapsed = false;
            panel.scrollTarget = 0.0f;
            panel.scroll = 0.0f;
        }
        EXPANDED.clear();
        OPEN_COLORS.clear();
    }

    private static float layoutLeft(int n) {
        return (float)(1386 - n * 178 + 12) / 2.0f;
    }

    private static float layoutWidth(int n) {
        return n * 178 - 12;
    }

    public DropdownScreen() {
        super((class_2561)class_2561.method_43470((String)"SoberClient"));
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25432() {
        SoberClient.CONFIG.save();
        DropdownScreen.save();
    }

    public void method_25419() {
        if (!this.closing) {
            if (this.editing != null) {
                this.commitEdit();
            }
            if (this.renaming) {
                this.commitRename();
            }
            this.binding = null;
            this.closing = true;
            UiSounds.close();
        }
    }

    private static MenuOptions options() {
        return SoberClient.MODULES.get(MenuOptions.class);
    }

    private static Module configs() {
        return SoberClient.MODULES.get(Module.class);
    }

    private static int withAlpha(int n, int n2) {
        return (Math.max(0, Math.min(255, n2)) & 0xFF) << 24 | n & 0xFFFFFF;
    }

    private static int lerp(int n, int n2, float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        int n3 = n >>> 24;
        int n4 = n >> 16 & 0xFF;
        int n5 = n >> 8 & 0xFF;
        int n6 = n & 0xFF;
        int n7 = n2 >>> 24;
        int n8 = n2 >> 16 & 0xFF;
        int n9 = n2 >> 8 & 0xFF;
        int n10 = n2 & 0xFF;
        return (int)((float)n3 + (float)(n7 - n3) * f) << 24 | (int)((float)n4 + (float)(n8 - n4) * f) << 16 | (int)((float)n5 + (float)(n9 - n5) * f) << 8 | (int)((float)n6 + (float)(n10 - n6) * f);
    }

    private int col(int n) {
        return DropdownScreen.withAlpha(n, Math.round((float)(n >>> 24) * this.alpha));
    }

    private static void palette() {
        PANEL = Theme.fill(-401270497);
        CARD = Theme.tint(0xBFFFFFF);
        CARD_HOVER = Theme.tint(0x16FFFFFF);
        SUB = Theme.tint(0x8FFFFFF);
        SUB_HOVER = Theme.tint(0x12FFFFFF);
        BORDER = Theme.tint(0x38FFFFFF);
        TEXT = Theme.textTint(-1184016);
        MUTED = Theme.textTint(Theme.liquidGlass() ? -3749167 : -6052178);
        ACCENT = Theme.accent();
        VALUE = Theme.tint(0x14FFFFFF);
        if (Theme.liquidGlass()) {
            CARD = 0x1CFFFFFF;
            CARD_HOVER = 0x30FFFFFF;
            SUB = 0x12FFFFFF;
            SUB_HOVER = 0x24FFFFFF;
            BORDER = 0x40FFFFFF;
        }
    }

    private int panel(int n) {
        return DropdownScreen.withAlpha(n, Math.round((float)((n >>> 24) * DropdownScreen.options().glassOpacity.get()) / 100.0f));
    }

    private float approach(float f, float f2, float f3) {
        float f4 = f + (f2 - f) * (1.0f - (float)Math.exp(-this.delta * f3 * Theme.animationSpeed()));
        return Math.abs(f4 - f2) < 0.002f ? f2 : f4;
    }

    private static int millis(String string) {
        return switch (string) {
            case "open", "bool", "switch" -> 480;
            case "expand", "picker" -> 620;
            default -> 300;
        };
    }

    private static boolean eased(String string) {
        return switch (string) {
            case "open", "expand", "picker", "match" -> true;
            default -> false;
        };
    }

    private float anim(String string, Object object, boolean bl) {
        Key key = new Key(string, object);
        float f = bl ? 1.0f : 0.0f;
        Timed timed = this.timed.get(key);
        if (timed == null) {
            timed = new Timed(f);
            this.timed.put(key, timed);
        } else if (timed.target != f) {
            timed.from = timed.at(this.frame);
            timed.target = f;
            timed.start = this.frame;
            timed.duration = Math.round((float)((long)DropdownScreen.millis(string) * 1000000L) / Math.max(0.05f, Theme.animationSpeed()));
            timed.eased = DropdownScreen.eased(string);
        }
        return timed.at(this.frame);
    }

    private float value(String string, Object object) {
        Timed timed = this.timed.get(new Key(string, object));
        return timed == null ? 0.0f : timed.at(this.frame);
    }

    private float press(Object object) {
        Long l = this.pressedAt.get(object);
        return l == null ? 0.0f : Math.max(0.0f, 1.0f - (float)(System.nanoTime() - l) / 2.1E8f);
    }

    private float fitScale() {
        return Math.min((float)this.field_22789 / 1386.0f, (float)this.field_22790 / 780.0f);
    }

    private float baseScale() {
        if (this.scaleShown < 0.0f) {
            this.scaleShown = DropdownScreen.options().guiScale.get().intValue();
        }
        return Math.max(0.2f, this.fitScale() * this.scaleShown / 100.0f);
    }

    private boolean previewingScale() {
        return this.dragging != null && this.dragging.target() == DropdownScreen.options().guiScale;
    }

    private void drawScalePreview(class_332 class_3322) {
        float f = this.anim("scalepreview", DropdownScreen.options().guiScale, this.previewingScale());
        if (!(f <= 0.01f)) {
            int n;
            int n2 = DropdownScreen.options().guiScale.get();
            float f2 = Math.max(0.2f, this.fitScale() * (float)n2 / 100.0f);
            float f3 = 1386.0f * f2;
            float f4 = 780.0f * f2;
            float f5 = ((float)this.field_22789 - f3) / 2.0f;
            float f6 = ((float)this.field_22790 - f4) / 2.0f;
            float f7 = this.alpha;
            this.alpha = f7 * f;
            this.rect(class_3322, f5, f6, f3, f4, 8, DropdownScreen.withAlpha(ACCENT, 20));
            int n3 = 7;
            int n4 = 5;
            int n5 = Math.round(f5);
            int n6 = Math.round(f6);
            int n7 = Math.round(f5 + f3);
            int n8 = Math.round(f6 + f4);
            int n9 = this.col(DropdownScreen.withAlpha(ACCENT, 230));
            for (n = n5; n < n7; n += n3 + n4) {
                class_3322.method_25294(n, n6, Math.min(n7, n + n3), n6 + 1, n9);
                class_3322.method_25294(n, n8 - 1, Math.min(n7, n + n3), n8, n9);
            }
            for (n = n6; n < n8; n += n3 + n4) {
                class_3322.method_25294(n5, n, n5 + 1, Math.min(n8, n + n3), n9);
                class_3322.method_25294(n7 - 1, n, n7, Math.min(n8, n + n3), n9);
            }
            double d = this.field_22787.method_22683().method_4495();
            String string = n2 + "%";
            String string2 = Math.round((double)f3 * d) + " \u00d7 " + Math.round((double)f4 * d);
            float f8 = 30.0f;
            float f9 = 9.0f;
            float f10 = CrispText.width(string, DropdownScreen.menuFont(true), DropdownScreen.menuEm(f8), 0.0f);
            float f11 = CrispText.width(string2, DropdownScreen.menuFont(false), DropdownScreen.menuEm(f9), 0.0f);
            float f12 = Math.max(f10, f11) + 36.0f;
            float f13 = 58.0f;
            float f14 = (float)this.field_22789 / 2.0f;
            float f15 = (float)this.field_22790 / 2.0f;
            this.rect(class_3322, f14 - f12 / 2.0f, f15 - f13 / 2.0f, f12, f13, 12, DropdownScreen.withAlpha(1316380, 216));
            CrispText.draw(class_3322, string, DropdownScreen.menuFont(true), f14 - f10 / 2.0f, f15 + 6.0f, DropdownScreen.menuEm(f8), 0.0f, this.col(-1));
            CrispText.draw(class_3322, string2, DropdownScreen.menuFont(false), f14 - f11 / 2.0f, f15 + 20.0f, DropdownScreen.menuEm(f9), 0.0f, this.col(DropdownScreen.withAlpha(0xFFFFFF, 168)));
            CrispText.draw(class_3322, "New size", DropdownScreen.menuFont(false), n5 + 8, n6 + 14, DropdownScreen.menuEm(f9), 0.0f, this.col(DropdownScreen.withAlpha(ACCENT, 240)));
            this.alpha = f7;
        }
    }

    private float viewLeft() {
        return 693.0f - (float)this.field_22789 / (2.0f * this.baseScale());
    }

    private float viewRight() {
        return 693.0f + (float)this.field_22789 / (2.0f * this.baseScale());
    }

    private float viewTop() {
        return 390.0f - (float)this.field_22790 / (2.0f * this.baseScale());
    }

    private float viewBottom() {
        return 390.0f + (float)this.field_22790 / (2.0f * this.baseScale());
    }

    private double uiX(double d) {
        return (d - (double)this.field_22789 / 2.0) / (double)this.renderScale + 693.0;
    }

    private double uiY(double d) {
        return (d - (double)this.field_22790 / 2.0) / (double)this.renderScale + 390.0;
    }

    private void rect(class_332 class_3322, float f, float f2, float f3, float f4, int n, int n2) {
        if (n2 >>> 24 != 0) {
            Smooth.rect(class_3322, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), n, this.col(n2));
        }
    }

    private void glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        if (Theme.liquidGlass()) {
            Smooth.liquid(class_3322, n, n2, n3, n4, n5, this.alpha, true);
            Smooth.rect(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(-2146825716, this.alpha));
        } else {
            Smooth.rect(class_3322, n, n2, n3, n4, n5, this.col(n6));
        }
    }

    private void text(class_332 class_3322, String string, int n, int n2, int n3) {
        if (Theme.menuCrisp()) {
            ScreenStyle.crisp(class_3322, string, n, n2, 1.0f, this.col(n3), false);
        } else if (Theme.smoothFont(string)) {
            SdfText.draw(class_3322, string, n, n2, this.col(n3));
        } else {
            class_3322.method_51439(this.field_22793, Theme.text(string), n, n2, this.col(n3), false);
        }
    }

    private int textWidth(String string) {
        if (Theme.menuCrisp()) {
            return (int)Math.ceil(ScreenStyle.crispWidth(string, 1.0f, false));
        }
        return Theme.smoothFont(string) ? SdfText.width(string) : this.field_22793.method_27525((class_5348)Theme.text(string));
    }

    private String fit(String string, int n) {
        if (n < 12) {
            return "";
        }
        if (this.textWidth(string) <= n) {
            return string;
        }
        while (!string.isEmpty() && this.textWidth(string + "...") > n) {
            string = string.substring(0, string.length() - 1);
        }
        return string + "...";
    }

    private String tail(String string, int n) {
        while (!string.isEmpty() && this.textWidth(string) > n) {
            string = string.substring(1);
        }
        return string;
    }

    private void icon(class_332 class_3322, Category category, int n, int n2, int n3) {
        String string = switch (category) {
            default -> "sparkles";
            case Category.BASE_FINDING -> "boxes";
            case Category.DONUT -> "crown";
            case Category.COMBAT -> "flame";
            case Category.VISUALS -> "sparkles";
            case Category.CLIENT -> "box";
            case Category.CONFIG -> "config";
            case Category.MOVEMENT -> "lock";
        };
        class_3322.method_25293(MenuKit.ICON_PIPELINE, class_2960.method_60655((String)"sober", (String)("textures/gui/" + string + ".png")), n, n2, 0.0f, 0.0f, n3, n3, 128, 128, 128, 128, this.col(-1));
    }

    private void brand(class_332 class_3322, int n, int n2, int n3) {
        Smooth.brand(class_3322, n, n2, n3, this.renderScale, this.col(-1));
    }

    private void hit(Kind kind, float f, float f2, float f3, float f4, Object object, int n) {
        this.hits.add(new Hit(kind, f, f2, f3, f4, object, n));
    }

    private void clippedHit(Kind kind, float f, float f2, float f3, float f4, Object object, int n, float f5, float f6) {
        float f7 = Math.max(f2, f5);
        float f8 = Math.min(f2 + f4, f6);
        if (f8 > f7) {
            this.hits.add(new Hit(kind, f, f7, f3, f8 - f7, object, n));
        }
    }

    private Hit hitAt(double d, double d2) {
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            if (!this.hits.get(i).contains(d, d2)) continue;
            return this.hits.get(i);
        }
        return null;
    }

    private static boolean inside(double d, double d2, float f, float f2, float f3, float f4) {
        return d >= (double)f && d2 >= (double)f2 && d < (double)(f + f3) && d2 < (double)(f2 + f4);
    }

    private float sinceOpen() {
        return (float)(System.nanoTime() - this.openedAt) / 1.0E9f;
    }

    private static float quint(float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        float f2 = 1.0f - f;
        return 1.0f - f2 * f2 * f2 * f2 * f2;
    }

    private void chevron(class_332 class_3322, float f, float f2, float f3, float f4, int n) {
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        matrix3x2fStack.translate(f, f2);
        matrix3x2fStack.rotate(f4);
        Smooth.triangle(class_3322, 0.0f, 0.0f, f3, this.col(n));
        matrix3x2fStack.popMatrix();
    }

    private int pillWidth(String string) {
        return Math.round(CrispText.width(string, DropdownScreen.menuFont(true), DropdownScreen.menuEm(8.0f), 0.5f)) + 40;
    }

    private float topY() {
        return this.viewTop() + 16.0f;
    }

    private float bottomY() {
        return this.viewBottom() - 22.0f - 12.0f;
    }

    private String[] bottomLabels() {
        return new String[]{BOTTOM[0], BOTTOM[1], "LAYOUT", BOTTOM[2]};
    }

    private int bottomWidth() {
        String[] stringArray;
        int n = 0;
        for (String string : stringArray = this.bottomLabels()) {
            n += this.pillWidth(string);
        }
        return n + (stringArray.length - 1) * 6;
    }

    private float barLeft() {
        return DropdownScreen.layoutLeft(PANELS.size());
    }

    private float barWidth() {
        return DropdownScreen.layoutWidth(PANELS.size());
    }

    private boolean inBars(double d, double d2) {
        return DropdownScreen.inside(d, d2, this.barLeft(), this.topY(), this.barWidth(), 34.0f) ? true : DropdownScreen.inside(d, d2, 693.0f - (float)this.bottomWidth() / 2.0f, this.bottomY(), this.bottomWidth(), 22.0f);
    }

    private void spaced(class_332 class_3322, String string, float f, float f2, float f3, int n) {
        CrispText.draw(class_3322, string, DropdownScreen.menuFont(true), f, f2, DropdownScreen.menuEm(f3), 0.5f, this.col(n));
    }

    private static String menuFont(boolean bl) {
        return Theme.crispFile(bl);
    }

    private static float menuEm(float f) {
        return f * Theme.crispScale();
    }

    private void zeroPanel(class_332 class_3322, float f, float f2, float f3, float f4, int n, int n2, int n3) {
        if (Theme.liquidGlass()) {
            Smooth.liquid(class_3322, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), n, this.alpha, true);
            Smooth.rect(class_3322, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), n, MenuKit.alpha(-2146825716, this.alpha));
        } else {
            MenuKit.shadow(class_3322, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), n, this.alpha * 0.85f);
            this.rect(class_3322, f, f2, f3, f4, n, n2);
            Smooth.outline(class_3322, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), n, this.col(n3));
        }
    }

    private static int groupCount(Module module) {
        int n = 0;
        String string = null;
        for (Setting<?> setting : DropdownScreen.visibleSettings(module)) {
            if (setting.getGroup().equals(string)) continue;
            string = setting.getGroup();
            ++n;
        }
        return n;
    }

    private List<Module> all(Category category) {
        ArrayList<Module> arrayList = new ArrayList<Module>();
        for (Module module : SoberClient.MODULES.all()) {
            if (module.category != category) continue;
            arrayList.add(module);
        }
        return arrayList;
    }

    private boolean matches(Module module) {
        return this.search.isEmpty() || module.name.toLowerCase(Locale.ROOT).contains(this.search.toLowerCase(Locale.ROOT));
    }

    private List<Module> modules(Category category) {
        ArrayList<Module> arrayList = new ArrayList<Module>();
        for (Module module : this.all(category)) {
            if (!this.matches(module)) continue;
            arrayList.add(module);
        }
        return arrayList;
    }

    private static List<Setting<?>> visibleSettings(Module module) {
        ArrayList arrayList = new ArrayList();
        for (Setting<?> setting : module.getSettings()) {
            if (!setting.isVisible()) continue;
            arrayList.add(setting);
        }
        return arrayList;
    }

    private float settingHeight(Setting<?> setting) {
        float f;
        if (setting instanceof IntSetting) {
            return 28.0f;
        }
        if (setting instanceof ColorSetting) {
            ColorSetting colorSetting = (ColorSetting)setting;
            f = 20.0f + 150.0f * this.value("picker", colorSetting);
        } else {
            f = 20.0f;
        }
        return f;
    }

    private static int tileColumns() {
        return Math.max(1, 5);
    }

    private static int tileRows(int n) {
        return (n + DropdownScreen.tileColumns() - 1) / DropdownScreen.tileColumns();
    }

    private float settingsHeight(Module module) {
        int n;
        Status status;
        int n2;
        float f = 4.0f;
        if (module instanceof Status && (n2 = (status = (Status)((Object)module)).statusRows().size()) > 0) {
            f += (float)(16 + n2 * 30 + 3);
        }
        if ((n = MenuKit.presetCount(module)) > 0 && MenuKit.presetIcons(module)) {
            f += (float)(15 + DropdownScreen.tileRows(n) * 27 + 3);
        } else if (n > 0) {
            f += (float)(15 + n * 20 + 3);
        }
        for (Setting<?> setting : DropdownScreen.visibleSettings(module)) {
            f += this.settingHeight(setting);
        }
        f += (float)(13 * DropdownScreen.groupCount(module));
        if (module.bindable()) {
            f += 20.0f;
        }
        return f + 2.0f;
    }

    private float moduleHeight(Module module) {
        return 21.0f + (this.settingsHeight(module) + 4.0f) * this.value("expand", module);
    }

    private float rowHeight(Module module) {
        return this.moduleHeight(module) * this.value("match", module);
    }

    private void clampPanel(Panel panel) {
        panel.x = Math.clamp(panel.x, this.viewLeft() + 2.0f, Math.max(this.viewLeft() + 2.0f, this.viewRight() - 166.0f - 2.0f));
        panel.y = Math.clamp(panel.y, this.viewTop() + 76.0f, Math.max(this.viewTop() + 76.0f, this.viewBottom() - 34.0f - 22.0f - 30.0f));
    }

    private void front(Panel panel) {
        ORDER.remove(panel);
        ORDER.add(panel);
    }

    public void method_25420(class_332 class_3322, int n, int n2, float f) {
        if (this.field_22787.field_1687 == null) {
            super.method_25420(class_3322, n, n2, f);
        } else {
            if (DropdownScreen.options().blur.get().booleanValue()) {
                class_3322.method_71278();
            }
            int n3 = Math.round((float)(255 * DropdownScreen.options().backgroundDim.get()) / 100.0f * this.alpha * (Theme.liquidGlass() ? 0.45f : 1.0f));
            class_3322.method_25294(0, 0, this.field_22789, this.field_22790, DropdownScreen.withAlpha(526861, n3));
            if (Theme.liquidGlass()) {
                float f2 = (float)DropdownScreen.options().glassTint.get().intValue() / 100.0f * this.alpha;
                int n4 = Theme.glassTint();
                class_3322.method_25296(0, 0, this.field_22789, this.field_22790, DropdownScreen.withAlpha(n4, Math.round(80.0f * f2)), DropdownScreen.withAlpha(656912, Math.round(112.0f * f2)));
            }
        }
    }

    public void method_25394(class_332 class_3322, int n, int n2, float f) {
        DropdownScreen.palette();
        long l = System.nanoTime();
        this.delta = Math.min(0.06f, (float)(l - this.lastFrame) / 1.0E9f);
        this.lastFrame = l;
        this.frame = l;
        this.openProgress = this.approach(this.openProgress, this.closing ? 0.0f : 1.0f, this.closing ? 11.0f : 6.5f);
        if (this.closing && this.openProgress < 0.025f) {
            this.field_22787.method_1507(null);
        } else {
            float f2;
            this.alpha = 1.0f - (float)Math.pow(1.0f - this.openProgress, 3.0);
            if (this.scaleShown < 0.0f) {
                this.scaleShown = DropdownScreen.options().guiScale.get().intValue();
            }
            if (!this.previewingScale()) {
                this.scaleShown = this.approach(this.scaleShown, DropdownScreen.options().guiScale.get().intValue(), 11.0f);
            }
            this.renderScale = f2 = this.baseScale();
            this.hits.clear();
            this.tooltip = null;
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate((float)this.field_22789 / 2.0f, (float)this.field_22790 / 2.0f);
            matrix3x2fStack.scale(f2, f2);
            matrix3x2fStack.translate(-693.0f, -390.0f);
            int n3 = (int)Math.round(this.uiX(n));
            int n4 = (int)Math.round(this.uiY(n2));
            Panel panel = this.topPanel(n3, n4);
            boolean bl = true;
            for (Panel panel2 : new ArrayList<Panel>(ORDER)) {
                this.clampPanel(panel2);
                if (!bl) {
                    class_3322.method_71048();
                }
                bl = false;
                boolean bl2 = panel2 == panel || this.draggingPanel == panel2;
                float f3 = Math.max(0.0f, Math.min(1.0f, (this.sinceOpen() - (float)panel2.category.ordinal() * 0.075f) / 0.95f));
                float f4 = f3 - 1.0f;
                float f5 = 1.0f + 2.1f * f4 * f4 * f4 + 1.1f * f4 * f4;
                float f6 = DropdownScreen.quint(f3 * 1.5f);
                float f7 = this.alpha;
                this.alpha = f7 * f6;
                matrix3x2fStack.pushMatrix();
                matrix3x2fStack.translate(0.0f, 54.0f * (1.0f - f5));
                this.drawPanel(class_3322, panel2, bl2 ? n3 : Integer.MIN_VALUE, bl2 ? n4 : Integer.MIN_VALUE);
                matrix3x2fStack.popMatrix();
                this.alpha = f7;
            }
            class_3322.method_71048();
            this.drawTopBar(class_3322, n3, n4);
            this.drawBottomBar(class_3322, n3, n4);
            this.drawConfigPopup(class_3322, n3, n4);
            matrix3x2fStack.popMatrix();
            class_3322.method_71048();
            this.drawScalePreview(class_3322);
            class_3322.method_71048();
            Notifications.render(class_3322, true);
            class_3322.method_71048();
            this.drawTooltip(class_3322, n, n2);
        }
        Custom.tab(class_3322, n, n2);
    }

    private Panel topPanel(double d, double d2) {
        if (this.inBars(d, d2)) {
            return null;
        }
        if (this.popupOpen > 0.5f && DropdownScreen.inside(d, d2, this.popupX, this.popupY, 436.0f, 254.0f)) {
            return null;
        }
        for (int i = ORDER.size() - 1; i >= 0; --i) {
            Panel panel = ORDER.get(i);
            if (!DropdownScreen.inside(d, d2, panel.x, panel.y, 166.0f, Math.max(34.0f, panel.height))) continue;
            return panel;
        }
        return null;
    }

    private void drawPanel(class_332 class_3322, Panel panel, int n, int n2) {
        boolean bl;
        float f;
        List<Module> list = this.all(panel.category);
        int n3 = 0;
        for (Module module : list) {
            boolean bl2 = this.matches(module);
            if (bl2) {
                ++n3;
            }
            this.anim("match", module, bl2);
            boolean bl3 = EXPANDED.contains(module);
            this.anim("expand", module, bl3);
            if (!bl3 && this.value("expand", module) < 0.01f) continue;
            for (Setting object : module.getSettings()) {
                if (!(object instanceof ColorSetting)) continue;
                ColorSetting colorSetting = (ColorSetting)object;
                this.anim("picker", colorSetting, OPEN_COLORS.contains(colorSetting));
            }
        }
        int n4 = Math.round(panel.x);
        int n5 = Math.round(panel.y);
        float f2 = this.anim("open", (Object)panel.category, !panel.collapsed);
        float f3 = 0.0f;
        for (Module module : list) {
            f3 += this.rowHeight(module);
        }
        float f4 = 6.0f + f3;
        if (n3 == 0) {
            f4 = Math.max(28.0f, f4);
        }
        float f5 = Math.max(40.0f, this.bottomY() - 12.0f - (float)(n5 + 34));
        panel.content = f4;
        panel.view = Math.min(f4, f5);
        panel.scrollTarget = Math.clamp(panel.scrollTarget, 0.0f, Math.max(0.0f, f4 - panel.view));
        panel.scroll = this.approach(panel.scroll, panel.scrollTarget, 10.0f);
        float f6 = panel.view * f2;
        int n6 = 34 + Math.round(f6);
        panel.height = n6;
        this.hit(Kind.PANEL, n4, n5, 166.0f, n6, panel, 0);
        this.zeroPanel(class_3322, n4, n5, 166.0f, n6, 9, PANEL, 0x22FFFFFF);
        if (!Theme.liquidGlass() && f2 > 0.05f) {
            this.rect(class_3322, n4 + 10, n5 + 32, 146.0f, 1.0f, 0, DropdownScreen.withAlpha(ACCENT, Math.round(96.0f * f2)));
        }
        if ((f = this.anim("header", (Object)panel.category, (bl = DropdownScreen.inside(n, n2, n4, n5, 166.0f, 34.0f)) || this.draggingPanel == panel)) > 0.01f) {
            this.rect(class_3322, n4 + 4, n5 + 4, 158.0f, 26.0f, 4, DropdownScreen.withAlpha(0xFFFFFF, Math.round(12.0f * f)));
        }
        this.icon(class_3322, panel.category, n4 + 12, n5 + 11, 12);
        String string = this.fit(panel.category.title.toUpperCase(Locale.ROOT), 106);
        this.spaced(class_3322, string, n4 + 32, (float)n5 + 20.5f, 9.2f, -1);
        float f7 = Math.max(f, 1.0f - f2);
        if (f7 > 0.01f) {
            this.chevron(class_3322, n4 + 166 - 15, (float)n5 + 17.0f, 5.0f, (float)(1.5707963267948966 + 1.5707963267948966 * (double)f2), DropdownScreen.withAlpha(DropdownScreen.lerp(MUTED, TEXT, f), Math.round(255.0f * f7)));
        }
        this.hit(Kind.HEADER, n4, n5, 166.0f, 34.0f, panel, 0);
        if (bl) {
            this.hover((Object)panel.category, "Drag to move. Click to fold the panel in or out.");
        }
        if (!(f6 < 0.5f)) {
            float f8;
            int n7 = n5 + 34 - 2;
            int n8 = n7 + Math.round(f6);
            class_3322.method_44379(n4, n7, n4 + 166, n8);
            float f9 = (float)n7 - panel.scroll;
            float f10 = this.sinceOpen() - (float)panel.category.ordinal() * 0.075f - 0.22f;
            int n9 = 0;
            for (Module module : list) {
                f8 = this.rowHeight(module);
                if (f8 < 0.5f) continue;
                int n10 = Math.max(n7, Math.round(f9));
                int n11 = Math.min(n8, Math.round(f9 + f8));
                if (n11 > n10) {
                    boolean bl2;
                    float f11 = DropdownScreen.quint((f10 - (float)n9 * 0.022f) / 0.6f);
                    float f12 = this.alpha;
                    this.alpha = f12 * f11;
                    boolean bl3 = bl2 = this.value("match", module) < 1.0f;
                    if (bl2) {
                        class_3322.method_44379(n4, n10, n4 + 166, n11);
                    }
                    this.drawModule(class_3322, module, n4, f9, panel.content > panel.view + 1.0f ? 6 : 0, n, n2, bl2 ? n10 : n7, bl2 ? n11 : n8);
                    if (bl2) {
                        class_3322.method_44380();
                    }
                    this.alpha = f12;
                }
                f9 += f8;
                ++n9;
            }
            if (n3 == 0) {
                float f13;
                float f14 = 1.0f - Math.min(1.0f, f3 / 21.0f);
                if (f13 > 0.01f) {
                    this.text(class_3322, this.search.isEmpty() ? "Empty" : "No matches", n4 + 12, n7 + 9, DropdownScreen.withAlpha(MUTED, Math.round(255.0f * f14)));
                }
            }
            class_3322.method_44380();
            if (panel.content > panel.view + 1.0f) {
                float f15 = Math.max(16.0f, f6 * panel.view / panel.content);
                f8 = (float)n7 + (f6 - f15) * (panel.scroll / Math.max(1.0f, panel.content - panel.view));
                this.rect(class_3322, n4 + 166 - 7, f8 + 2.0f, 2.5f, f15 - 6.0f, 1, 0x3CFFFFFF);
            }
        }
    }

    private String fitCrisp(String string, String string2, float f, float f2) {
        if (CrispText.width(string, string2, f, 0.0f) <= f2) {
            return string;
        }
        while (string.length() > 1 && CrispText.width(string + "...", string2, f, 0.0f) > f2) {
            string = string.substring(0, string.length() - 1);
        }
        return string + "...";
    }

    private void drawModule(class_332 class_3322, Module module, int n, float f, int n2, int n3, int n4, int n5, int n6) {
        float f2;
        float f3;
        float f4;
        int n7 = n + 6;
        int n8 = 154 - n2;
        int n9 = Math.round(f);
        boolean bl = n3 >= n7 && n3 < n7 + n8 && (float)n4 >= Math.max(f, (float)n5) && (float)n4 < Math.min(f + 20.0f, (float)n6);
        boolean bl2 = bl && n3 >= n7 + n8 - 22;
        float f5 = this.anim("module", module, bl);
        boolean bl3 = false;
        float f6 = this.anim("enabled", module, bl3 || module.isActive());
        float f7 = Math.max(f6, (f4 = Math.max(f5 * 0.6f, (f3 = this.value("expand", module)) * 0.6f)) * 0.6f);
        if (f7 > 0.01f && !bl3) {
            this.rect(class_3322, n7, n9, n8, 20.0f, 5, DropdownScreen.withAlpha(0xFFFFFF, Math.round(14.0f * f4)));
            if (f6 > 0.01f) {
                this.rect(class_3322, n7, n9, n8, 20.0f, 5, DropdownScreen.withAlpha(ACCENT, Math.round(48.0f * f6)));
                Smooth.outline(class_3322, n7, n9, n8, 20, 5, this.col(DropdownScreen.withAlpha(ACCENT, Math.round(84.0f * f6))));
                this.rect(class_3322, n7 + 2, n9 + 5, 2.0f, 10.0f, 1, DropdownScreen.withAlpha(ACCENT, Math.round(255.0f * f6)));
            }
        }
        float f8 = this.press(module);
        if (f2 > 0.0f) {
            this.rect(class_3322, n7, n9, n8, 20.0f, 3, DropdownScreen.withAlpha(0xFFFFFF, Math.round(255.0f * f8 * 0.12f)));
        }
        String string = DropdownScreen.menuFont(f6 > 0.5f);
        int n10 = DropdownScreen.lerp(DropdownScreen.lerp(Theme.liquidGlass() ? -3091238 : -3946546, -1512722, f5), -1, f6);
        String string2 = this.fitCrisp(Theme.label(module.name), string, DropdownScreen.menuEm(8.8f), n8 - (bl3 ? 52 : 30));
        CrispText.draw(class_3322, string2, string, n7 + 7, (float)n9 + 13.4f, DropdownScreen.menuEm(8.8f), 0.1f, this.col(n10));
        float f9 = Math.max(bl2 ? 1.0f : 0.0f, f3);
        float f10 = n7 + n8 - 12;
        float f11 = (float)n9 + 10.0f;
        if (bl3) {
            float f12 = CrispText.width("OPEN", DropdownScreen.menuFont(true), DropdownScreen.menuEm(8.0f), 0.4f);
            CrispText.draw(class_3322, "OPEN", DropdownScreen.menuFont(true), (float)(n7 + n8 - 8) - f12, (float)n9 + 13.2f, DropdownScreen.menuEm(8.0f), 0.4f, this.col(DropdownScreen.lerp(-2829096, -1, Math.max(f5, this.configOpen ? 1.0f : 0.0f))));
        } else if (f9 > 0.01f) {
            this.chevron(class_3322, f10, f11, 4.0f, (float)(1.5707963267948966 + 1.5707963267948966 * (double)f3), DropdownScreen.withAlpha(DropdownScreen.lerp(MUTED, TEXT, f3), Math.round(255.0f * f9)));
        } else {
            float f13 = 1.8f + 0.4f * f6;
            Smooth.softDot(class_3322, f10, f11, f13, this.col(DropdownScreen.lerp(0x3CFFFFFF, ACCENT | 0xFF000000, f6)));
        }
        this.clippedHit(Kind.MODULE, n7, f, n8, 20.0f, module, 0, n5, n6);
        if (!bl3) {
            this.clippedHit(Kind.MORE, n7 + n8 - 22, f, 22.0f, 20.0f, module, 0, n5, n6);
        }
        if (bl) {
            this.hover(module, module.description);
        }
        if (f3 > 0.01f) {
            this.drawModuleSettings(class_3322, module, n, f + 21.0f, f3, n3, n4, n5, n6);
        }
    }

    private void drawModuleSettings(class_332 class_3322, Module module, int n, float f, float f2, int n2, int n3, int n4, int n5) {
        float f3 = this.settingsHeight(module);
        float f4 = f3 * f2;
        int n6 = Math.max(n4, Math.round(f));
        int n7 = Math.min(n5, Math.round(f + f4));
        if (n7 > n6) {
            int n8;
            float f5;
            Status status;
            List<Status.Row> list;
            int n9;
            Object object;
            class_3322.method_44379(n, n6, n + 166, n7);
            this.rect(class_3322, n + 6, f, 154.0f, f3, 4, 0x38000000);
            int n10 = n + 6 + 4;
            int n11 = 146;
            float f6 = f + 4.0f;
            if (module.bindable()) {
                boolean bl = n2 >= n10 && n2 < n10 + n11 && (float)n3 >= Math.max(f6, (float)n6) && (float)n3 < Math.min(f6 + 18.0f, (float)n7);
                boolean bl2 = this.binding == module;
                float f7 = this.anim("bind", module, bl || bl2);
                this.rect(class_3322, n10, f6, n11, 18.0f, 4, DropdownScreen.lerp(CARD, CARD_HOVER, f7));
                this.text(class_3322, Theme.label("Keybind"), n10 + 7, Math.round(f6 + 5.0f), MUTED);
                object = this.fit(bl2 ? "Press a key" : MenuKit.keyName(module.getKey()), n11 - 70);
                n9 = this.textWidth((String)object) + 10;
                this.rect(class_3322, n10 + n11 - 3 - n9, f6 + 3.0f, n9, 12.0f, 3, bl2 ? DropdownScreen.withAlpha(ACCENT, 85) : VALUE);
                this.text(class_3322, (String)object, n10 + n11 - 3 - n9 + 5, Math.round(f6 + 5.0f), bl2 ? TEXT : MUTED);
                this.clippedHit(Kind.BIND, n10, f6, n11, 18.0f, module, 0, n6, n7);
                if (bl) {
                    this.hover("bind" + module.name, "Click, then press a key. Escape or Delete removes the bind.");
                }
                f6 += 20.0f;
            }
            if (module instanceof Status && !(list = (status = (Status)((Object)module)).statusRows()).isEmpty()) {
                this.text(class_3322, this.fit(status.statusTitle(), n11 - 6), n10 + 3, Math.round(f6 + 4.0f), MUTED);
                f6 += 16.0f;
                for (int i = 0; i < list.size(); ++i) {
                    object = list.get(i);
                    n9 = n2 >= n10 && n2 < n10 + n11 && (float)n3 >= Math.max(f6, (float)n6) && (float)n3 < Math.min(f6 + 28.0f, (float)n7) ? 1 : 0;
                    float f8 = this.anim("status", module.name + i, n9 != 0);
                    this.rect(class_3322, n10, f6, n11, 28.0f, 4, DropdownScreen.lerp(CARD, CARD_HOVER, f8));
                    f5 = this.press("status" + i);
                    if (f5 > 0.0f) {
                        this.rect(class_3322, n10, f6, n11, 28.0f, 6, DropdownScreen.withAlpha(ACCENT, Math.round(255.0f * f5 * 0.22f)));
                    }
                    int n12 = this.textWidth(((Status.Row)object).badge()) + 10;
                    this.rect(class_3322, n10 + n11 - 5 - n12, f6 + 7.0f, n12, 14.0f, 7, ((Status.Row)object).badgeColor());
                    this.text(class_3322, ((Status.Row)object).badge(), n10 + n11 - 5 - n12 + 5, Math.round(f6 + 10.0f), -1);
                    this.text(class_3322, this.fit(((Status.Row)object).title(), n11 - n12 - 18), n10 + 7, Math.round(f6 + 4.0f), TEXT);
                    this.text(class_3322, this.fit(((Status.Row)object).detail(), n11 - n12 - 18), n10 + 7, Math.round(f6 + 16.0f), DropdownScreen.lerp(MUTED, ACCENT, f8));
                    this.clippedHit(Kind.STATUS, n10, f6, n11, 28.0f, ((Status.Row)object).link(), i, n6, n7);
                    if (n9 != 0) {
                        this.hover("status" + module.name + i, status.statusDescription());
                    }
                    f6 += 30.0f;
                }
                f6 += 3.0f;
            }
            if ((n8 = MenuKit.presetCount(module)) > 0 && MenuKit.presetIcons(module)) {
                this.text(class_3322, "PRESETS", n10 + 3, Math.round(f6 + 4.0f), MUTED);
                f6 += 15.0f;
                int n13 = DropdownScreen.tileColumns();
                float f9 = (float)n10 + (float)(n11 - (n13 * 27 - 3)) / 2.0f;
                for (int i = 0; i < n8; ++i) {
                    f5 = f9 + (float)(i % n13 * 27);
                    float f10 = f6 + (float)(i / n13 * 27);
                    if (f10 + 24.0f < (float)n6 || f10 > (float)n7) continue;
                    boolean bl = MenuKit.presetActive(module, i);
                    boolean bl3 = (float)n2 >= f5 && (float)n2 < f5 + 24.0f && (float)n3 >= Math.max(f10, (float)n6) && (float)n3 < Math.min(f10 + 24.0f, (float)n7);
                    float f11 = this.anim("preset", module.name + i, bl3);
                    this.rect(class_3322, f5, f10, 24.0f, 24.0f, 5, DropdownScreen.lerp(CARD, CARD_HOVER, f11));
                    if (bl) {
                        Smooth.outline(class_3322, Math.round(f5), Math.round(f10), 24, 24, 5, this.col(ACCENT));
                    }
                    MenuKit.presetItem(class_3322, MenuKit.presetIcon(module, i), f5 + 12.0f, f10 + 12.0f - f11, 18.0f + 2.0f * f11);
                    this.clippedHit(Kind.PRESET, f5, f10, 24.0f, 24.0f, module, i, n6, n7);
                    if (!bl3) continue;
                    this.hover("preset" + module.name + i, MenuKit.presetName(module, i));
                }
                f6 += (float)(DropdownScreen.tileRows(n8) * 27 + 3);
            } else if (n8 > 0) {
                this.text(class_3322, "PRESETS", n10 + 3, Math.round(f6 + 4.0f), MUTED);
                f6 += 15.0f;
                for (int i = 0; i < n8; ++i) {
                    n9 = MenuKit.presetActive(module, i);
                    boolean bl = n2 >= n10 && n2 < n10 + n11 && (float)n3 >= Math.max(f6, (float)n6) && (float)n3 < Math.min(f6 + 18.0f, (float)n7);
                    f5 = this.anim("preset", module.name + i, bl);
                    this.rect(class_3322, n10, f6, n11, 18.0f, 4, n9 != 0 ? ACCENT : DropdownScreen.lerp(CARD, CARD_HOVER, f5));
                    this.text(class_3322, this.fit(MenuKit.presetName(module, i), n11 - 16), n10 + 7, Math.round(f6 + 5.0f), n9 != 0 ? -16182498 : TEXT);
                    this.clippedHit(Kind.PRESET, n10, f6, n11, 18.0f, module, i, n6, n7);
                    if (bl && module instanceof Presets) {
                        Presets presets = (Presets)((Object)module);
                        this.hover("preset" + module.name + i, presets.presetDescription());
                    }
                    f6 += 20.0f;
                }
                f6 += 3.0f;
            }
            String string = null;
            for (Setting<?> setting : DropdownScreen.visibleSettings(module)) {
                float f12;
                if (!setting.getGroup().equals(string)) {
                    string = setting.getGroup();
                    this.text(class_3322, this.fit(string.toUpperCase(Locale.ROOT), n11 - 8), n10 + 3, Math.round(f6 + 3.0f), DropdownScreen.withAlpha(MUTED, 192));
                    f6 += 13.0f;
                }
                f5 = this.settingHeight(setting);
                if (f6 + f12 >= (float)n6 && f6 <= (float)n7) {
                    this.drawSetting(class_3322, setting, n10, f6, n11, n2, n3, n6, n7);
                }
                f6 += f5;
            }
            class_3322.method_44380();
        }
    }

    private void drawSetting(class_332 class_3322, Setting<?> setting, int n, float f, int n2, int n3, int n4, int n5, int n6) {
        float f2;
        if (setting instanceof ColorSetting) {
            ColorSetting colorSetting = (ColorSetting)setting;
            f2 = this.value("picker", colorSetting);
        } else {
            f2 = 0.0f;
        }
        float f3 = f2;
        int n7 = setting instanceof IntSetting ? 26 : 18;
        int n8 = n7 + Math.round(150.0f * f3);
        int n9 = Math.round(f);
        boolean bl = n3 >= n && n3 < n + n2 && (float)n4 >= Math.max(f, (float)n5) && (float)n4 < Math.min(f + (float)n7, (float)n6);
        float f4 = this.anim("setting", setting, bl);
        this.rect(class_3322, n, n9, n2, n8, 4, DropdownScreen.lerp(CARD, CARD_HOVER, f4));
        float f5 = this.press(setting);
        if (f5 > 0.0f) {
            this.rect(class_3322, n, n9, n2, n7, 4, DropdownScreen.withAlpha(ACCENT, Math.round(255.0f * f5 * 0.2f)));
        }
        if (bl) {
            this.hover(setting, setting.description);
        }
        if (setting instanceof BoolSetting) {
            BoolSetting boolSetting = (BoolSetting)setting;
            this.text(class_3322, this.fit(setting.name, n2 - 40), n + 7, n9 + 5, TEXT);
            float f6 = this.anim("bool", setting, (Boolean)boolSetting.get());
            int n10 = n + n2 - 26;
            float f7 = 1.0f - 0.06f * f4;
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate((float)(n10 + 10), (float)(n9 + 9));
            matrix3x2fStack.scale(f7, f7);
            matrix3x2fStack.translate((float)(-(n10 + 10)), (float)(-(n9 + 9)));
            this.rect(class_3322, n10, n9 + 4, 20.0f, 10.0f, 5, BORDER);
            if (f6 > 0.0f) {
                class_3322.method_44379(n10, n9 + 4, n10 + Math.round(20.0f * f6), n9 + 14);
                this.rect(class_3322, n10, n9 + 4, 20.0f, 10.0f, 5, ACCENT);
                class_3322.method_44380();
            }
            this.rect(class_3322, (float)(n10 + 2) + 10.0f * f6, n9 + 6, 6.0f, 6.0f, 3, -1);
            matrix3x2fStack.popMatrix();
        } else if (setting instanceof IntSetting) {
            IntSetting intSetting = (IntSetting)setting;
            String string = intSetting.display();
            int n11 = this.textWidth(string) + 10;
            this.text(class_3322, this.fit(setting.name, n2 - 18 - n11), n + 7, n9 + 5, TEXT);
            this.rect(class_3322, n + n2 - 3 - n11, n9 + 3, n11, 12.0f, 3, VALUE);
            this.text(class_3322, string, n + n2 - 3 - n11 + 5, n9 + 5, TEXT);
            int n12 = n + 7;
            int n13 = n2 - 14;
            this.rect(class_3322, n12, n9 + 19, n13, 2.0f, 1, BORDER);
            float f8 = (float)((Integer)intSetting.get() - intSetting.min) / (float)Math.max(1, intSetting.max - intSetting.min);
            float f9 = this.approach(this.animations.getOrDefault(new Key("slider", setting), Float.valueOf(f8)).floatValue(), f8, 20.0f);
            this.animations.put(new Key("slider", setting), Float.valueOf(f9));
            if (f9 > 0.0f) {
                this.rect(class_3322, n12, n9 + 19, Math.max(2.0f, (float)n13 * f9), 2.0f, 1, ACCENT);
            }
            int n14 = n12 + Math.round((float)(n13 - 8) * f9);
            this.rect(class_3322, n14 - 1, n9 + 15, 10.0f, 10.0f, 5, 0x33000000);
            this.rect(class_3322, n14, n9 + 16, 8.0f, 8.0f, 4, -1);
        } else {
            Object object;
            boolean bl2;
            if (setting instanceof ColorSetting) {
                ColorSetting colorSetting = (ColorSetting)setting;
                boolean bl3 = this.editing == setting;
                boolean bl4 = this.invalidSetting == setting && System.currentTimeMillis() < this.invalidUntil;
                Object object2 = bl3 ? this.editBuffer + "|" : colorSetting.display();
                int n15 = Math.max(this.textWidth("#DDDDDD|"), this.textWidth((String)object2)) + 10;
                int n16 = n + n2 - 21 - n15;
                this.text(class_3322, this.fit(setting.name, n2 - 30 - n15), n + 7, n9 + 5, TEXT);
                this.rect(class_3322, n16, n9 + 3, n15, 12.0f, 3, bl4 ? -11525341 : VALUE);
                this.text(class_3322, (String)object2, n16 + 5, n9 + 5, bl3 ? TEXT : MUTED);
                this.rect(class_3322, n + n2 - 17, n9 + 2, 14.0f, 14.0f, 5, 0x40FFFFFF);
                this.rect(class_3322, n + n2 - 16, n9 + 3, 12.0f, 12.0f, 4, ((Color)colorSetting.get()).packed() | 0xFF000000);
                if (f3 > 0.01f) {
                    this.drawPicker(class_3322, colorSetting, n, n9, n2, f3, n5, n6);
                }
                this.clippedHit(Kind.SETTING, n, f, n2, n7, setting, 0, n5, n6);
                this.clippedHit(Kind.HEX, n16, f + 2.0f, n15, 14.0f, setting, 0, n5, n6);
                return;
            }
            boolean bl5 = this.editing == setting;
            boolean bl6 = bl2 = bl5 && System.currentTimeMillis() < this.invalidUntil;
            if (setting instanceof BlockListSetting) {
                BlockListSetting blockListSetting = (BlockListSetting)setting;
                int n17 = ((Set)blockListSetting.get()).size();
                object = n17 == 0 ? "Pick" : n17 + " blocks";
            } else if (bl5) {
                object = this.tail(this.editBuffer, n2 / 2 - 16) + "|";
            } else if (this.keyBinding == setting) {
                object = "Press a key";
            } else {
                String string;
                if (setting instanceof EnumSetting) {
                    EnumSetting enumSetting = (EnumSetting)setting;
                    string = enumSetting.display();
                } else {
                    string = setting.display();
                }
                object = string;
            }
            boolean bl7 = setting instanceof EnumSetting;
            int n18 = bl7 ? 10 : 0;
            int n19 = bl5 ? n2 / 2 : Math.max(30, Math.min(n2 / 2 + n18, this.textWidth((String)object) + 12 + n18));
            int n20 = n + n2 - 3 - n19;
            this.text(class_3322, this.fit(setting.name, n2 - n19 - 14), n + 7, n9 + 5, TEXT);
            this.rect(class_3322, n20, n9 + 3, n19, 12.0f, 3, bl2 ? -11525341 : VALUE);
            this.text(class_3322, this.fit((String)object, n19 - 10 - n18), n20 + 6, n9 + 5, TEXT);
            if (bl7) {
                this.chevron(class_3322, n20 + n19 - 7, n9 + 9, 4.0f, (float)Math.PI, MUTED);
            }
        }
        this.clippedHit(Kind.SETTING, n, f, n2, n7, setting, 0, n5, n6);
    }

    private void drawPicker(class_332 class_3322, ColorSetting colorSetting, int n, int n2, int n3, float f, int n4, int n5) {
        float[] fArray = colorSetting.hsv();
        int n6 = 96;
        int n7 = n + (n3 - n6) / 2;
        int n8 = n2 + 22;
        ColorWheel.draw(class_3322, n7, n8, n6, fArray[2], this.alpha);
        double d = (double)fArray[0] * Math.PI * 2.0;
        double d2 = (double)fArray[1] * ((double)n6 / 2.0 - 1.0);
        int n9 = n7 + n6 / 2 + (int)Math.round(Math.cos(d) * d2);
        int n10 = n8 + n6 / 2 + (int)Math.round(Math.sin(d) * d2);
        Smooth.circle(class_3322, n9, n10, 4, this.col(-1));
        Smooth.circle(class_3322, n9, n10, 3, this.col(0xFF000000 | Color.fromHsv(fArray[0], fArray[1], 1.0f, 255).packed()));
        if (f > 0.95f) {
            this.clippedHit(Kind.WHEEL, n7, n8, n6, n6, colorSetting, 0, n4, n5);
        }
        int n11 = n + 8;
        int n12 = n3 - 16;
        for (int i = 0; i < 2; ++i) {
            int n13 = n8 + n6 + 18 + i * 24;
            int n14 = i == 0 ? -16777216 : ((Color)colorSetting.get()).packed() & 0xFFFFFF;
            int n15 = 0xFF000000 | (i == 0 ? Color.fromHsv(fArray[0], fArray[1], 1.0f, 255).packed() : ((Color)colorSetting.get()).packed());
            this.text(class_3322, this.fit(i == 0 ? "Brightness" : "Alpha", n12), n11, n13 - 10, MUTED);
            Smooth.horizontalGradient(class_3322, n11 + 3, n13, n11 + n12 - 3, n13 + 5, this.col(n14), this.col(n15));
            Smooth.rect(class_3322, n11, n13, 5, 5, 2, this.col(n14));
            Smooth.rect(class_3322, n11 + n12 - 5, n13, 5, 5, 2, this.col(n15));
            float f2 = i == 0 ? fArray[2] : (float)((Color)colorSetting.get()).a() / 255.0f;
            Smooth.circle(class_3322, n11 + Math.round((float)n12 * f2), n13 + 2, 5, this.col(0x55000000));
            Smooth.circle(class_3322, n11 + Math.round((float)n12 * f2), n13 + 2, 4, this.col(TEXT));
            if (!(f > 0.95f)) continue;
            this.clippedHit(i == 0 ? Kind.BRIGHTNESS : Kind.ALPHA, n11 - 4, n13 - 4, n12 + 8, 13.0f, colorSetting, i, n4, n5);
        }
    }

    private void pill(class_332 class_3322, String string, int n, int n2, int n3, boolean bl, int n4, int n5) {
        float f;
        boolean bl2 = DropdownScreen.inside(n4, n5, n, n2, n3, 22.0f);
        float f2 = this.anim("pill", string, bl2);
        this.zeroPanel(class_3322, n, n2, n3, 22.0f, 4, this.panel(PANEL), DropdownScreen.lerp(0x1AFFFFFF, 0x40FFFFFF, Math.max(f2, bl ? 1.0f : 0.0f)));
        if (f2 > 0.01f) {
            this.rect(class_3322, n, n2, n3, 22.0f, 4, DropdownScreen.withAlpha(0xFFFFFF, Math.round(14.0f * f2)));
        }
        if (bl) {
            Smooth.outline(class_3322, n, n2, n3, 22, 4, this.col(-1929379841));
        }
        float f3 = this.press("pill" + string);
        if (f > 0.0f) {
            this.rect(class_3322, n, n2, n3, 22.0f, 4, DropdownScreen.withAlpha(0xFFFFFF, Math.round(255.0f * f3 * 0.14f)));
        }
        Icons.Icon icon = switch (string) {
            case "CONFIGS" -> Icons.Icon.CHEST;
            case "HUD" -> Icons.Icon.WINDOW;
            case "LAYOUT" -> Icons.Icon.GRID;
            default -> Icons.Icon.GEAR;
        };
        int n6 = DropdownScreen.lerp(-922746881, -1, Math.max(f2, bl ? 1.0f : 0.0f));
        Icons.draw(class_3322, icon, n + 10, n2 + 6, 10, this.col(n6));
        this.spaced(class_3322, string, n + 27, (float)n2 + 11.0f + 3.0f, 8.0f, n6);
    }

    private void drawTopBar(class_332 class_3323, int n2, int n3) {
        float f3;
        float f4 = this.topY();
        float f5 = this.barLeft();
        float f6 = this.barWidth();
        float f7 = 18.0f;
        float f8 = f7 / LOGO.aspect();
        LOGO.draw(class_3323, f5 - 2.0f, f4 + (34.0f - f7) / 2.0f, f8, this.col(-1));
        float f9 = 25.0f;
        float f10 = f9 / WORDMARK.aspect();
        WORDMARK.draw(class_3323, f5 + f8 + 3.0f, f4 + (34.0f - f9) / 2.0f, f10, this.col(-1));
        String string2 = this.field_22787.method_1548() == null ? "Player" : this.field_22787.method_1548().method_1676();
        float f11 = Math.max(200.0f, 52.0f + CrispText.width(string2, DropdownScreen.menuFont(true), DropdownScreen.menuEm(9.4f), 0.0f) + 20.0f);
        float f12 = f5 + f6 - f11;
        this.zeroPanel(class_3323, f12, f4, f11, 34.0f, 5, this.panel(PANEL), 0x1AFFFFFF);
        try {
            if (this.skin == null) {
                this.skin = this.field_22787.method_1582().method_73544(this.field_22787.method_53462(), false);
            }
            class_8685 class_86852 = this.skin.get();
            Module module = SoberClient.MODULES.get(Module.class);
            if (class_86852 != null && module != null) {
                if (false) {
                    class_86852 = null;
                }
            }
            if (class_86852 != null && this.alpha > 0.6f) {
                Avatars.draw(class_3323, class_86852, Math.round(f12 + 8.0f), Math.round(f4 + 6.0f), 22);
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        CrispText.draw(class_3323, string2, DropdownScreen.menuFont(true), f12 + 38.0f, f4 + 15.0f, DropdownScreen.menuEm(9.4f), 0.0f, this.col(-1));
        this.spaced(class_3323, this.field_22787.field_1687 != null ? "IN GAME" : "IN MENU", f12 + 38.0f, f4 + 26.0f, 7.0f, -1593835521);
        float f13 = Math.max(f5 + 166.0f + 12.0f + 120.0f, f5 + f8 + f10 + 16.0f);
        float f14 = f12 - 28.0f - f13;
        boolean bl = DropdownScreen.inside(n2, n3, f13, f4, f14, 34.0f);
        float f15 = this.anim("searchfocus", "search", this.searching);
        float f16 = this.anim("searchhover", "search", bl);
        this.zeroPanel(class_3323, f13, f4, f14, 34.0f, 5, this.panel(PANEL), DropdownScreen.lerp(DropdownScreen.lerp(0x1AFFFFFF, 0x30FFFFFF, f16), -1929379841, f15));
        int n4 = this.col(DropdownScreen.lerp(-1426063361, -1, f15));
        int n5 = Math.round(f13 + 14.0f);
        int n6 = Math.round(f4 + 17.0f);
        class_3323.method_25294(n5, n6 - 4, n5 + 8, n6 - 3, n4);
        class_3323.method_25294(n5, n6, n5 + 5, n6 + 1, n4);
        class_3323.method_25294(n5, n6 + 4, n5 + 5, n6 + 5, n4);
        Smooth.ring(class_3323, n5 + 9, n6 + 1, 3, n4);
        class_3323.method_25294(n5 + 11, n6 + 4, n5 + 13, n6 + 5, n4);
        int n7 = 0;
        if (!this.search.isEmpty()) {
            for (Panel panel : ORDER) {
                n7 += this.modules(panel.category).size();
            }
        }
        Object object = this.search.isEmpty() ? "" : n7 + (n7 == 1 ? " RESULT" : " RESULTS");
        float f17 = f3 = ((String)object).isEmpty() ? 0.0f : CrispText.width((String)object, DropdownScreen.menuFont(true), DropdownScreen.menuEm(7.4f), 0.5f) + 14.0f;
        if (!((String)object).isEmpty()) {
            this.spaced(class_3323, (String)object, f13 + f14 - 12.0f - f3 + 14.0f, f4 + 17.0f + 2.8f, 7.4f, -1258291201);
        }
        this.searchText.sync(this.search, string -> CrispText.width(string, DropdownScreen.menuFont(true), DropdownScreen.menuEm(8.6f), 0.3f));
        this.searchText.draw(class_3323, f13 + 36.0f, f4 + 17.0f - 3.6f, f14 - 52.0f - f3, 8.0f, this.searching, "SEARCH MODULES", -1, -1090519041, -1, this.alpha, string -> CrispText.width(string, DropdownScreen.menuFont(true), DropdownScreen.menuEm(8.6f), 0.3f), (class_3322, string, f, f2, n) -> CrispText.draw(class_3322, string, DropdownScreen.menuFont(true), f, f2 + 6.9f, DropdownScreen.menuEm(8.6f), 0.3f, this.col(n)));
        this.hit(Kind.SEARCH, f13, f4, f14, 34.0f, null, 0);
    }

    private void drawBottomBar(class_332 class_3322, int n, int n2) {
        int n3 = Math.round(this.bottomY());
        int n4 = Math.round(693.0f - (float)this.bottomWidth() / 2.0f);
        String[] stringArray = this.bottomLabels();
        for (int i = 0; i < stringArray.length; ++i) {
            String string = stringArray[i];
            int n5 = this.pillWidth(string);
            boolean bl = i == 0 && this.configOpen;
            this.pill(class_3322, string, n4, n3, n5, bl, n, n2);
            boolean bl2 = DropdownScreen.inside(n, n2, n4, n3, n5, 22.0f);
            switch (i) {
                case 2: {
                    this.hit(Kind.LAYOUT, n4, n3, n5, 22.0f, null, 0);
                    if (!bl2) break;
                    this.hover("layout", "Opens the chat so you can drag, resize and reset your HUD cards.");
                    break;
                }
                default: {
                    byte by = (byte)(i == 3 ? 2 : i);
                    this.hit(Kind.BOTTOM, n4, n3, n5, 22.0f, BOTTOM[by], by);
                    if (!bl2) break;
                    String string2 = "bottom" + by;
                    this.hover(string2, switch (by) {
                        case 0 -> "Opens your configs: save, activate, rename, delete, export and import.";
                        case 1 -> "Opens the HUD settings in the Client panel.";
                        default -> "Opens the menu settings: style, colors, fonts and sounds.";
                    });
                }
            }
            n4 += n5 + 6;
        }
    }

    private void reveal(Module module) {
        Panel panel;
        if (module != null && (panel = PANELS.get((Object)module.category)) != null) {
            this.search = "";
            this.searching = false;
            panel.collapsed = false;
            this.front(panel);
            EXPANDED.add(module);
            float f = 0.0f;
            for (Module module2 : this.modules(panel.category)) {
                if (module2 == module) break;
                f += this.moduleHeight(module2);
            }
            panel.scrollTarget = f;
            UiSounds.click();
            DropdownScreen.save();
        }
    }

    /*
     * Unable to fully structure code
     */
    private void drawConfigPopup(class_332 var1_1, int var2_2, int var3_3) {
        block9: {
            this.popupOpen = this.approach(this.popupOpen, this.configOpen != false ? 1.0f : 0.0f, 14.0f);
            if (this.popupOpen < 0.01f) break block9;
            var4_4 = Math.round(475.0f);
            var5_5 = 436;
            var6_6 = Math.round(this.bottomY() - 8.0f - 254.0f + (1.0f - this.popupOpen) * 12.0f);
            this.popupX = var4_4;
            this.popupY = var6_6;
            var7_7 = this.alpha;
            this.alpha = var7_7 * this.popupOpen;
            v0 = var8_8 = this.popupOpen > 0.5f;
            if (var8_8) {
                this.hit(Kind.PANEL, var4_4, var6_6, var5_5, 254.0f, null, 0);
            }
            this.glass(var1_1, var4_4, var6_6, var5_5, 254, 10, this.panel(DropdownScreen.PANEL));
            this.rect(var1_1, var4_4 + 9, var6_6 + 9, 22.0f, 22.0f, 7, DropdownScreen.CARD);
            this.icon(var1_1, Category.CONFIG, var4_4 + 13, var6_6 + 13, 14);
            this.text(var1_1, "CONFIGS", var4_4 + 38, var6_6 + 16, DropdownScreen.TEXT);
            this.configButton(var1_1, "+ ADD CONFIG", -1, var4_4 + var5_5 - 196, var6_6 + 8, 106, 24, 6, var2_2, var3_3, var8_8);
            this.configButton(var1_1, "IMPORT", -1, var4_4 + var5_5 - 84, var6_6 + 8, 76, 24, 5, var2_2, var3_3, var8_8);
            var9_9 = DropdownScreen.configs();
            var10_10 = ConfigSlots.active();
            var11_11 = var4_4 + 9;
            var12_12 = var5_5 - 18;
            var13_13 = var6_6 + 42;
            var14_14 = 0;
            for (var15_15 = 0; var15_15 < 5; ++var15_15) {
                if (ConfigSlots.empty(var15_15)) continue;
                ++var14_14;
                var16_17 = var10_10 == var15_15;
                var17_20 = var11_11 + var12_12 - 8 - 200 - 12;
                var18_21 = var17_20 - 12 - (var11_11 + 13);
                var19_22 = var8_8 != false && DropdownScreen.inside(var2_2, var3_3, var11_11, var13_13, var12_12, 34.0f) != false;
                var20_23 = this.anim("cslot", var15_15, var19_22);
                this.rect(var1_1, var11_11, var13_13, var12_12, 34.0f, 4, DropdownScreen.lerp(DropdownScreen.CARD, DropdownScreen.CARD_HOVER, var20_23));
                if (var16_17) {
                    this.rect(var1_1, var11_11, var13_13, var12_12, 34.0f, 4, DropdownScreen.withAlpha(DropdownScreen.ACCENT, 34));
                    this.rect(var1_1, var11_11 + 4, var13_13 + 9, 3.0f, 16.0f, 1, DropdownScreen.ACCENT);
                }
                if (!this.renaming) ** GOTO lbl-1000
                if (0 == var15_15) {
                    var21_24 = Math.max(60, var18_21);
                    this.rect(var1_1, var11_11 + 9, var13_13 + 4, var21_24, 14.0f, 5, DropdownScreen.VALUE);
                    this.text(var1_1, this.tail(this.renameBuffer, var21_24 - 14) + "|", var11_11 + 13, var13_13 + 7, DropdownScreen.TEXT);
                } else lbl-1000:
                // 2 sources

                {
                    var21_24 = this.textWidth("ACTIVE") + 12;
                    var22_25 = this.fit(ConfigSlots.name(var15_15), var18_21 - (var16_17 != false ? var21_24 + 6 : 0));
                    this.text(var1_1, var22_25, var11_11 + 13, var13_13 + 7, DropdownScreen.TEXT);
                    if (var16_17) {
                        var23_26 = var11_11 + 13 + this.textWidth(var22_25) + 6;
                        this.rect(var1_1, var23_26, var13_13 + 5, var21_24, 12.0f, 6, DropdownScreen.ACCENT);
                        this.text(var1_1, "ACTIVE", var23_26 + 6, var13_13 + 7, -16182498);
                    }
                }
                this.text(var1_1, this.fit(ConfigSlots.enabledCount(var15_15) + " modules  -  " + null, var18_21), var11_11 + 13, var13_13 + 21, DropdownScreen.MUTED);
                if (var8_8) {
                    this.hit(Kind.CONFIG_SLOT, var11_11, var13_13, var17_20 - var11_11 - 4, 34.0f, null, var15_15);
                }
                if (var19_22 && var2_2 < var17_20 - 4) {
                    this.hover("cslot" + var15_15, "Double click the name to rename this config.");
                }
                this.configButton(var1_1, "LOAD", var15_15, var17_20, var13_13 + 6, 50, 22, 1, var2_2, var3_3, var8_8);
                this.configButton(var1_1, "SAVE", var15_15, var17_20 + 54, var13_13 + 6, 50, 22, 0, var2_2, var3_3, var8_8);
                this.configButton(var1_1, "SHARE", var15_15, var17_20 + 108, var13_13 + 6, 50, 22, 2, var2_2, var3_3, var8_8);
                this.configButton(var1_1, "DELETE", var15_15, var17_20 + 162, var13_13 + 6, 50, 22, 4, var2_2, var3_3, var8_8);
                var13_13 += 38;
            }
            if (var14_14 == 0) {
                var15_16 = "NO CONFIGS YET";
                this.text(var1_1, var15_16, var4_4 + (var5_5 - this.textWidth(var15_16)) / 2, var6_6 + 110, DropdownScreen.TEXT);
                var16_18 = this.fit("Save your setup with + Add Config, or copy a code like SC-123456 and press Import.", var5_5 - 24);
                this.text(var1_1, var16_18, var4_4 + (var5_5 - this.textWidth(var16_18)) / 2, var6_6 + 126, DropdownScreen.MUTED);
            }
            var15_15 = 196;
            this.drawSetting(var1_1, null, var4_4 + var5_5 - 9 - var15_15, var6_6 + 254 - 22, var15_15, var2_2, var3_3, var6_6, var6_6 + 254);
            var16_19 = false != false ? "Connecting..." : "Double click a name to rename it.";
            this.text(var1_1, this.fit(var16_19, var5_5 - 32 - var15_15), var4_4 + 12, var6_6 + 254 - 16, DropdownScreen.MUTED);
            this.alpha = var7_7;
        }
    }

    /*
     * Enabled aggressive block sorting
     */
    private void configButton(class_332 class_3322, String string, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, boolean bl) {
        float f;
        boolean bl2;
        String string2 = n6 + ":" + n;
        boolean bl3 = bl && DropdownScreen.inside(n7, n8, n2, n3, n4, n5);
        float f2 = this.anim("caction", string2, bl3);
        if (n6 == 4) {
            DropdownScreen.configs();
        }
        boolean bl4 = false;
        boolean bl5 = bl4;
        boolean bl6 = bl2 = n6 == 6 || n6 == 1 && ConfigSlots.active() != n;
        int n9 = bl5 ? -7721158 : (bl2 ? ACCENT : DropdownScreen.lerp(CARD, CARD_HOVER, f2));
        float f3 = 1.0f - 0.06f * f2;
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        matrix3x2fStack.translate((float)n2 + (float)n4 / 2.0f, (float)n3 + (float)n5 / 2.0f);
        matrix3x2fStack.scale(f3, f3);
        matrix3x2fStack.translate(-((float)n2 + (float)n4 / 2.0f), -((float)n3 + (float)n5 / 2.0f));
        this.rect(class_3322, n2, n3, n4, n5, 4, n9);
        if (n6 == 4 && !bl5) {
            Smooth.outline(class_3322, n2, n3, n4, n5, 6, this.col(-1864346005));
        }
        if ((bl5 || bl2) && f2 > 0.01f) {
            this.rect(class_3322, n2, n3, n4, n5, 6, DropdownScreen.withAlpha(0xFFFFFF, Math.round(36.0f * f2)));
        }
        float f4 = this.press("caction" + string2);
        if (f > 0.0f) {
            this.rect(class_3322, n2, n3, n4, n5, 6, DropdownScreen.withAlpha(bl2 ? 0xFFFFFF : ACCENT, Math.round(255.0f * f4 * 0.22f)));
        }
        String string3 = bl5 ? "SURE?" : string;
        this.text(class_3322, string3, n2 + (n4 - this.textWidth(string3)) / 2, n3 + (n5 - 8) / 2, bl2 ? -16182498 : TEXT);
        matrix3x2fStack.popMatrix();
        if (bl) {
            this.hit(Kind.CONFIG_ACTION, n2, n3, n4, n5, n, n6);
        }
        if (bl3) {
            this.hover("caction" + string2, (String)null[n6]);
        }
    }

    private void startRename(int n) {
        DropdownScreen.configs();
        this.renaming = true;
        this.renameBuffer = ConfigSlots.name(n);
        this.searching = false;
    }

    private void commitRename() {
        this.renaming = false;
        DropdownScreen.configs();
    }

    private void configAction(int n, Object object) {
        Integer n2;
        if (object instanceof Integer && (n2 = (Integer)object) >= 0) {
            DropdownScreen.configs();
            n2.intValue();
        }
        DropdownScreen.configs();
        SoberClient.CONFIG.save();
    }

    private void hover(Object object, String string) {
        if (!(object == this.hoveredKey || this.hoveredKey != null && this.hoveredKey.equals(object))) {
            this.hoveredKey = object;
            this.hoverStart = System.currentTimeMillis();
            if (object instanceof Module || object instanceof Category) {
                UiSounds.hover();
            }
        }
        this.tooltip = string;
    }

    private void drawTooltip(class_332 class_3322, int n, int n2) {
        if (this.tooltip == null) {
            this.hoveredKey = null;
        } else if (!this.tooltip.isEmpty() && this.dragging == null && this.draggingPanel == null && System.currentTimeMillis() - this.hoverStart >= 600L) {
            float f = Math.min(1.0f, (float)(System.currentTimeMillis() - this.hoverStart - 600L) / 150.0f);
            float f2 = this.renderScale;
            int n3 = Math.round((float)n / f2);
            int n4 = Math.round((float)n2 / f2);
            int n5 = Math.round((float)this.field_22789 / f2);
            int n6 = Math.round((float)this.field_22790 / f2);
            List<String> list = this.wrap(this.tooltip, 190);
            int n7 = 0;
            for (String string : list) {
                n7 = Math.max(n7, this.textWidth(string));
            }
            int n8 = list.size() * 11 + 9;
            int n9 = Math.max(4, Math.min(n3 + 12, n5 - n7 - 18));
            int n10 = Math.max(4, Math.min(n4 + 14, n6 - n8 - 6));
            float f3 = this.alpha;
            this.alpha = f3 * f;
            class_3322.method_51448().pushMatrix();
            class_3322.method_51448().scale(f2, f2);
            this.rect(class_3322, n9, n10, n7 + 14, n8, 6, -266263510);
            int n11 = n10 + 7;
            for (String string : list) {
                this.text(class_3322, string, n9 + 7, n11, -2301722);
                n11 += 11;
            }
            class_3322.method_51448().popMatrix();
            this.alpha = f3;
        }
    }

    private List<String> wrap(String string, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.split(" ")) {
            String string3;
            String string4 = string3 = stringBuilder.isEmpty() ? string2 : String.valueOf(stringBuilder) + " " + string2;
            if (this.textWidth(string3) > n && !stringBuilder.isEmpty()) {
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

    private void toggleCollapse(Panel panel) {
        panel.collapsed = !panel.collapsed;
        UiSounds.click();
        DropdownScreen.save();
    }

    private void toggleExpand(Module module) {
        if (!EXPANDED.remove(module)) {
            EXPANDED.add(module);
        }
        if (this.editing != null) {
            this.commitEdit();
        }
        this.binding = null;
        UiSounds.click();
    }

    /*
     * Enabled aggressive block sorting
     */
    public boolean method_25402(class_11909 class_119092, boolean bl) {
        if (Custom.enter(this, class_119092)) {
            return true;
        }
        if (this.closing) return true;
        if (this.openProgress < 0.8f) return true;
        double d = this.uiX(class_119092.comp_4798());
        double d2 = this.uiY(class_119092.comp_4799());
        int n = class_119092.method_74245();
        Hit hit = this.hitAt(d, d2);
        if (this.editing != null && (hit == null || hit.target() != this.editing)) {
            this.commitEdit();
        }
        if (this.binding != null && (hit == null || hit.kind() != Kind.BIND)) {
            this.binding = null;
        }
        if (this.keyBinding != null && (hit == null || hit.target() != this.keyBinding)) {
            this.keyBinding = null;
        }
        if (hit == null || hit.kind() != Kind.SEARCH) {
            this.searching = false;
        }
        if (this.renaming && (hit == null || hit.kind() != Kind.CONFIG_SLOT)) {
            this.commitRename();
        }
        if (hit == null) {
            this.configOpen = false;
            return super.method_25402(class_119092, bl);
        }
        switch (hit.kind().ordinal()) {
            case 0: {
                Panel panel = (Panel)hit.target();
                this.front(panel);
                if (n == 0) {
                    this.draggingPanel = panel;
                    this.grabX = (float)(d - (double)panel.x);
                    this.grabY = (float)(d2 - (double)panel.y);
                    this.pressX = d;
                    this.pressY = d2;
                    this.panelMoved = false;
                    return true;
                }
                if (n != 1) return true;
                this.toggleCollapse(panel);
                return true;
            }
            case 1: {
                Module module = (Module)hit.target();
                this.pressedAt.put(module, System.nanoTime());
                if (n == 1 || module instanceof MenuOptions) {
                    this.toggleExpand(module);
                    return true;
                }
                if (n == 2) {
                    EXPANDED.add(module);
                    this.binding = module;
                    UiSounds.click();
                    return true;
                }
                if (n != 0) return true;
                module.toggle();
                UiSounds.moduleToggle(module.isActive());
                SoberClient.CONFIG.save();
                return true;
            }
            case 2: {
                this.clickSetting(hit, d, n);
                return true;
            }
            case 3: {
                ColorSetting colorSetting = (ColorSetting)hit.target();
                if (n == 1) {
                    colorSetting.reset();
                    this.editing = null;
                    SoberClient.CONFIG.save();
                } else if (this.editing != colorSetting) {
                    this.editing = colorSetting;
                    this.editBuffer = colorSetting.display();
                }
                UiSounds.click();
                return true;
            }
            case 4: {
                MenuKit.selectPreset((Module)hit.target(), hit.index());
                UiSounds.click();
                SoberClient.CONFIG.save();
                return true;
            }
            case 5: {
                this.binding = this.binding == hit.target() ? null : (Module)hit.target();
                UiSounds.click();
                return true;
            }
            case 6: 
            case 7: 
            case 8: {
                this.dragging = hit;
                this.updateDrag(hit, d, d2);
                return true;
            }
            case 9: {
                this.searching = true;
                return true;
            }
            case 10: {
                UiSounds.click();
                Module module = SoberClient.MODULES.get(Module.class);
                if (module != null) {
                }
                boolean bl2 = false;
                boolean bl3 = bl2;
                this.field_22787.method_1507((class_437)new class_408("", false));
                Notifications.push("HUD", bl3 ? "Drag your HUD cards to move them, scroll to resize, right click to reset the size." : "Turn on the HUD and Chat Editing in the HUD settings to move your HUD cards.", Notifications.Type.INFO);
                return true;
            }
            case 11: {
                this.pressedAt.put("pill" + String.valueOf(hit.target()), System.nanoTime());
                if (hit.index() == 0) {
                    this.configOpen = !this.configOpen;
                    UiSounds.click();
                    return true;
                }
                this.configOpen = false;
                this.reveal(hit.index() == 1 ? SoberClient.MODULES.get(Module.class) : DropdownScreen.options());
                return true;
            }
            case 12: {
                this.pressedAt.put(hit.target(), System.nanoTime());
                this.toggleExpand((Module)hit.target());
                return true;
            }
            case 13: {
                this.configOpen = !this.configOpen;
                UiSounds.click();
                return true;
            }
            case 14: {
                if (!bl) return true;
                if (this.renaming) return true;
                this.startRename(hit.index());
                UiSounds.click();
                return true;
            }
            case 15: {
                this.pressedAt.put("caction" + hit.index() + ":" + String.valueOf(hit.target()), System.nanoTime());
                UiSounds.click();
                this.configAction(hit.index(), hit.target());
                return true;
            }
            case 16: {
                this.pressedAt.put("status" + hit.index(), System.nanoTime());
                UiSounds.click();
                MenuKit.openLink((String)hit.target());
                return true;
            }
            case 17: {
                Object object = hit.target();
                if (!(object instanceof Panel)) return true;
                Panel panel = (Panel)object;
                this.front(panel);
                return true;
            }
        }
        return true;
    }

    private void clickSetting(Hit hit, double d, int n) {
        Setting setting = (Setting)hit.target();
        this.pressedAt.put(setting, System.nanoTime());
        if (setting instanceof BoolSetting) {
            BoolSetting boolSetting = (BoolSetting)setting;
            boolSetting.toggle();
            UiSounds.toggle((Boolean)boolSetting.get());
        } else if (setting instanceof IntSetting) {
            this.dragging = hit;
            this.updateDrag(hit, d, 0.0);
        } else if (setting instanceof EnumSetting) {
            EnumSetting enumSetting = (EnumSetting)setting;
            enumSetting.cycle(n != 1);
            UiSounds.click();
        } else if (setting instanceof ColorSetting) {
            ColorSetting colorSetting = (ColorSetting)setting;
            if (!OPEN_COLORS.remove(colorSetting)) {
                OPEN_COLORS.add(colorSetting);
            }
            UiSounds.click();
        } else {
            if (setting instanceof BlockListSetting) {
                BlockListSetting blockListSetting = (BlockListSetting)setting;
                UiSounds.click();
                this.field_22787.method_1507((class_437)new BlockPickerScreen(this, blockListSetting));
                return;
            }
            if (setting instanceof ItemSetting) {
                ItemSetting itemSetting = (ItemSetting)setting;
                if (n == 1) {
                    itemSetting.reset();
                    this.editing = null;
                } else {
                    this.editing = itemSetting;
                    this.editBuffer = itemSetting.id();
                }
            } else if (setting instanceof KeySetting) {
                KeySetting keySetting = (KeySetting)setting;
                if (n == 1) {
                    keySetting.bind(-1);
                    this.keyBinding = null;
                } else {
                    this.keyBinding = this.keyBinding == keySetting ? null : keySetting;
                }
                UiSounds.click();
            } else if (setting instanceof StringSetting) {
                StringSetting stringSetting = (StringSetting)setting;
                if (n == 1) {
                    stringSetting.set("");
                    this.editing = null;
                } else {
                    this.editing = stringSetting;
                    this.editBuffer = (String)stringSetting.get();
                }
            }
        }
        SoberClient.CONFIG.save();
    }

    private void updateDrag(Hit hit, double d, double d2) {
        Object object = hit.target();
        if (object instanceof IntSetting) {
            IntSetting intSetting = (IntSetting)object;
            double d3 = hit.x() + 7.0f;
            double d4 = hit.w() - 14.0f;
            double d5 = Math.max(0.0, Math.min(1.0, (d - d3 - 4.0) / (d4 - 8.0)));
            intSetting.set((int)Math.round((double)intSetting.min + d5 * (double)(intSetting.max - intSetting.min)));
        } else {
            object = hit.target();
            if (object instanceof ColorSetting) {
                ColorSetting colorSetting = (ColorSetting)object;
                if (hit.kind() == Kind.WHEEL) {
                    object = ColorWheel.pick(d, d2, Math.round(hit.x()), Math.round(hit.y()), Math.round(hit.w()));
                    float f = colorSetting.hsv()[2];
                    colorSetting.setHsv((float)object[0], (float)object[1], f < 0.05f ? 1.0f : f);
                } else {
                    double d6 = Math.max(0.0, Math.min(1.0, (d - (double)(hit.x() + 4.0f)) / (double)(hit.w() - 8.0f)));
                    if (hit.kind() == Kind.BRIGHTNESS) {
                        float[] fArray = colorSetting.hsv();
                        colorSetting.setHsv(fArray[0], fArray[1], (float)d6);
                    } else {
                        colorSetting.setAlpha((int)Math.round(d6 * 255.0));
                    }
                }
            }
        }
    }

    public boolean method_25403(class_11909 class_119092, double d, double d2) {
        double d3 = this.uiX(class_119092.comp_4798());
        double d4 = this.uiY(class_119092.comp_4799());
        if (this.draggingPanel != null) {
            if (!this.panelMoved && Math.hypot(d3 - this.pressX, d4 - this.pressY) < 3.0) {
                return true;
            }
            this.panelMoved = true;
            float f = (float)(d3 - (double)this.grabX);
            float f2 = (float)(d4 - (double)this.grabY);
            if (!this.field_22787.method_74187()) {
                for (Panel panel : ORDER) {
                    if (panel == this.draggingPanel) continue;
                    if (Math.abs(f2 - panel.y) < 6.0f) {
                        f2 = panel.y;
                    }
                    if (Math.abs(f - panel.x) < 6.0f) {
                        f = panel.x;
                    }
                    if (Math.abs(f - (panel.x + 166.0f + 12.0f)) < 6.0f) {
                        f = panel.x + 166.0f + 12.0f;
                    }
                    if (!(Math.abs(f + 166.0f + 12.0f - panel.x) < 6.0f)) continue;
                    f = panel.x - 166.0f - 12.0f;
                }
            }
            this.draggingPanel.x = f;
            this.draggingPanel.y = f2;
            this.clampPanel(this.draggingPanel);
            return true;
        }
        if (this.dragging != null) {
            this.updateDrag(this.dragging, d3, d4);
            return true;
        }
        return super.method_25403(class_119092, d, d2);
    }

    public boolean method_25406(class_11909 class_119092) {
        if (this.draggingPanel != null) {
            if (!this.panelMoved) {
                this.toggleCollapse(this.draggingPanel);
            }
            this.draggingPanel = null;
            DropdownScreen.save();
            return true;
        }
        if (this.dragging != null) {
            this.dragging = null;
            SoberClient.CONFIG.save();
            return true;
        }
        return super.method_25406(class_119092);
    }

    public boolean method_25401(double d, double d2, double d3, double d4) {
        Object object;
        if (this.closing) {
            return true;
        }
        double d5 = this.uiX(d);
        double d6 = this.uiY(d2);
        int n = d4 > 0.0 ? 1 : -1;
        Hit hit = this.hitAt(d5, d6);
        boolean bl = class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)341);
        boolean bl2 = class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)340);
        if (bl && hit != null && (object = hit.target()) instanceof IntSetting) {
            IntSetting intSetting = (IntSetting)object;
            intSetting.set((Integer)intSetting.get() + n * (bl2 ? 10 : 1));
            return true;
        }
        if (this.popupOpen > 0.5f && DropdownScreen.inside(d5, d6, this.popupX, this.popupY, 436.0f, 254.0f)) {
            return true;
        }
        Panel panel = this.topPanel(d5, d6);
        if (panel != null && !panel.collapsed && panel.content > panel.view) {
            panel.scrollTarget = Math.clamp(panel.scrollTarget - (float)(n * 21), 0.0f, Math.max(0.0f, panel.content - panel.view));
            UiSounds.key(0.3f);
        }
        return true;
    }

    private void commitEdit() {
        Setting<?> setting = this.editing;
        if (setting instanceof ItemSetting) {
            ItemSetting itemSetting = (ItemSetting)setting;
            if (!itemSetting.setFromId(this.editBuffer)) {
                this.invalidUntil = System.currentTimeMillis() + 600L;
                this.editing = null;
                return;
            }
        } else {
            setting = this.editing;
            if (setting instanceof StringSetting) {
                StringSetting stringSetting = (StringSetting)setting;
                stringSetting.set(this.editBuffer.trim());
            } else {
                ColorSetting colorSetting;
                setting = this.editing;
                if (setting instanceof ColorSetting && !(colorSetting = (ColorSetting)setting).setHex(this.editBuffer)) {
                    this.invalidSetting = colorSetting;
                    this.invalidUntil = System.currentTimeMillis() + 600L;
                }
            }
        }
        this.editing = null;
        SoberClient.CONFIG.save();
    }

    public boolean method_25404(class_11908 class_119082) {
        if (this.closing) {
            return true;
        }
        int n = class_119082.comp_4795();
        if (this.binding != null) {
            this.binding.setKey(n != 256 && n != 259 && n != 261 ? n : -1);
            UiSounds.keybind(this.binding.getKey() >= 0);
            this.binding = null;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
        }
        if (this.keyBinding != null) {
            if (n != 256) {
                this.keyBinding.bind(n != 259 && n != 261 ? n : -1);
            }
            UiSounds.keybind((Integer)this.keyBinding.get() >= 0);
            this.keyBinding = null;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
        }
        if (this.renaming) {
            switch (n) {
                case 86: {
                    if (!class_119082.method_75377()) break;
                    String string = this.renameBuffer + this.field_22787.field_1774.method_1460().replace("\n", "").replace("\r", "");
                    this.renameBuffer = string.length() > 32 ? string.substring(0, 32) : string;
                    break;
                }
                case 256: {
                    this.renaming = false;
                    break;
                }
                case 257: 
                case 335: {
                    this.commitRename();
                    break;
                }
                case 259: {
                    if (this.renameBuffer.isEmpty()) break;
                    this.renameBuffer = this.renameBuffer.substring(0, this.renameBuffer.length() - 1);
                }
            }
            return true;
        }
        if (this.editing != null) {
            switch (n) {
                case 86: {
                    if (!class_119082.method_75377()) break;
                    this.editBuffer = this.editBuffer + this.field_22787.field_1774.method_1460().replace("\n", "").replace("\r", "");
                    break;
                }
                case 256: {
                    this.commitEdit();
                    break;
                }
                case 257: 
                case 335: {
                    this.commitEdit();
                    break;
                }
                case 259: {
                    if (this.editBuffer.isEmpty()) break;
                    this.editBuffer = this.editBuffer.substring(0, this.editBuffer.length() - 1);
                }
            }
            return true;
        }
        if (n == 259 && !this.search.isEmpty()) {
            this.search = this.search.substring(0, this.search.length() - 1);
            this.searching = true;
            UiSounds.key(0.7f);
            return true;
        }
        if (n != 256) {
            if (n == DropdownScreen.options().getKey() && this.search.isEmpty()) {
                this.method_25419();
                return true;
            }
            return super.method_25404(class_119082);
        }
        if (this.searching || !this.search.isEmpty()) {
            this.search = "";
            this.searching = false;
        } else if (this.configOpen) {
            this.configOpen = false;
            UiSounds.close();
        } else {
            this.method_25419();
        }
        return true;
    }

    public boolean method_25400(class_11905 class_119052) {
        if (!this.closing && class_119052.method_74227()) {
            if (System.currentTimeMillis() < this.swallowUntil) {
                this.swallowUntil = 0L;
                return true;
            }
            if (this.renaming) {
                if (this.renameBuffer.length() < 32) {
                    this.renameBuffer = this.renameBuffer + class_119052.method_74226();
                }
                return true;
            }
            if (this.editing != null) {
                String string = class_119052.method_74226();
                if (this.editing instanceof ColorSetting) {
                    if (this.editBuffer.length() < 9 && string.matches("[#0-9a-fA-FxX]")) {
                        this.editBuffer = this.editBuffer + string.toUpperCase(Locale.ROOT);
                    }
                } else if (this.editBuffer.length() < 100) {
                    this.editBuffer = this.editBuffer + string;
                }
                return true;
            }
            String string = class_119052.method_74226();
            if (this.search.isEmpty() && string.isBlank()) {
                return true;
            }
            if (this.search.length() < 40) {
                this.search = this.search + string;
                this.searching = true;
                UiSounds.key(1.0f);
                for (Panel panel : ORDER) {
                    panel.scrollTarget = 0.0f;
                }
            }
            return true;
        }
        return true;
    }

    private static void load() {
        if (Files.exists(FILE, new LinkOption[0])) {
            try {
                JsonObject jsonObject = JsonParser.parseString((String)Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
                if (!jsonObject.has("version") || jsonObject.get("version").getAsInt() != 8) {
                    return;
                }
                for (Panel panel : PANELS.values()) {
                    if (!jsonObject.has(panel.category.name())) continue;
                    JsonObject jsonObject2 = jsonObject.getAsJsonObject(panel.category.name());
                    panel.x = jsonObject2.get("x").getAsFloat();
                    panel.y = jsonObject2.get("y").getAsFloat();
                    panel.collapsed = jsonObject2.has("collapsed") && jsonObject2.get("collapsed").getAsBoolean();
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    private static void save() {
        try {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("version", (Number)8);
            for (Panel panel : PANELS.values()) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("x", (Number)Math.round(panel.x));
                jsonObject2.addProperty("y", (Number)Math.round(panel.y));
                jsonObject2.addProperty("collapsed", Boolean.valueOf(panel.collapsed));
                jsonObject.add(panel.category.name(), (JsonElement)jsonObject2);
            }
            Files.createDirectories(FILE.getParent(), new FileAttribute[0]);
            Files.writeString(FILE, (CharSequence)GSON.toJson((JsonElement)jsonObject), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    static {
        ArrayList<Category> arrayList = new ArrayList<Category>();
        for (Object object : Category.values()) {
            if (object == Category.CONFIG) continue;
            arrayList.add((Category)((Object)object));
        }
        EnumMap enumMap = new EnumMap(Category.class);
        for (Module module : SoberClient.MODULES.all()) {
            enumMap.merge(module.category, 1, Integer::sum);
        }
        arrayList.sort(Comparator.comparingInt(category -> -enumMap.getOrDefault(category, 0).intValue()).thenComparing(category -> category.title));
        arrayList.add(Category.CONFIG);
        float f = DropdownScreen.layoutLeft(arrayList.size());
        int n = 0;
        for (Category category2 : arrayList) {
            Panel panel = new Panel(category2, f + (float)(n++ * 178), 76.0f);
            PANELS.put(category2, panel);
            ORDER.add(panel);
            HOME.add(panel);
        }
        DropdownScreen.load();
    }

    private static final class Panel {
        final Category category;
        float x;
        float y;
        boolean collapsed;
        float scroll;
        float scrollTarget;
        float content;
        float view;
        float height;

        Panel(Category category, float f, float f2) {
            this.category = category;
            this.x = f;
            this.y = f2;
        }
    }

    private record Key(String tag, Object target) {
    }

    private static final class Timed {
        float from;
        float target;
        long start;
        long duration;
        boolean eased;

        Timed(float f) {
            this.from = this.target = f;
        }

        float at(long l) {
            long l2 = l - this.start;
            if (this.duration > 0L && l2 < this.duration) {
                float f = (float)l2 / (float)this.duration;
                float f2 = f - 1.0f;
                float f3 = this.eased && this.target > this.from ? 1.0f + 2.0f * f2 * f2 * f2 + 1.0f * f2 * f2 : (this.eased ? (f < 0.5f ? 4.0f * f * f * f : 1.0f - (float)Math.pow(-2.0f * f + 2.0f, 3.0) / 2.0f) : 1.0f - f2 * f2 * f2 * f2);
                return this.from + (this.target - this.from) * f3;
            }
            return this.target;
        }
    }

    private record Hit(Kind kind, float x, float y, float w, float h, Object target, int index) {
        boolean contains(double d, double d2) {
            return d >= (double)this.x && d2 >= (double)this.y && d < (double)(this.x + this.w) && d2 < (double)(this.y + this.h);
        }
    }

    private static enum Kind {
        HEADER,
        MODULE,
        SETTING,
        HEX,
        PRESET,
        BIND,
        WHEEL,
        BRIGHTNESS,
        ALPHA,
        SEARCH,
        LAYOUT,
        BOTTOM,
        MORE,
        CONFIGS,
        CONFIG_SLOT,
        CONFIG_ACTION,
        STATUS,
        PANEL;

    }
}

