/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package dev.sober.gui;

import dev.sober.ConfigSlots;
import dev.sober.SoberClient;
import dev.sober.gui.BlockPickerScreen;
import dev.sober.gui.ColorWheel;
import dev.sober.gui.ConfigPanel;
import dev.sober.gui.Icons;
import dev.sober.gui.MenuFace;
import dev.sober.gui.MenuKit;
import dev.sober.gui.ModulePreview;
import dev.sober.gui.NamedPresets;
import dev.sober.gui.ScrollPreview;
import dev.sober.gui.Smooth;
import dev.sober.gui.Theme;
import dev.sober.gui.UiSounds;
import dev.sober.module.Module;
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
import dusk.SkinLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

final class SettingsPane {
    private static final float NAME = 0.8f;
    private static final float VALUE = 0.74f;
    private static final float SMALL = 0.62f;
    private static final int PICKER_H = 76;
    private static final Set<ColorSetting> OPEN_COLORS = new HashSet<ColorSetting>();
    private final class_437 host;
    private final class_310 client = class_310.method_1551();
    private final List<Hit> hits = new ArrayList<Hit>();
    private final Map<Key, Float> animations = new HashMap<Key, Float>();
    private final Map<Object, Long> pressedAt = new HashMap<Object, Long>();
    private Module module;
    private boolean preview = true;
    private float scroll;
    private float scrollTarget;
    private float content;
    private float view;
    private int boxX;
    private int boxY;
    private int boxW;
    private int boxH;
    private float opacity = 1.0f;
    private float delta;
    private Hit dragging;
    private Setting<?> editing;
    private String editBuffer = "";
    private Setting<?> invalidSetting;
    private float hexX;
    private float hexW;
    private long invalidUntil;
    private boolean binding;
    private KeySetting keyBinding;
    private long swallowUntil;
    private boolean renaming;
    private String renameBuffer = "";
    private boolean typingCode;
    private String codeText = "";
    private Setting<?> focused;
    private long focusedAt;
    private float focusOffset = -1.0f;
    private String tooltip;
    private Object hoverKey;
    static final Palette DARK = new Palette(true, -855051, -4012338, -6906969, 0x16FFFFFF, 0x28FFFFFF, 0x24FFFFFF, 0x3CFFFFFF, 0x26FFFFFF, 0xEFFFFFF, -855051, 0x3CFFFFFF, 0, true, 0);
    private Palette pal = DARK;
    private static final float TILE = 30.0f;
    private static final float TILE_GAP = 4.0f;
    private static final String CONFIG_NOTE = "Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.";
    private static final String CONFIG_NOTE_TEXT = "Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.";

    private int accent() {
        return Theme.accent();
    }

    void palette(Palette palette) {
        this.pal = palette;
    }

    private void well(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, float f2) {
        Smooth.rect(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(MenuKit.lerp(this.pal.soft(), this.pal.softHover(), f), f2));
        Smooth.outline(class_3322, n, n2, n3, n4, n5, MenuKit.alpha(MenuKit.lerp(this.pal.line(), this.pal.lineHover(), f), f2));
    }

    private void toggle(class_332 class_3322, float f, float f2, float f3, float f4, float f5) {
        int n;
        int n2 = Math.round(f);
        int n3 = Math.round(f2);
        int n4 = Math.round(f3);
        int n5 = Math.round(f4);
        int n6 = n = this.pal.toggleOn() != 0 ? this.pal.toggleOn() : this.accent();
        if (this.pal.glow() && f5 > 0.01f) {
            Smooth.glow(class_3322, n2 + n4 / 2, n3 + n5 / 2, Math.round((float)n4 * 0.75f), this.c(MenuKit.withAlpha(n, Math.round(85.0f * f5))));
        }
        Smooth.rect(class_3322, n2, n3, n4, n5, n5 / 2, this.c(MenuKit.lerp(this.pal.toggleOff(), n, f5)));
        if (this.pal.dark() && f5 < 0.99f) {
            Smooth.outline(class_3322, n2, n3, n4, n5, n5 / 2, this.c(MenuKit.alpha(0x22FFFFFF, 1.0f - f5)));
        }
        int n7 = n5 - 4;
        int n8 = Math.round((float)(n2 + 2) + (float)(n4 - n7 - 4) * f5);
        int n9 = ((n >> 16 & 0xFF) * 3 + (n >> 8 & 0xFF) * 6 + (n & 0xFF)) / 10;
        Smooth.rect(class_3322, n8, n3 + 3, n7, n7, n7 / 2, this.c(0x38000000));
        Smooth.rect(class_3322, n8, n3 + 2, n7, n7, n7 / 2, this.c(MenuKit.lerp(-1, n9 > 205 ? -15395042 : -1, f5)));
    }

    SettingsPane(class_437 class_4372) {
        this.host = class_4372;
    }

    Module module() {
        return this.module;
    }

    void show(Module module) {
        if (module != this.module) {
            this.commit();
            this.module = module;
            this.scroll = 0.0f;
            this.scrollTarget = 0.0f;
            this.focused = null;
            this.focusOffset = -1.0f;
            this.binding = false;
            this.keyBinding = null;
        }
    }

    void preview(boolean bl) {
        this.preview = bl;
    }

    void bindNow() {
        if (this.module != null && MenuFace.binding(this.module)) {
            this.binding = true;
        }
    }

    boolean binding() {
        return this.binding;
    }

    void focus(Setting<?> setting) {
        this.focused = setting;
        this.focusedAt = System.currentTimeMillis();
        this.focusOffset = -1.0f;
    }

    String tooltip() {
        return this.tooltip;
    }

    Object hoverKey() {
        return this.hoverKey;
    }

    boolean typing() {
        if (this.module instanceof ConfigPanel) {
            return ConfigPanel.typing();
        }
        return this.editing != null || this.renaming || this.typingCode || this.binding || this.keyBinding != null;
    }

    boolean contains(double d, double d2) {
        return d >= (double)this.boxX && d2 >= (double)this.boxY && d < (double)(this.boxX + this.boxW) && d2 < (double)(this.boxY + this.boxH);
    }

    float contentHeight() {
        return this.content;
    }

    private float anim(String string, Object object, boolean bl, float f) {
        Key key = new Key(string, object);
        float f2 = MenuKit.approach(this.animations.getOrDefault(key, Float.valueOf(bl ? 1.0f : 0.0f)).floatValue(), bl ? 1.0f : 0.0f, f, this.delta);
        this.animations.put(key, Float.valueOf(f2));
        return f2;
    }

    private float press(Object object) {
        Long l = this.pressedAt.get(object);
        return l == null ? 0.0f : Math.max(0.0f, 1.0f - (float)(System.nanoTime() - l) / 2.1E8f);
    }

    private int c(int n) {
        return MenuKit.alpha(n, this.opacity);
    }

    private void text(class_332 class_3322, String string, float f, float f2, float f3, int n, boolean bl) {
        MenuKit.text(class_3322, string, f, f2, f3, this.c(n), bl);
    }

    private void rect(class_332 class_3322, float f, float f2, float f3, float f4, int n, int n2) {
        Smooth.rect(class_3322, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), n, this.c(n2));
    }

    private void outline(class_332 class_3322, float f, float f2, float f3, float f4, int n, int n2) {
        Smooth.outline(class_3322, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), n, this.c(n2));
    }

    private void hit(Kind kind, float f, float f2, float f3, float f4, Object object, int n) {
        float f5 = this.boxY;
        float f6 = this.boxY + this.boxH;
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

    private void hover(Object object, String string) {
        this.hoverKey = object;
        this.tooltip = string;
    }

    private List<Setting<?>> visibleSettings() {
        ArrayList arrayList = new ArrayList();
        if (this.module == null) {
            return arrayList;
        }
        for (Setting setting : MenuFace.rows(this.module)) {
            if (!setting.isVisible()) continue;
            arrayList.add(setting);
        }
        return arrayList;
    }

    private float rowHeight(Setting<?> setting) {
        float f;
        float f2 = f = setting instanceof IntSetting ? 30.0f : 22.0f;
        if (setting instanceof ColorSetting) {
            ColorSetting colorSetting = (ColorSetting)setting;
            f += 76.0f * this.animations.getOrDefault(new Key("picker", colorSetting), Float.valueOf(0.0f)).floatValue();
        }
        return f;
    }

    private boolean grouped(List<Setting<?>> list) {
        String string = null;
        for (Setting<?> setting : list) {
            if (string == null) {
                string = setting.getGroup();
                continue;
            }
            if (string.equals(setting.getGroup())) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - void declaration
     */
    void render(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6, float f, float f2) {
        if (this.module instanceof ConfigPanel) {
            ConfigPanel.draw(class_3322, n, n2, n3, n4, n5, n6, f, f2);
            return;
        }
        this.opacity = f;
        this.delta = f2;
        this.boxX = n;
        this.boxY = n2;
        this.boxW = n3;
        this.boxH = n4;
        this.hits.clear();
        this.tooltip = null;
        this.hoverKey = null;
        if (this.module != null && !(f <= 0.01f)) {
            Module module;
            List<Object> list;
            this.view = n4;
            boolean bl = this.contains(n5, n6);
            int n7 = bl ? n5 : -10000;
            int n8 = bl ? n6 : -10000;
            List<Setting<?>> list2 = this.visibleSettings();
            boolean bl2 = this.grouped(list2);
            boolean bl3 = false;
            Module module2 = this.module;
            if (module2 instanceof Status) {
                Status status = (Status)((Object)module2);
                list = status.statusRows();
            } else {
                list = List.of();
            }
            List list3 = list;
            int n9 = bl3 ? 0 : MenuKit.presetCount(this.module);
            boolean bl4 = this.preview && ModulePreview.supports(this.module);
            float f3 = bl4 ? (float)Math.round((float)n3 * ModulePreview.ratio(this.module)) : 0.0f;
            float f4 = 0.0f;
            if (bl4) {
                f4 += f3 + 5.0f;
            }
            if (bl3) {
                f4 += this.configHeight(n3);
            }
            if (!list3.isEmpty()) {
                f4 += 16.0f + (float)list3.size() * 32.0f + 6.0f;
            }
            if (n9 > 0) {
                f4 += 16.0f + this.presetRowsHeight(n3, n9) + 4.0f;
            }
            String string = null;
            float f5 = -1.0f;
            for (Setting<?> object22 : list2) {
                if (bl2 && !object22.getGroup().equals(string)) {
                    string = object22.getGroup();
                    f4 += 18.0f;
                }
                if (object22 == this.focused) {
                    f5 = f4;
                }
                f4 += this.rowHeight(object22);
            }
            if (MenuFace.binding(this.module)) {
                f4 += 30.0f;
            }
            float f6 = SkinLayout.trim(this.module.name, f3, f4, n4);
            f3 -= f6;
            this.content = f4 - f6;
            if (this.focused != null && f5 >= 0.0f && this.focusOffset < 0.0f) {
                this.focusOffset = f5;
                this.scrollTarget = Math.max(0.0f, f5 - (float)n4 * 0.3f);
            }
            this.scrollTarget = Math.max(0.0f, Math.min(this.scrollTarget, Math.max(0.0f, this.content - this.view)));
            this.scroll = MenuKit.approach(this.scroll, this.scrollTarget, 16.0f, f2);
            class_3322.method_44379(n - 6, n2, n + n3 + 6, n2 + n4);
            float f7 = (float)n2 - this.scroll;
            if (bl4) {
                if (f7 + f3 >= (float)n2 && f7 <= (float)(n2 + n4)) {
                    ScrollPreview.draw(class_3322, this.module, n, f7, n3, f3, f);
                    String f13 = ModulePreview.subtitle(this.module);
                    Object object = f13.isEmpty() ? "PREVIEW" : "PREVIEW  \u00b7  " + f13;
                    MenuKit.chip(class_3322, MenuKit.fit((String)object, n3 - 24, 0.62f, true), n + 6, f7 + f3 - 17.0f, 0.62f, f);
                }
                f7 += f3 + 5.0f;
            }
            if (bl3) {
                f7 = this.drawConfigs(class_3322, n, f7, n3, n7, n8);
            }
            if (!list3.isEmpty() && (module = this.module) instanceof Status) {
                void var25_38;
                Status status = (Status)((Object)module);
                this.text(class_3322, MenuKit.label(status.statusTitle()), n + 2, f7 + 3.0f, 0.62f, this.pal.faint(), true);
                f7 += 16.0f;
                boolean bl5 = false;
                while (var25_38 < list3.size()) {
                    Status.Row row = (Status.Row)list3.get((int)var25_38);
                    float f8 = f7 + (float)var25_38 * 32.0f;
                    if (!(f8 + 28.0f < (float)n2) && !(f8 > (float)(n2 + n4))) {
                        boolean bl6 = n7 >= n && n7 < n + n3 && (float)n8 >= f8 && (float)n8 < f8 + 28.0f;
                        float f9 = this.anim("status", this.module.name + (int)var25_38, bl6, 12.0f);
                        this.well(class_3322, n, Math.round(f8), n3, 28, 7, f9, f);
                        float f10 = this.press("status" + (int)var25_38);
                        if (f10 > 0.0f) {
                            this.rect(class_3322, n, f8, n3, 28.0f, 7, MenuKit.withAlpha(this.accent(), Math.round(60.0f * f10)));
                        }
                        float f11 = MenuKit.width(row.badge(), 0.62f, true) + 10.0f;
                        this.rect(class_3322, (float)(n + n3 - 6) - f11, f8 + 8.0f, f11, 12.0f, 6, row.badgeColor());
                        this.text(class_3322, row.badge(), (float)(n + n3 - 1) - f11, f8 + 10.0f, 0.62f, -1, true);
                        this.text(class_3322, MenuKit.fit(row.title(), (float)n3 - f11 - 22.0f, 0.74f, true), n + 7, f8 + 4.0f, 0.74f, this.pal.text(), true);
                        this.text(class_3322, MenuKit.fit(row.detail(), (float)n3 - f11 - 22.0f, 0.62f, false), n + 7, f8 + 16.0f, 0.62f, MenuKit.lerp(this.pal.muted(), this.accent(), f9), false);
                        this.hit(Kind.STATUS, n, f8, n3, 28.0f, row.link(), (int)var25_38);
                        if (bl6) {
                            this.hover("status" + (int)var25_38, status.statusDescription());
                        }
                    }
                    ++var25_38;
                }
                f7 += (float)list3.size() * 32.0f + 6.0f;
            }
            if (n9 > 0) {
                this.text(class_3322, MenuFace.header(this.module), n + 2, f7 + 3.0f, 0.62f, this.pal.faint(), true);
                f7 += 16.0f;
                f7 = this.drawPresets(class_3322, n, f7, n3, n9, n7, n8) + 4.0f;
            }
            string = null;
            for (Setting<?> setting : list2) {
                float f12;
                if (bl2 && !setting.getGroup().equals(string)) {
                    string = setting.getGroup();
                    if (f7 + 18.0f >= (float)n2 && f7 <= (float)(n2 + n4)) {
                        this.text(class_3322, MenuKit.label(string), n + 2, f7 + 6.0f, 0.62f, this.pal.faint(), true);
                    }
                    f7 += 18.0f;
                }
                if (f7 + (f12 = this.rowHeight(setting)) >= (float)n2 && f7 <= (float)(n2 + n4)) {
                    this.drawSetting(class_3322, setting, n, f7, n3, n7, n8);
                }
                f7 += f12;
            }
            if (MenuFace.binding(this.module)) {
                if (f7 + 30.0f >= (float)n2 && f7 <= (float)(n2 + n4)) {
                    this.drawBind(class_3322, n, f7 + 6.0f, n3, n7, n8);
                }
                f7 += 30.0f;
            }
            if (list2.isEmpty() && n9 == 0 && !bl3 && list3.isEmpty() && !bl4 && !MenuFace.binding(this.module)) {
                this.text(class_3322, "No settings", n + 2, n2 + 6, 0.74f, this.pal.muted(), false);
            }
            class_3322.method_44380();
            if (this.content > this.view + 1.0f) {
                float f13 = (float)n4 - 4.0f;
                float f14 = Math.max(18.0f, f13 * this.view / this.content);
                float f15 = (float)n2 + 2.0f + (f13 - f14) * (this.scroll / Math.max(1.0f, this.content - this.view));
                this.rect(class_3322, n + n3 + 3, f15, 2.0f, f14, 1, this.pal.lineHover());
            }
        }
    }

    private int tileColumns(int n) {
        return Math.max(1, (int)(((float)n + 4.0f) / 34.0f));
    }

    private float presetRowsHeight(int n, int n2) {
        if (MenuKit.presetIcons(this.module)) {
            return (float)((n2 + this.tileColumns(n) - 1) / this.tileColumns(n)) * 34.0f;
        }
        float f = 0.0f;
        float f2 = 1.0f;
        for (int i = 0; i < n2; ++i) {
            float f3 = Math.min((float)n, NamedPresets.width(MenuKit.presetName(this.module, i), 0.74f, true) + 16.0f);
            if (f > 0.0f && f + f3 > (float)n) {
                f2 += 1.0f;
                f = 0.0f;
            }
            f += f3 + 2.0f;
        }
        return f2 * 19.0f;
    }

    private float drawTiles(class_332 class_3322, int n, float f, int n2, int n3, int n4, int n5) {
        int n6 = this.tileColumns(n2);
        float f2 = (float)n + ((float)n2 - ((float)n6 * 34.0f - 4.0f)) / 2.0f;
        int n7 = this.accent();
        for (int i = 0; i < n3; ++i) {
            float f3 = f2 + (float)(i % n6) * 34.0f;
            float f4 = f + (float)(i / n6) * 34.0f;
            if (f4 + 30.0f < (float)this.boxY || f4 > (float)(this.boxY + this.boxH)) continue;
            boolean bl = MenuKit.presetActive(this.module, i);
            boolean bl2 = (float)n4 >= f3 && (float)n4 < f3 + 30.0f && (float)n5 >= f4 && (float)n5 < f4 + 30.0f;
            float f5 = this.anim("preset", this.module.name + i, bl2, 14.0f);
            float f6 = this.anim("presetOn", this.module.name + i, bl, 14.0f);
            this.rect(class_3322, f3, f4, 30.0f, 30.0f, 7, MenuKit.lerp(this.pal.soft(), this.pal.softHover(), f5));
            if (f6 > 0.01f) {
                if (this.pal.glow()) {
                    Smooth.glow(class_3322, Math.round(f3 + 15.0f), Math.round(f4 + 15.0f), Math.round(21.0f), this.c(MenuKit.withAlpha(n7, Math.round(48.0f * f6))));
                }
                this.outline(class_3322, f3, f4, 30.0f, 30.0f, 7, MenuKit.alpha(n7, f6));
            } else {
                this.outline(class_3322, f3, f4, 30.0f, 30.0f, 7, MenuKit.alpha(this.pal.line(), 0.6f));
            }
            MenuKit.presetItem(class_3322, MenuKit.presetIcon(this.module, i), f3 + 15.0f, f4 + 15.0f - f5, 22.0f + 2.0f * f5);
            this.hit(Kind.PRESET, f3, f4, 30.0f, 30.0f, this.module, i);
            if (!bl2) continue;
            this.hover("preset" + i, MenuKit.presetName(this.module, i));
        }
        return f + (float)((n3 + n6 - 1) / n6) * 34.0f;
    }

    private float drawPresets(class_332 class_3322, int n, float f, int n2, int n3, int n4, int n5) {
        if (MenuKit.presetIcons(this.module)) {
            return this.drawTiles(class_3322, n, f, n2, n3, n4, n5);
        }
        float f2 = 0.0f;
        float f3 = 0.0f;
        int n6 = this.accent();
        for (int i = 0; i < n3; ++i) {
            String string = MenuKit.presetName(this.module, i);
            float f4 = Math.min((float)n2, NamedPresets.width(string, 0.74f, true) + 16.0f);
            if (f2 > 0.0f && f2 + f4 > (float)n2) {
                f2 = 0.0f;
                f3 += 19.0f;
            }
            float f5 = (float)n + f2;
            float f6 = f + f3;
            boolean bl = MenuKit.presetActive(this.module, i);
            boolean bl2 = (float)n4 >= f5 && (float)n4 < f5 + f4 && (float)n5 >= f6 && (float)n5 < f6 + 17.0f;
            float f7 = this.anim("preset", this.module.name + i, bl2, 14.0f);
            float f8 = this.anim("presetOn", this.module.name + i, bl, 14.0f);
            if (this.pal.glow() && f8 > 0.01f) {
                Smooth.glow(class_3322, Math.round(f5 + f4 / 2.0f), Math.round(f6 + 8.5f), Math.round(f4 * 0.6f), this.c(MenuKit.withAlpha(n6, Math.round(64.0f * f8))));
            }
            this.rect(class_3322, f5, f6, f4, 17.0f, 8, MenuKit.lerp(MenuKit.lerp(this.pal.soft(), this.pal.softHover(), f7), n6, f8));
            if (f8 < 0.99f) {
                this.outline(class_3322, f5, f6, f4, 17.0f, 8, MenuKit.alpha(this.pal.line(), 1.0f - f8));
            }
            NamedPresets.label(this, class_3322, NamedPresets.fit(string, f4 - 12.0f, 0.74f, true), f5 + 8.0f, f6 + 5.0f, 0.74f, MenuKit.lerp(this.pal.text(), -15069650, f8), true);
            this.hit(Kind.PRESET, f5, f6, f4, 17.0f, this.module, i);
            if (bl2) {
                this.hover("preset" + i, MenuKit.presetDescription(this.module));
            }
            f2 += f4 + 2.0f;
        }
        return f + f3 + 19.0f;
    }

    private void drawSetting(class_332 class_3322, Setting<?> setting, int n, float f, int n2, int n3, int n4) {
        float f2;
        float f3;
        float f4;
        float f5;
        if (setting instanceof ColorSetting) {
            ColorSetting colorSetting = (ColorSetting)setting;
            f5 = this.anim("picker", colorSetting, OPEN_COLORS.contains(colorSetting), 13.0f);
        } else {
            f5 = 0.0f;
        }
        float f6 = f5;
        float f7 = setting instanceof IntSetting ? 30.0f : 22.0f;
        float f8 = f7 + 76.0f * f6;
        boolean bl = n3 >= n - 4 && n3 < n + n2 + 4 && (float)n4 >= f && (float)n4 < f + f7;
        float f9 = this.anim("setting", setting, bl, 12.0f);
        if (f9 > 0.01f || f6 > 0.01f) {
            this.rect(class_3322, n - 4, f + 1.0f, n2 + 8, f8 - 2.0f, 7, MenuKit.alpha(this.pal.hover(), Math.max(f9, f6)));
        }
        if ((f4 = this.press(setting)) > 0.0f) {
            this.rect(class_3322, n - 4, f + 1.0f, n2 + 8, f7 - 2.0f, 7, MenuKit.withAlpha(this.accent(), Math.round(50.0f * f4)));
        }
        if (setting == this.focused && (f3 = Math.max(0.0f, 1.0f - (f2 = (float)(System.currentTimeMillis() - this.focusedAt) / 1000.0f) / 1.6f)) > 0.0f) {
            this.rect(class_3322, n - 4, f + 1.0f, n2 + 8, f7 - 2.0f, 7, MenuKit.withAlpha(this.accent(), Math.round(70.0f * f3)));
            this.outline(class_3322, n - 4, f + 1.0f, n2 + 8, f7 - 2.0f, 7, MenuKit.withAlpha(this.accent(), Math.round(200.0f * f3)));
        }
        if (bl) {
            this.hover(setting, setting.description);
        }
        int n5 = this.accent();
        f3 = n + n2;
        if (setting instanceof IntSetting) {
            IntSetting intSetting = (IntSetting)setting;
            String string = intSetting.display();
            float f10 = MenuKit.width(string, 0.74f, true);
            this.text(class_3322, MenuKit.fit(setting.name, (float)n2 - f10 - 10.0f, 0.8f, true), n, f + 4.0f, 0.8f, this.pal.text(), true);
            this.text(class_3322, string, f3 - f10, f + 4.5f, 0.74f, this.pal.dark() ? MenuKit.lerp(n5, -1, 0.45f) : n5, true);
            float f11 = (float)((Integer)intSetting.get() - intSetting.min) / (float)Math.max(1, intSetting.max - intSetting.min);
            Key key = new Key("slider", setting);
            float f12 = MenuKit.approach(this.animations.getOrDefault(key, Float.valueOf(f11)).floatValue(), f11, 20.0f, this.delta);
            this.animations.put(key, Float.valueOf(f12));
            float f13 = f + 19.0f;
            this.rect(class_3322, n, f13, n2, 3.0f, 1, this.pal.track());
            if (f12 > 0.0f) {
                this.rect(class_3322, n, f13, Math.max(3.0f, (float)n2 * f12), 3.0f, 1, n5);
            }
            float f14 = (float)n + (float)n2 * f12;
            if (this.pal.glow()) {
                Smooth.glow(class_3322, Math.round(f14), Math.round(f13 + 1.5f), 9, this.c(MenuKit.withAlpha(n5, 96)));
            }
            this.rect(class_3322, f14 - 4.0f, f13 - 2.5f, 8.0f, 8.0f, 4, this.pal.knob());
            if (!this.pal.dark()) {
                this.outline(class_3322, f14 - 4.0f, f13 - 2.5f, 8.0f, 8.0f, 4, this.pal.lineHover());
            }
            this.hit(Kind.SETTING, n - 4, f, n2 + 8, f7, setting, 0);
        } else {
            float f15 = (float)n2 * (0.56f - (float)(setting instanceof StringSetting | setting instanceof ItemSetting) * 0.11f);
            this.text(class_3322, MenuKit.fit(setting.name, f15, 0.8f, true), n, f + 7.0f, 0.8f, this.pal.text(), true);
            if (setting instanceof BoolSetting) {
                BoolSetting boolSetting = (BoolSetting)setting;
                float f16 = this.anim("bool", setting, (Boolean)boolSetting.get(), 15.0f);
                this.toggle(class_3322, f3 - 22.0f, f + 5.5f, 22.0f, 11.0f, f16);
            } else if (setting instanceof ColorSetting) {
                ColorSetting colorSetting = (ColorSetting)setting;
                boolean bl2 = this.editing == setting;
                Object object = bl2 ? this.editBuffer + "|" : colorSetting.display();
                this.hexW = Math.max(MenuKit.width("#DDDDDD|", 0.74f, false), MenuKit.width((String)object, 0.74f, false)) + 10.0f;
                this.hexX = f3 - 18.0f - this.hexW;
                boolean bl3 = (float)n3 >= this.hexX && (float)n3 < this.hexX + this.hexW && (float)n4 >= f && (float)n4 < f + f7;
                boolean bl4 = this.invalidSetting == setting && System.currentTimeMillis() < this.invalidUntil;
                float f17 = this.anim("hex", setting, bl3 || bl2, 14.0f);
                this.rect(class_3322, this.hexX, f + 4.0f, this.hexW, 14.0f, 5, bl4 ? -9819600 : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), f17));
                this.outline(class_3322, this.hexX, f + 4.0f, this.hexW, 14.0f, 5, bl2 ? MenuKit.withAlpha(n5, 192) : MenuKit.lerp(this.pal.line(), this.pal.lineHover(), f17));
                this.text(class_3322, (String)object, this.hexX + 5.0f, f + 7.5f, 0.74f, bl2 ? this.pal.text() : this.pal.muted(), false);
                if (bl3) {
                    this.hover("hex" + setting.name, "Click and type a color code like #FF0000.");
                }
                this.rect(class_3322, f3 - 12.0f, f + 5.0f, 12.0f, 12.0f, 4, ((Color)colorSetting.get()).packed() | 0xFF000000);
                this.outline(class_3322, f3 - 12.0f, f + 5.0f, 12.0f, 12.0f, 4, this.pal.lineHover());
                if (f6 > 0.01f) {
                    this.drawPicker(class_3322, colorSetting, n, f, n2, f6);
                }
            } else {
                BlockListSetting blockListSetting;
                boolean bl5;
                boolean bl6 = setting instanceof StringSetting || setting instanceof ItemSetting;
                boolean bl7 = bl5 = this.editing == setting;
                Object object = bl5 ? MenuKit.tail(this.editBuffer, (float)n2 * 0.52f - 14.0f, 0.74f, false) + "|" : (this.keyBinding == setting ? "Press a key" : (setting instanceof BlockListSetting ? (((Set)(blockListSetting = (BlockListSetting)setting).get()).isEmpty() ? "Pick blocks" : ((Set)blockListSetting.get()).size() + " blocks") : setting.display()));
                float f18 = bl6 ? Math.max(70.0f, (float)n2 * 0.52f) : Math.min((float)n2 * 0.44f, MenuKit.width((String)object, 0.74f, true) + (setting instanceof EnumSetting ? 22.0f : 14.0f));
                float f19 = f3 - f18;
                boolean bl8 = bl5 && System.currentTimeMillis() < this.invalidUntil;
                float f20 = this.anim("pill", setting, bl || bl5, 14.0f);
                this.rect(class_3322, f19, f + 2.0f, f18, 18.0f, 6, bl8 ? -9819600 : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), f20));
                this.outline(class_3322, f19, f + 2.0f, f18, 18.0f, 6, bl5 ? MenuKit.withAlpha(n5, 192) : MenuKit.lerp(this.pal.line(), this.pal.lineHover(), f20));
                String string = MenuKit.fit((String)object, f18 - (setting instanceof EnumSetting ? 20.0f : 10.0f), 0.74f, !bl6);
                this.text(class_3322, string, f19 + 6.0f, f + 7.5f, 0.74f, this.pal.text(), !bl6);
                if (setting instanceof EnumSetting) {
                    Icons.draw(class_3322, Icons.Icon.CHEVRON, Math.round(f3 - 12.0f), Math.round(f + 7.0f), 8, this.c(this.pal.muted()));
                }
            }
            this.hit(Kind.SETTING, n - 4, f, n2 + 8, f7, setting, 0);
            if (setting instanceof ColorSetting) {
                this.hit(Kind.HEX, this.hexX, f + 3.0f, this.hexW, 16.0f, setting, 0);
            }
        }
    }

    private void drawPicker(class_332 class_3322, ColorSetting colorSetting, int n, float f, int n2, float f2) {
        float f3 = this.opacity;
        this.opacity = f3 * f2;
        float[] fArray = colorSetting.hsv();
        int n3 = 60;
        int n4 = n + 4;
        int n5 = Math.round(f + 26.0f);
        ColorWheel.draw(class_3322, n4, n5, n3, fArray[2], this.opacity);
        double d = (double)fArray[0] * Math.PI * 2.0;
        double d2 = (double)fArray[1] * ((double)n3 / 2.0 - 1.0);
        int n6 = n4 + n3 / 2 + (int)Math.round(Math.cos(d) * d2);
        int n7 = n5 + n3 / 2 + (int)Math.round(Math.sin(d) * d2);
        Smooth.circle(class_3322, n6, n7, 4, this.c(-1));
        Smooth.circle(class_3322, n6, n7, 3, this.c(0xFF000000 | Color.fromHsv(fArray[0], fArray[1], 1.0f, 255).packed()));
        if (f2 > 0.95f) {
            this.hit(Kind.WHEEL, n4, n5, n3, n3, colorSetting, 0);
        }
        int n8 = n4 + n3 + 12;
        int n9 = n + n2 - 4 - n8;
        for (int i = 0; i < 2; ++i) {
            int n10 = n5 + 12 + i * 26;
            int n11 = i == 0 ? -16777216 : ((Color)colorSetting.get()).packed() & 0xFFFFFF;
            int n12 = 0xFF000000 | (i == 0 ? Color.fromHsv(fArray[0], fArray[1], 1.0f, 255).packed() : ((Color)colorSetting.get()).packed());
            this.text(class_3322, i == 0 ? "Brightness" : "Alpha", n8, n10 - 10, 0.62f, this.pal.muted(), false);
            Smooth.horizontalGradient(class_3322, n8 + 3, n10, n8 + n9 - 3, n10 + 6, this.c(n11), this.c(n12));
            Smooth.rect(class_3322, n8, n10, 6, 6, 3, this.c(n11));
            Smooth.rect(class_3322, n8 + n9 - 6, n10, 6, 6, 3, this.c(n12));
            float f4 = i == 0 ? fArray[2] : (float)((Color)colorSetting.get()).a() / 255.0f;
            Smooth.circle(class_3322, n8 + Math.round((float)n9 * f4), n10 + 3, 5, this.c(this.pal.text()));
            if (!(f2 > 0.95f)) continue;
            this.hit(i == 0 ? Kind.BRIGHTNESS : Kind.ALPHA, n8 - 4, n10 - 4, n9 + 8, 14.0f, colorSetting, i);
        }
        this.opacity = f3;
    }

    private void drawBind(class_332 class_3322, int n, float f, int n2, int n3, int n4) {
        boolean bl = n3 >= n - 4 && n3 < n + n2 + 4 && (float)n4 >= f && (float)n4 < f + 20.0f;
        float f2 = this.anim("bindRow", this.module, bl || this.binding, 12.0f);
        if (f2 > 0.01f) {
            this.rect(class_3322, n - 4, f, n2 + 8, 20.0f, 7, MenuKit.alpha(this.pal.hover(), f2));
        }
        this.text(class_3322, "Keybind", n, f + 6.0f, 0.8f, this.pal.text(), true);
        String string = this.binding ? "Press a key..." : MenuKit.keyName(this.module.getKey());
        float f3 = Math.min((float)n2 * 0.5f, MenuKit.width(string, 0.74f, true) + 14.0f);
        int n5 = this.accent();
        this.rect(class_3322, (float)(n + n2) - f3, f + 2.0f, f3, 16.0f, 6, this.binding ? MenuKit.withAlpha(n5, 80) : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), f2));
        this.outline(class_3322, (float)(n + n2) - f3, f + 2.0f, f3, 16.0f, 6, this.binding ? MenuKit.withAlpha(n5, 208) : this.pal.line());
        this.text(class_3322, MenuKit.fit(string, f3 - 10.0f, 0.74f, true), (float)(n + n2) - f3 + 7.0f, f + 6.5f, 0.74f, this.pal.text(), true);
        this.hit(Kind.BIND, n - 4, f, n2 + 8, 20.0f, this.module, 0);
        if (bl) {
            this.hover("bind", "Click, then press a key. Escape or Delete removes the bind.");
        }
    }

    private float configHeight(int n) {
        return 368.0f + (float)MenuKit.wrap("Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.", n - 20, 0.6f, false).size() * 9.0f + 8.0f;
    }

    private void sectionHeader(class_332 class_3322, String string, int n, float f) {
        this.text(class_3322, string, n + 10, f + 2.0f, 0.56f, this.pal.muted(), false);
    }

    private void group(class_332 class_3322, int n, float f, int n2, float f2) {
        this.rect(class_3322, n, f, n2, f2, 10, 1025252382);
        this.rect(class_3322, n, f, n2, f2, 10, 0xFFFFFFF);
    }

    private float drawConfigs(class_332 class_3322, int n, float f, int n2, int n3, int n4) {
        float f2;
        int n5;
        float f3;
        float f4;
        float f5;
        Module module = this.module;
        int n6 = 0;
        int n7 = Theme.accent();
        int n8 = -13577896;
        int n9 = -47814;
        float f6 = f;
        this.sectionHeader(class_3322, "MY CONFIGS", n, f6);
        float f7 = 26.0f;
        this.group(class_3322, n, f6 += 12.0f, n2, f7 * 5.0f);
        for (int i = 0; i < 5; ++i) {
            float f8;
            f5 = f6 + (float)i * f7;
            boolean bl = n3 >= n && n3 < n + n2 && (float)n4 >= f5 && (float)n4 < f5 + f7;
            f4 = this.anim("cslot", i, bl, 12.0f);
            if (f4 > 0.01f) {
                this.rect(class_3322, n + 2, f5 + 1.0f, n2 - 4, f7 - 2.0f, 8, MenuKit.withAlpha(0xFFFFFF, Math.round(18.0f * f4)));
            }
            if ((f3 = this.press("cslot" + i)) > 0.0f) {
                this.rect(class_3322, n + 2, f5 + 1.0f, n2 - 4, f7 - 2.0f, 8, MenuKit.withAlpha(0xFFFFFF, Math.round(40.0f * f3)));
            }
            boolean bl2 = ConfigSlots.active() == i;
            boolean bl3 = ConfigSlots.empty(i);
            n5 = bl2 ? n8 : (bl3 ? -10263706 : n7);
            this.rect(class_3322, n + 9, f5 + 6.0f, 14.0f, 14.0f, 4, n5);
            Icons.draw(class_3322, bl3 ? Icons.Icon.PLUS : Icons.Icon.COLUMNS, n + 12, Math.round(f5 + 9.0f), 8, this.c(-1));
            f2 = n + 31;
            if (this.renaming && i == n6) {
                f8 = Math.min(170, n2 - 90);
                this.rect(class_3322, f2 - 3.0f, f5 + 3.0f, f8, 12.0f, 4, 0x33FFFFFF);
                this.text(class_3322, MenuKit.tail(this.renameBuffer, f8 - 10.0f, 0.72f, false) + "|", f2, f5 + 5.0f, 0.72f, this.pal.text(), false);
            } else {
                this.text(class_3322, MenuKit.fit(ConfigSlots.name(i), n2 - 110, 0.72f, false), f2, f5 + 4.5f, 0.72f, bl3 ? this.pal.muted() : this.pal.text(), false);
            }
            this.text(class_3322, MenuKit.fit(null, n2 - 110, 0.58f, false), f2, f5 + 15.5f, 0.58f, this.pal.muted(), false);
            f8 = n + n2 - 12;
            if (i == n6) {
                int n10 = this.c(n7);
                Smooth.polyline(class_3322, new float[]{f8 - 9.0f, f8 - 5.5f, f8 + 1.0f}, new float[]{f5 + 13.0f, f5 + 16.5f, f5 + 9.5f}, new float[]{1.6f, 1.6f, 1.6f}, new int[]{n10, n10, n10}, 3);
                f8 -= 18.0f;
            }
            if (bl2) {
                float f9 = MenuKit.width("In use", 0.62f, false);
                this.text(class_3322, "In use", f8 - f9, f5 + 9.5f, 0.62f, n8, false);
            }
            if (i < 4) {
                this.rect(class_3322, f2, f5 + f7 - 1.0f, (float)(n + n2) - f2, 1.0f, 0, 0x1FFFFFFF);
            }
            this.hit(Kind.CONFIG_SLOT, n, f5, n2, f7, null, i);
            if (!bl) continue;
            this.hover("cslot" + i, "Tap to select this config. Double tap to rename it.");
        }
        this.sectionHeader(class_3322, "IMPORT", n, f6 += f7 * 5.0f + 14.0f);
        this.group(class_3322, n, f6 += 12.0f, n2, 24.0f);
        float f10 = MenuKit.width("Import", 0.66f, true) + 20.0f;
        f5 = (float)n2 - f10;
        String string = this.codeText.length() > 60 ? this.codeText.length() + " characters pasted" : MenuKit.tail(this.codeText, f5 - 20.0f, 0.66f, false);
        this.text(class_3322, (String)(this.codeText.isEmpty() ? MenuKit.fit("Paste a code, or leave empty to use the clipboard", f5 - 20.0f, 0.66f, false) : string), n + 10, f6 + 8.0f, 0.66f, this.codeText.isEmpty() ? this.pal.muted() : this.pal.text(), false);
        if (this.typingCode) {
            f4 = (float)(0.5 + 0.5 * Math.cos((double)System.currentTimeMillis() / 530.0 * Math.PI));
            f3 = (float)(n + 11) + (this.codeText.isEmpty() ? 0.0f : MenuKit.width(string, 0.66f, false));
            this.rect(class_3322, f3, f6 + 6.0f, 1.0f, 11.0f, 0, MenuKit.withAlpha(n7, Math.round(255.0f * f4)));
        }
        this.hit(Kind.CONFIG_CODE, n, f6, f5, 24.0f, null, 0);
        this.actionText(class_3322, "Import", (float)n + f5, f6, f10, 24.0f, 5, n7, true, n3, n4);
        this.sectionHeader(class_3322, "ACTIONS", n, f6 += 38.0f);
        f4 = 22.0f;
        this.group(class_3322, n, f6 += 12.0f, n2, f4 * 5.0f);
        boolean bl = false;
        String[] stringArray = new String[]{"Save to This Config", "Load This Config", "Share Code", this.renaming ? "Done Renaming" : "Rename", bl ? "Tap Again to Delete" : "Delete Config"};
        int[] nArray = new int[]{0, 1, 2, 3, 4};
        for (n5 = 0; n5 < 5; ++n5) {
            f2 = f6 + (float)n5 * f4;
            this.actionText(class_3322, stringArray[n5], n, f2, n2, f4, nArray[n5], n5 == 4 ? n9 : n7, false, n3, n4);
            if (n5 >= 4) continue;
            this.rect(class_3322, n + 10, f2 + f4 - 1.0f, n2 - 10, 1.0f, 0, 0x1FFFFFFF);
        }
        this.drawSetting(class_3322, null, n, f6 += f4 * 5.0f + 12.0f, n2, n3, n4);
        f6 += 26.0f;
        for (String string2 : MenuKit.wrap("Imported configs never change Auction Sniper, Auto Sell or Panic Order, because they send commands.", n2 - 20, 0.6f, false)) {
            this.text(class_3322, string2, n + 10, f6, 0.6f, this.pal.faint(), false);
            f6 += 9.0f;
        }
        return f6 + 8.0f;
    }

    private void actionText(class_332 class_3322, String string, float f, float f2, float f3, float f4, int n, int n2, boolean bl, int n3, int n4) {
        float f5;
        boolean bl2 = (float)n3 >= f && (float)n3 < f + f3 && (float)n4 >= f2 && (float)n4 < f2 + f4;
        float f6 = this.anim("caction", n, bl2, 12.0f);
        if (f6 > 0.01f) {
            this.rect(class_3322, f + 2.0f, f2 + 1.0f, f3 - 4.0f, f4 - 2.0f, 8, MenuKit.withAlpha(0xFFFFFF, Math.round(16.0f * f6)));
        }
        if ((f5 = this.press("caction" + n)) > 0.0f) {
            this.rect(class_3322, f + 2.0f, f2 + 1.0f, f3 - 4.0f, f4 - 2.0f, 8, MenuKit.withAlpha(0xFFFFFF, Math.round(40.0f * f5)));
        }
        String string2 = MenuKit.fit(string, f3 - 16.0f, 0.68f, bl);
        float f7 = MenuKit.width(string2, 0.68f, bl);
        float f8 = bl ? f + (f3 - f7) / 2.0f : f + 10.0f;
        this.text(class_3322, string2, f8, f2 + (f4 - 7.0f) / 2.0f, 0.68f, MenuKit.lerp(n2, -1, 0.25f * f6), bl);
        this.hit(Kind.CONFIG_ACTION, f, f2, f3, f4, null, n);
        if (bl2) {
            this.hover("caction" + n, (String)null[n]);
        }
    }

    /*
     * Enabled aggressive block sorting
     */
    private void configButton(class_332 class_3322, String string, float f, float f2, float f3, float f4, int n, int n2, int n3) {
        float f5;
        boolean bl = (float)n2 >= f && (float)n2 < f + f3 && (float)n3 >= f2 && (float)n3 < f2 + f4;
        float f6 = this.anim("caction", n, bl, 12.0f);
        Module module = this.module;
        if (n == 4) {
        }
        boolean bl2 = false;
        boolean bl3 = bl2;
        boolean bl4 = n == 1;
        int n4 = this.accent();
        int n5 = bl3 ? -47814 : (bl4 ? n4 : MenuKit.lerp(this.pal.soft(), this.pal.softHover(), f6));
        this.rect(class_3322, f, f2, f3, f4, 7, n5);
        if ((bl3 || bl4) && f6 > 0.01f) {
            this.rect(class_3322, f, f2, f3, f4, 7, MenuKit.withAlpha(0xFFFFFF, Math.round(36.0f * f6)));
        }
        if ((f5 = this.press("caction" + n)) > 0.0f) {
            this.rect(class_3322, f, f2, f3, f4, 7, MenuKit.withAlpha(0xFFFFFF, Math.round(50.0f * f5)));
        }
        String string2 = MenuKit.fit(bl3 ? "Sure?" : string, f3 - 6.0f, 0.62f, true);
        MenuKit.centered(class_3322, string2, f + f3 / 2.0f, f2 + (f4 - 6.0f) / 2.0f, 0.62f, this.c(bl4 || bl3 ? -1 : (n == 4 ? -47814 : this.pal.text())), true);
        this.hit(Kind.CONFIG_ACTION, f, f2, f3, f4, null, n);
        if (bl) {
            this.hover("caction" + n, (String)null[n]);
        }
    }

    private void startRename() {
        this.renaming = true;
        this.renameBuffer = ConfigSlots.name(0);
        this.typingCode = false;
    }

    private void commitRename() {
        this.renaming = false;
        Module module = this.module;
        if (false) {
            Module module2 = module;
        }
    }

    private void configAction(int n) {
        Module module = this.module;
        if (false) {
            Module module2 = module;
            if (n == 3) {
                if (this.renaming) {
                    this.commitRename();
                } else {
                    this.startRename();
                }
            } else {
                if (n == 5) {
                    this.codeText = "";
                    this.typingCode = false;
                }
                SoberClient.CONFIG.save();
            }
        }
    }

    void commit() {
        if (this.editing != null) {
            this.commitEdit();
        }
        if (this.renaming) {
            this.commitRename();
        }
        this.binding = false;
        this.keyBinding = null;
        this.typingCode = false;
        this.dragging = null;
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

    boolean click(double d, double d2, int n, boolean bl) {
        Hit hit;
        if (this.module instanceof ConfigPanel) {
            return ConfigPanel.click(d, d2, n, bl);
        }
        Hit hit2 = hit = this.contains(d, d2) ? this.hitAt(d, d2) : null;
        if (this.editing != null && (hit == null || hit.target() != this.editing)) {
            this.commitEdit();
        }
        if (this.binding && (hit == null || hit.kind() != Kind.BIND)) {
            this.binding = false;
        }
        if (this.keyBinding != null && (hit == null || hit.target() != this.keyBinding)) {
            this.keyBinding = null;
        }
        if (this.renaming && (hit == null || hit.kind() != Kind.CONFIG_ACTION || hit.index() != 3)) {
            this.commitRename();
        }
        if (hit == null || hit.kind() != Kind.CONFIG_CODE) {
            this.typingCode = false;
        }
        if (!this.contains(d, d2)) {
            return false;
        }
        if (hit == null) {
            return true;
        }
        switch (hit.kind().ordinal()) {
            case 0: {
                this.clickSetting(hit, d, n);
                break;
            }
            case 1: {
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
                break;
            }
            case 2: {
                MenuKit.selectPreset((Module)hit.target(), hit.index());
                UiSounds.click();
                SoberClient.CONFIG.save();
                break;
            }
            case 3: {
                this.pressedAt.put("status" + hit.index(), System.nanoTime());
                UiSounds.click();
                MenuKit.openLink((String)hit.target());
                break;
            }
            case 4: {
                this.binding = !this.binding;
                UiSounds.click();
                break;
            }
            case 5: 
            case 6: 
            case 7: {
                this.dragging = hit;
                this.updateDrag(hit, d, d2);
                break;
            }
            case 8: {
                hit.index();
                this.pressedAt.put("cslot" + hit.index(), System.nanoTime());
                UiSounds.click();
                if (bl) {
                    this.startRename();
                }
                SoberClient.CONFIG.save();
                break;
            }
            case 9: {
                this.pressedAt.put("caction" + hit.index(), System.nanoTime());
                UiSounds.click();
                this.configAction(hit.index());
                break;
            }
            case 10: {
                this.typingCode = true;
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
                this.client.method_1507((class_437)new BlockPickerScreen(this.host, blockListSetting));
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
            float f = hit.x() + 4.0f;
            float f2 = hit.w() - 8.0f;
            double d3 = Math.max(0.0, Math.min(1.0, (d - (double)f) / (double)f2));
            intSetting.set((int)Math.round((double)intSetting.min + d3 * (double)(intSetting.max - intSetting.min)));
        } else {
            object = hit.target();
            if (object instanceof ColorSetting) {
                ColorSetting colorSetting = (ColorSetting)object;
                if (hit.kind() == Kind.WHEEL) {
                    object = ColorWheel.pick(d, d2, Math.round(hit.x()), Math.round(hit.y()), Math.round(hit.w()));
                    float f = colorSetting.hsv()[2];
                    colorSetting.setHsv((float)object[0], (float)object[1], f < 0.05f ? 1.0f : f);
                } else {
                    double d4 = Math.max(0.0, Math.min(1.0, (d - (double)(hit.x() + 4.0f)) / (double)(hit.w() - 8.0f)));
                    if (hit.kind() == Kind.BRIGHTNESS) {
                        float[] fArray = colorSetting.hsv();
                        colorSetting.setHsv(fArray[0], fArray[1], (float)d4);
                    } else {
                        colorSetting.setAlpha((int)Math.round(d4 * 255.0));
                    }
                }
            }
        }
    }

    boolean drag(double d, double d2) {
        if (this.dragging == null) {
            return false;
        }
        this.updateDrag(this.dragging, d, d2);
        return true;
    }

    boolean release() {
        if (this.dragging == null) {
            return false;
        }
        this.dragging = null;
        SoberClient.CONFIG.save();
        return true;
    }

    boolean scroll(double d, double d2, double d3, boolean bl, boolean bl2) {
        if (this.contains(d, d2) && this.module != null) {
            Object object;
            int n = d3 > 0.0 ? 1 : -1;
            Hit hit = this.hitAt(d, d2);
            if (bl && hit != null && (object = hit.target()) instanceof IntSetting) {
                IntSetting intSetting = (IntSetting)object;
                intSetting.set((Integer)intSetting.get() + n * (bl2 ? 10 : 1));
                return true;
            }
            this.scrollTarget = Math.max(0.0f, Math.min(Math.max(0.0f, this.content - this.view), this.scrollTarget - (float)n * 34.0f));
            return true;
        }
        return false;
    }

    boolean key(class_11908 class_119082) {
        if (this.module instanceof ConfigPanel) {
            return ConfigPanel.key(class_119082);
        }
        int n = class_119082.comp_4795();
        if (this.binding && this.module != null) {
            this.module.setKey(n != 256 && n != 259 && n != 261 ? n : -1);
            UiSounds.keybind(this.module.getKey() >= 0);
            this.binding = false;
            this.swallowUntil = System.currentTimeMillis() + 150L;
            SoberClient.CONFIG.save();
            return true;
        }
        if (this.keyBinding == null) {
            if (this.renaming) {
                switch (n) {
                    case 86: {
                        if (!class_119082.method_75377()) break;
                        String string = this.renameBuffer + this.client.field_1774.method_1460().replace("\n", "").replace("\r", "");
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
            if (this.typingCode) {
                switch (n) {
                    case 86: {
                        if (!class_119082.method_75377()) break;
                        String string = this.codeText + this.client.field_1774.method_1460().replace("\r", "").replace('\n', ' ').replace('\t', ' ');
                        this.codeText = string.length() > 200000 ? string.substring(0, 200000) : string;
                        break;
                    }
                    case 256: {
                        this.typingCode = false;
                        break;
                    }
                    case 257: 
                    case 335: {
                        this.configAction(5);
                        break;
                    }
                    case 259: {
                        if (this.codeText.isEmpty()) break;
                        this.codeText = this.codeText.substring(0, this.codeText.length() - 1);
                    }
                }
                return true;
            }
            if (this.editing != null) {
                switch (n) {
                    case 86: {
                        if (!class_119082.method_75377()) break;
                        this.editBuffer = this.editBuffer + this.client.field_1774.method_1460().replace("\n", "").replace("\r", "");
                        break;
                    }
                    case 256: 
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
            return false;
        }
        if (n != 256) {
            this.keyBinding.bind(n != 259 && n != 261 ? n : -1);
        }
        UiSounds.keybind((Integer)this.keyBinding.get() >= 0);
        this.keyBinding = null;
        this.swallowUntil = System.currentTimeMillis() + 150L;
        SoberClient.CONFIG.save();
        return true;
    }

    boolean typed(class_11905 class_119052) {
        if (this.module instanceof ConfigPanel) {
            return ConfigPanel.typed(class_119052);
        }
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
        if (this.typingCode) {
            if (this.codeText.length() < 200000) {
                this.codeText = this.codeText + class_119052.method_74226();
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
        return this.binding || this.keyBinding != null;
    }

    record Palette(boolean dark, int text, int muted, int faint, int soft, int softHover, int line, int lineHover, int track, int hover, int knob, int toggleOff, int toggleOn, boolean glow, int accent) {
    }

    private record Key(String tag, Object target) {
    }

    private record Hit(Kind kind, float x, float y, float w, float h, Object target, int index) {
        boolean contains(double d, double d2) {
            return d >= (double)this.x && d2 >= (double)this.y && d < (double)(this.x + this.w) && d2 < (double)(this.y + this.h);
        }
    }

    private static enum Kind {
        SETTING,
        HEX,
        PRESET,
        STATUS,
        BIND,
        WHEEL,
        BRIGHTNESS,
        ALPHA,
        CONFIG_SLOT,
        CONFIG_ACTION,
        CONFIG_CODE;

    }
}

