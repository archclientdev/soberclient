/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.MenuKit;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.MonoKit;
import dev.sober.gui.Profiles;
import dev.sober.gui.PublicCodes;
import dev.sober.gui.Smooth;
import dev.sober.gui.Theme;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dusk.bridge.Addons;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class ConfigPanel
extends Module {
    public static final ConfigPanel INSTANCE = new ConfigPanel();
    static Profiles db;
    static int selected;
    static boolean editing;
    static boolean replaceName;
    static String buffer;
    static String msg;
    static int confirm;
    static long until;
    static final String FONT = "xuong-regular.ttf";
    static final List<Button> buttons;
    static boolean codeField;

    private ConfigPanel() {
        super("Configs", "Saved module switches", Category.CONFIG);
    }

    static boolean ready() {
        if (db == null) {
            try {
                db = new Profiles(FabricLoader.getInstance().getConfigDir().resolve("sober-module-slots.properties"));
                selected = Math.max(0, ConfigPanel.db.active);
            }
            catch (Exception exception) {
                msg = "Could not open saved profiles.";
                return false;
            }
        }
        return true;
    }

    public static int active() {
        return ConfigPanel.ready() ? ConfigPanel.db.active : -1;
    }

    public static String title(int n) {
        return ConfigPanel.ready() && n >= 0 && n < 5 && ConfigPanel.db.slots[n] != null ? ConfigPanel.db.slots[n].name() : "";
    }

    static boolean include(Module module) {
        return Addons.share(module) && !(module instanceof MenuOptions) && module.category != Category.CONFIG && !Set.of("Auto Sell", "Auction Sniper", "Panic Order").contains(module.name);
    }

    static Set<String> snapshot() {
        TreeSet<String> treeSet = new TreeSet<String>();
        for (Module module : SoberClient.MODULES.all()) {
            if (!ConfigPanel.include(module) || !module.isActive()) continue;
            treeSet.add(module.name);
        }
        return treeSet;
    }

    static String apply(Set<String> set) {
        for (boolean bl : new boolean[]{false, true}) {
            for (Module module : SoberClient.MODULES.all()) {
                if (!ConfigPanel.include(module) || set.contains(module.name) != bl || module.isActive() == bl) continue;
                module.setEnabled(bl);
            }
        }
        SoberClient.CONFIG.save();
        return ConfigPanel.snapshot().equals(set) ? (ConfigPanel.db.active < 0 ? "Previous modules restored." : "Config on. Switch off to restore.") : "Some modules unavailable. Check switches.";
    }

    public static void reset() {
        editing = false;
        msg = "";
        confirm = -1;
        buttons.clear();
    }

    public static boolean typing() {
        return editing;
    }

    static void label(class_332 class_3322, String string, int n, int n2, int n3, float f, int n4) {
        MonoKit.mid(class_3322, MonoKit.fit(string, FONT, f, n3), FONT, n, n2, f, n4);
    }

    static void button(class_332 class_3322, int n, String string, int n2, int n3, int n4, int n5, int n6, int n7, boolean bl, boolean bl2) {
        Button button = new Button(n, n2, n3, n4, n5);
        if (bl2) {
            buttons.add(button);
        }
        int n8 = bl ? Theme.accent() : -1;
        int n9 = (bl ? 76 : 20) + (bl2 && button.over(n6, n7) ? 36 : 0);
        MonoKit.rect(class_3322, n2, n3, n4, n5, Math.min(7, n5 / 3), MenuKit.withAlpha(n8, n9));
        if (bl) {
            Smooth.outline(class_3322, n2, n3, n4, n5, Math.min(7, n5 / 3), MenuKit.withAlpha(n8, 186));
        }
        float f = Math.min(12.0f, (float)n5 * 0.58f);
        MonoKit.midCenter(class_3322, MonoKit.fit(string, FONT, f, n4 - 8), FONT, (float)n2 + (float)n4 * 0.5f, (float)n3 + (float)n5 * 0.5f, f, bl2 ? -1 : Integer.MAX_VALUE);
    }

    public static void draw(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6, float f, float f2) {
        int n7;
        int n8;
        int n9;
        int n10;
        int n11;
        boolean bl;
        int n12;
        buttons.clear();
        if (!ConfigPanel.ready()) {
            ConfigPanel.label(class_3322, msg, n, n2 + 12, n3, 11.0f, -1);
            return;
        }
        int n13 = 4;
        int n14 = n3 * 34 / 100;
        int n15 = n + n14 + 8;
        int n16 = n3 - n14 - 8;
        int n17 = Math.min(42, n4 / 5);
        int n18 = n17 - n13;
        int n19 = n2 + (n4 - n17 * 5) / 2;
        int n20 = Theme.accent();
        for (int i = 0; i < 5; ++i) {
            n12 = n19 + i * n17;
            bl = i == selected;
            Button button = new Button(i, n, n12, n14, n18);
            buttons.add(button);
            n11 = bl ? n20 : -1;
            MonoKit.rect(class_3322, n, n12, n14, n18, 7, MenuKit.withAlpha(n11, (bl ? 62 : 16) + (button.over(n5, n6) ? 23 : 0)));
            Smooth.outline(class_3322, n, n12, n14, n18, 7, MenuKit.withAlpha(n11, bl ? 185 : 42));
            n10 = Math.min(23, n18 - 4);
            n9 = n12 + n18 / 2;
            MonoKit.rect(class_3322, n + 4, n9 - n10 / 2, n10, n10, Math.min(6, n10 / 2), MenuKit.withAlpha(i == ConfigPanel.db.active ? -11279954 : -1, i == ConfigPanel.db.active ? 135 : 24));
            MonoKit.midCenter(class_3322, (String)(i == ConfigPanel.db.active ? "ON" : "0" + (i + 1)), FONT, (float)(n + 4) + (float)n10 * 0.5f, n9, Math.min(10.0f, (float)n10 * 0.56f), -1);
            n8 = ConfigPanel.db.slots[i] == null ? 1 : 0;
            ConfigPanel.label(class_3322, n8 != 0 ? "Empty slot" : ConfigPanel.title(i), n + n10 + 9, n9, n14 - n10 - 14, Math.min(12.0f, (float)n18 * 0.53f), n8 != 0 ? -1711276033 : -1);
        }
        Profiles.Slot slot = ConfigPanel.db.slots[selected];
        n12 = slot != null ? 1 : 0;
        bl = ConfigPanel.db.active == selected;
        MonoKit.rect(class_3322, n15, n19, n16, 5 * n17 - n13, 9, 940578082);
        Smooth.outline(class_3322, n15, n19, n16, 5 * n17 - n13, 9, 0x42FFFFFF);
        n15 += 6;
        n16 -= 12;
        int n21 = (5 * n17 - n13 - 8) / 6;
        n11 = n19 + 5;
        n10 = n21 - 3;
        for (n9 = 0; n9 < 2; ++n9) {
            n8 = n11 + n9 * n21;
            int n22 = n16 / 5;
            ConfigPanel.label(class_3322, n9 == 0 ? "Name" : "Prefix", n15 + 2, n8 + n10 / 2, n22 - 4, Math.min(11.0f, (float)n10 * 0.6f), -822083585);
            int n23 = editing && codeField == (n9 == 1) ? 1 : (n7 = 0);
            String string = n7 != 0 ? buffer + "|" : (n9 == 0 ? (n12 != 0 ? slot.name() : "Name your config") : (ConfigPanel.alias().isEmpty() ? "Optional, e.g. sober-67" : ConfigPanel.alias()));
            ConfigPanel.button(class_3322, n9 == 0 ? 5 : 10, string, n15 + n22, n8, n16 - n22, n10, n5, n6, n7 != 0, true);
        }
        n9 = (n16 - n13) / 2;
        int[] nArray = new int[]{6, 7, 11, 9, 8, 12};
        String[] stringArray = new String[]{editing ? "Done" : (n12 != 0 ? "Save changes" : "Save current"), bl ? "Turn off" : "Turn on", "Copy short", "Paste code", "Copy full", "Clear prefix"};
        for (n7 = 0; n7 < 6; ++n7) {
            int n24;
            int n25 = nArray[n7];
            switch (n25) {
                case 7: 
                case 8: {
                    int n26 = n12;
                    break;
                }
                case 9: {
                    int n26;
                    if (!bl) {
                        n26 = 1;
                        break;
                    }
                    n26 = 0;
                    break;
                }
                case 11: {
                    int n26 = n12;
                    break;
                }
                case 12: {
                    int n26;
                    if (!ConfigPanel.alias().isEmpty()) {
                        n26 = 1;
                        break;
                    }
                    n26 = 0;
                    break;
                }
                default: {
                    int n26 = n24 = 1;
                }
            }
            ConfigPanel.button(class_3322, n25, confirm == n25 && System.nanoTime() < until ? (n25 == 11 ? "Make public?" : "Replace?") : stringArray[n7], n15 + n7 % 2 * (n9 + n13), n11 + (2 + n7 / 2) * n21, n9, n10, n5, n6, n7 == (n12 != 0 ? 1 : 0), n24 != 0);
        }
        String string = editing ? (codeField ? "3-26 letters, digits, - or _" : "Enter to save name") : (n12 != 0 ? (bl ? ConfigPanel.snapshot() : slot.on()).size() + " enabled   /   Module switches only" : "Save a setup or import a code");
        ConfigPanel.label(class_3322, msg.isEmpty() ? string : msg, n15 + 3, n11 + 5 * n21 + n10 / 2, n16 - 6, Math.min(11.0f, (float)n10 * 0.6f), -1118465);
    }

    static String alias() {
        return ConfigPanel.db.labels[selected];
    }

    static List<String> catalog() {
        TreeSet<String> treeSet = new TreeSet<String>();
        for (Module module : SoberClient.MODULES.all()) {
            if (!ConfigPanel.include(module)) continue;
            treeSet.add(module.name);
        }
        return List.copyOf(treeSet);
    }

    static void storeImport(String string, String string2) throws IOException {
        Profiles.Slot slot = string.startsWith("~") ? new Profiles.Slot(string2.isEmpty() ? "Imported" : string2, PublicCodes.decode(ConfigPanel.catalog(), string)) : Profiles.parse(string);
        String string3 = ConfigPanel.alias();
        ConfigPanel.db.labels[ConfigPanel.selected] = string2;
        try {
            db.store(selected, slot);
        }
        catch (IOException iOException) {
            ConfigPanel.db.labels[ConfigPanel.selected] = string3;
            throw iOException;
        }
        confirm = -1;
        msg = "Imported. Turn on to apply.";
    }

    static boolean replace(int n) {
        if (confirm == n && System.nanoTime() < until) {
            return true;
        }
        confirm = n;
        until = System.nanoTime() + 3500000000L;
        msg = "Click again to replace this slot.";
        return false;
    }

    static void commit() throws IOException {
        if (codeField) {
            String string = ConfigPanel.alias();
            try {
                ConfigPanel.db.labels[ConfigPanel.selected] = buffer.isBlank() ? "" : PublicCodes.clean(buffer);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                msg = "Use 3-26 letters, digits, - or _";
                return;
            }
            try {
                db.write();
            }
            catch (IOException iOException) {
                ConfigPanel.db.labels[ConfigPanel.selected] = string;
                throw iOException;
            }
            editing = false;
            msg = "Code saved locally.";
            return;
        }
        String string = buffer.strip();
        if (!Profiles.valid(string)) {
            msg = "Enter a name first.";
            return;
        }
        Profiles.Slot slot = ConfigPanel.db.slots[selected];
        db.store(selected, new Profiles.Slot(string, slot == null ? ConfigPanel.snapshot() : slot.on()));
        editing = false;
        msg = slot == null ? "Current modules saved." : "Name updated.";
    }

    public static boolean click(double d, double d2, int n, boolean bl) {
        if (n != 0 || db == null) {
            return false;
        }
        for (Button button : buttons) {
            if (!button.over(d, d2)) continue;
            int n2 = button.id;
            msg = "";
            try {
                if (editing) {
                    if (n2 == (codeField ? 10 : 5)) {
                        return true;
                    }
                    ConfigPanel.commit();
                    if (editing || n2 == 6) {
                        return true;
                    }
                }
                if (n2 != confirm) {
                    confirm = -1;
                }
                if (n2 < 5) {
                    selected = n2;
                    return true;
                }
                Profiles.Slot slot = ConfigPanel.db.slots[selected];
                switch (n2) {
                    case 10: {
                        codeField = true;
                        buffer = ConfigPanel.alias();
                        editing = true;
                        replaceName = true;
                        break;
                    }
                    case 5: {
                        codeField = false;
                        buffer = ConfigPanel.title(selected);
                        editing = true;
                        replaceName = true;
                        break;
                    }
                    case 6: {
                        if (slot == null) {
                            codeField = false;
                            buffer = "";
                            editing = true;
                            replaceName = false;
                            msg = "Type a name and press Enter.";
                            break;
                        }
                        if (selected != ConfigPanel.db.active && !ConfigPanel.replace(n2)) break;
                        db.store(selected, new Profiles.Slot(slot.name(), ConfigPanel.snapshot()));
                        msg = "Current modules saved.";
                        confirm = -1;
                        break;
                    }
                    case 7: {
                        if (slot == null) break;
                        msg = ConfigPanel.apply(db.toggle(selected, ConfigPanel.snapshot()));
                        break;
                    }
                    case 8: {
                        if (slot == null) break;
                        if (ConfigPanel.db.active == selected) {
                            slot = new Profiles.Slot(slot.name(), ConfigPanel.snapshot());
                            db.store(selected, slot);
                        }
                        class_310.method_1551().field_1774.method_1455(ConfigPanel.alias().isEmpty() ? slot.code() : PublicCodes.envelope(ConfigPanel.alias(), slot));
                        msg = "Code copied to clipboard.";
                        break;
                    }
                    case 9: {
                        String string;
                        if (selected == ConfigPanel.db.active) break;
                        String string2 = class_310.method_1551().field_1774.method_1460().strip();
                        int n3 = string2.indexOf(58);
                        String string3 = string = n3 < 0 ? "" : PublicCodes.clean(string2.substring(0, n3));
                        if (slot == null || ConfigPanel.replace(n2)) {
                            ConfigPanel.storeImport(string2.substring(n3 + 1), string);
                        }
                        break;
                    }
                    case 11: {
                        if (slot == null) break;
                        String string = PublicCodes.compact(ConfigPanel.catalog(), selected == ConfigPanel.db.active ? ConfigPanel.snapshot() : slot.on());
                        String string4 = ConfigPanel.alias().isEmpty() ? string : ConfigPanel.alias() + ":" + string;
                        class_310.method_1551().field_1774.method_1455(string4);
                        msg = "Copied " + string4.length() + " characters. Same build only.";
                        break;
                    }
                    case 12: {
                        buffer = "";
                        codeField = true;
                        ConfigPanel.commit();
                        msg = "Prefix cleared.";
                    }
                }
            }
            catch (IllegalArgumentException illegalArgumentException) {
                msg = "Invalid code or different build.";
            }
            catch (Exception exception) {
                msg = "Could not complete action.";
            }
            return true;
        }
        return false;
    }

    public static boolean key(class_11908 class_119082) {
        if (!editing) {
            return false;
        }
        switch (class_119082.comp_4795()) {
            case 256: {
                editing = false;
                break;
            }
            case 259: {
                replaceName = false;
                if (buffer.isEmpty()) break;
                buffer = buffer.substring(0, buffer.length() - 1);
                break;
            }
            case 257: 
            case 335: {
                try {
                    ConfigPanel.commit();
                }
                catch (IOException iOException) {
                    msg = "Could not save.";
                }
                break;
            }
            case 65: {
                if ((class_119082.comp_4797() & 2) == 0) break;
                buffer = "";
            }
        }
        return true;
    }

    public static boolean typed(class_11905 class_119052) {
        if (!editing) {
            return false;
        }
        String string = class_119052.method_74226();
        if (string.matches("[a-zA-Z0-9 _.-]")) {
            if (replaceName) {
                buffer = "";
            }
            replaceName = false;
            if (buffer.length() < 26) {
                buffer = buffer + string;
            }
        }
        return true;
    }

    static {
        buffer = "";
        msg = "";
        confirm = -1;
        buttons = new ArrayList<Button>();
    }

    record Button(int id, int x, int y, int w, int h) {
        boolean over(double d, double d2) {
            return d >= (double)this.x && d < (double)(this.x + this.w) && d2 >= (double)this.y && d2 < (double)(this.y + this.h);
        }
    }
}

