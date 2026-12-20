/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_3675
 *  net.minecraft.class_437
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.Backdrop;
import dev.sober.gui.ConfigPanel;
import dev.sober.gui.Icons;
import dev.sober.gui.LivePalette;
import dev.sober.gui.MenuKit;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.MonoKit;
import dev.sober.gui.SettingsPane;
import dev.sober.gui.Silver;
import dev.sober.gui.SkinTab;
import dev.sober.gui.Smooth;
import dev.sober.gui.UiSounds;
import dev.sober.gui.UiTheme;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.Setting;
import dusk.bridge.Addons;
import dusk.gifts.PackLoot;
import dusk.gifts.Packs;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1041;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_437;

public final class GlassScreen
extends class_437 {
    private static final Category[] CATS = new Category[]{Category.COMBAT, Category.MOVEMENT, Category.BASE_FINDING, Category.DONUT, Category.VISUALS, Category.CLIENT, Category.EMODES, Category.PACKS};
    private static final int W = 372;
    private static final int H = 232;
    private static final int STRIP_W = 28;
    private static final int ROW = 28;
    private static final float SIZE = 0.92f;
    private static final float FOLLOW = 16.0f;
    private static final float PS = 0.76f;
    private static final SettingsPane.Palette PALETTE = new SettingsPane.Palette(true, -167772161, -1711276033, 0x59FFFFFF, 0x1AFFFFFF, 0x29FFFFFF, 0x1FFFFFFF, 0x3DFFFFFF, 0x2EFFFFFF, 0x14FFFFFF, -1, 0x38FFFFFF, -218103809, false, -218103809);
    public static Open openStyle = Open.SIDE;
    private static final int SIDE_W = 196;
    private static final int POP_W = 214;
    private static Tab tab = Tab.MODULES;
    private static Category category = Category.COMBAT;
    private static float targetX = Float.NaN;
    private static float targetY = Float.NaN;
    private final SettingsPane pane = new SettingsPane(this);
    private final SkinTab skins = new SkinTab();
    private final List<Hit> hits = new ArrayList<Hit>();
    private float x = Float.NaN;
    private float y;
    private float z = 1.0f;
    private float vw;
    private float vh;
    private boolean dragging;
    private double grabX;
    private double grabY;
    private Module selected;
    private Module binding;
    private String search = "";
    private float scroll;
    private float scrollTarget;
    private float content;
    private float expandH;
    private Module expandFor;
    private float open;
    private boolean closing;
    private long lastFrame = System.nanoTime();
    private float delta;
    private int listX;
    private int listY;
    private int listW;
    private int listH;
    private float sideShift;
    private float sideOpen;
    private float selectedRowTop = Float.NaN;
    private float[] popRect;

    public GlassScreen() {
        super((class_2561)class_2561.method_43470((String)"SoberClient"));
        this.pane.palette(PALETTE);
    }

    public void openSettings(Module module) {
        tab = Tab.MODULES;
        if (module != null && module.category != Category.CONFIG) {
            category = module.category;
        }
        this.search = "";
        this.select(module);
    }

    public void openSettingsTab() {
        this.switchTab(Tab.SETTINGS);
    }

    public void openConfigsTab() {
        this.switchTab(Tab.CONFIGS);
    }

    public static GlassScreen openCategory(Category category) {
        tab = Tab.MODULES;
        GlassScreen.category = category;
        return new GlassScreen();
    }

    public static GlassScreen openTab(String string) {
        GlassScreen glassScreen = new GlassScreen();
        glassScreen.switchTab(switch (string) {
            case "configs" -> Tab.CONFIGS;
            case "skins" -> Tab.SKINS;
            default -> Tab.SETTINGS;
        });
        return glassScreen;
    }

    public static GlassScreen openSkins() {
        GlassScreen glassScreen = new GlassScreen();
        glassScreen.switchTab(Tab.SKINS);
        return glassScreen;
    }

    public boolean method_25421() {
        return false;
    }

    protected void method_25426() {
        this.layout();
        if (tab != Tab.MODULES) {
            this.pane.show(GlassScreen.tabModule(tab));
        }
    }

    private void layout() {
        class_1041 class_10412 = this.field_22787.method_22683();
        float f = (float)Math.max(1.0, (double)class_10412.method_4495());
        float f2 = (float)class_10412.method_4506() / 360.0f * 0.92f;
        this.z = Math.max(0.25f, f2 / f);
        this.vw = (float)this.field_22789 / this.z;
        this.vh = (float)this.field_22790 / this.z;
        if (Float.isNaN(targetX)) {
            targetX = (this.vw - 372.0f) / 2.0f + 14.0f;
            targetY = (this.vh - 232.0f) / 2.0f - 14.0f;
        }
        targetX = GlassScreen.clamp(targetX, 42.0f, this.vw - 372.0f - 4.0f);
        targetY = GlassScreen.clamp(targetY, 4.0f, this.vh - 232.0f - 40.0f);
        if (Float.isNaN(this.x)) {
            this.x = targetX;
            this.y = targetY;
        }
    }

    private static float clamp(float f, float f2, float f3) {
        return f3 < f2 ? f2 : Math.max(f2, Math.min(f3, f));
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
        GlassScreen.tab = tab;
        this.selected = null;
        this.binding = null;
        this.scroll = 0.0f;
        this.scrollTarget = 0.0f;
        this.pane.show(GlassScreen.tabModule(tab));
        if (tab == Tab.SKINS) {
            this.skins.reset();
        }
    }

    private void select(Module module) {
        this.selected = module;
        this.pane.show(module);
        int n = this.modules().indexOf(module);
        if (n >= 0) {
            this.scrollTarget = Math.max(0.0f, (float)(n * 28));
        }
    }

    private List<Module> modules() {
        ArrayList<Module> arrayList = new ArrayList<Module>();
        String string = this.search.toLowerCase(Locale.ROOT).trim();
        for (Module module : SoberClient.MODULES.all()) {
            if (!(!string.isEmpty() ? module.name.toLowerCase(Locale.ROOT).contains(string) : Addons.belongs(module, category))) continue;
            arrayList.add(module);
        }
        return arrayList;
    }

    private int c(int n) {
        return MenuKit.alpha(n, this.alpha());
    }

    private float alpha() {
        return 1.0f - (float)Math.pow(1.0f - this.open, 3.0);
    }

    private void hit(String string, float f, float f2, float f3, float f4, Object object) {
        this.hits.add(new Hit(string, f, f2, f3, f4, object));
    }

    private void glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5) {
        float f = this.alpha();
        Smooth.shadow(class_3322, n, n2, n3, n4, n5, 20, 8, this.c(0x66000000));
        Backdrop.drawFrost(class_3322, n, n2, n3, n4, n5, f);
        Smooth.rect(class_3322, n, n2, n3, n4, n5, this.c(0x2E000000));
        if (UiTheme.colored()) {
            Smooth.rect(class_3322, n, n2, n3, n4, n5, this.c(UiTheme.argb(UiTheme.mixRgb(UiTheme.deep(), UiTheme.tint(), 0.3f), 0.5f)));
            Smooth.outline(class_3322, n, n2, n3, n4, n5, this.c(UiTheme.argb(UiTheme.accent(), 0.45f)));
        } else {
            Smooth.rect(class_3322, n, n2, n3, n4, n5, this.c(0x17FFFFFF));
            Smooth.outline(class_3322, n, n2, n3, n4, n5, this.c(0x26FFFFFF));
        }
    }

    private void renderPane(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6) {
        class_3322.method_51448().pushMatrix();
        class_3322.method_51448().scale(0.76f, 0.76f);
        this.pane.render(class_3322, Math.round((float)n / 0.76f), Math.round((float)n2 / 0.76f), Math.round((float)n3 / 0.76f), Math.round((float)n4 / 0.76f), Math.round((float)n5 / 0.76f), Math.round((float)n6 / 0.76f), this.alpha(), this.delta);
        class_3322.method_51448().popMatrix();
    }

    private static int onColor() {
        return UiTheme.colored() ? 0xF2000000 | UiTheme.mixRgb(UiTheme.accent(), 0xFFFFFF, 0.15f) : -218103809;
    }

    private void icon(class_332 class_3322, String string, int n, int n2, int n3, int n4) {
        MonoKit.iconFile(class_3322, "sc", string, n, n2, n3, this.c(n4));
    }

    public void method_25420(class_332 class_3322, int n, int n2, float f) {
        if (this.field_22787.field_1687 == null) {
            Silver.landscape(class_3322, this.field_22789, this.field_22790, 1.0f);
        } else {
            class_3322.method_25294(0, 0, this.field_22789, this.field_22790, MenuKit.withAlpha(0, Math.round(70.0f * this.alpha())));
        }
    }

    public void method_25394(class_332 class_3322, int n, int n2, float f) {
        LivePalette.restore();
        Packs.reset();
        long l = System.nanoTime();
        this.delta = Math.min(0.06f, (float)(l - this.lastFrame) / 1.0E9f);
        this.lastFrame = l;
        this.open = MenuKit.approach(this.open, this.closing ? 0.0f : 1.0f, this.closing ? 11.0f : 7.0f, this.delta);
        if (this.closing && this.open < 0.03f) {
            this.field_22787.method_1507(null);
            return;
        }
        super.method_25394(class_3322, n, n2, f);
        if (UiTheme.colored()) {
            int n3 = 0xF2000000 | UiTheme.accent();
            this.pane.palette(new SettingsPane.Palette(true, -167772161, -1711276033, 0x59FFFFFF, 0x1AFFFFFF, 0x29FFFFFF, 0x1FFFFFFF, 0x3DFFFFFF, 0x2EFFFFFF, 0x14FFFFFF, -1, 0x38FFFFFF, n3, false, n3));
        } else {
            this.pane.palette(PALETTE);
        }
        MenuOptions menuOptions = SoberClient.MODULES.get(MenuOptions.class);
        if (menuOptions != null) {
            openStyle = menuOptions.settingsOpen.get();
        }
        this.layout();
        float f2 = 1.0f - (float)Math.exp(-16.0f * this.delta);
        this.x += (targetX - this.x) * f2;
        this.y += (targetY - this.y) * f2;
        this.hits.clear();
        float f3 = (float)n / this.z;
        float f4 = (float)n2 / this.z;
        class_3322.method_51448().pushMatrix();
        class_3322.method_51448().scale(this.z, this.z);
        float f5 = 0.95f + 0.05f * this.alpha();
        float f6 = this.x + 186.0f;
        float f7 = this.y + 116.0f;
        class_3322.method_51448().translate(f6, f7);
        class_3322.method_51448().scale(f5, f5);
        class_3322.method_51448().translate(-f6, -f7);
        boolean bl = tab == Tab.MODULES && openStyle == Open.SIDE && this.selected != null && this.modules().contains(this.selected);
        this.sideOpen = MenuKit.approach(this.sideOpen, bl ? 1.0f : 0.0f, 12.0f, this.delta);
        this.sideShift = 103.0f * this.sideOpen;
        int n4 = Math.round(this.x - this.sideShift);
        int n5 = Math.round(this.y);
        this.glass(class_3322, n4, n5, 372, 232, 22);
        this.strip(class_3322, n4, n5, f3, f4);
        this.header(class_3322, n4, n5, f3, f4);
        if (tab == Tab.MODULES) {
            this.moduleList(class_3322, n4, n5, Math.round(f3), Math.round(f4));
        } else if (tab == Tab.SKINS) {
            this.skins.render(class_3322, n4 + 1, n5 + 44, 370, 187, Math.round(f3), Math.round(f4), this.alpha(), this.delta, this.z);
        } else {
            this.page(class_3322, n4, n5, Math.round(f3), Math.round(f4));
        }
        this.tabs(class_3322, n4, n5, f3, f4);
        String string = this.pane.tooltip();
        if (string != null && !string.isEmpty()) {
            MenuKit.tooltip(class_3322, string, Math.round(f3), Math.round(f4), Math.round(this.vw), Math.round(this.vh), this.alpha());
        }
        class_3322.method_51448().popMatrix();
    }

    private void strip(class_332 class_3322, int n, int n2, float f, float f2) {
        int n3 = CATS.length * 24 + 8;
        int n4 = n - 28 - 10;
        int n5 = n2 + (232 - n3) / 2;
        this.glass(class_3322, n4, n5, 28, n3, 14);
        for (int i = 0; i < CATS.length; ++i) {
            boolean bl;
            int n6 = n5 + 4 + i * 24;
            boolean bl2 = tab == Tab.MODULES && this.search.isEmpty() && CATS[i] == category;
            boolean bl3 = bl = f >= (float)n4 && f < (float)(n4 + 28) && f2 >= (float)n6 && f2 < (float)(n6 + 24);
            if (bl2) {
                Smooth.rect(class_3322, n4 + 3, n6 + 2, 22, 22, 11, this.c(0x38FFFFFF));
            } else if (bl) {
                Smooth.rect(class_3322, n4 + 3, n6 + 2, 22, 22, 11, this.c(0x17FFFFFF));
            }
            this.icon(class_3322, "cat_" + CATS[i].name().toLowerCase(Locale.ROOT), n4 + 14 - 7, n6 + 6, 14, bl2 || bl ? -1 : -1275068417);
            this.hit("cat", n4, n6, 28.0f, 24.0f, (Object)CATS[i]);
        }
    }

    private void header(class_332 class_3322, int n, int n2, float f, float f2) {
        Object object;
        int n3;
        this.hit("drag", n, n2, 372.0f, 42.0f, null);
        String string = switch (tab.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (!this.search.isEmpty()) {
                    yield "\u201c" + this.search + "\u201d";
                }
                if (category == Category.MOVEMENT) {
                    yield "AC Off";
                }
                yield GlassScreen.category.title;
            }
            case 1 -> "3D Skins";
            case 2 -> "HUD";
            case 3 -> "Configs";
            case 4 -> "Themes";
        };
        MonoKit.top(class_3322, MonoKit.fit(string, "inter-bold.ttf", 10.0f, 182.0f), "inter-bold.ttf", n + 18, n2 + 13, 10.0f, this.c(-167772161));
        if (tab == Tab.MODULES) {
            List<Module> list = this.modules();
            n3 = 0;
            for (Module module : list) {
                if (!module.isActive()) continue;
                ++n3;
            }
            object = list.size() + (list.size() == 1 ? " module" : " modules") + "  \u00b7  " + n3 + " on";
        } else {
            object = switch (tab.ordinal()) {
                case 2 -> "What your HUD shows. Open the chat to move cards.";
                case 3 -> "Save module switches in five slots. Turn off to restore your previous setup.";
                case 4 -> "Choose a theme.";
                default -> "Wear a 3D model in game.";
            };
        }
        MonoKit.top(class_3322, MonoKit.fit((String)object, "inter-regular.ttf", 4.6f, 182.0f), "inter-regular.ttf", n + 18, n2 + 27, 4.6f, this.c(-1711276033));
        int n4 = n + 372 - 14 - 18;
        n3 = n2 + 11;
        boolean bl = f >= (float)n4 && f < (float)(n4 + 18) && f2 >= (float)n3 && f2 < (float)(n3 + 18);
        Smooth.rect(class_3322, n4, n3, 18, 18, 9, this.c(bl ? 0x38FFFFFF : 0x24FFFFFF));
        Icons.draw(class_3322, Icons.Icon.CLOSE, n4 + 5, n3 + 5, 8, this.c(-167772161));
        this.hit("close", n4, n3, 18.0f, 18.0f, null);
        if (tab == Tab.MODULES) {
            int n5 = 96;
            int n6 = n4 - 6 - n5;
            boolean bl2 = !this.search.isEmpty();
            Smooth.rect(class_3322, n6, n3, n5, 18, 9, this.c(bl2 ? 0x33FFFFFF : 0x24FFFFFF));
            Icons.draw(class_3322, Icons.Icon.SEARCH, n6 + 7, n3 + 5, 8, this.c(-1711276033));
            String string2 = bl2 ? MonoKit.fit(this.search, "inter-regular.ttf", 5.0f, n5 - 30) + (System.currentTimeMillis() / 500L % 2L == 0L ? "|" : "") : "Search";
            MonoKit.mid(class_3322, string2, "inter-regular.ttf", n6 + 19, n3 + 9, 5.0f, this.c(bl2 ? -167772161 : 0x59FFFFFF));
        }
    }

    private void tabs(class_332 class_3322, int n, int n2, float f, float f2) {
        float f3 = 6.0f;
        float[] fArray = new float[Tab.values().length];
        for (Tab tabArray : (Tab[])LivePalette.tabs(Tab.values())) {
            fArray[tabArray.ordinal()] = MonoKit.w(tabArray.label, "inter-bold.ttf", 5.0f) + 20.0f;
            f3 += fArray[tabArray.ordinal()];
        }
        int n3 = Math.round((float)n + (372.0f - f3) / 2.0f);
        int n4 = n2 + 232 + 8;
        this.glass(class_3322, n3, n4, Math.round(f3), 22, 11);
        float f4 = n3 + 3;
        for (Tab tab : (Tab[])LivePalette.tabs(Tab.values())) {
            boolean bl;
            float f5 = fArray[tab.ordinal()];
            boolean bl2 = tab == GlassScreen.tab;
            boolean bl3 = bl = f >= f4 && f < f4 + f5 && f2 >= (float)n4 && f2 < (float)(n4 + 22);
            if (bl2) {
                Smooth.rect(class_3322, Math.round(f4), n4 + 3, Math.round(f5), 16, 8, this.c(-218103809));
            } else if (bl) {
                Smooth.rect(class_3322, Math.round(f4), n4 + 3, Math.round(f5), 16, 8, this.c(0x1AFFFFFF));
            }
            MonoKit.midCenter(class_3322, tab.label, "inter-bold.ttf", f4 + f5 / 2.0f, n4 + 11, 5.0f, this.c(bl2 ? -15658733 : -1711276033));
            this.hit("tab", f4, n4, f5, 22.0f, (Object)tab);
            f4 += f5;
        }
    }

    private void page(class_332 class_3322, int n, int n2, int n3, int n4) {
        int n5 = n + 12;
        int n6 = n2 + 44;
        int n7 = 348;
        int n8 = 176;
        Smooth.rect(class_3322, n5, n6, n7, n8, 14, this.c(0xFFFFFFF));
        this.renderPane(class_3322, n5 + 12, n6 + 8, n7 - 24, n8 - 16, n3, n4);
    }

    private void sober$originalList(class_332 class_3322, int n, int n2, int n3, int n4) {
        List<Module> list = this.modules();
        this.listX = n + 12;
        this.listY = n2 + 44;
        this.listW = 348;
        this.listH = 176;
        this.popRect = null;
        this.selectedRowTop = Float.NaN;
        Smooth.rect(class_3322, this.listX, this.listY, this.listW, this.listH, 14, this.c(0xFFFFFFF));
        if (openStyle == Open.PAGE && this.selected != null && list.contains(this.selected)) {
            this.settingsPage(class_3322, n3, n4);
            return;
        }
        if (list.isEmpty()) {
            MonoKit.midCenter(class_3322, "No modules found", "inter-bold.ttf", (float)this.listX + (float)this.listW / 2.0f, this.listY + 40, 6.5f, this.c(-167772161));
            MonoKit.midCenter(class_3322, "Check the spelling or try another word.", "inter-regular.ttf", (float)this.listX + (float)this.listW / 2.0f, this.listY + 52, 4.8f, this.c(-1711276033));
            return;
        }
        if (this.expandFor != this.selected) {
            this.expandFor = this.selected;
            this.expandH = 0.0f;
        }
        boolean bl = openStyle == Open.INLINE && this.selected != null && list.contains(this.selected);
        float f = Math.max(80.0f, (float)this.listH * 0.72f);
        float f2 = bl ? Math.min(Math.max(this.pane.contentHeight() * 0.76f, 20.0f), f) + 12.0f : 0.0f;
        this.expandH = MenuKit.approach(this.expandH, f2, 14.0f, this.delta);
        this.content = (float)(list.size() * 28) + this.expandH + 8.0f;
        this.scrollTarget = GlassScreen.clamp(this.scrollTarget, 0.0f, Math.max(0.0f, this.content - (float)this.listH));
        this.scroll = MenuKit.approach(this.scroll, this.scrollTarget, 12.0f, this.delta);
        boolean bl2 = n3 >= this.listX && n3 < this.listX + this.listW && n4 >= this.listY && n4 < this.listY + this.listH;
        class_3322.method_44379(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH);
        float f3 = (float)(this.listY + 4) - this.scroll;
        for (int i = 0; i < list.size(); ++i) {
            float f4;
            boolean bl3;
            Module module = list.get(i);
            boolean bl4 = bl3 = openStyle == Open.INLINE && module == this.selected && this.expandH > 0.5f;
            if (module == this.selected) {
                this.selectedRowTop = f3;
            }
            if ((f4 = f3 + 28.0f + (bl3 ? this.expandH : 0.0f)) >= (float)this.listY && f3 <= (float)(this.listY + this.listH)) {
                boolean bl5 = bl2 && (float)n4 >= f3 && (float)n4 < f3 + 28.0f;
                this.row(class_3322, module, this.listX, Math.round(f3), this.listW, bl5 || module == this.selected, bl3, i == list.size() - 1);
                if (bl3) {
                    int n5 = this.listX + 38;
                    int n6 = Math.round(f3 + 28.0f + 2.0f);
                    int n7 = this.listW - 38 - 14;
                    int n8 = Math.round(this.expandH) - 10;
                    if (n8 > 4) {
                        this.renderPane(class_3322, n5, n6, n7, n8, n3, n4);
                    }
                }
            }
            f3 = f4;
        }
        class_3322.method_44380();
        if (this.selected != null && list.contains(this.selected)) {
            if (openStyle == Open.SIDE && this.sideOpen > 0.02f) {
                this.sidePanel(class_3322, n, n2, n3, n4);
            } else if (openStyle == Open.POPOVER && !Float.isNaN(this.selectedRowTop)) {
                this.popover(class_3322, Math.round(this.selectedRowTop), n3, n4);
            }
        }
        if (this.content > (float)this.listH + 1.0f) {
            float f5 = (float)this.listH - 16.0f;
            float f6 = Math.max(16.0f, f5 * (float)this.listH / this.content);
            float f7 = (float)this.listY + 8.0f + (f5 - f6) * (this.scroll / Math.max(1.0f, this.content - (float)this.listH));
            Smooth.rect(class_3322, this.listX + this.listW - 4, Math.round(f7), 2, Math.round(f6), 1, this.c(0x4DFFFFFF));
        }
    }

    private void settingsHeader(class_332 class_3322, Module module, int n, int n2, int n3, boolean bl) {
        this.icon(class_3322, MonoKit.slug(module), n, n2, 18, -218103809);
        int n4 = n + n3;
        int n5 = n3 - 26 - 30 - (bl ? 22 : 0);
        MonoKit.mid(class_3322, MonoKit.fit(module.name, "inter-bold.ttf", 6.2f, n5), "inter-bold.ttf", n + 26, n2 + 6, 6.2f, this.c(-167772161));
        MonoKit.mid(class_3322, MonoKit.fit(module.description, "inter-regular.ttf", 4.3f, n5), "inter-regular.ttf", n + 26, (float)n2 + 14.5f, 4.3f, this.c(-1711276033));
        int n6 = n4 - 22 - (bl ? 22 : 0);
        boolean bl2 = module.isActive();
        Smooth.rect(class_3322, n6, n2 + 3, 22, 13, 6, this.c(bl2 ? GlassScreen.onColor() : 0x38FFFFFF));
        Smooth.rect(class_3322, bl2 ? n6 + 11 : n6 + 2, n2 + 5, 9, 9, 4, this.c(bl2 ? -14935010 : -1));
        this.hit("toggleSel", n6, n2 + 1, 22.0f, 17.0f, module);
        if (bl) {
            Smooth.rect(class_3322, n4 - 16, n2 + 2, 16, 16, 8, this.c(0x24FFFFFF));
            Icons.draw(class_3322, Icons.Icon.CLOSE, n4 - 12, n2 + 6, 8, this.c(-167772161));
            this.hit("closeSettings", n4 - 16, n2 + 2, 16.0f, 16.0f, null);
        }
    }

    private void sidePanel(class_332 class_3322, int n, int n2, int n3, int n4) {
        float f = 1.0f - this.sideOpen;
        int n5 = Math.round((float)(n + 372 + 10) - 16.0f * f);
        int n6 = n2;
        this.glass(class_3322, n5, n6, 196, 232, 22);
        this.hit("panel", n5, n6, 196.0f, 232.0f, null);
        this.settingsHeader(class_3322, this.selected, n5 + 12, n6 + 12, 172, true);
        class_3322.method_25294(n5 + 12, n6 + 38, n5 + 196 - 12, n6 + 39, this.c(0x1AFFFFFF));
        this.renderPane(class_3322, n5 + 12, n6 + 44, 172, 176, n3, n4);
    }

    private void popover(class_332 class_3322, int n, int n2, int n3) {
        int n4 = Math.round(Math.min(this.pane.contentHeight() * 0.76f + 52.0f, 168.0f));
        int n5 = this.listX + this.listW - 214 - 8;
        int n6 = n + 28 + 4;
        if (n6 + n4 > this.listY + this.listH + 30) {
            n6 = n - n4 - 4;
        }
        this.glass(class_3322, n5, n6, 214, n4, 16);
        int n7 = this.listX + this.listW - 14 - 34;
        boolean bl = n6 > n;
        int n8 = bl ? n6 : n6 + n4;
        Smooth.triangle(class_3322, n7, bl ? (float)(n8 - 2) : (float)(n8 + 2), 5.0f, this.c(0x40FFFFFF));
        this.popRect = new float[]{n5, n6, 214.0f, n4};
        this.hit("panel", n5, n6, 214.0f, n4, null);
        this.settingsHeader(class_3322, this.selected, n5 + 10, n6 + 9, 194, false);
        class_3322.method_25294(n5 + 10, n6 + 34, n5 + 214 - 10, n6 + 35, this.c(0x1AFFFFFF));
        this.renderPane(class_3322, n5 + 10, n6 + 40, 194, n4 - 48, n2, n3);
    }

    private void settingsPage(class_332 class_3322, int n, int n2) {
        int n3 = this.listX + 10;
        int n4 = this.listY + 8;
        String string = this.search.isEmpty() ? (category == Category.MOVEMENT ? "AC Off" : GlassScreen.category.title) : "Results";
        MonoKit.chevronLeft(class_3322, n3 + 2, n4 + 6, this.c(-855638017));
        MonoKit.mid(class_3322, string, "inter-regular.ttf", n3 + 8, n4 + 6, 5.0f, this.c(-855638017));
        this.hit("back", n3 - 4, n4 - 2, MonoKit.w(string, "inter-regular.ttf", 5.0f) + 18.0f, 16.0f, null);
        this.settingsHeader(class_3322, this.selected, n3, n4 + 18, this.listW - 24, false);
        class_3322.method_25294(n3, n4 + 44, this.listX + this.listW - 14, n4 + 45, this.c(0x1AFFFFFF));
        this.renderPane(class_3322, n3 + 4, n4 + 50, this.listW - 32, this.listH - 66, n, n2);
    }

    private void row(class_332 class_3322, Module module, int n, int n2, int n3, boolean bl, boolean bl2, boolean bl3) {
        int n4;
        String string;
        if (bl2 || bl) {
            Smooth.rect(class_3322, n + 4, n2, n3 - 8, 28, 11, this.c(bl2 ? 0x17FFFFFF : 0xFFFFFFF));
        }
        this.icon(class_3322, MonoKit.slug(module), n + 11, n2 + 5, 18, -218103809);
        boolean bl4 = module == this.binding;
        String string2 = MonoKit.fit(module.name, "inter-bold.ttf", 5.8f, n3 - 120);
        MonoKit.mid(class_3322, string2, "inter-bold.ttf", n + 38, (float)n2 + 10.5f, 5.8f, this.c(-167772161));
        String string3 = string = bl4 ? "..." : MonoKit.bind(module);
        if (!string.isEmpty()) {
            float f = (float)(n + 38) + MonoKit.w(string2, "inter-bold.ttf", 5.8f) + 6.0f;
            n4 = Math.max(10, Math.round(MonoKit.w(string, "inter-bold.ttf", 4.0f)) + 7);
            Smooth.rect(class_3322, Math.round(f), n2 + 5, n4, 11, 3, this.c(bl4 ? 0x66FFFFFF : 0x26FFFFFF));
            MonoKit.midCenter(class_3322, string, "inter-bold.ttf", f + (float)n4 / 2.0f, (float)n2 + 10.5f, 4.0f, this.c(-855638017));
        }
        int n5 = n + n3 - 14;
        MonoKit.mid(class_3322, MonoKit.fit(module.description, "inter-regular.ttf", 4.4f, n3 - 38 - 14 - 22 - 26), "inter-regular.ttf", n + 38, (float)n2 + 19.5f, 4.4f, this.c(-1711276033));
        n4 = n5 - 22;
        int n6 = n2 + 7;
        boolean bl5 = module.isActive();
        Smooth.rect(class_3322, n4, n6, 22, 13, 6, this.c(bl5 ? GlassScreen.onColor() : 0x38FFFFFF));
        Smooth.rect(class_3322, bl5 ? n4 + 11 : n4 + 2, n6 + 2, 9, 9, 4, this.c(bl5 ? -14935010 : -1));
        this.hit("card", n, n2, n3, 28.0f, module);
        if (GlassScreen.hasSettings(module)) {
            int n7 = n5 - 34;
            if (bl2) {
                MonoKit.chevronDown(class_3322, n7, (float)n2 + 14.0f, this.c(-167772161));
            } else {
                MonoKit.chevronRight(class_3322, n7, (float)n2 + 14.0f, this.c(bl ? -855638017 : 0x59FFFFFF));
            }
            this.hit("expand", n7 - 10, n2, 20.0f, 28.0f, module);
        }
        if (!bl3 && !bl2) {
            class_3322.method_25294(n + 38, n2 + 28 - 1, n + n3 - 14, n2 + 28, this.c(0x1AFFFFFF));
        }
    }

    private static boolean hasSettings(Module module) {
        if (MenuKit.opensMenu(module) || module.bindable()) {
            return true;
        }
        for (Setting<?> setting : module.getSettings()) {
            if (!setting.isVisible()) continue;
            return true;
        }
        return false;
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
        if (this.binding != null) {
            this.binding = null;
            return true;
        }
        boolean bl3 = bl2 = tab != Tab.MODULES && tab != Tab.SKINS || this.selected != null;
        if (bl2 && this.pane.click(d / (double)0.76f, d2 / (double)0.76f, n, bl)) {
            return true;
        }
        Hit hit = this.hitAt(d, d2);
        if (!(openStyle != Open.POPOVER || this.selected == null || hit != null && ("panel".equals(hit.kind()) || "toggleSel".equals(hit.kind())) || hit != null && hit.target() == this.selected && "expand".equals(hit.kind()))) {
            this.selected = null;
            this.pane.show(null);
            if (hit == null) {
                return true;
            }
        }
        if (hit == null) {
            if (tab == Tab.SKINS) {
                this.skins.click(d, d2, n);
            }
            return true;
        }
        switch (hit.kind()) {
            case "drag": {
                if (n != 0) break;
                this.dragging = true;
                this.grabX = d - (double)targetX;
                this.grabY = d2 - (double)targetY;
                break;
            }
            case "close": {
                this.method_25419();
                break;
            }
            case "tab": {
                if (hit.target() != tab) {
                    this.switchTab((Tab)((Object)hit.target()));
                }
                UiSounds.click();
                break;
            }
            case "cat": {
                tab = Tab.MODULES;
                category = PackLoot.choose((Category)((Object)hit.target()), this, category);
                this.search = "";
                this.selected = null;
                this.pane.show(null);
                this.scroll = 0.0f;
                this.scrollTarget = 0.0f;
                UiSounds.click();
                break;
            }
            case "expand": {
                this.clickModule((Module)hit.target(), 1);
                break;
            }
            case "toggleSel": {
                this.clickModule((Module)hit.target(), 0);
                break;
            }
            case "closeSettings": 
            case "back": {
                this.selected = null;
                this.pane.show(null);
                UiSounds.click();
                break;
            }
            case "card": {
                this.clickModule((Module)hit.target(), n);
                break;
            }
        }
        return true;
    }

    private void clickModule(Module module, int n) {
        if (n == 2) {
            this.binding = module.bindable() ? module : null;
            UiSounds.click();
        } else if (n != 1 && !MenuKit.opensMenu(module)) {
            module.toggle();
            MenuKit.touch(module);
            UiSounds.moduleToggle(module.isActive());
            SoberClient.CONFIG.save();
        } else {
            if (this.selected == module) {
                this.selected = null;
                this.pane.show(null);
            } else {
                this.select(module);
            }
            UiSounds.click();
        }
    }

    public boolean method_25403(class_11909 class_119092, double d, double d2) {
        double d3 = class_119092.comp_4798() / (double)this.z;
        double d4 = class_119092.comp_4799() / (double)this.z;
        if (this.dragging) {
            targetX = (float)(d3 - this.grabX);
            targetY = (float)(d4 - this.grabY);
            return true;
        }
        if (tab == Tab.SKINS && this.skins.drag(d3)) {
            return true;
        }
        return this.pane.drag(d3 / (double)0.76f, d4 / (double)0.76f) || super.method_25403(class_119092, d, d2);
    }

    public boolean method_25406(class_11909 class_119092) {
        if (this.dragging) {
            this.dragging = false;
            return true;
        }
        this.skins.release();
        return this.pane.release() || super.method_25406(class_119092);
    }

    public boolean method_25401(double d, double d2, double d3, double d4) {
        boolean bl;
        double d5 = d / (double)this.z;
        double d6 = d2 / (double)this.z;
        boolean bl2 = class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)341) || class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)345);
        boolean bl3 = class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)340);
        if (tab == Tab.SKINS) {
            this.skins.scroll(d4);
            return true;
        }
        boolean bl4 = bl = tab != Tab.MODULES || this.selected != null && (bl2 || this.pane.contentHeight() * 0.76f > this.expandH - 12.0f + 1.0f);
        if (bl && this.pane.scroll(d5 / (double)0.76f, d6 / (double)0.76f, d4, bl2, bl3)) {
            return true;
        }
        if (tab == Tab.MODULES) {
            this.scrollTarget = GlassScreen.clamp(this.scrollTarget - (float)d4 * 30.0f, 0.0f, Math.max(0.0f, this.content - (float)this.listH));
        }
        return true;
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
            SoberClient.CONFIG.save();
            return true;
        }
        if (tab == Tab.SKINS ? this.skins.key(n) : this.pane.key(class_119082)) {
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
        MenuOptions menuOptions = SoberClient.MODULES.get(MenuOptions.class);
        if (menuOptions != null && n == menuOptions.getKey() && this.search.isEmpty() && !this.pane.typing()) {
            this.method_25419();
            return true;
        }
        return super.method_25404(class_119082);
    }

    public boolean method_25400(class_11905 class_119052) {
        if (this.closing || !class_119052.method_74227()) {
            return true;
        }
        if (tab == Tab.SKINS) {
            this.skins.typed(class_119052.method_74226());
            return true;
        }
        if (this.pane.typed(class_119052) || tab != Tab.MODULES) {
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
            this.scroll = 0.0f;
            this.scrollTarget = 0.0f;
            UiSounds.key(1.0f);
        }
        return true;
    }

    public void method_25419() {
        if (!this.closing) {
            this.pane.commit();
            this.binding = null;
            this.dragging = false;
            this.closing = true;
            UiSounds.close();
        }
    }

    public void method_25432() {
        SoberClient.CONFIG.save();
    }

    private void moduleList(class_332 class_3322, int n, int n2, int n3, int n4) {
        if (category == Category.PACKS && this.search.isEmpty()) {
            Packs.draw(this, class_3322, n + 12, n2 + 44, 348, 176, n3, n4);
            return;
        }
        this.sober$originalList(class_3322, n, n2, n3, n4);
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

    private record Hit(String kind, float x, float y, float w, float h, Object target) {
        boolean contains(double d, double d2) {
            return d >= (double)this.x && d2 >= (double)this.y && d < (double)(this.x + this.w) && d2 < (double)(this.y + this.h);
        }
    }

    public static enum Open {
        INLINE("In The List"),
        SIDE("Side Panel"),
        POPOVER("Popover"),
        PAGE("Own Page");

        private final String title;

        private Open(String string2) {
            this.title = string2;
        }

        public String toString() {
            return this.title;
        }
    }
}

