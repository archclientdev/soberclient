/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.LivePalette;
import dev.sober.gui.MenuOptions;

public final class UiTheme {
    private UiTheme() {
    }

    public static Preset preset() {
        MenuOptions menuOptions = SoberClient.MODULES == null ? null : SoberClient.MODULES.get(MenuOptions.class);
        return menuOptions == null ? Preset.Frost : menuOptions.theme.get();
    }

    public static int accent() {
        return LivePalette.rgb();
    }

    public static int tint() {
        Preset preset = UiTheme.preset();
        if (preset == Preset.Custom) {
            return UiTheme.mixRgb(UiTheme.accent(), 0, 0.25f);
        }
        return preset.tint;
    }

    public static int deep() {
        Preset preset = UiTheme.preset();
        if (preset == Preset.Custom) {
            return UiTheme.mixRgb(UiTheme.accent(), 0, 0.88f);
        }
        return preset.deep;
    }

    public static int text() {
        return UiTheme.preset().text;
    }

    public static boolean colored() {
        return UiTheme.preset().colored;
    }

    public static int argb(int n, float f) {
        int n2 = Math.round(Math.max(0.0f, Math.min(1.0f, f)) * 255.0f);
        return n2 << 24 | n & 0xFFFFFF;
    }

    public static int mixRgb(int n, int n2, float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        int n3 = Math.round((float)(n >> 16 & 0xFF) + (float)((n2 >> 16 & 0xFF) - (n >> 16 & 0xFF)) * f);
        int n4 = Math.round((float)(n >> 8 & 0xFF) + (float)((n2 >> 8 & 0xFF) - (n >> 8 & 0xFF)) * f);
        int n5 = Math.round((float)(n & 0xFF) + (float)((n2 & 0xFF) - (n & 0xFF)) * f);
        return n3 << 16 | n4 << 8 | n5;
    }

    public static enum Preset {
        Frost("Frost", 0xF2F4FF, 0xFFFFFF, 790036, 0xF5F7FF, false),
        Sakura("Sakura", 16757721, 15240128, 2756126, 0xFFF4FA, true),
        Lilac("Lilac", 13219327, 10322674, 1511212, 0xF7F3FF, true),
        Midnight("Midnight", 9417983, 4482776, 461854, 0xF0F5FF, true),
        Mint("Mint", 10483154, 4179866, 399892, 0xF0FFF9, true),
        Ember("Ember", 16757642, 15231034, 2099716, 0xFFF6F0, true),
        Noir("Noir", 0xFFFFFF, 2894896, 0, 0xFFFFFF, true),
        Custom("Custom", 0xFFFFFF, 0xFFFFFF, 790036, 0xFFFFFF, true);

        public final String title;
        public final int accent;
        public final int tint;
        public final int deep;
        public final int text;
        public final boolean colored;

        private Preset(String string2, int n2, int n3, int n4, int n5, boolean bl) {
            this.title = string2;
            this.accent = n2;
            this.tint = n3;
            this.deep = n4;
            this.text = n5;
            this.colored = bl;
        }

        public String toString() {
            return this.title;
        }
    }
}

