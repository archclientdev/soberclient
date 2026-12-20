/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_10799
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_3675
 *  net.minecraft.class_437
 *  org.joml.Matrix3x2fStack
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.Avatars;
import dev.sober.gui.ConfigPanel;
import dev.sober.gui.CrispText;
import dev.sober.gui.Drift;
import dev.sober.gui.DropdownScreen;
import dev.sober.gui.ExactImage;
import dev.sober.gui.Icons;
import dev.sober.gui.LivePalette;
import dev.sober.gui.MenuKit;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.ModuleIcons;
import dev.sober.gui.SettingsPane;
import dev.sober.gui.Silver;
import dev.sober.gui.SkinTab;
import dev.sober.gui.Smooth;
import dev.sober.gui.Theme;
import dev.sober.gui.UiSounds;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.Setting;
import dusk.bridge.Addons;
import dusk.gifts.PackLoot;
import dusk.gifts.Packs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1041;
import net.minecraft.class_10799;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import org.joml.Matrix3x2fStack;

public final class PanelScreen
extends class_437 {
    private static final ExactImage WORDMARK = new ExactImage("textures/brand/lockup.png");
    private static final Category[] SIDEBAR = new Category[]{Category.COMBAT, Category.MOVEMENT, Category.BASE_FINDING, Category.DONUT, Category.VISUALS, Category.EMODES, Category.CLIENT, Category.PACKS};
    private static final int TOP_H = 30;
    private static final int CARD_H = 26;
    private static final int GAP = 5;
    private static final int SEARCH_W = 170;
    private static final int FOOTER_H = 16;
    private static final int MIN_W = 380;
    private static final int MIN_H = 250;
    private static final int GRIP = 12;
    private static final String HINT = "Left click toggles  \u00b7  Right click opens settings  \u00b7  Middle click binds a key";
    private static final float NAME_EM = 7.6f;
    private static final float SMALL_EM = 6.4f;
    private static final float TAB_EM = 7.2f;
    private static final SettingsPane.Palette PALETTE = new SettingsPane.Palette(true, -1, -1712591883, 1307306997, 0x1FFFFFFF, 0x33FFFFFF, 0x26FFFFFF, 0x47FFFFFF, 1551399040, 0x14FFFFFF, -1, 1551399040, -13318311, false, -16087809);
    private static Tab tab = Tab.MODULES;
    private static Category category = Category.VISUALS;
    private static boolean acUnlocked;
    private final List<Hit> hits = new ArrayList<Hit>();
    private final Map<Key, Float> animations = new HashMap<Key, Float>();
    private final SettingsPane pane = new SettingsPane(this);
    private final SkinTab skins = new SkinTab();
    private Module selected;
    private Module binding;
    private String search = "";
    private float scroll;
    private float scrollTarget;
    private float content;
    private float view;
    private long lastFrame = System.nanoTime();
    private long swallowUntil;
    private float delta;
    private float open;
    private float alpha;
    private boolean closing;
    private int wx;
    private int wy;
    private int ww;
    private int wh;
    private int gridX;
    private int gridY;
    private int gridW;
    private int gridH;
    private float z = 1.0f;
    private int vw;
    private int vh;
    private boolean resizing;
    private double resizeX;
    private double resizeY;
    private int resizeW;
    private int resizeH;
    private String tooltip;
    private float tabPillX = -1.0f;
    private float tabPillW;
    private float catPill = -1.0f;
    private String listKey = "";
    private long listTime = System.nanoTime();
    private static final int BLUE = -16087809;
    private static final int GREEN = -13318311;
    private static final int LABEL2 = -1712591883;
    private static final int LABEL3 = 1307306997;
    private static final int SWITCH_OFF = 1551399040;
    private static final String SEMI = "inter-bold.ttf";
    private static final String MED = "inter-regular.ttf";
    private static final String BOLD = "inter-bold.ttf";
    private static final String REG = "inter-regular.ttf";
    private static final int SIDE_X = 8;
    private static final int SIDE_PANEL_W = 138;
    private static final int SIDE_PILL_W = 122;
    private static final int CONTENT_X = 160;
    private static final int RIGHT = 14;
    private static final int BAR_Y = 13;
    private static final int BAR_H = 24;
    private static final int LIST_TOP = 70;
    private static final int ROW = 24;
    private static final ExactImage MARK;

    public PanelScreen() {
        super((class_2561)class_2561.method_43470((String)"SoberClient"));
        this.pane.palette(PALETTE);
    }

    private static MenuOptions options() {
        return SoberClient.MODULES.get(MenuOptions.class);
    }

    public void openSettings(Module module) {
        tab = Tab.MODULES;
        this.selected = module;
        this.pane.show(module);
    }

    public static PanelScreen openSkins() {
        PanelScreen panelScreen = new PanelScreen();
        panelScreen.switchTab(Tab.SKINS);
        return panelScreen;
    }

    public void openConfigsTab() {
        this.switchTab(Tab.CONFIGS);
    }

    public void openSettingsTab() {
        this.switchTab(Tab.SETTINGS);
    }

    public boolean method_25421() {
        return false;
    }

    protected void method_25426() {
        this.layout();
        if (tab != Tab.MODULES) {
            this.pane.show(PanelScreen.tabModule(tab));
        } else if (this.selected != null) {
            this.pane.show(this.selected);
        }
    }

    private void layout() {
        MenuOptions menuOptions = PanelScreen.options();
        float f = Math.max(0.5f, Math.min((float)this.field_22789 / 538.0f, (float)this.field_22790 / 258.0f));
        Math.max(0.5f, Math.min((float)menuOptions.panelScale.get().intValue() / 100.0f, f));
        this.z = Silver.scale(this.field_22789, this.field_22790);
        this.vw = Math.round((float)this.field_22789 / this.z);
        this.vh = Math.round((float)this.field_22790 / this.z);
        this.ww = Math.min(Math.clamp((long)Math.round((float)(this.vw * menuOptions.panelWidth.get()) / 100.0f), Math.min(530, this.vw - 8), this.vw - 8), 560);
        this.wh = Math.min(Math.clamp((long)Math.round((float)(this.vh * menuOptions.panelHeight.get()) / 100.0f), Math.min(250, this.vh - 8), this.vh - 8), 252);
        this.wx = (this.vw - this.ww) / 2;
        this.wy = (this.vh - this.wh) / 2;
    }

    public void method_25419() {
        if (!this.closing) {
            this.pane.commit();
            this.binding = null;
            this.closing = true;
            UiSounds.close();
        }
    }

    public void method_25432() {
        SoberClient.CONFIG.save();
    }

    private static Module tabModule(Tab tab) {
        if (tab == Tab.CONFIGS) {
            return ConfigPanel.INSTANCE;
        }
        return switch (tab.ordinal()) {
            case 2 -> SoberClient.MODULES.get(Module.class);
            case 3 -> SoberClient.MODULES.get(Module.class);
            case 4 -> SoberClient.MODULES.get(MenuOptions.class);
            default -> null;
        };
    }

    private void switchTab(Tab tab) {
        ConfigPanel.reset();
        Packs.reset();
        PanelScreen.tab = tab;
        this.selected = null;
        this.binding = null;
        this.scrollTarget = 0.0f;
        this.scroll = 0.0f;
        this.pane.show(PanelScreen.tabModule(tab));
        if (tab == Tab.SKINS) {
            this.skins.reset();
        }
    }

    private float anim(String string, Object object, boolean bl, float f) {
        Key key = new Key(string, object);
        float f2 = MenuKit.approach(this.animations.getOrDefault(key, Float.valueOf(bl ? 1.0f : 0.0f)).floatValue(), bl ? 1.0f : 0.0f, f, this.delta);
        this.animations.put(key, Float.valueOf(f2));
        return f2;
    }

    private int c(int n) {
        return MenuKit.alpha(n, this.alpha);
    }

    private void text(class_332 class_3322, String string, String string2, float f, float f2, float f3, int n) {
        CrispText.draw(class_3322, string, string2, f, f2, f3, 0.0f, this.c(n));
    }

    private static float width(String string, String string2, float f) {
        return CrispText.width(string, string2, f, 0.0f);
    }

    private static String fit(String string, String string2, float f, float f2) {
        if (string != null && !(f < 8.0f)) {
            if (PanelScreen.width(string, string2, f2) <= f) {
                return string;
            }
            String string3 = string;
            while (string3.length() > 1 && PanelScreen.width(string3 + "...", string2, f2) > f) {
                string3 = string3.substring(0, string3.length() - 1);
            }
            return string3.stripTrailing() + "...";
        }
        return "";
    }

    private void hit(String string, float f, float f2, float f3, float f4, Object object) {
        this.hits.add(new Hit(string, f, f2, f3, f4, object));
    }

    private void toggle(class_332 class_3322, float f, float f2, float f3) {
        int n = Math.round(f);
        int n2 = Math.round(f2);
        Smooth.rect(class_3322, n, n2, 24, 14, 7, this.c(MenuKit.lerp(1551399040, -16152577, f3)));
        int n3 = n + 1 + Math.round(10.0f * f3);
        Smooth.shadow(class_3322, n3, n2 + 1, 12, 12, 6, 2, 1, this.c(0x66000000));
        Smooth.rect(class_3322, n3, n2 + 1, 12, 12, 6, this.c(-1));
    }

    private void chevron(class_332 class_3322, float f, float f2, int n) {
        int n2 = this.c(n);
        Smooth.polyline(class_3322, new float[]{f - 2.0f, f + 2.0f, f - 2.0f}, new float[]{f2 - 4.0f, f2, f2 + 4.0f}, new float[]{1.4f, 1.4f, 1.4f}, new int[]{n2, n2, n2}, 3);
    }

    private static boolean hasSettings(Module module) {
        if (MenuKit.opensMenu(module)) {
            return true;
        }
        for (Setting<?> setting : module.getSettings()) {
            if (!setting.isVisible()) continue;
            return true;
        }
        return false;
    }

    private void soft(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        Smooth.rect(class_3322, n, n2, n3, n4, n5, this.c(MenuKit.lerp(1031305344, 1551399040, f)));
    }

    private void glassButton(class_332 class_3322, int n, int n2, int n3, int n4, float f) {
        Smooth.frost(class_3322, n, n2, n3, n4, n4 / 2, this.alpha, 0x33FFFFFF);
        this.rim(class_3322, n, n2, n3, n4, n4 / 2);
        if (f > 0.01f) {
            Smooth.rect(class_3322, n, n2, n3, n4, n4 / 2, this.c(MenuKit.withAlpha(0xFFFFFF, Math.round(22.0f * f))));
        }
    }

    private static int active(Category category) {
        int n = 0;
        for (Module module : SoberClient.MODULES.all()) {
            if (!Addons.belongs(module, category) || !module.isActive()) continue;
            ++n;
        }
        return n;
    }

    private void lock(class_332 class_3322, float f, float f2, float f3, int n) {
        int n2;
        int n3 = Math.round(f3);
        int n4 = Math.round(f3 * 0.68f);
        int n5 = Math.round(f - (float)n3 / 2.0f);
        int n6 = Math.round(f2 - (float)n4 / 2.0f + f3 * 0.2f);
        Smooth.rect(class_3322, n5, n6, n3, n4, 1, this.c(n));
        int n7 = 11;
        float f4 = f3 * 0.3f;
        float f5 = (float)n6 - 0.5f;
        float[] fArray = new float[n7 + 2];
        float[] fArray2 = new float[n7 + 2];
        float[] fArray3 = new float[n7 + 2];
        int[] nArray = new int[n7 + 2];
        fArray[0] = f - f4;
        fArray2[0] = (float)n6 + 1.0f;
        for (n2 = 0; n2 < n7; ++n2) {
            double d = Math.PI + Math.PI * (double)n2 / (double)(n7 - 1);
            fArray[n2 + 1] = f + (float)Math.cos(d) * f4;
            fArray2[n2 + 1] = f5 + (float)Math.sin(d) * f4;
        }
        fArray[n7 + 1] = f + f4;
        fArray2[n7 + 1] = (float)n6 + 1.0f;
        for (n2 = 0; n2 < n7 + 2; ++n2) {
            fArray3[n2] = Math.max(1.0f, f3 * 0.14f);
            nArray[n2] = this.c(n);
        }
        Smooth.polyline(class_3322, fArray, fArray2, fArray3, nArray, n7 + 2);
    }

    public void method_25420(class_332 class_3322, int n, int n2, float f) {
        if (this.field_22787.field_1687 == null) {
            Silver.landscape(class_3322, this.field_22789, this.field_22790, 1.0f);
        } else {
            class_3322.method_25294(0, 0, this.field_22789, this.field_22790, MenuKit.withAlpha(0, Math.round(0.0f * this.alpha)));
        }
    }

    private void rim(class_332 class_3322, int n, int n2, int n3, int n4, int n5) {
        Smooth.outline(class_3322, n, n2, n3, n4, n5, this.c(0x21FFFFFF));
        int n6 = n + n3 / 2;
        int n7 = Math.max(2, n5);
        if (n3 > n7 * 2 + 4) {
            Smooth.horizontalGradient(class_3322, n + n7, n2, n6, n2 + 1, this.c(0xFFFFFF), this.c(0x66FFFFFF));
            Smooth.horizontalGradient(class_3322, n6, n2, n + n3 - n7, n2 + 1, this.c(0x66FFFFFF), this.c(0xFFFFFF));
        }
    }

    private static int tileColor(Category category) {
        return switch (category) {
            case Category.COMBAT -> -47814;
            case Category.MOVEMENT -> -24822;
            case Category.BASE_FINDING -> Theme.accent();
            case Category.DONUT -> -51361;
            case Category.VISUALS -> -4236558;
            case Category.CLIENT -> -7434605;
            default -> -13577896;
        };
    }

    public void method_25394(class_332 class_3322, int n, int n2, float f) {
        LivePalette.restore();
        Packs.reset();
        long l = System.nanoTime();
        this.delta = Math.min(0.06f, (float)(l - this.lastFrame) / 1.0E9f);
        this.lastFrame = l;
        this.open = MenuKit.approach(this.open, this.closing ? 0.0f : 1.0f, this.closing ? 11.0f : 6.5f, this.delta);
        if (this.closing && this.open < 0.03f) {
            this.field_22787.method_1507(null);
        } else {
            this.alpha = 1.0f - (float)Math.pow(1.0f - this.open, 3.0);
            super.method_25394(class_3322, n, n2, f);
            this.hits.clear();
            this.tooltip = null;
            this.layout();
            class_3322.method_51448().pushMatrix();
            class_3322.method_51448().scale(this.z, this.z);
            float f2 = this.open - 1.0f;
            float f3 = this.closing ? this.open : 1.0f + 2.1f * f2 * f2 * f2 + 1.1f * f2 * f2;
            float f4 = 0.9f + 0.1f * f3;
            float f5 = (float)this.wx + (float)this.ww / 2.0f;
            float f6 = (float)this.wy + (float)this.wh / 2.0f;
            class_3322.method_51448().translate(f5, f6);
            class_3322.method_51448().scale(f4, f4);
            class_3322.method_51448().translate(-f5, -f6);
            int n3 = Math.round((float)n / this.z);
            int n4 = Math.round((float)n2 / this.z);
            int n5 = 28;
            Smooth.shadow(class_3322, this.wx, this.wy, this.ww, this.wh, n5, 22, 8, this.c(-1728053248));
            Smooth.frost(class_3322, this.wx, this.wy, this.ww, this.wh, n5, this.alpha, 1880495642);
            LivePalette.glass(class_3322, this.wx, this.wy, this.ww, this.wh, this.alpha);
            Smooth.rect(class_3322, this.wx, this.wy, this.ww, this.wh, n5, this.c(0xAFFFFFF));
            this.rim(class_3322, this.wx, this.wy, this.ww, this.wh, n5);
            if (tab == Tab.MODULES) {
                this.drawSidebar(class_3322, n3, n4);
            }
            this.drawTop(class_3322, n3, n4);
            if (tab == Tab.MODULES) {
                this.drawModules(class_3322, n3, n4);
            } else if (tab == Tab.SKINS) {
                this.skins.render(class_3322, this.wx + 1, this.wy + 46, this.ww - 2, this.wh - 47, n3, n4, this.alpha, this.delta, this.z);
            } else {
                this.drawTabSettings(class_3322, n3, n4);
            }
            this.drawGrip(class_3322, n3, n4);
            String string = this.pane.tooltip();
            if (string == null || string.isEmpty()) {
                string = this.tooltip;
            }
            if (string != null && !string.isEmpty()) {
                MenuKit.tooltip(class_3322, string, n3, n4, this.vw, this.vh, this.alpha);
            }
            class_3322.method_51448().popMatrix();
        }
    }

    private boolean overGrip(double d, double d2) {
        return d >= (double)(this.wx + this.ww - 12) && d < (double)(this.wx + this.ww + 2) && d2 >= (double)(this.wy + this.wh - 12) && d2 < (double)(this.wy + this.wh + 2);
    }

    private void drawGrip(class_332 class_3322, int n, int n2) {
        float f = this.anim("grip", (Object)this, this.resizing || this.overGrip(n, n2), 8.0f);
        int n3 = this.c(MenuKit.lerp(-10724252, -723723, f));
        float f2 = (float)(this.wx + this.ww) - 3.0f;
        float f3 = (float)(this.wy + this.wh) - 3.0f;
        for (int i = 0; i < 3; ++i) {
            float f4 = 3.0f + (float)i * 3.0f;
            Smooth.polyline(class_3322, new float[]{f2 - f4, f2}, new float[]{f3, f3 - f4}, new float[]{1.0f, 1.0f}, new int[]{n3, n3}, 2);
        }
        if (this.overGrip(n, n2) && !this.resizing) {
            this.tooltip = "Drag to resize";
        }
    }

    private List<Tab> topTabs() {
        ArrayList<Tab> arrayList = new ArrayList<Tab>();
        for (Tab tab : (Tab[])LivePalette.tabs(Tab.values())) {
            arrayList.add(tab);
        }
        return arrayList;
    }

    private int contentLeft() {
        return tab == Tab.MODULES ? this.wx + 160 : this.wx + 18;
    }

    private void drawTop(class_332 class_3322, int n, int n2) {
        float f;
        float f2;
        List<Tab> list = this.topTabs();
        float f3 = this.contentLeft();
        float f4 = this.wy + 13;
        float f5 = 0.0f;
        for (Tab tab : list) {
            f5 += PanelScreen.width(tab.label, "inter-bold.ttf", 7.0f);
        }
        float f6 = (float)(this.wx + this.ww - 14 - 24) - 8.0f - f3;
        float f7 = Math.max(10.0f, Math.min(22.0f, (f6 - 6.0f - f5) / (float)Math.max(1, list.size())));
        float f8 = 6.0f;
        float f9 = f3 + 3.0f;
        float f10 = 0.0f;
        for (Tab tab : list) {
            float f11 = PanelScreen.width(tab.label, "inter-bold.ttf", 7.0f) + f7;
            if (tab == PanelScreen.tab) {
                f9 = f3 + f8 - 3.0f;
                f10 = f11;
            }
            f8 += f11;
        }
        Smooth.rect(class_3322, Math.round(f3), Math.round(f4), Math.round(f8), 24, 12, this.c(0x1FFFFFFF));
        this.rim(class_3322, Math.round(f3), Math.round(f4), Math.round(f8), 24, 12);
        if (this.tabPillX < 0.0f) {
            this.tabPillX = f9;
            this.tabPillW = f10;
        }
        this.tabPillX = MenuKit.approach(this.tabPillX, f9, 13.0f, this.delta);
        this.tabPillW = MenuKit.approach(this.tabPillW, f10, 13.0f, this.delta);
        if (this.tabPillW > 1.0f) {
            int n3 = Math.round(this.tabPillX);
            int n4 = Math.round(this.tabPillW);
            Smooth.rect(class_3322, n3, Math.round(f4 + 3.0f), n4, 18, 9, this.c(0x1AFFFFFF));
        }
        float f12 = f3 + 3.0f;
        for (Tab tab : list) {
            f2 = PanelScreen.width(tab.label, "inter-bold.ttf", 7.0f) + f7;
            boolean bl = (float)n >= f12 && (float)n < f12 + f2 && (float)n2 >= f4 && (float)n2 < f4 + 24.0f;
            float f13 = this.anim("tabOn", (Object)tab, tab == PanelScreen.tab, 8.0f);
            f = this.anim("tab", (Object)tab, bl, 8.0f);
            String string = tab == PanelScreen.tab ? "inter-bold.ttf" : "inter-regular.ttf";
            float f14 = PanelScreen.width(tab.label, string, 7.0f);
            this.text(class_3322, tab.label, string, f12 + (f2 - f14) / 2.0f, f4 + 14.6f, 7.0f, MenuKit.lerp(MenuKit.lerp(-637534209, -1, f), -1, f13));
            this.hit("tab", f12, f4, f2, 24.0f, (Object)tab);
            f12 += f2;
        }
        int n5 = this.wx + this.ww - 14 - 24;
        boolean bl = n >= n5 && n < n5 + 24 && (float)n2 >= f4 && (float)n2 < f4 + 24.0f;
        this.glassButton(class_3322, n5, Math.round(f4), 24, 24, this.anim("closeBtn", (Object)this, bl, 8.0f));
        Icons.draw(class_3322, Icons.Icon.CLOSE, n5 + 8, Math.round(f4 + 8.0f), 8, this.c(-1));
        this.hit("close", n5, f4, 24.0f, 24.0f, null);
        if (tab == Tab.MODULES) {
            boolean bl2;
            f2 = (float)n5 - 6.0f;
            float f15 = f2 - (f3 + f8 + 8.0f);
            boolean bl3 = bl2 = !this.search.isEmpty();
            if (f15 >= 90.0f) {
                f = Math.min(118.0f, f15);
                float f16 = f2 - f;
                this.glassButton(class_3322, Math.round(f16), Math.round(f4), Math.round(f), 24, bl2 ? 0.6f : 0.0f);
                Icons.draw(class_3322, Icons.Icon.SEARCH, Math.round(f16 + 9.0f), Math.round(f4 + 7.0f), 10, this.c(-1712591883));
                String string = bl2 ? PanelScreen.fit(this.search, "inter-regular.ttf", f - 32.0f, 7.0f) + (System.currentTimeMillis() / 500L % 2L == 0L ? "|" : "") : PanelScreen.fit("Search", "inter-regular.ttf", f - 30.0f, 7.0f);
                this.text(class_3322, string, "inter-regular.ttf", f16 + 24.0f, f4 + 14.8f, 7.0f, bl2 ? -1 : -1712591883);
            } else if (f15 >= 24.0f) {
                int n6 = Math.round(f2 - 24.0f);
                boolean bl4 = n >= n6 && n < n6 + 24 && (float)n2 >= f4 && (float)n2 < f4 + 24.0f;
                this.glassButton(class_3322, n6, Math.round(f4), 24, 24, bl2 ? 0.6f : this.anim("searchBtn", (Object)this, bl4, 8.0f));
                Icons.draw(class_3322, Icons.Icon.SEARCH, n6 + 7, Math.round(f4 + 7.0f), 10, this.c(bl2 ? -1 : -1712591883));
                if (bl4) {
                    this.tooltip = "Just start typing to search";
                }
            }
        }
    }

    private void drawSidebar(class_332 class_3322, int n, int n2) {
        int n3;
        int n4 = this.wx + 8;
        int n5 = this.wy + 8;
        int n6 = this.wh - 16;
        Smooth.rect(class_3322, n4, n5, 138, n6, 20, this.c(0x12FFFFFF));
        this.rim(class_3322, n4, n5, 138, n6, 20);
        float f = 15.0f;
        MARK.draw(class_3322, n4 + 13, (float)(this.wy + 13) + 12.0f - f * MARK.aspect() / 2.0f, f, this.c(-1));
        this.text(class_3322, "Modules", "inter-bold.ttf", n4 + 12, (float)this.wy + 50.0f, 5.8f, -1712591883);
        int n7 = n4 + 8;
        float f2 = (float)this.wy + 60.0f;
        float f3 = 19.0f;
        int n8 = -1;
        for (int i = 0; i < SIDEBAR.length; ++i) {
            if (SIDEBAR[i] != category) continue;
            n8 = i;
        }
        float f4 = f2 + (float)Math.max(0, n8) * f3;
        if (this.catPill < 0.0f) {
            this.catPill = f4;
        }
        this.catPill = MenuKit.approach(this.catPill, f4, 12.7f, this.delta);
        float f5 = this.anim("catPill", (Object)this, n8 >= 0 && this.search.isEmpty(), 8.0f);
        if (f5 > 0.01f) {
            Smooth.rect(class_3322, n7, Math.round(this.catPill), 122, 18, 11, this.c(MenuKit.withAlpha(Theme.accent(), Math.round(255.0f * f5))));
        }
        for (n3 = 0; n3 < SIDEBAR.length; ++n3) {
            Category category = SIDEBAR[n3];
            float f6 = f2 + (float)n3 * f3;
            boolean bl = n >= n7 && n < n7 + 122 && (float)n2 >= f6 && (float)n2 < f6 + 18.0f;
            boolean bl2 = category == PanelScreen.category && this.search.isEmpty();
            float f7 = this.anim("cat", (Object)category, bl, 8.0f);
            float f8 = this.anim("catOn", (Object)category, bl2, 8.0f);
            if (f7 > 0.01f && f8 < 0.99f) {
                Smooth.rect(class_3322, n7, Math.round(f6), 122, 18, 11, this.c(MenuKit.withAlpha(0xFFFFFF, Math.round(20.0f * f7 * (1.0f - f8)))));
            }
            Icons.draw(class_3322, PanelScreen.sidebarIcon(category), n7 + 9, Math.round(f6 + 6.0f), 10, this.c(MenuKit.lerp(-7434605, -1, f8)));
            String string = category == Category.MOVEMENT ? "AC Off" : category.title;
            this.text(class_3322, PanelScreen.fit(string, "inter-regular.ttf", 72.0f, 7.2f), "inter-regular.ttf", (float)n7 + 27.0f, f6 + 12.7f, 7.2f, -1);
            String string2 = Integer.toString(PackLoot.sidebarCount(PanelScreen.count(category), category));
            float f9 = PanelScreen.width(string2, "inter-regular.ttf", 6.6f);
            this.text(class_3322, string2, "inter-regular.ttf", (float)(n7 + 122) - 9.0f - f9, f6 + 12.7f, 6.6f, MenuKit.lerp(-1712591883, -419430401, f8));
            this.hit("cat", n7, f6, 122.0f, 19.0f, (Object)category);
        }
        n3 = n5 + n6 - 34;
        if ((float)n3 > f2 + (float)SIDEBAR.length * f3 + 6.0f) {
            class_3322.method_25294(n4 + 12, n3 - 6, n4 + 138 - 12, n3 - 5, this.c(0x26FFFFFF));
            this.drawProfile(class_3322, n4 + 12, n3 + 3, 118, 18);
        }
    }

    private void sober$originalList(class_332 class_3322, int n, int n2) {
        boolean bl;
        boolean bl2;
        int n3 = this.wx + 160;
        int n4 = this.ww - 160 - 14;
        Object object = !this.search.isEmpty() ? "\u201c" + this.search + "\u201d" : (category == Category.MOVEMENT ? "AC Off" : PanelScreen.category.title);
        this.text(class_3322, PanelScreen.fit((String)object, "inter-bold.ttf", n4 - 70, 12.0f), "inter-bold.ttf", n3, (float)this.wy + 63.0f, 12.0f, -1);
        List<Module> list = this.modules();
        int n5 = 0;
        for (Module module : list) {
            if (!module.isActive()) continue;
            ++n5;
        }
        String string = n5 + " on  \u00b7  " + list.size() + (list.size() == 1 ? " module" : " modules");
        this.text(class_3322, string, "inter-regular.ttf", (float)(n3 + n4) - PanelScreen.width(string, "inter-regular.ttf", 5.6f), (float)this.wy + 62.0f, 5.6f, -1712591883);
        int n6 = this.selected == null ? n4 : Math.round((float)n4 * 0.54f - 6.0f);
        boolean bl3 = bl2 = this.selected != null && n6 < 210;
        if (bl2) {
            n6 = 0;
        }
        this.gridX = n3;
        this.gridY = this.wy + 70;
        this.gridW = n6;
        this.gridH = this.wy + this.wh - 14 - this.gridY;
        boolean bl4 = bl = category == Category.MOVEMENT && !acUnlocked && this.search.isEmpty();
        if (bl) {
            this.drawLock(class_3322, n3, n4, n, n2);
        } else {
            if (bl2) {
                this.content = 0.0f;
                this.drawDrawer(class_3322, n3, this.gridY, n4, this.gridH, n, n2);
            } else {
                this.drawGrid(class_3322, list, n, n2);
            }
            if (this.selected != null && !bl2) {
                this.drawDrawer(class_3322, n3 + n6 + 10, this.gridY, n4 - n6 - 10, this.gridH, n, n2);
            }
        }
    }

    private void drawProfile(class_332 class_3322, int n, int n2, int n3, int n4) {
        if (this.field_22787.field_1724 != null) {
            Avatars.draw(class_3322, this.field_22787.field_1724.method_52814(), n, n2, n4);
            Smooth.outline(class_3322, n, n2, n4, n4, 5, this.c(0x1AFFFFFF));
        } else {
            Smooth.rect(class_3322, n, n2, n4, n4, n4 / 2, this.c(1551399040));
            Icons.draw(class_3322, Icons.Icon.PERSON, n + 6, n2 + 6, n4 - 12, this.c(-1));
        }
        String string = this.field_22787.method_1548() == null ? "Player" : this.field_22787.method_1548().method_1676();
        this.text(class_3322, PanelScreen.fit(string, "inter-bold.ttf", n3 - n4 - 10, 7.0f), "inter-bold.ttf", n + n4 + 7, (float)n2 + 9.5f, 7.0f, -1);
        String string2 = "Default";
        try {
            String string3;
            int n5 = ConfigPanel.active();
            if (n5 >= 0 && (string3 = ConfigPanel.title(n5)) != null && !string3.isBlank()) {
                string2 = string3;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.text(class_3322, PanelScreen.fit("Config \u00b7 " + string2, "inter-regular.ttf", n3 - n4 - 10, 5.8f), "inter-regular.ttf", n + n4 + 7, (float)n2 + 18.5f, 5.8f, -1712591883);
    }

    private List<Module> modules() {
        ArrayList<Module> arrayList = new ArrayList<Module>();
        String string = this.search.toLowerCase(Locale.ROOT).trim();
        for (Module module : SoberClient.MODULES.all()) {
            if (!string.isEmpty()) {
                if (!module.name.toLowerCase(Locale.ROOT).contains(string)) continue;
                arrayList.add(module);
                continue;
            }
            if (!Addons.belongs(module, category)) continue;
            arrayList.add(module);
        }
        return arrayList;
    }

    private static int count(Category category) {
        int n = 0;
        for (Module module : SoberClient.MODULES.all()) {
            if (!Addons.belongs(module, category)) continue;
            ++n;
        }
        return n;
    }

    private void drawGrid(class_332 class_3322, List<Module> list, int n, int n2) {
        float f;
        String string = String.valueOf((Object)category) + "|" + this.search;
        if (!string.equals(this.listKey)) {
            this.listKey = string;
            this.listTime = System.nanoTime();
        }
        float f2 = (float)(System.nanoTime() - this.listTime) / 1.0E9f;
        this.content = Drift.rows(list.size(), this.gridW) * 32;
        this.view = this.gridH;
        this.scrollTarget = Math.max(0.0f, Math.min(this.scrollTarget, Math.max(0.0f, this.content - this.view)));
        this.scroll = MenuKit.approach(this.scroll, this.scrollTarget, 10.0f, this.delta);
        if (list.isEmpty()) {
            String string2 = "No Results";
            this.text(class_3322, string2, "inter-bold.ttf", (float)this.gridX + ((float)this.gridW - PanelScreen.width(string2, "inter-bold.ttf", 9.0f)) / 2.0f, this.gridY + 40, 9.0f, -1);
            String string3 = "Check the spelling or try a new search.";
            this.text(class_3322, string3, "inter-regular.ttf", (float)this.gridX + ((float)this.gridW - PanelScreen.width(string3, "inter-regular.ttf", 6.6f)) / 2.0f, this.gridY + 52, 6.6f, -1712591883);
            return;
        }
        int n3 = Math.round(Math.min((float)this.gridH, this.content));
        Smooth.rect(class_3322, this.gridX, this.gridY, this.gridW, n3, 12, this.c(0));
        Smooth.rect(class_3322, this.gridX, this.gridY, this.gridW, n3, 12, this.c(0));
        this.rim(class_3322, this.gridX, this.gridY, this.gridW, n3, 12);
        boolean bl = n >= this.gridX && n < this.gridX + this.gridW && n2 >= this.gridY && n2 < this.gridY + n3;
        class_3322.method_44379(this.gridX, this.gridY, this.gridX + this.gridW, this.gridY + n3);
        for (int i = 0; i < list.size(); ++i) {
            Module module = list.get(i);
            f = Math.max(0.0f, Math.min(1.0f, (f2 - (float)i * 0.02f) / 0.3f));
            f = 1.0f - (1.0f - f) * (1.0f - f) * (1.0f - f);
            float f3 = (float)(this.gridY + Drift.row(i, this.gridW) * 32) - this.scroll + (1.0f - f) * 6.0f;
            if (f3 + 32.0f < (float)this.gridY || f3 > (float)(this.gridY + n3)) continue;
            boolean bl2 = Drift.hover(bl && (float)n2 >= f3 && (float)n2 < f3 + 32.0f, n, i, this.gridX, this.gridW);
            float f4 = this.alpha;
            this.alpha = f4 * f;
            this.drawCard(class_3322, module, Drift.left(this.gridX, i, this.gridW), f3, Drift.width(this.gridW), bl2, i == list.size() - 1);
            this.alpha = f4;
            float f5 = Math.max(f3, (float)this.gridY);
            float f6 = Math.min(f3 + 32.0f, (float)(this.gridY + n3));
            if (!(f6 > f5)) continue;
            this.hit("card", Drift.left(this.gridX, i, this.gridW), f5, Drift.width(this.gridW), f6 - f5, module);
        }
        class_3322.method_44380();
        if (this.content > this.view + 1.0f) {
            float f7 = (float)n3 - 12.0f;
            float f8 = Math.max(18.0f, f7 * this.view / this.content);
            f = (float)this.gridY + 6.0f + (f7 - f8) * (this.scroll / Math.max(1.0f, this.content - this.view));
            Smooth.rect(class_3322, this.gridX + this.gridW - 4, Math.round(f), 2, Math.round(f8), 1, this.c(0x59FFFFFF));
        }
    }

    private void drawCard(class_332 class_3322, Module module, float f, float f2, float f3, boolean bl, boolean bl2) {
        String string;
        boolean bl3;
        bl2 = true;
        float f4 = this.anim("card", module, bl, 12.0f);
        float f5 = this.anim("on", module, module.isActive(), 10.0f);
        float f6 = Math.max(f4, module == this.selected ? 1.0f : 0.0f);
        Silver.card(class_3322, f, f2 += 4.0f, f3, f6, f5, this.alpha);
        if (f6 > 0.01f) {
            class_3322.method_25294(Math.round(f), Math.round(f2), Math.round(f + f3), Math.round(f2 + 24.0f), this.c(MenuKit.withAlpha(0xFFFFFF, Math.round(0.0f * f6))));
        }
        if (!bl2) {
            class_3322.method_25294(Math.round(f + 33.0f), Math.round(f2 + 24.0f) - 1, Math.round(f + f3), Math.round(f2 + 24.0f), this.c(0x29FFFFFF));
        }
        float f7 = f + f3 - 12.0f - 24.0f;
        this.toggle(class_3322, f7, f2 + 5.0f, f5);
        boolean bl4 = PanelScreen.hasSettings(module);
        float f8 = f7 - 8.0f;
        if (bl4) {
            this.chevron(class_3322, f7 - 10.0f, f2 + 12.0f, MenuKit.lerp(1307306997, -1712591883, f6));
            f8 = f7 - 18.0f;
        }
        int n = 15;
        int n2 = Math.round(f + 10.0f);
        int n3 = Math.round(f2 + (float)(24 - n) / 2.0f);
        class_2960 class_29602 = ModuleIcons.of(module);
        if (class_29602 != null) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate((float)n2, (float)n3);
            matrix3x2fStack.scale((float)n / 64.0f, (float)n / 64.0f);
            class_3322.method_25293(class_10799.field_56883, class_29602, 0, 0, 0.0f, 0.0f, 64, 64, 64, 64, 64, 64, this.c(-1));
            matrix3x2fStack.popMatrix();
        } else {
            Smooth.rect(class_3322, n2, n3, n, n, 4, this.c(-14803424));
            Icons.draw(class_3322, MenuKit.icon(module), n2 + 3, n3 + 3, n - 6, this.c(-1));
        }
        float f9 = f + 10.0f + (float)n + 8.0f;
        String string2 = PanelScreen.fit(Theme.label(module.name), "inter-regular.ttf", Math.max(20.0f, f8 - f9 - 22.0f), 6.8f);
        this.text(class_3322, string2, "inter-regular.ttf", f9, f2 + 10.6f, 6.8f, -1);
        boolean bl5 = bl3 = module == this.binding;
        if (bl3 || module.getKey() >= 0) {
            string = bl3 ? "..." : MenuKit.keyName(module.getKey()).toUpperCase(Locale.ROOT);
            float f10 = Math.max(10.0f, PanelScreen.width(string, "inter-bold.ttf", 4.8f) + 7.0f);
            float f11 = f9 + PanelScreen.width(string2, "inter-regular.ttf", 6.8f) + 5.0f;
            if (f11 + f10 < f8) {
                Smooth.rect(class_3322, Math.round(f11), Math.round(f2 + 3.5f), Math.round(f10), 9, 4, this.c(bl3 ? Theme.accent() : 1551399040));
                this.text(class_3322, string, "inter-bold.ttf", f11 + (f10 - PanelScreen.width(string, "inter-bold.ttf", 4.8f)) / 2.0f, f2 + 10.0f, 4.8f, -1);
            }
        }
        if (!(string = PanelScreen.fit(module.description, "inter-regular.ttf", f8 - f9, 5.2f)).isEmpty()) {
            this.text(class_3322, string, "inter-regular.ttf", f9, f2 + 18.8f, 5.2f, -1712591883);
        }
    }

    private void drawDrawer(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        Smooth.rect(class_3322, n, n2, n3, n4, 14, this.c(0x1AFFFFFF));
        this.rim(class_3322, n, n2, n3, n4, 14);
        String string = "Done";
        float f = PanelScreen.width(string, "inter-bold.ttf", 7.4f);
        float f2 = (float)(n + n3 - 12) - f;
        boolean bl = (float)n5 >= f2 - 6.0f && (float)n5 < f2 + f + 6.0f && n6 >= n2 + 6 && n6 < n2 + 24;
        this.text(class_3322, string, "inter-bold.ttf", f2, (float)n2 + 18.0f, 7.4f, bl ? -10833665 : Theme.accent());
        this.hit("drawerClose", f2 - 6.0f, n2 + 6, f + 12.0f, 18.0f, null);
        this.text(class_3322, PanelScreen.fit(Theme.label(this.selected.name), "inter-bold.ttf", f2 - (float)n - 24.0f, 9.0f), "inter-bold.ttf", n + 12, (float)n2 + 18.0f, 9.0f, -1);
        this.text(class_3322, PanelScreen.fit(this.selected.description, "inter-regular.ttf", n3 - 24, 6.0f), "inter-regular.ttf", n + 12, (float)n2 + 30.0f, 6.0f, -1712591883);
        class_3322.method_25294(n + 12, n2 + 37, n + n3 - 12, n2 + 38, this.c(0x29FFFFFF));
        this.pane.render(class_3322, n + 8, n2 + 44, n3 - 16, n4 - 50, n5, n6, this.alpha, this.delta);
    }

    private void drawLock(class_332 class_3322, int n, int n2, int n3, int n4) {
        float f = (float)n + (float)n2 / 2.0f;
        float f2 = (float)this.gridY + Math.max(16.0f, (float)this.gridH * 0.22f);
        this.lock(class_3322, f, f2, 13.0f, -723723);
        String string = "AC Off";
        this.text(class_3322, string, "geist-semibold.ttf", f - PanelScreen.width(string, "geist-semibold.ttf", 10.0f) / 2.0f, f2 + 26.0f, 10.0f, -723723);
        String[] stringArray = new String[]{"Anticheats can easily spot these modules.", "Only use them on servers where the anticheat is off."};
        for (int i = 0; i < stringArray.length; ++i) {
            this.text(class_3322, stringArray[i], "geist-medium.ttf", f - PanelScreen.width(stringArray[i], "geist-medium.ttf", 6.8f) / 2.0f, f2 + 42.0f + (float)(i * 11), 6.8f, -7434602);
        }
        float f3 = 96.0f;
        float f4 = 20.0f;
        float f5 = f2 + 70.0f;
        float f6 = 8.0f;
        float f7 = f - f3 - f6 / 2.0f;
        float f8 = f + f6 / 2.0f;
        boolean bl = (float)n3 >= f7 && (float)n3 < f7 + f3 && (float)n4 >= f5 && (float)n4 < f5 + f4;
        boolean bl2 = (float)n3 >= f8 && (float)n3 < f8 + f3 && (float)n4 >= f5 && (float)n4 < f5 + f4;
        this.soft(class_3322, Math.round(f7), Math.round(f5), Math.round(f3), Math.round(f4), 7, this.anim("lockCancel", (Object)this, bl, 8.0f));
        Smooth.rect(class_3322, Math.round(f8), Math.round(f5), Math.round(f3), Math.round(f4), 7, this.c(MenuKit.lerp(Theme.accent(), -1, 0.25f * this.anim("lockOpen", (Object)this, bl2, 8.0f))));
        String string2 = "Cancel";
        String string3 = "Show modules";
        this.text(class_3322, string2, "geist-semibold.ttf", f7 + (f3 - PanelScreen.width(string2, "geist-semibold.ttf", 7.2f)) / 2.0f, f5 + 13.2f, 7.2f, -723723);
        this.text(class_3322, string3, "geist-semibold.ttf", f8 + (f3 - PanelScreen.width(string3, "geist-semibold.ttf", 7.2f)) / 2.0f, f5 + 13.2f, 7.2f, -1);
        this.hit("lockCancel", f7, f5, f3, f4, null);
        this.hit("lockOpen", f8, f5, f3, f4, null);
    }

    private void drawTabSettings(class_332 class_3322, int n, int n2) {
        Module module = PanelScreen.tabModule(tab);
        if (module != null) {
            int n3 = Math.min(this.ww - 60, 460);
            int n4 = this.wx + (this.ww - n3) / 2;
            int n5 = this.wy + 48;
            String string = switch (tab.ordinal()) {
                case 2 -> "HUD";
                case 3 -> "Configs";
                default -> "Themes";
            };
            String string2 = switch (tab.ordinal()) {
                case 2 -> "What your HUD shows. Open the chat to move and resize the cards.";
                case 3 -> "Save module switches in five slots. Turn off to restore your previous setup.";
                default -> "Choose a theme.";
            };
            this.text(class_3322, string, "inter-bold.ttf", n4, (float)n5 + 18.0f, 15.0f, -1);
            this.text(class_3322, PanelScreen.fit(string2, "inter-regular.ttf", n3, 6.4f), "inter-regular.ttf", n4, (float)n5 + 30.0f, 6.4f, -1712591883);
            int n6 = n5 + 37;
            int n7 = this.wy + this.wh - 14 - n6;
            Smooth.rect(class_3322, n4, n6, n3, n7, 14, this.c(1025252382));
            Smooth.rect(class_3322, n4, n6, n3, n7, 14, this.c(0xFFFFFFF));
            this.rim(class_3322, n4, n6, n3, n7, 14);
            this.pane.render(class_3322, n4 + 8, n6 + 8, n3 - 16, n7 - 16, n, n2, this.alpha, this.delta);
        }
    }

    private Hit hitAt(double d, double d2) {
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            if (!this.hits.get(i).contains(d, d2)) continue;
            return this.hits.get(i);
        }
        return null;
    }

    public boolean method_25402(class_11909 class_119092, boolean bl) {
        boolean bl2;
        if (Packs.press(this, class_119092)) {
            return true;
        }
        if (this.closing) {
            return true;
        }
        double d = class_119092.comp_4798() / (double)this.z;
        double d2 = class_119092.comp_4799() / (double)this.z;
        int n = class_119092.method_74245();
        if (n == 0 && this.overGrip(d, d2)) {
            this.resizing = true;
            this.resizeX = d;
            this.resizeY = d2;
            this.resizeW = this.ww;
            this.resizeH = this.wh;
            return true;
        }
        if (this.binding != null) {
            this.binding = null;
            return true;
        }
        boolean bl3 = bl2 = tab != Tab.MODULES && tab != Tab.SKINS || this.selected != null;
        if (bl2 && this.pane.click(d, d2, n, bl)) {
            return true;
        }
        Hit hit = this.hitAt(d, d2);
        if (hit == null) {
            if (tab == Tab.SKINS) {
                this.skins.click(d, d2, n);
            }
            return true;
        }
        switch (hit.kind()) {
            case "tab": {
                if (hit.target() != tab) {
                    this.switchTab((Tab)((Object)hit.target()));
                }
                UiSounds.click();
                break;
            }
            case "close": {
                this.method_25419();
                break;
            }
            case "style": {
                PanelScreen.options().style.set(MenuOptions.Style.Dropdown);
                SoberClient.CONFIG.save();
                UiSounds.click();
                this.pane.commit();
                this.field_22787.method_1507((class_437)new DropdownScreen());
                break;
            }
            case "cat": {
                category = PackLoot.choose((Category)((Object)hit.target()), this, category);
                this.search = "";
                this.selected = null;
                this.pane.show(null);
                this.scrollTarget = 0.0f;
                this.scroll = 0.0f;
                UiSounds.click();
                break;
            }
            case "card": {
                this.clickCard((Module)hit.target(), n);
                break;
            }
            case "drawerClose": {
                this.selected = null;
                this.pane.show(null);
                UiSounds.click();
                break;
            }
            case "lockCancel": {
                category = PackLoot.choose(Category.BASE_FINDING, this, category);
                UiSounds.click();
                break;
            }
            case "lockOpen": {
                acUnlocked = true;
                UiSounds.click();
            }
        }
        return true;
    }

    private void clickCard(Module module, int n) {
        if (n == 2) {
            this.binding = module.bindable() ? module : null;
            UiSounds.click();
        } else if (n != 1 && !MenuKit.opensMenu(module)) {
            module.toggle();
            MenuKit.touch(module);
            UiSounds.moduleToggle(module.isActive());
            SoberClient.CONFIG.save();
        } else {
            this.selected = this.selected == module ? null : module;
            this.pane.show(this.selected);
            UiSounds.click();
        }
    }

    public boolean method_25403(class_11909 class_119092, double d, double d2) {
        if (this.resizing) {
            double d3 = class_119092.comp_4798() / (double)this.z;
            double d4 = class_119092.comp_4799() / (double)this.z;
            int n = (int)Math.round((double)this.resizeW + (d3 - this.resizeX) * 2.0);
            int n2 = (int)Math.round((double)this.resizeH + (d4 - this.resizeY) * 2.0);
            PanelScreen.options().panelWidth.set(Math.round((float)Math.clamp((long)n, 380, this.vw - 8) * 100.0f / (float)this.vw));
            PanelScreen.options().panelHeight.set(Math.round((float)Math.clamp((long)n2, 250, this.vh - 8) * 100.0f / (float)this.vh));
            return true;
        }
        return tab == Tab.SKINS && this.skins.drag(class_119092.comp_4798() / (double)this.z) ? true : this.pane.drag(class_119092.comp_4798() / (double)this.z, class_119092.comp_4799() / (double)this.z) || super.method_25403(class_119092, d, d2);
    }

    public boolean method_25406(class_11909 class_119092) {
        if (this.resizing) {
            this.resizing = false;
            SoberClient.CONFIG.save();
            return true;
        }
        this.skins.release();
        return this.pane.release() || super.method_25406(class_119092);
    }

    public boolean method_25401(double d, double d2, double d3, double d4) {
        boolean bl = class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)341) || class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)345);
        boolean bl2 = class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)340);
        if (tab == Tab.SKINS) {
            this.skins.scroll(d4);
            return true;
        }
        if ((tab != Tab.MODULES || this.selected != null) && this.pane.scroll(d /= (double)this.z, d2 /= (double)this.z, d4, bl, bl2)) {
            return true;
        }
        if (bl && d4 != 0.0) {
            PanelScreen.options().panelScale.set(PanelScreen.options().panelScale.get() + (d4 > 0.0 ? 10 : -10));
            SoberClient.CONFIG.save();
            return true;
        }
        if (tab == Tab.MODULES && Silver.coord(d, this.selected, this.z) >= (double)this.gridX && Silver.coord(d, this.selected, this.z) < (double)(this.gridX + this.gridW + 6) && Silver.coord(d2, this.selected, this.z) >= (double)this.gridY && Silver.coord(d2, this.selected, this.z) < (double)(this.gridY + this.gridH)) {
            this.scrollTarget = Math.max(0.0f, Math.min(Math.max(0.0f, this.content - this.view), this.scrollTarget - (float)d4 * 32.0f));
        }
        return true;
    }

    public boolean method_25404(class_11908 class_119082) {
        if (this.closing) {
            return true;
        }
        int n = class_119082.comp_4795();
        if (this.binding == null) {
            if (tab == Tab.SKINS) {
                if (this.skins.key(n)) {
                    return true;
                }
                if (n != 256 && n != PanelScreen.options().getKey()) {
                    return super.method_25404(class_119082);
                }
                this.method_25419();
                return true;
            }
            if (this.pane.key(class_119082)) {
                return true;
            }
            if (n == 259 && !this.search.isEmpty()) {
                this.search = this.search.substring(0, this.search.length() - 1);
                UiSounds.key(0.7f);
                return true;
            }
            if (n == 256) {
                if (!this.search.isEmpty()) {
                    this.search = "";
                } else if (this.selected != null) {
                    this.selected = null;
                    this.pane.show(null);
                } else {
                    this.method_25419();
                }
                return true;
            }
            if (n == PanelScreen.options().getKey() && this.search.isEmpty() && !this.pane.typing()) {
                this.method_25419();
                return true;
            }
            return super.method_25404(class_119082);
        }
        this.binding.setKey(n != 256 && n != 259 && n != 261 ? n : -1);
        UiSounds.keybind(this.binding.getKey() >= 0);
        this.binding = null;
        this.swallowUntil = System.currentTimeMillis() + 150L;
        SoberClient.CONFIG.save();
        return true;
    }

    public boolean method_25400(class_11905 class_119052) {
        if (!this.closing && class_119052.method_74227()) {
            if (System.currentTimeMillis() < this.swallowUntil) {
                this.swallowUntil = 0L;
                return true;
            }
            if (tab == Tab.SKINS) {
                this.skins.typed(class_119052.method_74226());
                return true;
            }
            if (this.pane.typed(class_119052)) {
                return true;
            }
            if (tab != Tab.MODULES) {
                return true;
            }
            String string = class_119052.method_74226();
            if (this.search.isEmpty() && string.isBlank()) {
                return true;
            }
            if (this.search.length() < 40) {
                this.search = this.search + string;
                this.selected = null;
                this.pane.show(null);
                this.scrollTarget = 0.0f;
                this.scroll = 0.0f;
                UiSounds.key(1.0f);
            }
            return true;
        }
        return true;
    }

    static {
        MARK = new ExactImage("textures/brand/sc_mark.png");
    }

    private static Icons.Icon sidebarIcon(Category category) {
        if (category == Category.PACKS) {
            return Icons.Icon.CUBE;
        }
        return MenuKit.icon(category);
    }

    private void drawModules(class_332 class_3322, int n, int n2) {
        if (category == Category.PACKS && this.search.isEmpty()) {
            Packs.draw(this, class_3322, this.wx + 160, this.wy + 47, this.ww - 174, this.wh - 59, n, n2);
            return;
        }
        this.sober$originalList(class_3322, n, n2);
    }

    private static enum Tab {
        MODULES("Modules"),
        SKINS("3D Skins"),
        HUD("HUD"),
        CONFIGS("Configs"),
        SETTINGS("Themes");

        final String label;

        private Tab(String string2) {
            this.label = string2;
        }
    }

    private record Key(String tag, Object target) {
    }

    private record Hit(String kind, float x, float y, float w, float h, Object target) {
        boolean contains(double d, double d2) {
            return d >= (double)this.x && d2 >= (double)this.y && d < (double)(this.x + this.w) && d2 < (double)(this.y + this.h);
        }
    }
}

